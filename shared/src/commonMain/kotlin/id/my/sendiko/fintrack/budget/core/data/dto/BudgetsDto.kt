package id.my.sendiko.fintrack.budget.core.data.dto

import id.my.sendiko.fintrack.budget.core.domain.model.Budget
import id.my.sendiko.fintrack.budget.core.domain.model.Summary
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class BudgetsDto(

	@SerialName("summary")
	val summaryItem: SummaryItem? = null,

	@SerialName("createdAt")
	val createdAt: String,

	@SerialName("amount")
	val amount: Int,

	@SerialName("endDate")
	val endDate: String,

	@SerialName("id")
	val id: String,

	@SerialName("userId")
	val userId: String,

	@SerialName("startDate")
	val startDate: String,

	@SerialName("updatedAt")
	val updatedAt: String
) {
	fun toDomain() = Budget(
        id = id,
        amount = amount,
        startDate = startDate,
        endDate = endDate,
        summary = summaryItem?.toDomain() ?: Summary(
            totalAmount = amount,
            remainingAmount = amount,
            spent = 0,
            remainingDays = 0,
            spentToday = 0,
            remainingToday = 0.0,
            isActive = false,
            todayBudget = 0.0,
            dailyPercentageUsed = 0,
            totalPercentageUsed = 0,
        )
    )
}