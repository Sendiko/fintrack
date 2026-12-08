package id.my.sendiko.fintrack.transaction.list.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.my.sendiko.fintrack.core.network.utils.asUiText
import id.my.sendiko.fintrack.core.network.utils.onError
import id.my.sendiko.fintrack.transaction.core.domain.TransactionRepository
import id.my.sendiko.fintrack.transaction.core.domain.model.TransactionType
import id.my.sendiko.fintrack.transaction.list.presentation.components.TransactionMonth
import id.my.sendiko.fintrack.transaction.list.presentation.components.toTransactionMonth
import id.my.sendiko.fintrack.wallet.core.domain.WalletRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.Month

class ListTransactionViewModel(
    val repository: TransactionRepository,
    val walletRepository: WalletRepository,
) : ViewModel() {

    private var isMonthInitialized = false
    private val _allTransactions = repository.observeTransactions()
    private val _wallets = walletRepository.observeWallets()
    private val _state = MutableStateFlow(ListTransactionState())

    val state = combine(
        _state,
        _allTransactions,
        _wallets,
    ) { state, allTransactions, wallets ->
        val validSelectedWalletId = state.selectedWalletId?.takeIf { selectedId ->
            wallets.isEmpty() || wallets.any { it.id == selectedId }
        }
        val availableMonths = buildSet {
            add(TransactionMonth.current())
            state.selectedMonth?.let(::add)
            allTransactions.forEach { add(it.createdAt.date.toTransactionMonth()) }
        }.sortedDescending()

        val monthAndWalletTransactions = allTransactions.filter { item ->
            val matchesMonth = state.selectedMonth == null ||
                item.createdAt.date.toTransactionMonth() == state.selectedMonth
            val matchesWallet = validSelectedWalletId == null ||
                item.wallet.id == validSelectedWalletId
            matchesMonth && matchesWallet
        }

        val totalIncome = monthAndWalletTransactions
            .filter { it.type == TransactionType.INCOME }
            .sumOf { it.amount.toDouble() }
        val totalExpense = monthAndWalletTransactions
            .filter { it.type == TransactionType.EXPENSE }
            .sumOf { it.amount.toDouble() }
        val netAmount = totalIncome - totalExpense

        val filtered = monthAndWalletTransactions
            .sortedByDescending { it.createdAt }
            .filter { item ->
                val matchesType = state.selectedType == null || item.type == state.selectedType
                val matchesQuery = state.searchQuery.isBlank() ||
                    item.merchant.contains(state.searchQuery, ignoreCase = true) ||
                    item.category.name.contains(state.searchQuery, ignoreCase = true) ||
                    item.wallet.name.contains(state.searchQuery, ignoreCase = true)
                matchesType && matchesQuery
            }
        state.copy(
            transactions = filtered,
            wallets = wallets,
            selectedWalletId = validSelectedWalletId,
            availableMonths = availableMonths,
            totalIncome = totalIncome,
            totalExpense = totalExpense,
            netAmount = netAmount,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ListTransactionState())

    fun initializeMonth(year: Int?, monthNumber: Int?) {
        if (isMonthInitialized) return
        val month = monthNumber?.let { Month.entries.getOrNull(it - 1) } ?: return
        val targetYear = year ?: return
        isMonthInitialized = true
        _state.update {
            it.copy(
                selectedMonth = TransactionMonth(
                    year = targetYear,
                    month = month,
                )
            )
        }
    }

    fun onEvent(event: ListTransactionEvent) {
        when (event) {
            ListTransactionEvent.LoadData -> syncData(force = false)
            ListTransactionEvent.OnRefresh -> syncData(force = true)
            is ListTransactionEvent.OnTypeChanged -> {
                _state.update { it.copy(selectedType = event.type) }
            }
            is ListTransactionEvent.OnWalletSelected -> {
                _state.update { it.copy(selectedWalletId = event.walletId) }
            }
            is ListTransactionEvent.OnMonthSelected -> {
                _state.update { it.copy(selectedMonth = event.month) }
            }
            is ListTransactionEvent.OnSearchQueryChanged -> {
                _state.update { it.copy(searchQuery = event.query) }
            }
        }
    }

    private fun setLoading(loading: Boolean) {
        _state.update { it.copy(isLoading = loading) }
    }

    private fun syncData(force: Boolean) {
        viewModelScope.launch {
            if (force || state.value.transactions.isEmpty()) {
                setLoading(true)
            }
            walletRepository.syncWallets(force = force)
            repository.syncTransactions(force = force)
                .onError { error ->
                    _state.update { it.copy(message = error.asUiText().asString(), isError = true) }
                }
            setLoading(false)
        }
    }

}