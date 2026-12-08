package id.my.sendiko.fintrack.transaction.core.data

import androidx.compose.ui.graphics.Color
import id.my.sendiko.fintrack.category.core.domain.model.Category
import id.my.sendiko.fintrack.core.database.dao.BudgetDao
import id.my.sendiko.fintrack.core.database.dao.CategoryDao
import id.my.sendiko.fintrack.core.database.dao.PendingSyncDao
import id.my.sendiko.fintrack.core.database.dao.TransactionDao
import id.my.sendiko.fintrack.core.database.dao.WalletDao
import id.my.sendiko.fintrack.core.database.entity.CategoryEntity
import id.my.sendiko.fintrack.core.database.entity.PendingSyncEntity
import id.my.sendiko.fintrack.core.database.entity.SyncEntityType
import id.my.sendiko.fintrack.core.database.entity.SyncOperation
import id.my.sendiko.fintrack.core.database.entity.TransactionEntity
import id.my.sendiko.fintrack.core.database.entity.WalletEntity
import id.my.sendiko.fintrack.core.database.mapper.toDomain
import id.my.sendiko.fintrack.core.database.mapper.toDomainWithCategoryAndWallet
import id.my.sendiko.fintrack.core.database.mapper.toEntity
import id.my.sendiko.fintrack.core.network.utils.DataError
import id.my.sendiko.fintrack.core.network.utils.Result
import id.my.sendiko.fintrack.core.network.utils.isOfflineOrTransient
import id.my.sendiko.fintrack.core.preferences.PreferenceRepository
import id.my.sendiko.fintrack.core.sync.SyncManager
import id.my.sendiko.fintrack.core.sync.SyncManager.Companion.isLocalId
import id.my.sendiko.fintrack.transaction.core.data.datasource.TransactionDataSource
import id.my.sendiko.fintrack.transaction.core.data.dto.PostTransactionRequest
import id.my.sendiko.fintrack.transaction.core.domain.TransactionRepository
import id.my.sendiko.fintrack.transaction.core.domain.model.Transaction
import id.my.sendiko.fintrack.transaction.core.domain.model.TransactionWithCategoryAndWallet
import id.my.sendiko.fintrack.wallet.core.domain.Wallet
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.serialization.json.Json
import kotlin.math.roundToInt
import kotlin.time.Clock

