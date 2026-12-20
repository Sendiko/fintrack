package id.my.sendiko.fintrack.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey val id: String,
    val merchant: String,
    val description: String = "",
    val amount: Float,
    val type: String,
    val categoryId: String,
    val userId: String,
    val walletId: String,
    val createdAt: String,
    val isTransfer: Boolean = false,
    val transferId: String? = null,
)
