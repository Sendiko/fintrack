package id.my.sendiko.fintrack.budget.detail.presentation

import id.my.sendiko.fintrack.budget.core.domain.model.Budget
import id.my.sendiko.fintrack.core.presentation.UiText

data class DetailBudgetState(
    val isLoading: Boolean = true,
    val message: UiText = UiText.DynamicString(""),
    val isRefreshing: Boolean = false,
    val budget: Budget? = null,
    val budgetId: String = "",
    val limitAmount: Double = 0.0,
    val remainingPercentage: Int = 100,
    val dailyRemainingPercentage: Int = 100,
    val showDailyBreakdown: Boolean = false,
)
