package id.my.sendiko.fintrack.analysis.domain

import id.my.sendiko.fintrack.analysis.domain.model.AnalysisDateRange
import id.my.sendiko.fintrack.analysis.domain.model.AnalysisRangeType
import id.my.sendiko.fintrack.analysis.domain.model.CashflowBucket
import id.my.sendiko.fintrack.analysis.domain.model.CashflowSummary
import id.my.sendiko.fintrack.analysis.domain.model.CategorySpending
import id.my.sendiko.fintrack.analysis.domain.model.MonthlySpendingPoint
import id.my.sendiko.fintrack.analysis.domain.model.SpendingAnalysis
import id.my.sendiko.fintrack.analysis.domain.model.SpendingHistory
import id.my.sendiko.fintrack.analysis.domain.model.WalletBreakdownItem
import id.my.sendiko.fintrack.category.core.domain.model.Category
import id.my.sendiko.fintrack.core.presentation.toHexString
import id.my.sendiko.fintrack.transaction.core.domain.model.Transaction
import id.my.sendiko.fintrack.transaction.core.domain.model.TransactionType
import id.my.sendiko.fintrack.transaction.core.domain.model.TransactionWithCategoryAndWallet
import id.my.sendiko.fintrack.wallet.core.domain.Wallet
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlin.math.round

object AnalysisCalculator {

    private val shortMonthLabels = listOf(
        "JAN", "FEB", "MAR", "APR", "MAY", "JUN",
        "JUL", "AUG", "SEP", "OCT", "NOV", "DEC",
    )

    private val shortDayLabels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

    fun resolveDateRange(
        rangeType: AnalysisRangeType,
        today: LocalDate,
        customStart: LocalDate? = null,
        customEnd: LocalDate? = null,
    ): AnalysisDateRange {
        return when (rangeType) {
            AnalysisRangeType.WEEK -> {
                val daysSinceMonday = today.dayOfWeek.isoDayNumber - 1
                val monday = today.minus(daysSinceMonday, DateTimeUnit.DAY)
                val sunday = monday.plus(6, DateTimeUnit.DAY)
                AnalysisDateRange(
                    type = AnalysisRangeType.WEEK,
                    startDate = monday,
                    endDate = sunday,
                )
            }

            AnalysisRangeType.MONTH -> {
                val start = LocalDate(today.year, today.month, 1)
                val end = start.plus(1, DateTimeUnit.MONTH).minus(1, DateTimeUnit.DAY)
                AnalysisDateRange(
                    type = AnalysisRangeType.MONTH,
                    startDate = start,
                    endDate = end,
                )
            }

            AnalysisRangeType.CUSTOM -> {
                if (customStart != null && customEnd != null && customStart <= customEnd) {
                    AnalysisDateRange(
                        type = AnalysisRangeType.CUSTOM,
                        startDate = customStart,
                        endDate = customEnd,
                    )
                } else {
                    resolveDateRange(AnalysisRangeType.MONTH, today)
                }
            }
        }
    }

