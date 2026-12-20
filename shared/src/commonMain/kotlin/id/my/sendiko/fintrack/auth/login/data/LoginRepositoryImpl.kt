package id.my.sendiko.fintrack.auth.login.data

import id.my.sendiko.fintrack.auth.core.data.datasource.AuthRemoteDataSource
import id.my.sendiko.fintrack.auth.core.data.dto.FirebaseAuthRequest
import id.my.sendiko.fintrack.auth.login.data.dto.LoginRequest
import id.my.sendiko.fintrack.auth.login.domain.LoginRepository
import id.my.sendiko.fintrack.auth.login.domain.model.UserWithToken
import id.my.sendiko.fintrack.core.network.utils.DataError
import id.my.sendiko.fintrack.core.network.utils.Result
import id.my.sendiko.fintrack.core.notification.data.datasource.NotificationDataSource
import id.my.sendiko.fintrack.core.notification.data.dto.PostFcmTokenRequest
import id.my.sendiko.fintrack.core.notification.domain.model.Device
import id.my.sendiko.fintrack.core.preferences.PreferenceRepository
import id.my.sendiko.fintrack.core.sync.SyncManager
import kotlinx.coroutines.flow.first

class LoginRepositoryImpl(
    private val remoteDataSource: AuthRemoteDataSource,
    private val notificationDataSource: NotificationDataSource,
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

    override suspend fun loginWithFirebase(
        idToken: String,
    ): Result<Pair<UserWithToken, Boolean>, DataError.Remote> {
        return when (val response = remoteDataSource.firebaseAuth(FirebaseAuthRequest(idToken))) {
            is Result.Success -> Result.Success(
                response.data.user.toDomainWithToken() to response.data.isNewUser
            )
            is Result.Error -> Result.Error(response.error)
        }
    }

    override suspend fun linkFirebaseAccount(idToken: String): Result<Unit, DataError.Remote> {
        return when (
            val response = remoteDataSource.linkFirebaseAccount(FirebaseAuthRequest(idToken))
        ) {
            is Result.Success -> Result.Success(Unit)
            is Result.Error -> Result.Error(response.error)
        }
    }

    override suspend fun saveUser(
        userId: String,
        token: String,
        username: String,
        profilePhotoUrl: String?,
    ) {
        val previousUserId = prefs.getUserId().first()
        if (previousUserId.isNotBlank() && previousUserId != userId) {
            syncManager.clearAllLocalData()
        }
        prefs.setUserId(userId)
        prefs.setToken(token)
        prefs.setUsername(username)
        prefs.setProfilePhotoUrl(profilePhotoUrl)
    }

    override suspend fun setOnboardingPending(pending: Boolean) {
        prefs.setOnboardingPending(pending)
    }

    override suspend fun postFcmToken(
        token: String,
        deviceName: String,
        platform: String,
        timezone: String
    ): Result<Device, DataError.Remote> {
        val request = PostFcmTokenRequest(
            token = token,
            deviceName = deviceName,
            platform = platform,
            timezone = timezone
        )
        return when (val response = notificationDataSource.postFcmToken(request)) {
            is Result.Success -> Result.Success(response.data.deviceDto.toDomain())
            is Result.Error -> Result.Error(response.error)
        }
    }

}
