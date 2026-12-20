package id.my.sendiko.fintrack.transaction.core.domain.model

import kotlinx.datetime.LocalDateTime

data class Transaction(
    val id: String,
    val merchant: String,
    val description: String,
    val amount: Float,
    val type: TransactionType,
    val categoryId: String,
    val userId: String,
    val walletId: String,
    val createdAt: LocalDateTime,
    val isTransfer: Boolean = false,
    val transferId: String? = null,
)