class TransactionRepositoryImpl(
    private val dataSource: TransactionDataSource,
    private val transactionDao: TransactionDao,
    private val categoryDao: CategoryDao,
    private val walletDao: WalletDao,
    private val budgetDao: BudgetDao,
    private val pendingSyncDao: PendingSyncDao,
    private val syncManager: SyncManager,
    private val preferences: PreferenceRepository,
) : TransactionRepository {

    private val json = Json { ignoreUnknownKeys = true }

    override fun observeTransactions(): Flow<List<TransactionWithCategoryAndWallet>> {
        return combine(
            transactionDao.observeTransactions(),
            categoryDao.observeCategories(),
            walletDao.observeWallets(),
        ) { transactions, categories, wallets ->
            combineEntities(transactions, categories, wallets)
        }
    }

    override suspend fun syncTransactions(force: Boolean): Result<Unit, DataError.Remote> {
        return syncManager.syncTransactions(force)
    }

    override suspend fun getTransactions(): Result<List<TransactionWithCategoryAndWallet>, DataError.Remote> {
        val local = transactionDao.getTransactions()
        if (local.isNotEmpty()) {
            syncManager.syncTransactions(force = false)
            return Result.Success(readTransactionsWithCategoryAndWallet())
        }

        return when (val sync = syncManager.syncTransactions(force = false)) {
            is Result.Success -> Result.Success(readTransactionsWithCategoryAndWallet())
            is Result.Error -> {
                val cached = readTransactionsWithCategoryAndWallet()
                if (cached.isNotEmpty()) Result.Success(cached)
                else Result.Error(sync.error)
            }
        }
    }

    override suspend fun getTransaction(id: String): Result<TransactionWithCategoryAndWallet, DataError.Remote> {
        transactionDao.getTransactionById(id)?.let { cached ->
            val category = categoryDao.getCategoryById(cached.categoryId)?.toDomain()
                ?: fallbackCategory(cached.categoryId)
            val wallet = walletDao.getWalletById(cached.walletId)?.toDomain()
                ?: fallbackWallet(cached.walletId)
            return Result.Success(
                cached.toDomainWithCategoryAndWallet(
                    category = category,
                    wallet = wallet,
                )
            )
        }

        return when (val response = dataSource.getTransaction(id)) {
            is Result.Success -> {
                val dto = response.data.transaction
                transactionDao.upsertTransaction(dto.toEntity())
                categoryDao.upsertCategory(dto.category.toEntity())
                walletDao.upsertWallet(dto.wallet.toEntity())
                Result.Success(dto.toDomainWithCategoryAndWallet())
            }

            is Result.Error -> Result.Error(response.error)
        }
    }

    override suspend fun postTransaction(
        userId: String,
        categoryId: String,
        walletId: String,
        amount: Int,
        merchant: String,
        description: String,
        type: String,
        date: String,
    ): Result<Transaction, DataError.Remote> {
        val request = PostTransactionRequest(
            walletId = walletId,
            amount = amount,
            merchant = merchant,
            description = description,
            type = type,
            userId = userId,
            categoryId = categoryId,
            date = date,
        )

        if (walletId.isLocalId() || categoryId.isLocalId()) {
            return saveLocalTransactionCreate(request)
        }

        return when (val response = dataSource.postTransaction(request)) {
            is Result.Success -> {
                val entity = response.data.transaction.toEntity()
                transactionDao.upsertTransaction(entity)
                applyWalletAndBudgetDelta(
                    walletId = entity.walletId,
                    type = entity.type,
                    amount = entity.amount.toDouble(),
                    isReversal = false,
                )
                Result.Success(entity.toDomain())
            }

            is Result.Error -> {
                if (response.error.isOfflineOrTransient()) {
                    saveLocalTransactionCreate(request)
                } else {
                    Result.Error(response.error)
                }
            }
        }
    }

    override suspend fun putTransaction(
        transactionId: String,
        userId: String,
        categoryId: String,
        walletId: String,
        amount: Int,
        merchant: String,
        description: String,
        type: String,
        date: String,
    ): Result<Transaction, DataError.Remote> {
        val request = PostTransactionRequest(
            walletId = walletId,
            amount = amount,
            merchant = merchant,
            description = description,
            type = type,
            userId = userId,
            categoryId = categoryId,
            date = date,
        )
        val previous = transactionDao.getTransactionById(transactionId)
        val localUpdated = TransactionEntity(
            id = transactionId,
            merchant = merchant,
            description = description,
            amount = amount.toFloat(),
            type = type.lowercase(),
            categoryId = categoryId,
            userId = userId,
            walletId = walletId,
            createdAt = date,
        )

        if (transactionId.isLocalId()) {
            updateLocalTransactionEntity(previous, localUpdated)
            val pendingCreate = pendingSyncDao.getByEntity(SyncEntityType.TRANSACTION, transactionId)
                .firstOrNull { it.operation == SyncOperation.CREATE }
            if (pendingCreate != null) {
                pendingSyncDao.updatePayload(pendingCreate.id, json.encodeToString(request))
            }
            return Result.Success(localUpdated.toDomain())
        }

        return when (val response = dataSource.putTransaction(transactionId, request)) {
            is Result.Success -> {
                val entity = response.data.transaction.toEntity()
                updateLocalTransactionEntity(previous, entity)
                Result.Success(entity.toDomain())
            }

            is Result.Error -> {
                if (response.error.isOfflineOrTransient()) {
                    updateLocalTransactionEntity(previous, localUpdated)
                    pendingSyncDao.deleteByEntity(SyncEntityType.TRANSACTION, transactionId)
                    pendingSyncDao.insert(
                        PendingSyncEntity(
                            entityType = SyncEntityType.TRANSACTION,
                            entityId = transactionId,
                            operation = SyncOperation.UPDATE,
                            payload = json.encodeToString(request),
                            createdAt = Clock.System.now().toEpochMilliseconds(),
                        )
                    )
                    Result.Success(localUpdated.toDomain())
                } else {
                    Result.Error(response.error)
                }
            }
        }
    }

    override suspend fun deleteTransaction(id: String): Result<String, DataError.Remote> {
        val previous = transactionDao.getTransactionById(id)

        if (id.isLocalId()) {
            transactionDao.deleteTransactionById(id)
            if (previous != null) {
                applyWalletAndBudgetDelta(
                    walletId = previous.walletId,
                    type = previous.type,
                    amount = previous.amount.toDouble(),
                    isReversal = true,
                )
            }
            pendingSyncDao.deleteByEntity(SyncEntityType.TRANSACTION, id)
            return Result.Success("Transaction deleted")
        }

        return when (val response = dataSource.deleteTransaction(id)) {
            is Result.Success -> {
                transactionDao.deleteTransactionById(id)
                if (previous != null) {
                    applyWalletAndBudgetDelta(
                        walletId = previous.walletId,
                        type = previous.type,
                        amount = previous.amount.toDouble(),
                        isReversal = true,
                    )
                }
                pendingSyncDao.deleteByEntity(SyncEntityType.TRANSACTION, id)
                Result.Success(response.data.message)
            }

            is Result.Error -> {
                if (response.error.isOfflineOrTransient()) {
                    transactionDao.deleteTransactionById(id)
                    if (previous != null) {
                        applyWalletAndBudgetDelta(
                            walletId = previous.walletId,
                            type = previous.type,
                            amount = previous.amount.toDouble(),
                            isReversal = true,
                        )
                    }
                    pendingSyncDao.deleteByEntity(SyncEntityType.TRANSACTION, id)
                    pendingSyncDao.insert(
                        PendingSyncEntity(
                            entityType = SyncEntityType.TRANSACTION,
                            entityId = id,
                            operation = SyncOperation.DELETE,
                            payload = "",
                            createdAt = Clock.System.now().toEpochMilliseconds(),
                        )
                    )
                    Result.Success("Transaction deleted offline")
                } else {
                    Result.Error(response.error)
                }
            }
        }
    }

    override fun getUserId(): Flow<String> {
        return preferences.getUserId()
    }

    private suspend fun saveLocalTransactionCreate(
        request: PostTransactionRequest,
    ): Result<Transaction, DataError.Remote> {
        val localId = SyncManager.generateLocalId()
        val localEntity = TransactionEntity(
            id = localId,
            merchant = request.merchant,
            description = request.description,
            amount = request.amount.toFloat(),
            type = request.type.lowercase(),
            categoryId = request.categoryId,
            userId = request.userId,
            walletId = request.walletId,
            createdAt = request.date,
        )
        transactionDao.upsertTransaction(localEntity)
        applyWalletAndBudgetDelta(
            walletId = localEntity.walletId,
            type = localEntity.type,
            amount = localEntity.amount.toDouble(),
            isReversal = false,
        )
        pendingSyncDao.insert(
            PendingSyncEntity(
                entityType = SyncEntityType.TRANSACTION,
                entityId = localId,
                operation = SyncOperation.CREATE,
                payload = json.encodeToString(request),
                createdAt = Clock.System.now().toEpochMilliseconds(),
            )
        )
        return Result.Success(localEntity.toDomain())
    }

    private suspend fun updateLocalTransactionEntity(
        previous: TransactionEntity?,
        updated: TransactionEntity,
    ) {
        if (previous != null) {
            applyWalletAndBudgetDelta(
                walletId = previous.walletId,
                type = previous.type,
                amount = previous.amount.toDouble(),
                isReversal = true,
            )
        }
        transactionDao.upsertTransaction(updated)
        applyWalletAndBudgetDelta(
            walletId = updated.walletId,
            type = updated.type,
            amount = updated.amount.toDouble(),
            isReversal = false,
        )
    }

    private suspend fun applyWalletAndBudgetDelta(
        walletId: String,
        type: String,
        amount: Double,
        isReversal: Boolean,
    ) {
        val isIncome = type.equals("income", ignoreCase = true)
        val signedWalletDelta = if (isIncome) amount else -amount
        val effectiveWalletDelta = if (isReversal) -signedWalletDelta else signedWalletDelta
        walletDao.adjustBalance(walletId, effectiveWalletDelta)

        if (!isIncome) {
            val expenseDelta = (if (isReversal) -amount else amount).roundToInt()
            budgetDao.getTodaySummary()?.let { summary ->
                val newSpent = (summary.spent + expenseDelta).coerceAtLeast(0)
                val newRemaining = (summary.remainingAmount - expenseDelta).coerceAtLeast(0)
                val newSpentToday = (summary.spentToday + expenseDelta).coerceAtLeast(0)
                val newRemainingToday = (summary.remainingToday - expenseDelta).coerceAtLeast(0.0)
                val totalPct = if (summary.totalAmount > 0) {
                    ((newSpent.toDouble() / summary.totalAmount) * 100).roundToInt().coerceIn(0, 100)
                } else summary.totalPercentageUsed
                val dailyPct = if (summary.todayBudget > 0) {
                    ((newSpentToday.toDouble() / summary.todayBudget) * 100).roundToInt().coerceIn(0, 100)
                } else summary.dailyPercentageUsed

                budgetDao.upsertTodaySummary(
                    summary.copy(
                        spent = newSpent,
                        remainingAmount = newRemaining,
                        spentToday = newSpentToday,
                        remainingToday = newRemainingToday,
                        dailyPercentageUsed = dailyPct,
                        totalPercentageUsed = totalPct,
                    )
                )
            }
            budgetDao.getActiveBudget()?.let { budget ->
                val newSpent = (budget.spent + expenseDelta).coerceAtLeast(0)
                val newRemaining = (budget.remainingAmount - expenseDelta).coerceAtLeast(0)
                val newSpentToday = (budget.spentToday + expenseDelta).coerceAtLeast(0)
                val newRemainingToday = (budget.remainingToday - expenseDelta).coerceAtLeast(0.0)
                val totalPct = if (budget.totalAmount > 0) {
                    ((newSpent.toDouble() / budget.totalAmount) * 100).roundToInt().coerceIn(0, 100)
                } else budget.totalPercentageUsed
                val dailyPct = if (budget.todayBudget > 0) {
                    ((newSpentToday.toDouble() / budget.todayBudget) * 100).roundToInt().coerceIn(0, 100)
                } else budget.dailyPercentageUsed

                budgetDao.upsertBudget(
                    budget.copy(
                        spent = newSpent,
                        remainingAmount = newRemaining,
                        spentToday = newSpentToday,
                        remainingToday = newRemainingToday,
                        dailyPercentageUsed = dailyPct,
                        totalPercentageUsed = totalPct,
                    )
                )
            }
        }
    }

    private suspend fun readTransactionsWithCategoryAndWallet(): List<TransactionWithCategoryAndWallet> {
        return combineEntities(
            transactions = transactionDao.getTransactions(),
            categories = categoryDao.getCategories(),
            wallets = walletDao.getWallets(),
        )
    }

    private fun combineEntities(
        transactions: List<TransactionEntity>,
        categories: List<CategoryEntity>,
        wallets: List<WalletEntity>,
    ): List<TransactionWithCategoryAndWallet> {
        val categoryMap = categories.associate { it.id to it.toDomain() }
        val walletMap = wallets.associate { it.id to it.toDomain() }
        return transactions.map { entity ->
            entity.toDomainWithCategoryAndWallet(
                category = categoryMap[entity.categoryId] ?: fallbackCategory(entity.categoryId),
                wallet = walletMap[entity.walletId] ?: fallbackWallet(entity.walletId),
            )
        }
    }

    private fun fallbackCategory(id: String) = Category(
        id = id,
        name = "",
        icon = "category",
        color = Color(0xFFFF6B35),
    )

    private fun fallbackWallet(id: String) = Wallet(
        id = id,
        name = "",
        purpose = "",
        type = "CASH",
        amount = 0.0,
        number = "",
    )

}