package id.my.sendiko.fintrack.dashboard.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.my.sendiko.fintrack.budget.core.domain.model.Summary
import id.my.sendiko.fintrack.category.core.domain.model.Category
import id.my.sendiko.fintrack.category.core.domain.model.CategoryWithTransactions
import id.my.sendiko.fintrack.category.core.domain.model.TopCategory
import id.my.sendiko.fintrack.core.network.utils.asUiText
import id.my.sendiko.fintrack.core.network.utils.onError
import id.my.sendiko.fintrack.dashboard.domain.DashboardRepository
import id.my.sendiko.fintrack.transaction.core.domain.model.TransactionWithCategoryAndWallet
import id.my.sendiko.fintrack.wallet.core.domain.Wallet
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

    private val _cachedData = combine(
        repository.observeWallets(),
        repository.observeCategories(),
        repository.observeTransactions(),
        repository.observeTodayBudget(),
    ) { wallets, categories, transactions, summary ->
        CachedDashboardData(
            wallets = wallets,
            categories = categories,
            transactions = transactions,
            summary = summary,
        )
    }

    val state = combine(_state, _user, _cachedData) { state, user, cached ->
        val topCategory = cached.categories
            .map { category ->
                val totalAmount = category.transactions.sumOf { it.amount.toDouble() }
                category to totalAmount
            }
            .sortedByDescending { it.second }
            .take(2)
            .map { (category, totalAmount) ->
                TopCategory(
                    name = category.name,
                    totalAmount = totalAmount,
                )
            }

        state.copy(
            userId = user.userId,
            username = user.name,
            profilePhotoUrl = user.profilePhotoUrl,
            totalBalance = cached.wallets.sumOf { it.amount },
            wallets = cached.wallets,
            categories = cached.categories.map {
                Category(
                    id = it.id,
                    name = it.name,
                    icon = it.icon,
                    color = it.color,
                    description = it.description,
                )
            },
            topCategory = topCategory,
            transactions = cached.transactions.sortedByDescending { it.createdAt },
            summary = cached.summary,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardState())

    fun onEvent(event: DashboardEvent) {
        when (event) {
            DashboardEvent.OnLoadData -> fetchData(force = false)
            DashboardEvent.OnRefresh -> fetchData(force = true)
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

    fun fetchData(force: Boolean = false) {
        viewModelScope.launch {
            val hasCachedContent = state.value.wallets.isNotEmpty() ||
                state.value.categories.isNotEmpty() ||
                state.value.transactions.isNotEmpty()
            if (force || !hasCachedContent) {
                _state.update { it.copy(isLoading = true) }
            }
            repository.syncDashboard(force = force)
                .onError { error ->
                    _state.update { it.copy(message = error.asUiText().asString()) }
                }
            _state.update { it.copy(isLoading = false) }
        }
    }

    private fun clearState() {
        _state.update { it.copy(isLoading = false, message = "") }
    }

    private fun changeBalanceVisibility(visible: Boolean) {
        _state.update { it.copy(balanceVisible = visible) }
    }

    private data class CachedDashboardData(
        val wallets: List<Wallet>,
        val categories: List<CategoryWithTransactions>,
        val transactions: List<TransactionWithCategoryAndWallet>,
        val summary: Summary?,
    )

}