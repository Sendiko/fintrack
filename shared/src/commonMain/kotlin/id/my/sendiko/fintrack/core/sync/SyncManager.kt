package id.my.sendiko.fintrack.core.sync

import id.my.sendiko.fintrack.budget.core.data.datasource.BudgetRemoteDataSource
import id.my.sendiko.fintrack.budget.core.data.dto.PostBudgetRequest
import id.my.sendiko.fintrack.category.core.data.datasource.CategoryDataSource
import id.my.sendiko.fintrack.category.core.data.dto.SaveCategoryRequest
import id.my.sendiko.fintrack.core.database.dao.BudgetDao
import id.my.sendiko.fintrack.core.database.dao.CategoryDao
import id.my.sendiko.fintrack.core.database.dao.PendingSyncDao
import id.my.sendiko.fintrack.core.database.dao.TransactionDao
import id.my.sendiko.fintrack.core.database.dao.WalletDao
import id.my.sendiko.fintrack.core.database.entity.PendingSyncEntity
import id.my.sendiko.fintrack.core.database.entity.SyncEntityType
import id.my.sendiko.fintrack.core.database.entity.SyncOperation
import id.my.sendiko.fintrack.core.database.mapper.toEntity
import id.my.sendiko.fintrack.core.database.mapper.toTodaySummaryEntity
import id.my.sendiko.fintrack.core.network.utils.DataError
import id.my.sendiko.fintrack.core.network.utils.Result
import id.my.sendiko.fintrack.core.network.utils.isOfflineOrTransient
import id.my.sendiko.fintrack.core.preferences.PreferenceRepository
import id.my.sendiko.fintrack.transaction.core.data.datasource.TransactionDataSource
import id.my.sendiko.fintrack.transaction.core.data.dto.PostTransactionRequest
import id.my.sendiko.fintrack.wallet.core.data.datasource.WalletDataSource
import id.my.sendiko.fintrack.wallet.core.data.dto.post.PostWalletRequest
import id.my.sendiko.fintrack.wallet.core.data.dto.put.PutWalletRequest
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json
import kotlin.random.Random
import kotlin.time.Clock

