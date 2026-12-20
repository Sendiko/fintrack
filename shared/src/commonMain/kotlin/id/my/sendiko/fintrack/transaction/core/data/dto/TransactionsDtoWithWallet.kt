package id.my.sendiko.fintrack.transaction.core.data.dto

import id.my.sendiko.fintrack.category.core.data.dto.CategoryDto
import id.my.sendiko.fintrack.core.presentation.convertStringToDateTime
import id.my.sendiko.fintrack.transaction.core.domain.model.Transaction
import id.my.sendiko.fintrack.transaction.core.domain.model.TransactionType
import id.my.sendiko.fintrack.transaction.core.domain.model.TransactionWithCategoryAndWallet
import id.my.sendiko.fintrack.wallet.core.data.dto.WalletDto
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TransactionsDtoWithWallet(

    @SerialName("walletId")
    val walletId: String,

    @SerialName("createdAt")
    val createdAt: String,

    @SerialName("amount")
    val amount: Int,

    @SerialName("deletedAt")
    val deletedAt: String?,

    @SerialName("wallet")
    val wallet: WalletDto,

    @SerialName("merchant")
    val merchant: String,

    @SerialName("description")
    val description: String? = "",

    @SerialName("id")
    val id: String,

    @SerialName("type")
    val type: String,

    @SerialName("category")
    val category: CategoryDto,

    @SerialName("userId")
    val userId: String,

    @SerialName("categoryId")
    val categoryId: String,

    @SerialName("updatedAt")
    val updatedAt: String,

    @SerialName("isTransfer")
    val isTransfer: Boolean = false,

    @SerialName("transferId")
    val transferId: String? = null,
) {
    fun toDomain() = Transaction(
        id = id,
        merchant = merchant,
        description = description ?: "",
        amount = amount.toFloat(),
        type = TransactionType.valueOf(type.uppercase()),
        categoryId = categoryId,
        userId = userId,
        walletId = walletId,
        createdAt = convertStringToDateTime(createdAt),
        isTransfer = isTransfer,
        transferId = transferId,
    )

    fun toDomainWithCategoryAndWallet() = TransactionWithCategoryAndWallet(
        id = id,
        merchant = merchant,
        description = description ?: "",
        amount = amount.toFloat(),
        type = TransactionType.valueOf(type.uppercase()),
        categoryId = categoryId,
        userId = userId,
        walletId = walletId,
        createdAt = convertStringToDateTime(createdAt),
        category = this.category.toDomain(),
        wallet = this.wallet.toDomain(),
        isTransfer = isTransfer,
        transferId = transferId,
    )
}