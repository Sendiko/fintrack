package id.my.sendiko.fintrack.profile.domain

import id.my.sendiko.fintrack.core.media.PickedPhoto
import id.my.sendiko.fintrack.core.network.utils.DataError
import id.my.sendiko.fintrack.core.network.utils.Result
import id.my.sendiko.fintrack.core.notification.domain.model.NotificationPreferences
import id.my.sendiko.fintrack.profile.domain.model.UserWithCategoriesWallets
import kotlinx.coroutines.flow.Flow

interface ProfileRepository {

    fun getUserId(): Flow<String>

    suspend fun getUser(id: String): Result<UserWithCategoriesWallets, DataError.Remote>

    suspend fun uploadProfilePhoto(
        id: String,
        photo: PickedPhoto,
    ): Result<UserWithCategoriesWallets, DataError.Remote>

    suspend fun deleteProfilePhoto(id: String): Result<UserWithCategoriesWallets, DataError.Remote>

    suspend fun linkFirebaseAccount(idToken: String): Result<Unit, DataError.Remote>

    suspend fun unlinkFirebaseAccount(): Result<Unit, DataError.Remote>

    suspend fun isNotificationPermissionGranted(): Boolean

    suspend fun requestNotificationPermission(): Boolean

    fun openNotificationSettings()

    suspend fun registerNotificationDevice(): Result<Unit, DataError.Remote>

    suspend fun unregisterNotificationDevice(): Result<Unit, DataError.Remote>

    suspend fun getNotificationPreferences(): Result<NotificationPreferences, DataError.Remote>

    suspend fun updateNotificationPreferences(
        preferences: NotificationPreferences,
    ): Result<NotificationPreferences, DataError.Remote>

    suspend fun logout()

}
