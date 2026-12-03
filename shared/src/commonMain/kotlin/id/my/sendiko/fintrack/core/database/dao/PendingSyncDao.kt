package id.my.sendiko.fintrack.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import id.my.sendiko.fintrack.core.database.entity.PendingSyncEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PendingSyncDao {

    @Query("SELECT * FROM pending_sync ORDER BY id ASC")
    suspend fun getAll(): List<PendingSyncEntity>

    @Query("SELECT COUNT(*) FROM pending_sync")
    fun observePendingCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM pending_sync WHERE entityType = :entityType")
    suspend fun countByEntityType(entityType: String): Int

    @Query("SELECT * FROM pending_sync WHERE entityType = :entityType AND entityId = :entityId ORDER BY id ASC")
    suspend fun getByEntity(entityType: String, entityId: String): List<PendingSyncEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(operation: PendingSyncEntity): Long

    @Query("UPDATE pending_sync SET payload = :payload WHERE id = :id")
    suspend fun updatePayload(id: Long, payload: String)

    @Query("UPDATE pending_sync SET entityId = :newEntityId WHERE entityType = :entityType AND entityId = :oldEntityId")
    suspend fun remapEntityId(entityType: String, oldEntityId: String, newEntityId: String)

    @Query("DELETE FROM pending_sync WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM pending_sync WHERE entityType = :entityType AND entityId = :entityId")
    suspend fun deleteByEntity(entityType: String, entityId: String)

    @Query("DELETE FROM pending_sync")
    suspend fun clearAll()
}
