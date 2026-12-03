package id.my.sendiko.fintrack.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "wallets")
data class WalletEntity(
    @PrimaryKey val id: String,
    val name: String,
    val purpose: String,
    val type: String,
    val amount: Double,
    val number: String,
)
