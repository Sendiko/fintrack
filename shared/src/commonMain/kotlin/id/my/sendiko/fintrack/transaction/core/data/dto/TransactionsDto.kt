package id.my.sendiko.fintrack.transaction.core.data.dto

import id.my.sendiko.fintrack.core.presentation.convertStringToDateTime
import id.my.sendiko.fintrack.transaction.core.domain.model.Transaction
import id.my.sendiko.fintrack.transaction.core.domain.model.TransactionType
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TransactionsDto(

	@SerialName("walletId")
	val walletId: String,

	@SerialName("createdAt")
	val createdAt: String,

	@SerialName("amount")
	val amount: Int,

	@SerialName("merchant")
	val merchant: String,

	@SerialName("id")
	val id: String,

	@SerialName("type")
	val type: String,

	@SerialName("userId")
	val userId: String,

	@SerialName("categoryId")
	val categoryId: String,

	@SerialName("updatedAt")
	val updatedAt: String,

	@SerialName("description")
	val description: String? = "",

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
}