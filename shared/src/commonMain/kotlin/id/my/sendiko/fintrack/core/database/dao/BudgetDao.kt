package id.my.sendiko.fintrack.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import id.my.sendiko.fintrack.core.database.entity.BudgetEntity
import id.my.sendiko.fintrack.core.database.entity.TodaySummaryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BudgetDao {

    @Query("SELECT * FROM budgets")
    fun observeBudgets(): Flow<List<BudgetEntity>>

    @Query("SELECT * FROM budgets")
    suspend fun getBudgets(): List<BudgetEntity>

    @Query("SELECT COUNT(*) FROM budgets")
    suspend fun count(): Int

    @Query("SELECT * FROM budgets WHERE id = :id LIMIT 1")
    suspend fun getBudgetById(id: String): BudgetEntity?

    @Query("SELECT * FROM budgets WHERE isActive = 1 LIMIT 1")
    suspend fun getActiveBudget(): BudgetEntity?

    @Upsert
    suspend fun upsertBudget(budget: BudgetEntity)

    @Upsert
    suspend fun upsertBudgets(budgets: List<BudgetEntity>)

    @Query("DELETE FROM budgets WHERE id = :id")
    suspend fun deleteBudgetById(id: String)

    @Query("DELETE FROM budgets WHERE id NOT LIKE 'local-%'")
    suspend fun deleteSynced()

    @Transaction
    suspend fun replaceSyncedBudgets(budgets: List<BudgetEntity>) {
        deleteSynced()
        upsertBudgets(budgets)
    }

    @Query("SELECT * FROM today_summary WHERE id = :id LIMIT 1")
    fun observeTodaySummary(id: String = TodaySummaryEntity.SINGLETON_ID): Flow<TodaySummaryEntity?>

    @Query("SELECT * FROM today_summary WHERE id = :id LIMIT 1")
    suspend fun getTodaySummary(id: String = TodaySummaryEntity.SINGLETON_ID): TodaySummaryEntity?

    @Upsert
    suspend fun upsertTodaySummary(summary: TodaySummaryEntity)

    @Query("DELETE FROM today_summary")
    suspend fun clearTodaySummary()

    @Query("DELETE FROM budgets")
    suspend fun clearAll()
}
