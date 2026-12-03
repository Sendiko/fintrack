package id.my.sendiko.fintrack.transaction.list.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.my.sendiko.fintrack.core.network.utils.asUiText
import id.my.sendiko.fintrack.core.network.utils.onError
import id.my.sendiko.fintrack.transaction.core.domain.TransactionRepository
import id.my.sendiko.fintrack.transaction.core.domain.model.TransactionType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ListTransactionViewModel(
    val repository: TransactionRepository
) : ViewModel() {

    private val _allTransactions = repository.observeTransactions()
    private val _selectedType = MutableStateFlow<TransactionType?>(null)
    private val _searchQuery = MutableStateFlow("")
    private val _state = MutableStateFlow(ListTransactionState())

    val state = combine(
        _state,
        _allTransactions,
        _selectedType,
        _searchQuery,
    ) { state, allTransactions, selectedType, query ->
        val filtered = allTransactions
            .sortedByDescending { it.transaction.createdAt }
            .filter { item ->
                val matchesType = selectedType == null || item.transaction.type == selectedType
                val matchesQuery = query.isBlank() ||
                    item.transaction.name.contains(query, ignoreCase = true) ||
                    item.category.name.contains(query, ignoreCase = true) ||
                    item.wallet.name.contains(query, ignoreCase = true)
                matchesType && matchesQuery
            }
        state.copy(
            transactions = filtered,
            selectedType = selectedType,
            searchQuery = query,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ListTransactionState())

    fun onEvent(event: ListTransactionEvent) {
        when (event) {
            ListTransactionEvent.LoadData -> syncData(force = false)
            ListTransactionEvent.OnRefresh -> syncData(force = true)
            is ListTransactionEvent.OnTypeChanged -> _selectedType.value = event.type
            is ListTransactionEvent.OnSearchQueryChanged -> _searchQuery.value = event.query
        }
    }

    private fun setLoading(loading: Boolean) {
        _state.update { it.copy(isLoading = loading) }
    }

    private fun syncData(force: Boolean) {
        viewModelScope.launch {
            if (force || state.value.transactions.isEmpty()) {
                setLoading(true)
            }
            repository.syncTransactions(force = force)
                .onError { error ->
                    _state.update { it.copy(message = error.asUiText().asString(), isError = true) }
                }
            setLoading(false)
        }
    }

}