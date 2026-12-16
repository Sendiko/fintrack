package id.my.sendiko.fintrack.wallet.list.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fintrack.composeapp.generated.resources.Res
import fintrack.composeapp.generated.resources.wallet_number_copied
import id.my.sendiko.fintrack.core.network.utils.asUiText
import id.my.sendiko.fintrack.core.network.utils.onError
import id.my.sendiko.fintrack.core.network.utils.onSuccess
import id.my.sendiko.fintrack.transaction.core.domain.TransactionRepository
import id.my.sendiko.fintrack.transaction.core.domain.model.TransactionType
import id.my.sendiko.fintrack.transaction.core.domain.model.TransactionWithCategoryAndWallet
import id.my.sendiko.fintrack.transaction.list.presentation.components.TransactionMonth
import id.my.sendiko.fintrack.transaction.list.presentation.components.toTransactionMonth
import id.my.sendiko.fintrack.wallet.core.domain.Wallet
import id.my.sendiko.fintrack.wallet.core.domain.WalletRepository
import id.my.sendiko.fintrack.wallet.core.domain.WalletType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString

class ListWalletViewModel(
    private val repository: WalletRepository,
    private val transactionRepository: TransactionRepository,
) : ViewModel() {

    private val _token = repository.getToken()
    private val _userId = repository.getUserId()
    private val _wallets = repository.observeWallets()
    private val _transactions = transactionRepository.observeTransactions()
    private val _state = MutableStateFlow(ListWalletState())
    val state = combine(
        _token,
        _userId,
        _wallets,
        _transactions,
        _state,
    ) { token, userId, wallets, transactions, state ->
        val totalBalance = wallets.sumOf { it.amount }
        val assetAllocation = calculateAssetAllocation(wallets)
        val monthlyChangePercentage = calculateMonthlyChangePercentage(
            totalBalance = totalBalance,
            wallets = wallets,
            transactions = transactions,
        )
        state.copy(
            token = token,
            userId = userId,
            wallets = wallets,
            totalBalance = totalBalance,
            monthlyChangePercentage = monthlyChangePercentage,
            assetAllocation = assetAllocation,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ListWalletState())

    fun onEvent(event: ListWalletEvent) {
        when (event) {
            ListWalletEvent.OnLoadData -> syncData(force = false)
            ListWalletEvent.OnRefresh -> syncData(force = true)
            is ListWalletEvent.OnBalanceViewChanged -> changeBalanceView(event.isVisible)
            is ListWalletEvent.OnShowDeleteDialog -> showDeleteDialog(event.walletId)
            ListWalletEvent.OnDismissDeleteDialog -> dismissDeleteDialog()
            ListWalletEvent.OnDelete -> deleteWallet()
            ListWalletEvent.OnNumberCopied -> onNumberCopied()
            ListWalletEvent.ClearMessage -> clearMessage()
        }
    }

    private fun onNumberCopied() {
        viewModelScope.launch {
            val copiedMessage = getString(Res.string.wallet_number_copied)
            _state.update { it.copy(message = copiedMessage) }
        }
    }

    private fun clearMessage() {
        _state.update { it.copy(message = "") }
    }

    private fun setLoading(loading: Boolean) {
        _state.update { it.copy(isLoading = loading) }
    }

    private fun showDeleteDialog(walletId: String) {
        _state.update { it.copy(showDeleteDialog = true, walletId = walletId) }
    }

    private fun dismissDeleteDialog() {
        _state.update { it.copy(showDeleteDialog = false) }
    }

    private fun changeBalanceView(visible: Boolean) {
        _state.update { it.copy(balanceVisible = visible) }
    }

    private fun syncData(force: Boolean) {
        viewModelScope.launch {
            if (force || state.value.wallets.isEmpty()) {
                setLoading(true)
            }
            launch {
                transactionRepository.syncTransactions(force = force)
            }
            repository.syncWallets(force = force)
                .onError { error ->
                    _state.update {
                        it.copy(message = error.asUiText().asString())
                    }
                }
            setLoading(false)
        }
    }

    private fun deleteWallet() {
        viewModelScope.launch {
            setLoading(true)
            dismissDeleteDialog()
            repository.deleteWallet(state.value.walletId)
                .onSuccess { result ->
                    _state.update { it.copy(message = result) }
                }
                .onError { error ->
                    _state.update { it.copy(message = error.asUiText().asString()) }
                }
            setLoading(false)
        }
    }

    private fun calculateAssetAllocation(wallets: List<Wallet>): WalletAssetAllocation {
        var bankTotal = 0.0
        var eWalletTotal = 0.0
        var otherTotal = 0.0

        wallets.forEach { wallet ->
            val positiveAmount = wallet.amount.coerceAtLeast(0.0)
            when (WalletType.fromRaw(wallet.type)) {
                WalletType.CARD -> bankTotal += positiveAmount
                WalletType.E_MONEY -> eWalletTotal += positiveAmount
                WalletType.CASH -> otherTotal += positiveAmount
            }
        }

        val grandTotal = bankTotal + eWalletTotal + otherTotal
        if (grandTotal <= 0.0) {
            return WalletAssetAllocation()
        }

        val fractions = listOf(
            bankTotal / grandTotal,
            eWalletTotal / grandTotal,
            otherTotal / grandTotal,
        )
        val percentages = distributePercentages(fractions)

        return WalletAssetAllocation(
            bankPercentage = percentages[0],
            eWalletPercentage = percentages[1],
            otherPercentage = percentages[2],
            bankFraction = fractions[0].toFloat(),
            eWalletFraction = fractions[1].toFloat(),
            otherFraction = fractions[2].toFloat(),
        )
    }

    private fun distributePercentages(fractions: List<Double>): List<Int> {
        val exacts = fractions.map { it * 100.0 }
        val floors = exacts.map { it.toInt() }.toMutableList()
        var remaining = 100 - floors.sum()
        val order = exacts.indices.sortedByDescending { exacts[it] - floors[it] }
        var index = 0
        while (remaining > 0 && index < order.size) {
            floors[order[index]] += 1
            remaining -= 1
            index += 1
        }
        return floors
    }

    private fun calculateMonthlyChangePercentage(
        totalBalance: Double,
        wallets: List<Wallet>,
        transactions: List<TransactionWithCategoryAndWallet>,
    ): Double? {
        if (wallets.isEmpty()) return null
        val currentMonth = TransactionMonth.current()
        val currentMonthTransactions = transactions.filter {
            it.createdAt.date.toTransactionMonth() == currentMonth
        }
        if (currentMonthTransactions.isEmpty()) {
            return if (totalBalance > 0.0) 0.0 else null
        }
        val netThisMonth = currentMonthTransactions.sumOf { item ->
            when (item.type) {
                TransactionType.INCOME -> item.amount.toDouble()
                TransactionType.EXPENSE -> -item.amount.toDouble()
            }
        }
        val openingBalance = totalBalance - netThisMonth
        return when {
            openingBalance > 0.0 -> (netThisMonth / openingBalance) * 100.0
            netThisMonth > 0.0 -> 100.0
            netThisMonth < 0.0 -> -100.0
            else -> 0.0
        }
    }
}
