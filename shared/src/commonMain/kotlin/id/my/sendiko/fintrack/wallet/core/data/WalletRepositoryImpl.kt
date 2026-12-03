package id.my.sendiko.fintrack.wallet.core.data

import id.my.sendiko.fintrack.core.database.dao.PendingSyncDao
import id.my.sendiko.fintrack.core.database.dao.WalletDao
import id.my.sendiko.fintrack.core.database.entity.PendingSyncEntity
import id.my.sendiko.fintrack.core.database.entity.SyncEntityType
import id.my.sendiko.fintrack.core.database.entity.SyncOperation
import id.my.sendiko.fintrack.core.database.entity.WalletEntity
import id.my.sendiko.fintrack.core.database.mapper.toDomain
import id.my.sendiko.fintrack.core.database.mapper.toEntity
import id.my.sendiko.fintrack.core.network.utils.DataError
import id.my.sendiko.fintrack.core.network.utils.Result
import id.my.sendiko.fintrack.core.network.utils.isOfflineOrTransient
import id.my.sendiko.fintrack.core.preferences.PreferenceRepository
import id.my.sendiko.fintrack.core.sync.SyncManager
import id.my.sendiko.fintrack.core.sync.SyncManager.Companion.isLocalId
import id.my.sendiko.fintrack.wallet.core.data.datasource.WalletDataSource
import id.my.sendiko.fintrack.wallet.core.data.dto.post.PostWalletRequest
import id.my.sendiko.fintrack.wallet.core.data.dto.put.PutWalletRequest
import id.my.sendiko.fintrack.wallet.core.domain.Wallet
import id.my.sendiko.fintrack.wallet.core.domain.WalletRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import kotlin.time.Clock

