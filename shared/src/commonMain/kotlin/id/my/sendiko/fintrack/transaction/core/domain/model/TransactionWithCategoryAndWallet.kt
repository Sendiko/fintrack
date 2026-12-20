package id.my.sendiko.fintrack.transaction.core.domain.model

import id.my.sendiko.fintrack.category.core.domain.model.Category
import id.my.sendiko.fintrack.wallet.core.domain.Wallet
import kotlinx.datetime.LocalDateTime

data class TransactionWithCategoryAndWallet(
    val id: String,
    val merchant: String,
    val description: String,
    val amount: Float,
    val type: TransactionType,
    val categoryId: String,
    val userId: String,
    val walletId: String,
    val createdAt: LocalDateTime,
    val category: Category,
    val wallet: Wallet,
    val isTransfer: Boolean = false,
    val transferId: String? = null,
)
