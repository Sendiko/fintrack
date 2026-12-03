package id.my.sendiko.fintrack.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import id.my.sendiko.fintrack.core.database.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {

    @Query("SELECT * FROM transactions ORDER BY createdAt DESC")
    fun observeTransactions(): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions ORDER BY createdAt DESC")
    suspend fun getTransactions(): List<TransactionEntity>

    @Query("SELECT * FROM transactions WHERE categoryId = :categoryId ORDER BY createdAt DESC")
    suspend fun getTransactionsByCategory(categoryId: String): List<TransactionEntity>

    @Query("SELECT COUNT(*) FROM transactions")
    suspend fun count(): Int

    @Query("SELECT * FROM transactions WHERE id = :id LIMIT 1")
    suspend fun getTransactionById(id: String): TransactionEntity?

    @Upsert
    suspend fun upsertTransaction(transaction: TransactionEntity)

    @Upsert
    suspend fun upsertTransactions(transactions: List<TransactionEntity>)

    @Query("UPDATE transactions SET categoryId = :newCategoryId WHERE categoryId = :oldCategoryId")
    suspend fun remapCategoryId(oldCategoryId: String, newCategoryId: String)

    @Query("UPDATE transactions SET walletId = :newWalletId WHERE walletId = :oldWalletId")
    suspend fun remapWalletId(oldWalletId: String, newWalletId: String)

    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteTransactionById(id: String)

    @Query("DELETE FROM transactions WHERE id NOT LIKE 'local-%'")
    suspend fun deleteSynced()

    @Transaction
    suspend fun replaceSyncedTransactions(transactions: List<TransactionEntity>) {
        deleteSynced()
        upsertTransactions(transactions)
    }

    @Query("DELETE FROM transactions")
    suspend fun clearAll()
}