    /**
     * Mirrors GET /api/analysis/spending semantics for offline Room fallback.
     */
    fun computeLocalSpendingAnalysis(
        range: AnalysisDateRange,
        transactions: List<Transaction>,
        categories: List<Category>,
        today: LocalDate,
    ): SpendingAnalysis {
        val eligibleExpenses = transactions.filter {
            it.type == TransactionType.EXPENSE && !it.isTransfer
        }

        val periodExpenses = eligibleExpenses.filter { tx ->
            val date = tx.createdAt.date
            date >= range.startDate && date <= range.endDate
        }

        val totalSpending = periodExpenses.sumOf { it.amount.toDouble() }
        val spendingByCategory = periodExpenses.groupBy { it.categoryId }
            .mapValues { (_, items) -> items.sumOf { it.amount.toDouble() } }

        val categoryBreakdown = categories
            .map { category ->
                val amount = spendingByCategory[category.id] ?: 0.0
                val percentageOfTotal = if (totalSpending > 0.0) {
                    roundToOneDecimal((amount / totalSpending) * 100.0)
                } else {
                    0.0
                }
                val percentageOfBudget = if (category.budget > 0.0) {
                    roundToOneDecimal((amount / category.budget) * 100.0)
                } else {
                    0.0
                }
                CategorySpending(
                    id = category.id,
                    name = category.name,
                    colorHex = category.color.toHexString(),
                    icon = category.icon,
                    amount = amount,
                    budget = category.budget,
                    percentageOfTotal = percentageOfTotal,
                    percentageOfBudget = percentageOfBudget,
                )
            }
            .sortedByDescending { it.amount }

        val currentMonthStart = LocalDate(today.year, today.month, 1)
        val rollingMonths = (5 downTo 0).map { monthsBack ->
            val targetMonth = currentMonthStart.minus(monthsBack, DateTimeUnit.MONTH)
            val amount = eligibleExpenses
                .filter { tx ->
                    tx.createdAt.year == targetMonth.year && tx.createdAt.month == targetMonth.month
                }
                .sumOf { it.amount.toDouble() }
            MonthlySpendingPoint(
                month = shortMonthLabels[targetMonth.month.ordinal],
                amount = amount,
            )
        }

        val prevAmount = rollingMonths[4].amount
        val currAmount = rollingMonths[5].amount
        val momChange = when {
            prevAmount == 0.0 && currAmount == 0.0 -> 0.0
            prevAmount == 0.0 && currAmount > 0.0 -> 100.0
            else -> roundToOneDecimal(((currAmount - prevAmount) / prevAmount) * 100.0)
        }

        return SpendingAnalysis(
            totalSpending = totalSpending,
            range = range,
            categories = categoryBreakdown,
            history = SpendingHistory(
                momChangePercentage = momChange,
                months = rollingMonths,
            ),
        )
    }

    fun computeCashflow(
        transactions: List<TransactionWithCategoryAndWallet>,
        range: AnalysisDateRange,
        includeTransfers: Boolean,
    ): CashflowSummary {
        val filtered = transactions.filter { tx ->
            (includeTransfers || !tx.isTransfer) &&
                tx.createdAt.date >= range.startDate &&
                tx.createdAt.date <= range.endDate
        }

        val totalIncome = filtered
            .filter { it.type == TransactionType.INCOME }
            .sumOf { it.amount.toDouble() }
        val totalExpense = filtered
            .filter { it.type == TransactionType.EXPENSE }
            .sumOf { it.amount.toDouble() }

        val buckets = when (range.type) {
            AnalysisRangeType.WEEK -> buildDailyBuckets(filtered, range)
            AnalysisRangeType.MONTH -> buildWeeklyBuckets(filtered, range)
            AnalysisRangeType.CUSTOM -> {
                val spanDays = range.startDate.daysUntil(range.endDate) + 1
                when {
                    spanDays <= 14 -> buildDailyBuckets(filtered, range)
                    spanDays <= 62 -> buildWeeklyBuckets(filtered, range)
                    else -> buildMonthlyBuckets(filtered, range)
                }
            }
        }

        return CashflowSummary(
            totalIncome = totalIncome,
            totalExpense = totalExpense,
            netAmount = totalIncome - totalExpense,
            buckets = buckets,
        )
    }

    fun computeWalletBreakdown(
        transactions: List<TransactionWithCategoryAndWallet>,
        wallets: List<Wallet>,
        includeTransfers: Boolean,
    ): List<WalletBreakdownItem> {
        val filtered = if (includeTransfers) {
            transactions
        } else {
            transactions.filter { !it.isTransfer }
        }

        val walletMap = LinkedHashMap<String, Wallet>()
        wallets.forEach { walletMap[it.id] = it }
        filtered.forEach { tx ->
            if (!walletMap.containsKey(tx.walletId)) {
                walletMap[tx.walletId] = tx.wallet
            }
        }

        val totalExpense = filtered
            .filter { it.type == TransactionType.EXPENSE }
            .sumOf { it.amount.toDouble() }

        val grouped = filtered.groupBy { it.walletId }

        return walletMap.values
            .map { wallet ->
                val items = grouped[wallet.id].orEmpty()
                val income = items
                    .filter { it.type == TransactionType.INCOME }
                    .sumOf { it.amount.toDouble() }
                val expense = items
                    .filter { it.type == TransactionType.EXPENSE }
                    .sumOf { it.amount.toDouble() }
                val share = if (totalExpense > 0.0) {
                    roundToOneDecimal((expense / totalExpense) * 100.0)
                } else {
                    0.0
                }
                WalletBreakdownItem(
                    wallet = wallet,
                    income = income,
                    expense = expense,
                    shareOfExpensePercentage = share,
                )
            }
            .sortedWith(
                compareByDescending<WalletBreakdownItem> { it.expense }
                    .thenByDescending { it.income }
                    .thenByDescending { it.wallet.amount },
            )
    }

