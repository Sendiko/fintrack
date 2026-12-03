package id.my.sendiko.fintrack.auth.login.data

import id.my.sendiko.fintrack.auth.core.data.datasource.AuthRemoteDataSource
import id.my.sendiko.fintrack.auth.login.data.dto.LoginRequest
import id.my.sendiko.fintrack.auth.login.domain.LoginRepository
import id.my.sendiko.fintrack.auth.login.domain.model.UserWithToken
import id.my.sendiko.fintrack.core.network.utils.DataError
import id.my.sendiko.fintrack.core.network.utils.Result
import id.my.sendiko.fintrack.core.preferences.PreferenceRepository
import id.my.sendiko.fintrack.core.sync.SyncManager
import kotlinx.coroutines.flow.first

class LoginRepositoryImpl(
    private val remoteDataSource: AuthRemoteDataSource,
    private val prefs: PreferenceRepository,
    private val syncManager: SyncManager,
) : LoginRepository {

    override suspend fun login(
        username: String,
        password: String
    ): Result<UserWithToken, DataError.Remote> {
        val request = LoginRequest(name = username, password = password)
        return when (val response = remoteDataSource.login(request)) {
            is Result.Success -> Result.Success(response.data.userDto.toDomainWithToken())
            is Result.Error -> Result.Error(response.error)
        }
    }

    override suspend fun saveUser(
        userId: String,
        token: String,
        username: String
    ) {
        val previousUserId = prefs.getUserId().first()
        if (previousUserId.isNotBlank() && previousUserId != userId) {
            syncManager.clearAllLocalData()
        }
        prefs.setUserId(userId)
        prefs.setToken(token)
        prefs.setUsername(username)
    }

}