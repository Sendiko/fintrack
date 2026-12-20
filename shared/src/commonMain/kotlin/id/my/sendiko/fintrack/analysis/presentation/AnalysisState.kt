package id.my.sendiko.fintrack.analysis.presentation

import id.my.sendiko.fintrack.analysis.domain.model.AnalysisDateRange
import id.my.sendiko.fintrack.analysis.domain.model.AnalysisRangeType
import id.my.sendiko.fintrack.analysis.domain.model.CashflowSummary
import id.my.sendiko.fintrack.analysis.domain.model.SpendingAnalysis
import id.my.sendiko.fintrack.analysis.domain.model.WalletBreakdownItem
import id.my.sendiko.fintrack.core.presentation.UiText
import id.my.sendiko.fintrack.transaction.core.domain.model.TransactionWithCategoryAndWallet
import id.my.sendiko.fintrack.wallet.core.domain.Wallet
import kotlinx.datetime.LocalDate

data class AnalysisState(
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val selectedRangeType: AnalysisRangeType = AnalysisRangeType.MONTH,
    val customStartDate: LocalDate? = null,
    val customEndDate: LocalDate? = null,
    val resolvedRange: AnalysisDateRange? = null,
    val includeTransfers: Boolean = false,
    val showUnusedCategories: Boolean = false,
    val showCustomDatePicker: Boolean = false,
    val spending: SpendingAnalysis? = null,
    val spendingError: UiText? = null,
    val spendingFromCache: Boolean = false,
    val rawTransactions: List<TransactionWithCategoryAndWallet> = emptyList(),
    val transactionsError: UiText? = null,
    val transactionsFromCache: Boolean = false,
    val wallets: List<Wallet> = emptyList(),
    val walletsFromCache: Boolean = false,
    val cashflow: CashflowSummary = CashflowSummary(
        totalIncome = 0.0,
        totalExpense = 0.0,
        netAmount = 0.0,
        buckets = emptyList(),
    ),
    val walletBreakdown: List<WalletBreakdownItem> = emptyList(),
    val topExpenses: List<TransactionWithCategoryAndWallet> = emptyList(),
) {
    val isOfflineFallback: Boolean
        get() = spendingFromCache || transactionsFromCache || walletsFromCache

    val hasAnyContent: Boolean
        get() = spending != null || rawTransactions.isNotEmpty() || walletBreakdown.isNotEmpty()
}