    fun computeTopExpenses(
        transactions: List<TransactionWithCategoryAndWallet>,
        includeTransfers: Boolean,
        limit: Int = 5,
    ): List<TransactionWithCategoryAndWallet> {
        return transactions
            .asSequence()
            .filter { it.type == TransactionType.EXPENSE }
            .filter { includeTransfers || !it.isTransfer }
            .sortedByDescending { it.amount }
            .take(limit)
            .toList()
    }

    private fun buildDailyBuckets(
        transactions: List<TransactionWithCategoryAndWallet>,
        range: AnalysisDateRange,
    ): List<CashflowBucket> {
        val byDate = transactions.groupBy { it.createdAt.date }
        val buckets = mutableListOf<CashflowBucket>()
        var cursor = range.startDate
        while (cursor <= range.endDate) {
            val dayTxs = byDate[cursor].orEmpty()
            val label = if (range.type == AnalysisRangeType.WEEK) {
                shortDayLabels[cursor.dayOfWeek.isoDayNumber - 1]
            } else {
                "${cursor.day}"
            }
            buckets.add(
                CashflowBucket(
                    label = label,
                    income = dayTxs.filter { it.type == TransactionType.INCOME }
                        .sumOf { it.amount.toDouble() },
                    expense = dayTxs.filter { it.type == TransactionType.EXPENSE }
                        .sumOf { it.amount.toDouble() },
                ),
            )
            cursor = cursor.plus(1, DateTimeUnit.DAY)
        }
        return buckets
    }

    private fun buildWeeklyBuckets(
        transactions: List<TransactionWithCategoryAndWallet>,
        range: AnalysisDateRange,
    ): List<CashflowBucket> {
        val buckets = mutableListOf<CashflowBucket>()
        var chunkStart = range.startDate
        var weekIndex = 1
        while (chunkStart <= range.endDate) {
            val candidateEnd = chunkStart.plus(6, DateTimeUnit.DAY)
            val chunkEnd = if (candidateEnd < range.endDate) candidateEnd else range.endDate
            val items = transactions.filter { tx ->
                val date = tx.createdAt.date
                date >= chunkStart && date <= chunkEnd
            }
            buckets.add(
                CashflowBucket(
                    label = "W$weekIndex",
                    income = items.filter { it.type == TransactionType.INCOME }
                        .sumOf { it.amount.toDouble() },
                    expense = items.filter { it.type == TransactionType.EXPENSE }
                        .sumOf { it.amount.toDouble() },
                ),
            )
            chunkStart = chunkEnd.plus(1, DateTimeUnit.DAY)
            weekIndex++
        }
        return buckets
    }

    private fun buildMonthlyBuckets(
        transactions: List<TransactionWithCategoryAndWallet>,
        range: AnalysisDateRange,
    ): List<CashflowBucket> {
        val buckets = mutableListOf<CashflowBucket>()
        var cursor = LocalDate(range.startDate.year, range.startDate.month, 1)
        val lastMonth = LocalDate(range.endDate.year, range.endDate.month, 1)
        while (cursor <= lastMonth) {
            val items = transactions.filter { tx ->
                tx.createdAt.year == cursor.year && tx.createdAt.month == cursor.month
            }
            buckets.add(
                CashflowBucket(
                    label = shortMonthLabels[cursor.month.ordinal],
                    income = items.filter { it.type == TransactionType.INCOME }
                        .sumOf { it.amount.toDouble() },
                    expense = items.filter { it.type == TransactionType.EXPENSE }
                        .sumOf { it.amount.toDouble() },
                ),
            )
            cursor = cursor.plus(1, DateTimeUnit.MONTH)
        }
        return buckets
    }

    fun roundToOneDecimal(value: Double): Double {
        return round(value * 10.0) / 10.0
    }
}
