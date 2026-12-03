package id.my.sendiko.fintrack.category.core.data

import id.my.sendiko.fintrack.category.core.data.datasource.CategoryDataSource
import id.my.sendiko.fintrack.category.core.data.dto.SaveCategoryRequest
import id.my.sendiko.fintrack.category.core.domain.CategoryRepository
import id.my.sendiko.fintrack.category.core.domain.model.Category
import id.my.sendiko.fintrack.category.core.domain.model.CategoryWithTransactions
import id.my.sendiko.fintrack.core.database.dao.CategoryDao
import id.my.sendiko.fintrack.core.database.dao.PendingSyncDao
import id.my.sendiko.fintrack.core.database.dao.TransactionDao
import id.my.sendiko.fintrack.core.database.entity.CategoryEntity
import id.my.sendiko.fintrack.core.database.entity.PendingSyncEntity
import id.my.sendiko.fintrack.core.database.entity.SyncEntityType
import id.my.sendiko.fintrack.core.database.entity.SyncOperation
import id.my.sendiko.fintrack.core.database.mapper.toDomain
import id.my.sendiko.fintrack.core.database.mapper.toDomainWithTransactions
import id.my.sendiko.fintrack.core.database.mapper.toEntity
import id.my.sendiko.fintrack.core.network.utils.DataError
import id.my.sendiko.fintrack.core.network.utils.Result
import id.my.sendiko.fintrack.core.network.utils.isOfflineOrTransient
import id.my.sendiko.fintrack.core.preferences.PreferenceRepository
import id.my.sendiko.fintrack.core.sync.SyncManager
import id.my.sendiko.fintrack.core.sync.SyncManager.Companion.isLocalId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.serialization.json.Json
import kotlin.time.Clock

