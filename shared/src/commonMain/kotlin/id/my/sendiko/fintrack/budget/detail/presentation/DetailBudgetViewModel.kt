package id.my.sendiko.fintrack.budget.detail.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.my.sendiko.fintrack.budget.core.domain.BudgetRepository
import id.my.sendiko.fintrack.core.network.utils.asUiText
import id.my.sendiko.fintrack.core.network.utils.onError
import id.my.sendiko.fintrack.core.network.utils.onSuccess
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DetailBudgetViewModel(
    private val repository: BudgetRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(DetailBudgetState(isLoading = false))
    val state = _state.asStateFlow()

    fun onEvent(event: DetailBudgetEvent) {
        when (event) {
            is DetailBudgetEvent.OnLoad -> fetchBudget(event.budgetId, forceRefresh = false)
            is DetailBudgetEvent.OnRefresh -> fetchBudget(event.budgetId, forceRefresh = true)
        }
    }

    fun fetchBudget(budgetId: String, forceRefresh: Boolean = false) = viewModelScope.launch {
        _state.update {
            it.copy(
                budgetId = budgetId,
                isLoading = !forceRefresh && it.budget == null,
                isRefreshing = forceRefresh,
            )
        }
        repository.getBudget(budgetId, forceRefresh = forceRefresh)
            .onSuccess { result ->
                val limitAmount = if (result.summary.totalAmount > 0) {
                    result.summary.totalAmount.toDouble()
                } else {
                    result.amount.toDouble()
                }
                val remainingPercentage = (100 - result.summary.totalPercentageUsed).coerceIn(0, 100)
                val dailyRemainingPercentage = (100 - result.summary.dailyPercentageUsed).coerceIn(0, 100)
                val showDailyBreakdown = result.summary.isActive ||
                    (result.summary.todayBudget > 0.0) ||
                    (result.summary.spentToday > 0)

                _state.update {
                    it.copy(
                        budget = result,
                        limitAmount = limitAmount,
                        remainingPercentage = remainingPercentage,
                        dailyRemainingPercentage = dailyRemainingPercentage,
                        showDailyBreakdown = showDailyBreakdown,
                    )
                }
            }
            .onError { error ->
                _state.update { it.copy(message = error.asUiText()) }
            }
        _state.update { it.copy(isLoading = false, isRefreshing = false) }
    }
}
