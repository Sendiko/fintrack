package id.my.sendiko.fintrack.transaction.list.presentation

import id.my.sendiko.fintrack.transaction.core.domain.model.TransactionType
import id.my.sendiko.fintrack.transaction.core.domain.model.TransactionWithCategoryAndWallet
import id.my.sendiko.fintrack.transaction.list.presentation.components.TransactionMonth
import id.my.sendiko.fintrack.wallet.core.domain.Wallet

data class ListTransactionState(
    val isSuccess: Boolean = false,
    val isError: Boolean = false,
    val isLoading: Boolean = false,
    val message: String = "",
    val transactions: List<TransactionWithCategoryAndWallet> = emptyList(),
    val wallets: List<Wallet> = emptyList(),
    val selectedType: TransactionType? = null,
    val selectedWalletId: String? = null,
    val selectedMonth: TransactionMonth? = TransactionMonth.current(),
    val availableMonths: List<TransactionMonth> = listOf(TransactionMonth.current()),
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val netAmount: Double = 0.0,
    val searchQuery: String = "",
)