class CategoryRepositoryImpl(
    private val dataSource: CategoryDataSource,
    private val categoryDao: CategoryDao,
    private val transactionDao: TransactionDao,
    private val pendingSyncDao: PendingSyncDao,
    private val syncManager: SyncManager,
    private val preferences: PreferenceRepository,
) : CategoryRepository {

    private val json = Json { ignoreUnknownKeys = true }

    override fun observeCategories(): Flow<List<CategoryWithTransactions>> {
        return combine(
            categoryDao.observeCategories(),
            transactionDao.observeTransactions(),
        ) { categories, transactions ->
            val txByCategory = transactions
                .map { it.toDomain() }
                .groupBy { it.categoryId }
            categories.map { category ->
                category.toDomainWithTransactions(
                    transactions = txByCategory[category.id].orEmpty(),
                )
            }
        }
    }

    override suspend fun syncCategories(force: Boolean): Result<Unit, DataError.Remote> {
        return syncManager.syncCategories(force)
    }

    override suspend fun getCategories(): Result<List<CategoryWithTransactions>, DataError.Remote> {
        val localCategories = categoryDao.getCategories()
        if (localCategories.isNotEmpty()) {
            syncManager.syncCategories(force = false)
            return Result.Success(readCategoriesWithTransactions())
        }

        return when (val sync = syncManager.syncCategories(force = false)) {
            is Result.Success -> Result.Success(readCategoriesWithTransactions())
            is Result.Error -> {
                val cached = readCategoriesWithTransactions()
                if (cached.isNotEmpty()) Result.Success(cached)
                else Result.Error(sync.error)
            }
        }
    }

    override suspend fun getCategory(id: String): Result<CategoryWithTransactions, DataError.Remote> {
        categoryDao.getCategoryById(id)?.let { cached ->
            val txs = transactionDao.getTransactionsByCategory(id).map { it.toDomain() }
            return Result.Success(cached.toDomainWithTransactions(txs))
        }

        return when (val sync = syncManager.syncCategories(force = true)) {
            is Result.Success -> {
                val entity = categoryDao.getCategoryById(id)
                if (entity != null) {
                    val txs = transactionDao.getTransactionsByCategory(id).map { it.toDomain() }
                    Result.Success(entity.toDomainWithTransactions(txs))
                } else {
                    Result.Error(DataError.Remote.NotFound)
                }
            }

            is Result.Error -> Result.Error(sync.error)
        }
    }

    override suspend fun saveCategory(
        id: String,
        userId: String,
        name: String,
        icon: String?,
        color: String?,
        description: String?,
    ): Result<Category, DataError.Remote> {
        val request = SaveCategoryRequest(
            name = name,
            userId = userId,
            icon = icon,
            color = color,
            description = description?.takeIf { it.isNotBlank() },
        )
        val resolvedIcon = icon?.takeIf { it.isNotBlank() } ?: "category"
        val resolvedColor = color?.takeIf { it.isNotBlank() } ?: "#FF6B35"
        val resolvedDescription = description.orEmpty()

        if (id.isBlank()) {
            return when (val response = dataSource.postCategory(request)) {
                is Result.Success -> {
                    val entity = response.data.category.toEntity()
                    categoryDao.upsertCategory(entity)
                    Result.Success(entity.toDomain())
                }

                is Result.Error -> {
                    if (response.error.isOfflineOrTransient()) {
                        val localId = SyncManager.generateLocalId()
                        val localEntity = CategoryEntity(
                            id = localId,
                            name = name,
                            icon = resolvedIcon,
                            colorHex = resolvedColor,
                            description = resolvedDescription,
                        )
                        categoryDao.upsertCategory(localEntity)
                        pendingSyncDao.insert(
                            PendingSyncEntity(
                                entityType = SyncEntityType.CATEGORY,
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

        val existing = categoryDao.getCategoryById(id)
        val localUpdated = CategoryEntity(
            id = id,
            name = name,
            icon = icon?.takeIf { it.isNotBlank() } ?: existing?.icon ?: resolvedIcon,
            colorHex = color?.takeIf { it.isNotBlank() } ?: existing?.colorHex ?: resolvedColor,
            description = if (description != null) resolvedDescription else existing?.description.orEmpty(),
        )

        if (id.isLocalId()) {
            categoryDao.upsertCategory(localUpdated)
            val pendingCreate = pendingSyncDao.getByEntity(SyncEntityType.CATEGORY, id)
                .firstOrNull { it.operation == SyncOperation.CREATE }
            if (pendingCreate != null) {
                pendingSyncDao.updatePayload(pendingCreate.id, json.encodeToString(request))
            }
            return Result.Success(localUpdated.toDomain())
        }

        return when (val response = dataSource.putCategory(id, request)) {
            is Result.Success -> {
                val entity = response.data.category.toEntity()
                categoryDao.upsertCategory(entity)
                Result.Success(entity.toDomain())
            }

            is Result.Error -> {
                if (response.error.isOfflineOrTransient()) {
                    categoryDao.upsertCategory(localUpdated)
                    pendingSyncDao.deleteByEntity(SyncEntityType.CATEGORY, id)
                    pendingSyncDao.insert(
                        PendingSyncEntity(
                            entityType = SyncEntityType.CATEGORY,
                            entityId = id,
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

    override suspend fun deleteCategory(id: String): Result<String, DataError.Remote> {
        if (id.isLocalId()) {
            categoryDao.deleteCategoryById(id)
            pendingSyncDao.deleteByEntity(SyncEntityType.CATEGORY, id)
            return Result.Success("Category deleted")
        }

        return when (val response = dataSource.deleteCategory(id)) {
            is Result.Success -> {
                categoryDao.deleteCategoryById(id)
                pendingSyncDao.deleteByEntity(SyncEntityType.CATEGORY, id)
                Result.Success(response.data.message)
            }

            is Result.Error -> {
                if (response.error.isOfflineOrTransient()) {
                    categoryDao.deleteCategoryById(id)
                    pendingSyncDao.deleteByEntity(SyncEntityType.CATEGORY, id)
                    pendingSyncDao.insert(
                        PendingSyncEntity(
                            entityType = SyncEntityType.CATEGORY,
                            entityId = id,
                            operation = SyncOperation.DELETE,
                            payload = "",
                            createdAt = Clock.System.now().toEpochMilliseconds(),
                        )
                    )
                    Result.Success("Category deleted offline")
                } else {
                    Result.Error(response.error)
                }
            }
        }
    }

    override fun getUserId(): Flow<String> {
        return preferences.getUserId()
    }

    private suspend fun readCategoriesWithTransactions(): List<CategoryWithTransactions> {
        val categories = categoryDao.getCategories()
        val txByCategory = transactionDao.getTransactions()
            .map { it.toDomain() }
            .groupBy { it.categoryId }
        return categories.map { category ->
            category.toDomainWithTransactions(txByCategory[category.id].orEmpty())
        }
    }
}