package id.my.sendiko.fintrack.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import id.my.sendiko.fintrack.core.database.entity.WalletEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WalletDao {

    @Query("SELECT * FROM wallets")
    fun observeWallets(): Flow<List<WalletEntity>>

    @Query("SELECT * FROM wallets")
    suspend fun getWallets(): List<WalletEntity>

    @Query("SELECT COUNT(*) FROM wallets")
    suspend fun count(): Int

    @Query("SELECT * FROM wallets WHERE id = :id LIMIT 1")
    suspend fun getWalletById(id: String): WalletEntity?

    @Upsert
    suspend fun upsertWallet(wallet: WalletEntity)

    @Upsert
    suspend fun upsertWallets(wallets: List<WalletEntity>)

    @Query("UPDATE wallets SET amount = amount + :delta WHERE id = :id")
    suspend fun adjustBalance(id: String, delta: Double)

    @Query("DELETE FROM wallets WHERE id = :id")
    suspend fun deleteWalletById(id: String)

    @Query("DELETE FROM wallets WHERE id NOT LIKE 'local-%'")
    suspend fun deleteSynced()

    @Transaction
    suspend fun replaceSyncedWallets(wallets: List<WalletEntity>) {
        deleteSynced()
        upsertWallets(wallets)
    }

    @Query("DELETE FROM wallets")
    suspend fun clearAll()
}
