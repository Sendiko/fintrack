package id.my.sendiko.fintrack.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pending_sync")
data class PendingSyncEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val entityType: String,
    val entityId: String,
    val operation: String,
    val payload: String,
    val createdAt: Long,
)

object SyncEntityType {
    const val WALLET = "WALLET"
    const val CATEGORY = "CATEGORY"
    const val TRANSACTION = "TRANSACTION"
    const val BUDGET = "BUDGET"
}

object SyncOperation {
    const val CREATE = "CREATE"
    const val UPDATE = "UPDATE"
    const val DELETE = "DELETE"
}