class SyncManager(
    private val walletDao: WalletDao,
    private val categoryDao: CategoryDao,
    private val transactionDao: TransactionDao,
    private val budgetDao: BudgetDao,
    private val pendingSyncDao: PendingSyncDao,
    private val walletDataSource: WalletDataSource,
    private val categoryDataSource: CategoryDataSource,
    private val transactionDataSource: TransactionDataSource,
    private val budgetRemoteDataSource: BudgetRemoteDataSource,
    private val preferences: PreferenceRepository,
) {
    private val json = Json { ignoreUnknownKeys = true }

    private val flushMutex = Mutex()
    private val walletsMutex = Mutex()
    private val categoriesMutex = Mutex()
    private val transactionsMutex = Mutex()
    private val budgetsMutex = Mutex()
    private val todayBudgetMutex = Mutex()

    suspend fun syncAll(force: Boolean = false): Result<Unit, DataError.Remote> {
        val flushResult = flushPendingOperations()
        val effectiveForce = force || flushResult.flushedAny

        return coroutineScope {
            val walletsDeferred = async { syncWalletsInternal(effectiveForce) }
            val categoriesDeferred = async { syncCategoriesInternal(effectiveForce) }
            val transactionsDeferred = async { syncTransactionsInternal(effectiveForce) }
            val todayBudgetDeferred = async { syncTodayBudgetInternal(effectiveForce) }

            val results = listOf(
                walletsDeferred.await(),
                categoriesDeferred.await(),
                transactionsDeferred.await(),
                todayBudgetDeferred.await(),
            )
            results.filterIsInstance<Result.Error<DataError.Remote>>().firstOrNull()
                ?: Result.Success(Unit)
        }
    }

    suspend fun syncWallets(force: Boolean = false): Result<Unit, DataError.Remote> {
        val flushResult = flushPendingOperations()
        return syncWalletsInternal(force || flushResult.flushedAny)
    }

    suspend fun syncCategories(force: Boolean = false): Result<Unit, DataError.Remote> {
        val flushResult = flushPendingOperations()
        return syncCategoriesInternal(force || flushResult.flushedAny)
    }

    suspend fun syncTransactions(force: Boolean = false): Result<Unit, DataError.Remote> {
        val flushResult = flushPendingOperations()
        return syncTransactionsInternal(force || flushResult.flushedAny)
    }

    suspend fun syncBudgets(force: Boolean = false): Result<Unit, DataError.Remote> {
        val flushResult = flushPendingOperations()
        return syncBudgetsInternal(force || flushResult.flushedAny)
    }

    suspend fun syncTodayBudget(force: Boolean = false): Result<Unit, DataError.Remote> {
        val flushResult = flushPendingOperations()
        return syncTodayBudgetInternal(force || flushResult.flushedAny)
    }

    private suspend fun syncWalletsInternal(force: Boolean): Result<Unit, DataError.Remote> {
        return walletsMutex.withLock {
            val hasPending = pendingSyncDao.countByEntityType(SyncEntityType.WALLET) > 0
            if (!force && !isStale(KEY_WALLETS)) {
                return@withLock Result.Success(Unit)
            }
            if (hasPending) {
                return@withLock Result.Success(Unit)
            }

            when (val response = walletDataSource.getWallets()) {
                is Result.Success -> {
                    val entities = response.data.wallets.map { it.toEntity() }
                    walletDao.replaceSyncedWallets(entities)
                    markSynced(KEY_WALLETS)
                    Result.Success(Unit)
                }

                is Result.Error -> {
                    if (!force && hasEverSynced(KEY_WALLETS)) {
                        Result.Success(Unit)
                    } else {
                        Result.Error(response.error)
                    }
                }
            }
        }
    }

    private suspend fun syncCategoriesInternal(force: Boolean): Result<Unit, DataError.Remote> {
        return categoriesMutex.withLock {
            val hasPending = pendingSyncDao.countByEntityType(SyncEntityType.CATEGORY) > 0
            if (!force && !isStale(KEY_CATEGORIES)) {
                return@withLock Result.Success(Unit)
            }
            if (hasPending) {
                return@withLock Result.Success(Unit)
            }

            when (val response = categoryDataSource.getCategories()) {
                is Result.Success -> {
                    val categories = response.data.categories.map { it.toEntity() }
                    categoryDao.replaceSyncedCategories(categories)
                    val nestedTransactions = response.data.categories
                        .flatMap { it.transactions }
                        .map { it.toEntity() }
                    if (nestedTransactions.isNotEmpty() && pendingSyncDao.countByEntityType(SyncEntityType.TRANSACTION) == 0) {
                        transactionDao.upsertTransactions(nestedTransactions)
                    }
                    markSynced(KEY_CATEGORIES)
                    Result.Success(Unit)
                }

                is Result.Error -> {
                    if (!force && hasEverSynced(KEY_CATEGORIES)) {
                        Result.Success(Unit)
                    } else {
                        Result.Error(response.error)
                    }
                }
            }
        }
    }

    private suspend fun syncTransactionsInternal(force: Boolean): Result<Unit, DataError.Remote> {
        return transactionsMutex.withLock {
            val hasPending = pendingSyncDao.countByEntityType(SyncEntityType.TRANSACTION) > 0
            if (!force && !isStale(KEY_TRANSACTIONS)) {
                return@withLock Result.Success(Unit)
            }
            if (hasPending) {
                return@withLock Result.Success(Unit)
            }

            when (val response = transactionDataSource.getTransactions()) {
                is Result.Success -> {
                    val dtoList = response.data.transactions
                    val transactions = dtoList.map { it.toEntity() }
                    transactionDao.replaceSyncedTransactions(transactions)

                    // Also ensure referenced wallets & categories exist locally if tables are empty
                    if (walletDao.count() == 0) {
                        val wallets = dtoList.map { it.wallet.toEntity() }.distinctBy { it.id }
                        if (wallets.isNotEmpty()) walletDao.upsertWallets(wallets)
                    }
                    if (categoryDao.count() == 0) {
                        val categories = dtoList.map { it.category.toEntity() }.distinctBy { it.id }
                        if (categories.isNotEmpty()) categoryDao.upsertCategories(categories)
                    }

                    markSynced(KEY_TRANSACTIONS)
                    Result.Success(Unit)
                }

                is Result.Error -> {
                    if (!force && hasEverSynced(KEY_TRANSACTIONS)) {
                        Result.Success(Unit)
                    } else {
                        Result.Error(response.error)
                    }
                }
            }
        }
    }

    private suspend fun syncBudgetsInternal(force: Boolean): Result<Unit, DataError.Remote> {
        return budgetsMutex.withLock {
            val hasPending = pendingSyncDao.countByEntityType(SyncEntityType.BUDGET) > 0
            if (!force && !isStale(KEY_BUDGETS)) {
                return@withLock Result.Success(Unit)
            }
            if (hasPending) {
                return@withLock Result.Success(Unit)
            }

            when (val response = budgetRemoteDataSource.getBudgets()) {
                is Result.Success -> {
                    val budgets = response.data.budgets.map { it.toEntity() }
                    budgetDao.replaceSyncedBudgets(budgets)
                    val activeSummary = response.data.budgets
                        .mapNotNull { it.summaryItem }
                        .firstOrNull { it.isActive }
                    if (activeSummary != null) {
                        budgetDao.upsertTodaySummary(activeSummary.toTodaySummaryEntity())
                        markSynced(KEY_TODAY_BUDGET)
                    }
                    markSynced(KEY_BUDGETS)
                    Result.Success(Unit)
                }

                is Result.Error -> {
                    if (!force && hasEverSynced(KEY_BUDGETS)) {
                        Result.Success(Unit)
                    } else {
                        Result.Error(response.error)
                    }
                }
            }
        }
    }

    private suspend fun syncTodayBudgetInternal(force: Boolean): Result<Unit, DataError.Remote> {
        return todayBudgetMutex.withLock {
            if (!force && !isStale(KEY_TODAY_BUDGET)) {
                return@withLock Result.Success(Unit)
            }

            when (val response = budgetRemoteDataSource.getTodayBudget()) {
                is Result.Success -> {
                    budgetDao.upsertTodaySummary(response.data.summaryItem.toTodaySummaryEntity())
                    markSynced(KEY_TODAY_BUDGET)
                    Result.Success(Unit)
                }

                is Result.Error -> {
                    if (response.error == DataError.Remote.NotFound) {
                        budgetDao.clearTodaySummary()
                        markSynced(KEY_TODAY_BUDGET)
                        Result.Success(Unit)
                    } else if (!force && hasEverSynced(KEY_TODAY_BUDGET)) {
                        Result.Success(Unit)
                    } else {
                        Result.Error(response.error)
                    }
                }
            }
        }
    }

    suspend fun flushPendingOperations(): FlushResult {
        return flushMutex.withLock {
            val initialOps = pendingSyncDao.getAll()
            if (initialOps.isEmpty()) {
                return@withLock FlushResult(allFlushed = true, flushedAny = false)
            }

            var flushedAny = false
            while (true) {
                val nextOp = pendingSyncDao.getAll().firstOrNull()
                    ?: return@withLock FlushResult(allFlushed = true, flushedAny = flushedAny)

                when (val result = executePendingOperation(nextOp)) {
                    is Result.Success -> {
                        pendingSyncDao.deleteById(nextOp.id)
                        flushedAny = true
                    }

                    is Result.Error -> {
                        if (result.error.isOfflineOrTransient()) {
                            return@withLock FlushResult(allFlushed = false, flushedAny = flushedAny)
                        } else {
                            // Drop non-retryable client error so queue does not stall forever
                            pendingSyncDao.deleteById(nextOp.id)
                        }
                    }
                }
            }
            @Suppress("UNREACHABLE_CODE")
            FlushResult(allFlushed = true, flushedAny = flushedAny)
        }
    }

    private suspend fun executePendingOperation(op: PendingSyncEntity): Result<Unit, DataError.Remote> {
        return when (op.entityType) {
            SyncEntityType.WALLET -> executeWalletOperation(op)
            SyncEntityType.CATEGORY -> executeCategoryOperation(op)
            SyncEntityType.TRANSACTION -> executeTransactionOperation(op)
            SyncEntityType.BUDGET -> executeBudgetOperation(op)
            else -> Result.Success(Unit)
        }
    }

    private suspend fun executeWalletOperation(op: PendingSyncEntity): Result<Unit, DataError.Remote> {
        return when (op.operation) {
            SyncOperation.CREATE -> {
                val request = json.decodeFromString<PostWalletRequest>(op.payload)
                when (val response = walletDataSource.postWallet(request)) {
                    is Result.Success -> {
                        val serverWallet = response.data.wallet.toEntity()
                        walletDao.deleteWalletById(op.entityId)
                        walletDao.upsertWallet(serverWallet)
                        transactionDao.remapWalletId(op.entityId, serverWallet.id)
                        remapWalletReferencesInPendingQueue(op.entityId, serverWallet.id)
                        Result.Success(Unit)
                    }

                    is Result.Error -> Result.Error(response.error)
                }
            }

            SyncOperation.UPDATE -> {
                val request = json.decodeFromString<PutWalletRequest>(op.payload)
                when (val response = walletDataSource.putWallet(op.entityId, request)) {
                    is Result.Success -> {
                        walletDao.upsertWallet(response.data.wallet.toEntity())
                        Result.Success(Unit)
                    }

                    is Result.Error -> Result.Error(response.error)
                }
            }

            SyncOperation.DELETE -> {
                when (val response = walletDataSource.deleteWallet(op.entityId)) {
                    is Result.Success -> Result.Success(Unit)
                    is Result.Error -> {
                        if (response.error == DataError.Remote.NotFound) Result.Success(Unit)
                        else Result.Error(response.error)
                    }
                }
            }

            else -> Result.Success(Unit)
        }
    }

    private suspend fun executeCategoryOperation(op: PendingSyncEntity): Result<Unit, DataError.Remote> {
        return when (op.operation) {
            SyncOperation.CREATE -> {
                val request = json.decodeFromString<SaveCategoryRequest>(op.payload)
                when (val response = categoryDataSource.postCategory(request)) {
                    is Result.Success -> {
                        val serverCategory = response.data.category.toEntity()
                        categoryDao.deleteCategoryById(op.entityId)
                        categoryDao.upsertCategory(serverCategory)
                        transactionDao.remapCategoryId(op.entityId, serverCategory.id)
                        remapCategoryReferencesInPendingQueue(op.entityId, serverCategory.id)
                        Result.Success(Unit)
                    }

                    is Result.Error -> Result.Error(response.error)
                }
            }

            SyncOperation.UPDATE -> {
                val request = json.decodeFromString<SaveCategoryRequest>(op.payload)
                when (val response = categoryDataSource.putCategory(op.entityId, request)) {
                    is Result.Success -> {
                        categoryDao.upsertCategory(response.data.category.toEntity())
                        Result.Success(Unit)
                    }

                    is Result.Error -> Result.Error(response.error)
                }
            }

            SyncOperation.DELETE -> {
                when (val response = categoryDataSource.deleteCategory(op.entityId)) {
                    is Result.Success -> Result.Success(Unit)
                    is Result.Error -> {
                        if (response.error == DataError.Remote.NotFound) Result.Success(Unit)
                        else Result.Error(response.error)
                    }
                }
            }

            else -> Result.Success(Unit)
        }
    }

    private suspend fun executeTransactionOperation(op: PendingSyncEntity): Result<Unit, DataError.Remote> {
        return when (op.operation) {
            SyncOperation.CREATE -> {
                val request = json.decodeFromString<PostTransactionRequest>(op.payload)
                when (val response = transactionDataSource.postTransaction(request)) {
                    is Result.Success -> {
                        val serverTx = response.data.transaction.toEntity()
                        transactionDao.deleteTransactionById(op.entityId)
                        transactionDao.upsertTransaction(serverTx)
                        pendingSyncDao.remapEntityId(SyncEntityType.TRANSACTION, op.entityId, serverTx.id)
                        Result.Success(Unit)
                    }

                    is Result.Error -> Result.Error(response.error)
                }
            }

            SyncOperation.UPDATE -> {
                val request = json.decodeFromString<PostTransactionRequest>(op.payload)
                when (val response = transactionDataSource.putTransaction(op.entityId, request)) {
                    is Result.Success -> {
                        transactionDao.upsertTransaction(response.data.transaction.toEntity())
                        Result.Success(Unit)
                    }

                    is Result.Error -> Result.Error(response.error)
                }
            }

            SyncOperation.DELETE -> {
                when (val response = transactionDataSource.deleteTransaction(op.entityId)) {
                    is Result.Success -> Result.Success(Unit)
                    is Result.Error -> {
                        if (response.error == DataError.Remote.NotFound) Result.Success(Unit)
                        else Result.Error(response.error)
                    }
                }
            }

            else -> Result.Success(Unit)
        }
    }

    private suspend fun executeBudgetOperation(op: PendingSyncEntity): Result<Unit, DataError.Remote> {
        return when (op.operation) {
            SyncOperation.CREATE -> {
                val request = json.decodeFromString<PostBudgetRequest>(op.payload)
                when (val response = budgetRemoteDataSource.postBudget(request)) {
                    is Result.Success -> {
                        val serverBudget = response.data.budget.toEntity()
                        budgetDao.deleteBudgetById(op.entityId)
                        budgetDao.upsertBudget(serverBudget)
                        val summary = response.data.budget.summaryItem
                        if (summary != null && summary.isActive) {
                            budgetDao.upsertTodaySummary(summary.toTodaySummaryEntity())
                        }
                        Result.Success(Unit)
                    }

                    is Result.Error -> Result.Error(response.error)
                }
            }

            else -> Result.Success(Unit)
        }
    }

    private suspend fun remapWalletReferencesInPendingQueue(oldId: String, newId: String) {
        pendingSyncDao.remapEntityId(SyncEntityType.WALLET, oldId, newId)
        pendingSyncDao.getAll().forEach { pending ->
            when (pending.entityType) {
                SyncEntityType.TRANSACTION -> {
                    if (pending.operation != SyncOperation.DELETE && pending.payload.contains(oldId)) {
                        val req = runCatching {
                            json.decodeFromString<PostTransactionRequest>(pending.payload)
                        }.getOrNull()
                        if (req != null && req.walletId == oldId) {
                            pendingSyncDao.updatePayload(
                                id = pending.id,
                                payload = json.encodeToString(req.copy(walletId = newId)),
                            )
                        }
                    }
                }

                SyncEntityType.BUDGET -> {
                    if (pending.operation == SyncOperation.CREATE && pending.payload.contains(oldId)) {
                        val req = runCatching {
                            json.decodeFromString<PostBudgetRequest>(pending.payload)
                        }.getOrNull()
                        if (req != null && req.walletId == oldId) {
                            pendingSyncDao.updatePayload(
                                id = pending.id,
                                payload = json.encodeToString(req.copy(walletId = newId)),
                            )
                        }
                    }
                }
            }
        }
    }

    private suspend fun remapCategoryReferencesInPendingQueue(oldId: String, newId: String) {
        pendingSyncDao.remapEntityId(SyncEntityType.CATEGORY, oldId, newId)
        pendingSyncDao.getAll().forEach { pending ->
            if (pending.entityType == SyncEntityType.TRANSACTION &&
                pending.operation != SyncOperation.DELETE &&
                pending.payload.contains(oldId)
            ) {
                val req = runCatching {
                    json.decodeFromString<PostTransactionRequest>(pending.payload)
                }.getOrNull()
                if (req != null && req.categoryId == oldId) {
                    pendingSyncDao.updatePayload(
                        id = pending.id,
                        payload = json.encodeToString(req.copy(categoryId = newId)),
                    )
                }
            }
        }
    }

    suspend fun clearAllLocalData() {
        walletDao.clearAll()
        categoryDao.clearAll()
        transactionDao.clearAll()
        budgetDao.clearAll()
        budgetDao.clearTodaySummary()
        pendingSyncDao.clearAll()
        preferences.clearSyncTimestamps()
    }

    private suspend fun isStale(key: String): Boolean {
        val lastSynced = preferences.getLastSyncedAt(key)
        if (lastSynced <= 0L) return true
        val now = Clock.System.now().toEpochMilliseconds()
        return (now - lastSynced) >= SYNC_FRESHNESS_MS
    }

    private suspend fun hasEverSynced(key: String): Boolean {
        return preferences.getLastSyncedAt(key) > 0L
    }

    private suspend fun markSynced(key: String) {
        preferences.setLastSyncedAt(key, Clock.System.now().toEpochMilliseconds())
    }

    data class FlushResult(
        val allFlushed: Boolean,
        val flushedAny: Boolean,
    )

    companion object {
        const val KEY_WALLETS = "wallets"
        const val KEY_CATEGORIES = "categories"
        const val KEY_TRANSACTIONS = "transactions"
        const val KEY_BUDGETS = "budgets"
        const val KEY_TODAY_BUDGET = "today_budget"

        const val LOCAL_ID_PREFIX = "local-"
        private const val SYNC_FRESHNESS_MS = 5 * 60 * 1000L

        fun generateLocalId(): String {
            val timestamp = Clock.System.now().toEpochMilliseconds()
            val suffix = Random.nextInt(1000, 9999)
            return "$LOCAL_ID_PREFIX$timestamp-$suffix"
        }

        fun String.isLocalId(): Boolean = startsWith(LOCAL_ID_PREFIX)
    }
}
