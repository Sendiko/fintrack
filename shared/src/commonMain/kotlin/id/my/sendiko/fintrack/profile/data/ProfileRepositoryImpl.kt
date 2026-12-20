package id.my.sendiko.fintrack.profile.data

import id.my.sendiko.fintrack.auth.core.data.datasource.AuthRemoteDataSource
import id.my.sendiko.fintrack.auth.core.data.dto.FirebaseAuthRequest
import id.my.sendiko.fintrack.core.auth.SocialAuthService
import id.my.sendiko.fintrack.core.media.PickedPhoto
import id.my.sendiko.fintrack.core.network.utils.DataError
import id.my.sendiko.fintrack.core.network.utils.Result
import id.my.sendiko.fintrack.core.notification.NotificationPermissionController
import id.my.sendiko.fintrack.core.notification.PushNotificationManager
import id.my.sendiko.fintrack.core.notification.data.datasource.NotificationDataSource
import id.my.sendiko.fintrack.core.notification.data.dto.PostFcmTokenRequest
import id.my.sendiko.fintrack.core.notification.data.dto.UnregisterFcmTokenRequest
import id.my.sendiko.fintrack.core.notification.domain.model.NotificationPreferences
import id.my.sendiko.fintrack.core.notification.domain.model.toDomain
import id.my.sendiko.fintrack.core.notification.getDeviceInfo
import id.my.sendiko.fintrack.core.preferences.PreferenceRepository
import id.my.sendiko.fintrack.core.sync.SyncManager
import id.my.sendiko.fintrack.profile.data.datasource.ProfileDataSource
import id.my.sendiko.fintrack.profile.domain.ProfileRepository
import id.my.sendiko.fintrack.profile.domain.model.UserWithCategoriesWallets
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class ProfileRepositoryImpl(
    private val dataSource: ProfileDataSource,
    private val authDataSource: AuthRemoteDataSource,
    private val socialAuthService: SocialAuthService,
    private val notificationDataSource: NotificationDataSource,
    private val notificationPermissionController: NotificationPermissionController,
    private val pushNotificationManager: PushNotificationManager,
    private val prefs: PreferenceRepository,
    private val syncManager: SyncManager,
) : ProfileRepository {

    override fun getUserId(): Flow<String> = prefs.getUserId()

    override suspend fun getUser(id: String): Result<UserWithCategoriesWallets, DataError.Remote> {
        return when (val response = dataSource.getUser(id)) {
            is Result.Success -> {
                prefs.setProfilePhotoUrl(response.data.user.profilePhotoUrl)
                Result.Success(response.data.user.toDomain())
            }
            is Result.Error -> Result.Error(response.error)
        }
    }

    override suspend fun uploadProfilePhoto(
        id: String,
        photo: PickedPhoto,
    ): Result<UserWithCategoriesWallets, DataError.Remote> {
        return when (val response = dataSource.uploadProfilePhoto(id, photo)) {
            is Result.Success -> {
                prefs.setProfilePhotoUrl(response.data.user.profilePhotoUrl)
                Result.Success(response.data.user.toDomain())
            }
            is Result.Error -> Result.Error(response.error)
        }
    }

    override suspend fun deleteProfilePhoto(
        id: String,
    ): Result<UserWithCategoriesWallets, DataError.Remote> {
        return when (val response = dataSource.deleteProfilePhoto(id)) {
            is Result.Success -> {
                prefs.setProfilePhotoUrl(response.data.user.profilePhotoUrl)
                Result.Success(response.data.user.toDomain())
            }
            is Result.Error -> Result.Error(response.error)
        }
    }

    override suspend fun linkFirebaseAccount(idToken: String): Result<Unit, DataError.Remote> {
        return when (val response = authDataSource.linkFirebaseAccount(FirebaseAuthRequest(idToken))) {
            is Result.Success -> Result.Success(Unit)
            is Result.Error -> Result.Error(response.error)
        }
    }

    override suspend fun unlinkFirebaseAccount(): Result<Unit, DataError.Remote> {
        return when (val response = authDataSource.unlinkFirebaseAccount()) {
            is Result.Success -> Result.Success(Unit)
            is Result.Error -> Result.Error(response.error)
        }
    }

    override suspend fun isNotificationPermissionGranted(): Boolean {
        return notificationPermissionController.isPermissionGranted()
    }

    override suspend fun requestNotificationPermission(): Boolean {
        return notificationPermissionController.requestPermission()
    }

    override fun openNotificationSettings() {
        notificationPermissionController.openNotificationSettings()
    }

    override suspend fun registerNotificationDevice(): Result<Unit, DataError.Remote> {
        val fcmToken = pushNotificationManager.token.first()
            .ifBlank { pushNotificationManager.syncToken().orEmpty() }
        if (fcmToken.isBlank()) return Result.Success(Unit)

        val (deviceName, platform, timezone) = getDeviceInfo()
        val request = PostFcmTokenRequest(
            token = fcmToken,
            deviceName = deviceName,
            platform = platform,
            timezone = timezone,
        )
        return when (val response = notificationDataSource.postFcmToken(request)) {
            is Result.Success -> Result.Success(Unit)
            is Result.Error -> Result.Error(response.error)
        }
    }

    override suspend fun unregisterNotificationDevice(): Result<Unit, DataError.Remote> {
        val fcmToken = pushNotificationManager.token.first()
        if (fcmToken.isBlank()) return Result.Success(Unit)

        val request = UnregisterFcmTokenRequest(token = fcmToken)
        return when (val response = notificationDataSource.unregisterFcmToken(request)) {
            is Result.Success -> Result.Success(Unit)
            is Result.Error -> Result.Error(response.error)
        }
    }

    override suspend fun getNotificationPreferences(): Result<NotificationPreferences, DataError.Remote> {
        val budgetAlertEnabled = prefs.getBudgetAlertEnabled().first()
        return when (val response = notificationDataSource.getNotificationPreferences()) {
            is Result.Success -> Result.Success(
                response.data.notificationPrefDto.toDomain(budgetAlertEnabled = budgetAlertEnabled)
            )
            is Result.Error -> Result.Error(response.error)
        }
    }

    override suspend fun updateNotificationPreferences(
        preferences: NotificationPreferences,
    ): Result<NotificationPreferences, DataError.Remote> {
        return when (
            val response = notificationDataSource.putNotificationPreferences(preferences.toPutRequest())
        ) {
            is Result.Success -> {
                prefs.setBudgetAlertEnabled(preferences.budgetAlertEnabled)
                Result.Success(
                    response.data.preferences.toDomain(
                        budgetAlertEnabled = preferences.budgetAlertEnabled,
                    )
                )
            }
            is Result.Error -> Result.Error(response.error)
        }
    }

    override suspend fun logout() {
        runCatching { unregisterNotificationDevice() }
        runCatching { socialAuthService.signOut() }
        syncManager.clearAllLocalData()
        prefs.setToken("")
        prefs.setUserId("")
        prefs.setUsername("")
        prefs.setProfilePhotoUrl(null)
        prefs.setOnboardingPending(false)
    }

}
