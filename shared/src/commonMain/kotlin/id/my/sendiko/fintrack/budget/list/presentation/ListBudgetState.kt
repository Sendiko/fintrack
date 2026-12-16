package id.my.sendiko.fintrack.budget.list.presentation

import id.my.sendiko.fintrack.budget.core.domain.model.Budget
import id.my.sendiko.fintrack.core.presentation.UiText

data class ListBudgetState(
    val isLoading: Boolean = true,
    val message: UiText = UiText.DynamicString(""),
    val budgets: List<Budget> = emptyList(),
    val activeBudgets: List<Budget> = emptyList(),
    val pastBudgets: List<Budget> = emptyList(),
    val totalLimit: Double = 0.0,
    val totalSpent: Double = 0.0,
    val totalRemaining: Double = 0.0,
)
