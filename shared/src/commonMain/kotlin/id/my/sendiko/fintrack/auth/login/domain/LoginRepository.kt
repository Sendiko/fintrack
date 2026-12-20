package id.my.sendiko.fintrack.auth.login.domain

import id.my.sendiko.fintrack.auth.login.domain.model.UserWithToken
import id.my.sendiko.fintrack.core.network.utils.DataError
import id.my.sendiko.fintrack.core.network.utils.Result
import id.my.sendiko.fintrack.core.notification.domain.model.Device

interface LoginRepository {

    suspend fun login(username: String, password: String): Result<UserWithToken, DataError.Remote>

    suspend fun loginWithFirebase(idToken: String): Result<Pair<UserWithToken, Boolean>, DataError.Remote>

    suspend fun linkFirebaseAccount(idToken: String): Result<Unit, DataError.Remote>

    suspend fun saveUser(
        userId: String,
        token: String,
        username: String,
        profilePhotoUrl: String? = null,
    )

    suspend fun setOnboardingPending(pending: Boolean)

    suspend fun postFcmToken(
        token: String,
        deviceName: String,
        platform: String,
        timezone: String,
    ): Result<Device, DataError.Remote>

}
