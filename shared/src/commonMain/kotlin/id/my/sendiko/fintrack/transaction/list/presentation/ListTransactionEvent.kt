package id.my.sendiko.fintrack.transaction.list.presentation

import id.my.sendiko.fintrack.transaction.core.domain.model.TransactionType
import id.my.sendiko.fintrack.transaction.list.presentation.components.TransactionMonth

sealed interface ListTransactionEvent {

    data object LoadData : ListTransactionEvent

    data object OnRefresh : ListTransactionEvent

    data class OnTypeChanged(val type: TransactionType?) : ListTransactionEvent

    data class OnWalletSelected(val walletId: String?) : ListTransactionEvent

    data class OnMonthSelected(val month: TransactionMonth?) : ListTransactionEvent

    data class OnSearchQueryChanged(val query: String) : ListTransactionEvent

}