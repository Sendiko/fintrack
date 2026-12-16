package id.my.sendiko.fintrack.budget.list.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.my.sendiko.fintrack.budget.core.domain.BudgetRepository
import id.my.sendiko.fintrack.core.network.utils.asUiText
import id.my.sendiko.fintrack.core.network.utils.onError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ListBudgetViewModel(
    private val budgetRepository: BudgetRepository
) : ViewModel() {

    private val _budgets = budgetRepository.observeBudgets()
    private val _state = MutableStateFlow(ListBudgetState(isLoading = false))
    val state = combine(_state, _budgets) { state, budgets ->
        val (activeBudgets, pastBudgets) = budgets.partition { it.summary.isActive }
        val summaryBudgets = activeBudgets.ifEmpty { budgets }
        val totalLimit = summaryBudgets.sumOf { budget ->
            if (budget.summary.totalAmount > 0) {
                budget.summary.totalAmount.toDouble()
            } else {
                budget.amount.toDouble()
            }
        }
        val totalSpent = summaryBudgets.sumOf { it.summary.spent.toDouble() }
        val totalRemaining = summaryBudgets.sumOf { it.summary.remainingAmount.toDouble() }

        state.copy(
            budgets = budgets,
            activeBudgets = activeBudgets,
            pastBudgets = pastBudgets,
            totalLimit = totalLimit,
            totalSpent = totalSpent,
            totalRemaining = totalRemaining,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ListBudgetState(isLoading = false))

    init {
        syncBudgets(force = false)
    }

    fun onRefresh() {
        syncBudgets(force = true)
    }

    private fun syncBudgets(force: Boolean) = viewModelScope.launch {
        if (force || state.value.budgets.isEmpty()) {
            _state.update { it.copy(isLoading = true) }
        }
        budgetRepository.syncBudgets(force = force)
            .onError { error ->
                _state.update { it.copy(message = error.asUiText()) }
            }
        _state.update { it.copy(isLoading = false) }
    }

}
