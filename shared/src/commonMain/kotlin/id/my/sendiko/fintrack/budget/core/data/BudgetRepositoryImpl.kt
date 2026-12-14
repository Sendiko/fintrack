package id.my.sendiko.fintrack.budget.core.data

import id.my.sendiko.fintrack.budget.core.data.datasource.BudgetRemoteDataSource
import id.my.sendiko.fintrack.budget.core.data.dto.PostBudgetRequest
import id.my.sendiko.fintrack.budget.core.domain.BudgetRepository
import id.my.sendiko.fintrack.budget.core.domain.model.Budget
import id.my.sendiko.fintrack.budget.core.domain.model.Summary
import id.my.sendiko.fintrack.core.database.dao.BudgetDao
import id.my.sendiko.fintrack.core.database.dao.PendingSyncDao
import id.my.sendiko.fintrack.core.database.entity.BudgetEntity
import id.my.sendiko.fintrack.core.database.entity.PendingSyncEntity
import id.my.sendiko.fintrack.core.database.entity.SyncEntityType
import id.my.sendiko.fintrack.core.database.entity.SyncOperation
import id.my.sendiko.fintrack.core.database.mapper.toDomain
import id.my.sendiko.fintrack.core.database.mapper.toEntity
import id.my.sendiko.fintrack.core.database.mapper.toTodaySummaryEntity
import id.my.sendiko.fintrack.core.network.utils.DataError
import id.my.sendiko.fintrack.core.network.utils.Result
import id.my.sendiko.fintrack.core.network.utils.isOfflineOrTransient
import id.my.sendiko.fintrack.core.sync.SyncManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import kotlin.time.Clock

class BudgetRepositoryImpl(
    private val remoteDataSource: BudgetRemoteDataSource,
    private val budgetDao: BudgetDao,
    private val pendingSyncDao: PendingSyncDao,
    private val syncManager: SyncManager,
) : BudgetRepository {

    private val json = Json { ignoreUnknownKeys = true }

    override fun observeBudgets(): Flow<List<Budget>> {
        return budgetDao.observeBudgets().map { list -> list.map { it.toDomain() } }
    }

    override fun observeTodayBudget(): Flow<Summary?> {
        return budgetDao.observeTodaySummary().map { it?.toDomain() }
    }

    override suspend fun syncBudgets(force: Boolean): Result<Unit, DataError.Remote> {
        return syncManager.syncBudgets(force)
    }

    override suspend fun syncTodayBudget(force: Boolean): Result<Unit, DataError.Remote> {
        return syncManager.syncTodayBudget(force)
    }

    override suspend fun getBudgets(): Result<List<Budget>, DataError.Remote> {
        val local = budgetDao.getBudgets()
        if (local.isNotEmpty()) {
            syncManager.syncBudgets(force = false)
            return Result.Success(budgetDao.getBudgets().map { it.toDomain() })
        }

        return when (val sync = syncManager.syncBudgets(force = false)) {
            is Result.Success -> Result.Success(budgetDao.getBudgets().map { it.toDomain() })
            is Result.Error -> {
                val cached = budgetDao.getBudgets()
                if (cached.isNotEmpty()) Result.Success(cached.map { it.toDomain() })
                else Result.Error(sync.error)
            }
        }
    }

    override suspend fun getBudget(
        id: String,
        forceRefresh: Boolean,
    ): Result<Budget, DataError.Remote> {
        if (!forceRefresh) {
            budgetDao.getBudgetById(id)?.let { cached ->
                return Result.Success(cached.toDomain())
            }
        }

        return when (val response = remoteDataSource.getBudget(id)) {
            is Result.Success -> {
                val entity = response.data.budgetsDto.toEntity()
                budgetDao.upsertBudget(entity)
                val summary = response.data.budgetsDto.summaryItem
                if (entity.isActive && summary != null) {
                    budgetDao.upsertTodaySummary(summary.toTodaySummaryEntity())
                }
                Result.Success(entity.toDomain())
            }

            is Result.Error -> {
                val cached = budgetDao.getBudgetById(id)
                if (cached != null) Result.Success(cached.toDomain())
                else Result.Error(response.error)
            }
        }
    }

    override suspend fun getTodayBudget(): Result<Summary, DataError.Remote> {
        val local = budgetDao.getTodaySummary()
        if (local != null) {
            syncManager.syncTodayBudget(force = false)
            return Result.Success((budgetDao.getTodaySummary() ?: local).toDomain())
        }

        return when (val sync = syncManager.syncTodayBudget(force = false)) {
            is Result.Success -> {
                val summary = budgetDao.getTodaySummary()
                if (summary != null) Result.Success(summary.toDomain())
                else Result.Error(DataError.Remote.NotFound)
            }

            is Result.Error -> Result.Error(sync.error)
        }
    }

    override suspend fun postBudget(
        amount: Int,
        startDate: String,
        endDate: String,
        walletId: String
    ): Result<Budget, DataError.Remote> {
        val request = PostBudgetRequest(
            amount = amount,
            startDate = startDate,
            endDate = endDate,
            walletId = walletId,
        )
        return when (val response = remoteDataSource.postBudget(request)) {
            is Result.Success -> {
                val entity = response.data.budget.toEntity()
                budgetDao.upsertBudget(entity)
                val summary = response.data.budget.summaryItem
                if (entity.isActive && summary != null) {
                    budgetDao.upsertTodaySummary(summary.toTodaySummaryEntity())
                }
                Result.Success(entity.toDomain())
            }

            is Result.Error -> {
                if (response.error.isOfflineOrTransient()) {
                    val localId = SyncManager.generateLocalId()
                    val defaultDays = 30
                    val dailyBudget = amount.toDouble() / defaultDays
                    val localEntity = BudgetEntity(
                        id = localId,
                        amount = amount,
                        startDate = startDate,
                        endDate = endDate,
                        totalAmount = amount,
                        remainingAmount = amount,
                        spent = 0,
                        remainingDays = defaultDays,
                        spentToday = 0,
                        remainingToday = dailyBudget,
                        isActive = true,
                        todayBudget = dailyBudget,
                        dailyPercentageUsed = 0,
                        totalPercentageUsed = 0,
                    )
                    budgetDao.upsertBudget(localEntity)
                    budgetDao.upsertTodaySummary(localEntity.toDomain().summary.toTodaySummaryEntity())
                    pendingSyncDao.insert(
                        PendingSyncEntity(
                            entityType = SyncEntityType.BUDGET,
                            entityId = localId,
                            operation = SyncOperation.CREATE,
                            payload = json.encodeToString(request),
                            createdAt = Clock.System.now().toEpochMilliseconds(),
                        )
                    )
                    Result.Success(localEntity.toDomain())
                } else {
                    Result.Error(response.error)
                }
            }
        }
    }
}