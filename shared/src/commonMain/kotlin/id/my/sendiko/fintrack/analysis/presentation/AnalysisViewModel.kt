package id.my.sendiko.fintrack.analysis.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.my.sendiko.fintrack.analysis.domain.AnalysisCalculator
import id.my.sendiko.fintrack.analysis.domain.AnalysisRepository
import id.my.sendiko.fintrack.analysis.domain.model.AnalysisDateRange
import id.my.sendiko.fintrack.analysis.domain.model.AnalysisRangeType
import id.my.sendiko.fintrack.core.network.utils.asUiText
import id.my.sendiko.fintrack.transaction.core.domain.model.TransactionWithCategoryAndWallet
import id.my.sendiko.fintrack.wallet.core.domain.Wallet
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AnalysisViewModel(
    private val repository: AnalysisRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(AnalysisState())
    val state: StateFlow<AnalysisState> = _state.asStateFlow()

    private var hasLoadedOnce = false
    private var fetchJob: Job? = null

    fun onEvent(event: AnalysisEvent) {
        when (event) {
            AnalysisEvent.OnLoad -> {
                if (!hasLoadedOnce) {
                    hasLoadedOnce = true
                    loadData(isRefresh = false)
                }
            }

            AnalysisEvent.OnRefresh -> {
                loadData(isRefresh = true)
            }

            is AnalysisEvent.OnSelectRange -> {
                if (event.rangeType == AnalysisRangeType.CUSTOM) {
                    _state.update { it.copy(showCustomDatePicker = true) }
                } else {
                    _state.update {
                        it.copy(
                            selectedRangeType = event.rangeType,
                            showCustomDatePicker = false,
                        )
                    }
                    loadData(isRefresh = _state.value.hasAnyContent)
                }
            }

            is AnalysisEvent.OnApplyCustomRange -> {
                val validStart = if (event.startDate <= event.endDate) event.startDate else event.endDate
                val validEnd = if (event.startDate <= event.endDate) event.endDate else event.startDate
                _state.update {
                    it.copy(
                        selectedRangeType = AnalysisRangeType.CUSTOM,
                        customStartDate = validStart,
                        customEndDate = validEnd,
                        showCustomDatePicker = false,
                    )
                }
                loadData(isRefresh = _state.value.hasAnyContent)
            }

            AnalysisEvent.OnDismissCustomRangePicker -> {
                _state.update { it.copy(showCustomDatePicker = false) }
            }

            AnalysisEvent.OnToggleIncludeTransfers -> {
                _state.update { current ->
                    val nextIncludeTransfers = !current.includeTransfers
                    val range = current.resolvedRange
                    recomputeDerivedMetrics(
                        current = current.copy(includeTransfers = nextIncludeTransfers),
                        transactions = current.rawTransactions,
                        wallets = current.wallets,
                        range = range,
                        includeTransfers = nextIncludeTransfers,
                    )
                }
            }

            AnalysisEvent.OnToggleUnusedCategories -> {
                _state.update { it.copy(showUnusedCategories = !it.showUnusedCategories) }
            }
        }
    }

    private fun loadData(isRefresh: Boolean) {
        fetchJob?.cancel()
        val snapshot = _state.value
        fetchJob = viewModelScope.launch {
            _state.update {
                it.copy(
                    isLoading = !isRefresh,
                    isRefreshing = isRefresh,
                )
            }

            val bundle = repository.fetchAnalysis(
                rangeType = snapshot.selectedRangeType,
                customStart = snapshot.customStartDate,
                customEnd = snapshot.customEndDate,
            )

            _state.update { current ->
                val updated = current.copy(
                    isLoading = false,
                    isRefreshing = false,
                    resolvedRange = bundle.resolvedRange,
                    spending = bundle.spending,
                    spendingError = bundle.spendingError?.asUiText(),
                    spendingFromCache = bundle.spendingFromCache,
                    rawTransactions = bundle.transactions,
                    transactionsError = bundle.transactionsError?.asUiText(),
                    transactionsFromCache = bundle.transactionsFromCache,
                    wallets = bundle.wallets,
                    walletsFromCache = bundle.walletsFromCache,
                )
                recomputeDerivedMetrics(
                    current = updated,
                    transactions = bundle.transactions,
                    wallets = bundle.wallets,
                    range = bundle.resolvedRange,
                    includeTransfers = updated.includeTransfers,
                )
            }
        }
    }

    private fun recomputeDerivedMetrics(
        current: AnalysisState,
        transactions: List<TransactionWithCategoryAndWallet>,
        wallets: List<Wallet>,
        range: AnalysisDateRange?,
        includeTransfers: Boolean,
    ): AnalysisState {
        val cashflow = if (range != null) {
            AnalysisCalculator.computeCashflow(
                transactions = transactions,
                range = range,
                includeTransfers = includeTransfers,
            )
        } else {
            current.cashflow
        }
        val walletBreakdown = AnalysisCalculator.computeWalletBreakdown(
            transactions = transactions,
            wallets = wallets,
            includeTransfers = includeTransfers,
        )
        val topExpenses = AnalysisCalculator.computeTopExpenses(
            transactions = transactions,
            includeTransfers = includeTransfers,
            limit = 5,
        )
        return current.copy(
            cashflow = cashflow,
            walletBreakdown = walletBreakdown,
            topExpenses = topExpenses,
        )
    }
}