class WalletRepositoryImpl(
    private val remoteDataSource: WalletDataSource,
    private val walletDao: WalletDao,
    private val pendingSyncDao: PendingSyncDao,
    private val syncManager: SyncManager,
    private val prefs: PreferenceRepository,
) : WalletRepository {

    private val json = Json { ignoreUnknownKeys = true }

    override fun observeWallets(): Flow<List<Wallet>> {
        return walletDao.observeWallets().map { list -> list.map { it.toDomain() } }
    }

    override suspend fun syncWallets(force: Boolean): Result<Unit, DataError.Remote> {
        return syncManager.syncWallets(force)
    }

    override suspend fun getWallets(): Result<List<Wallet>, DataError.Remote> {
        val local = walletDao.getWallets()
        if (local.isNotEmpty()) {
            // Serve immediately from Room; only sync in background if stale
            syncManager.syncWallets(force = false)
            return Result.Success(walletDao.getWallets().map { it.toDomain() })
        }

        return when (val sync = syncManager.syncWallets(force = false)) {
            is Result.Success -> Result.Success(walletDao.getWallets().map { it.toDomain() })
            is Result.Error -> {
                val cached = walletDao.getWallets()
                if (cached.isNotEmpty()) Result.Success(cached.map { it.toDomain() })
                else Result.Error(sync.error)
            }
        }
    }

    override suspend fun getWallet(id: String): Result<Wallet, DataError.Remote> {
        walletDao.getWalletById(id)?.let { cached ->
            return Result.Success(cached.toDomain())
        }
        return when (val response = remoteDataSource.getWallet(id)) {
            is Result.Success -> {
                val entity = response.data.wallet.toEntity()
                walletDao.upsertWallet(entity)
                Result.Success(entity.toDomain())
            }

            is Result.Error -> Result.Error(response.error)
        }
    }

    override suspend fun createWallet(
        userId: String,
        wallet: Wallet
    ): Result<Wallet, DataError.Remote> {
        val request = PostWalletRequest(
            balance = wallet.amount,
            purpose = wallet.purpose,
            name = wallet.name,
            type = wallet.type,
            userId = userId,
        )
        return when (val response = remoteDataSource.postWallet(request)) {
            is Result.Success -> {
                val entity = response.data.wallet.toEntity().copy(number = wallet.number)
                walletDao.upsertWallet(entity)
                Result.Success(entity.toDomain())
            }

            is Result.Error -> {
                if (response.error.isOfflineOrTransient()) {
                    val localId = SyncManager.generateLocalId()
                    val localEntity = WalletEntity(
                        id = localId,
                        name = wallet.name,
                        purpose = wallet.purpose,
                        type = wallet.type,
                        amount = wallet.amount,
                        number = wallet.number,
                    )
                    walletDao.upsertWallet(localEntity)
                    pendingSyncDao.insert(
                        PendingSyncEntity(
                            entityType = SyncEntityType.WALLET,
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

    override suspend fun updateWallet(
        userId: String,
        wallet: Wallet
    ): Result<Wallet, DataError.Remote> {
        val request = PutWalletRequest(
            balance = wallet.amount,
            purpose = wallet.purpose,
            name = wallet.name,
            type = wallet.type,
            userId = userId,
        )
        val updatedEntity = wallet.toEntity()

        if (wallet.id.isLocalId()) {
            walletDao.upsertWallet(updatedEntity)
            val pendingCreate = pendingSyncDao.getByEntity(SyncEntityType.WALLET, wallet.id)
                .firstOrNull { it.operation == SyncOperation.CREATE }
            if (pendingCreate != null) {
                val createRequest = PostWalletRequest(
                    balance = wallet.amount,
                    purpose = wallet.purpose,
                    name = wallet.name,
                    type = wallet.type,
                    userId = userId,
                )
                pendingSyncDao.updatePayload(pendingCreate.id, json.encodeToString(createRequest))
            }
            return Result.Success(updatedEntity.toDomain())
        }

        return when (val response = remoteDataSource.putWallet(wallet.id, request)) {
            is Result.Success -> {
                val entity = response.data.wallet.toEntity().copy(number = wallet.number)
                walletDao.upsertWallet(entity)
                Result.Success(entity.toDomain())
            }

            is Result.Error -> {
                if (response.error.isOfflineOrTransient()) {
                    walletDao.upsertWallet(updatedEntity)
                    pendingSyncDao.deleteByEntity(SyncEntityType.WALLET, wallet.id)
                    pendingSyncDao.insert(
                        PendingSyncEntity(
                            entityType = SyncEntityType.WALLET,
                            entityId = wallet.id,
                            operation = SyncOperation.UPDATE,
                            payload = json.encodeToString(request),
                            createdAt = Clock.System.now().toEpochMilliseconds(),
                        )
                    )
                    Result.Success(updatedEntity.toDomain())
                } else {
                    Result.Error(response.error)
                }
            }
        }
    }

    override suspend fun deleteWallet(id: String): Result<String, DataError.Remote> {
        if (id.isLocalId()) {
            walletDao.deleteWalletById(id)
            pendingSyncDao.deleteByEntity(SyncEntityType.WALLET, id)
            return Result.Success("Wallet deleted")
        }

        return when (val response = remoteDataSource.deleteWallet(id)) {
            is Result.Success -> {
                walletDao.deleteWalletById(id)
                pendingSyncDao.deleteByEntity(SyncEntityType.WALLET, id)
                Result.Success(response.data.message)
            }

            is Result.Error -> {
                if (response.error.isOfflineOrTransient()) {
                    walletDao.deleteWalletById(id)
                    pendingSyncDao.deleteByEntity(SyncEntityType.WALLET, id)
                    pendingSyncDao.insert(
                        PendingSyncEntity(
                            entityType = SyncEntityType.WALLET,
                            entityId = id,
                            operation = SyncOperation.DELETE,
                            payload = "",
                            createdAt = Clock.System.now().toEpochMilliseconds(),
                        )
                    )
                    Result.Success("Wallet deleted offline")
                } else {
                    Result.Error(response.error)
                }
            }
        }
    }

    override fun getUserId(): Flow<String> {
        return prefs.getUserId()
    }

    override fun getToken(): Flow<String> {
        return prefs.getToken()
    }

}