package id.my.sendiko.fintrack.core.database

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import id.my.sendiko.fintrack.core.database.dao.BudgetDao
import id.my.sendiko.fintrack.core.database.dao.CategoryDao
import id.my.sendiko.fintrack.core.database.dao.PendingSyncDao
import id.my.sendiko.fintrack.core.database.dao.TransactionDao
import id.my.sendiko.fintrack.core.database.dao.WalletDao
import id.my.sendiko.fintrack.core.database.entity.BudgetEntity
import id.my.sendiko.fintrack.core.database.entity.CategoryEntity
import id.my.sendiko.fintrack.core.database.entity.PendingSyncEntity
import id.my.sendiko.fintrack.core.database.entity.TodaySummaryEntity
import id.my.sendiko.fintrack.core.database.entity.TransactionEntity
import id.my.sendiko.fintrack.core.database.entity.WalletEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

internal const val DATABASE_NAME = "fintrack.db"

@Database(
    entities = [
        WalletEntity::class,
        CategoryEntity::class,
        TransactionEntity::class,
        BudgetEntity::class,
        TodaySummaryEntity::class,
        PendingSyncEntity::class,
    ],
    version = 3,
    exportSchema = true,
)
@ConstructedBy(FinTrackDatabaseConstructor::class)
abstract class FinTrackDatabase : RoomDatabase() {
    abstract fun walletDao(): WalletDao
    abstract fun categoryDao(): CategoryDao
    abstract fun transactionDao(): TransactionDao
    abstract fun budgetDao(): BudgetDao
    abstract fun pendingSyncDao(): PendingSyncDao
}

@Suppress("KotlinNoActualForExpect")
expect object FinTrackDatabaseConstructor : RoomDatabaseConstructor<FinTrackDatabase> {
    override fun initialize(): FinTrackDatabase
}

fun getRoomDatabase(
    builder: RoomDatabase.Builder<FinTrackDatabase>,
): FinTrackDatabase {
    return builder
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .fallbackToDestructiveMigration(dropAllTables = true)
        .build()
}
