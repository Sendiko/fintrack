package id.my.sendiko.fintrack.analysis.domain.model

import id.my.sendiko.fintrack.core.network.utils.DataError
import id.my.sendiko.fintrack.transaction.core.domain.model.TransactionWithCategoryAndWallet
import id.my.sendiko.fintrack.wallet.core.domain.Wallet
import kotlinx.datetime.LocalDate

enum class AnalysisRangeType(val raw: String) {
    WEEK("week"),
    MONTH("month"),
    CUSTOM("custom");

    companion object {
        fun fromRaw(raw: String): AnalysisRangeType {
            return entries.find { it.raw.equals(raw, ignoreCase = true) } ?: MONTH
        }
    }
}

data class AnalysisDateRange(
    val type: AnalysisRangeType,
    val startDate: LocalDate,
    val endDate: LocalDate,
)

data class CategorySpending(
    val id: String,
    val name: String,
    val colorHex: String,
    val icon: String,
    val amount: Double,
    val budget: Double,
    val percentageOfTotal: Double,
    val percentageOfBudget: Double,
)

data class MonthlySpendingPoint(
    val month: String,
    val amount: Double,
)

data class SpendingHistory(
    val momChangePercentage: Double,
    val months: List<MonthlySpendingPoint>,
)

data class SpendingAnalysis(
    val totalSpending: Double,
    val range: AnalysisDateRange,
    val categories: List<CategorySpending>,
    val history: SpendingHistory,
)

data class CashflowBucket(
    val label: String,
    val income: Double,
    val expense: Double,
)

data class CashflowSummary(
    val totalIncome: Double,
    val totalExpense: Double,
    val netAmount: Double,
    val buckets: List<CashflowBucket>,
)

data class WalletBreakdownItem(
    val wallet: Wallet,
    val income: Double,
    val expense: Double,
    val shareOfExpensePercentage: Double,
)

data class AnalysisBundle(
    val resolvedRange: AnalysisDateRange,
    val spending: SpendingAnalysis?,
    val spendingError: DataError.Remote? = null,
    val spendingFromCache: Boolean = false,
    val transactions: List<TransactionWithCategoryAndWallet> = emptyList(),
    val transactionsError: DataError.Remote? = null,
    val transactionsFromCache: Boolean = false,
    val wallets: List<Wallet> = emptyList(),
    val walletsFromCache: Boolean = false,
)
