package id.my.sendiko.fintrack.analysis.data.dto

import id.my.sendiko.fintrack.analysis.domain.model.AnalysisDateRange
import id.my.sendiko.fintrack.analysis.domain.model.AnalysisRangeType
import id.my.sendiko.fintrack.analysis.domain.model.CategorySpending
import id.my.sendiko.fintrack.analysis.domain.model.MonthlySpendingPoint
import id.my.sendiko.fintrack.analysis.domain.model.SpendingAnalysis
import id.my.sendiko.fintrack.analysis.domain.model.SpendingHistory
import id.my.sendiko.fintrack.core.presentation.convertStringToDateTime
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SpendingAnalysisResponse(
    @SerialName("status")
    val status: Int,
    @SerialName("message")
    val message: String,
    @SerialName("data")
    val data: SpendingAnalysisDataDto,
)

@Serializable
data class SpendingAnalysisDataDto(
    @SerialName("totalSpending")
    val totalSpending: Double,
    @SerialName("range")
    val range: AnalysisRangeDto,
    @SerialName("categories")
    val categories: List<CategoryAnalysisDto> = emptyList(),
    @SerialName("history")
    val history: SpendingHistoryDto,
) {
    fun toDomain(): SpendingAnalysis = SpendingAnalysis(
        totalSpending = totalSpending,
        range = AnalysisDateRange(
            type = AnalysisRangeType.fromRaw(range.type),
            startDate = convertStringToDateTime(range.startDate).date,
            endDate = convertStringToDateTime(range.endDate).date,
        ),
        categories = categories.map { it.toDomain() },
        history = SpendingHistory(
            momChangePercentage = history.momChangePercentage,
            months = history.months.map {
                MonthlySpendingPoint(month = it.month, amount = it.amount)
            },
        ),
    )
}

@Serializable
data class AnalysisRangeDto(
    @SerialName("type")
    val type: String,
    @SerialName("startDate")
    val startDate: String,
    @SerialName("endDate")
    val endDate: String,
)

@Serializable
data class CategoryAnalysisDto(
    @SerialName("id")
    val id: String,
    @SerialName("name")
    val name: String,
    @SerialName("color")
    val color: String,
    @SerialName("icon")
    val icon: String,
    @SerialName("amount")
    val amount: Double,
    @SerialName("budget")
    val budget: Double = 0.0,
    @SerialName("percentageOfTotal")
    val percentageOfTotal: Double = 0.0,
    @SerialName("percentageOfBudget")
    val percentageOfBudget: Double = 0.0,
) {
    fun toDomain(): CategorySpending = CategorySpending(
        id = id,
        name = name,
        colorHex = color,
        icon = icon,
        amount = amount,
        budget = budget,
        percentageOfTotal = percentageOfTotal,
        percentageOfBudget = percentageOfBudget,
    )
}

@Serializable
data class SpendingHistoryDto(
    @SerialName("momChangePercentage")
    val momChangePercentage: Double = 0.0,
    @SerialName("months")
    val months: List<MonthlySpendingDto> = emptyList(),
)

@Serializable
data class MonthlySpendingDto(
    @SerialName("month")
    val month: String,
    @SerialName("amount")
    val amount: Double = 0.0,
)
