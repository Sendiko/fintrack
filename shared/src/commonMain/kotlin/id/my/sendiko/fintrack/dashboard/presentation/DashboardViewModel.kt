package id.my.sendiko.fintrack.dashboard.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.my.sendiko.fintrack.category.core.domain.model.Category
import id.my.sendiko.fintrack.category.core.domain.model.TopCategory
import id.my.sendiko.fintrack.core.network.utils.asUiText
import id.my.sendiko.fintrack.core.network.utils.onError
import id.my.sendiko.fintrack.core.network.utils.onSuccess
import id.my.sendiko.fintrack.dashboard.domain.DashboardRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds

class DashboardViewModel(
    private val repository: DashboardRepository
) : ViewModel() {
    private val _user = repository.getUser()
    private val _state = MutableStateFlow(DashboardState())
    val state = combine(_state, _user) { state, user ->
        state.copy(userId = user.userId, username = user.name)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardState())

    fun onEvent(event: DashboardEvent) {
        when (event) {
            DashboardEvent.OnLoadData -> fetchData()
            DashboardEvent.ClearState -> clearState()
            is DashboardEvent.OnBalanceViewChanged -> changeBalanceVisibility(event.isVisible)
            DashboardEvent.OnLogout -> logout()
        }
    }

    private fun logout() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            repository.logout()
            delay(2.seconds)
            _state.update { it.copy(isLoading = false, logoutSuccess = true) }
        }
    }

    fun fetchData() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            getWallets()
            getCategories()
            getTransactions()
            getTodayBudget()
            _state.update { it.copy(isLoading = false) }
        }
    }

    private suspend fun getTodayBudget() = repository.getTodayBudget()
        .onSuccess { result ->
            _state.update { state -> state.copy(summary = result) }
        }

    private suspend fun getTransactions() = repository.getTransactions()
        .onSuccess { result ->
            _state.update { state -> state.copy(transactions = result.sortedByDescending { it.transaction.createdAt }) }
        }

    private suspend fun getCategories() = repository.getCategories()
        .onSuccess { result ->
            val topCategory = result
                .map { category ->
                    val totalAmount = category.transactions.sumOf { it.amount.toDouble() }
                    category to totalAmount
                }
                .sortedByDescending { it.second }
                .take(2)
                .map { (category, totalAmount) ->
                    TopCategory(
                        name = category.name,
                        totalAmount = totalAmount
                    )
                }
            _state.update { state ->
                state.copy(
                    categories = result.map { Category(
                        id = it.id,
                        name = it.name,
                        icon = it.icon,
                        color = it.color
                    ) },
                    topCategory = topCategory
                )
            }
        }
        .onError { error ->
            _state.update {
                it.copy(message = error.asUiText().asString())
            }
        }

    private suspend fun getWallets() = repository.getWallets()
        .onSuccess { result ->
            _state.update {
                it.copy(wallets = result)
            }
        }
        .onError { error ->
            _state.update {
                it.copy(message = error.asUiText().asString())
            }
        }

    private fun clearState() {
        _state.update { it.copy(isLoading = false, message = "") }
    }

    private fun changeBalanceVisibility(visible: Boolean) {
        _state.update { it.copy(balanceVisible = visible) }
    }

}