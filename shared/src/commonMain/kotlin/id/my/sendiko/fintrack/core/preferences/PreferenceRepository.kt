package id.my.sendiko.fintrack.core.preferences

import kotlinx.coroutines.flow.Flow

interface PreferenceRepository {

    suspend fun setToken(token: String)

    fun getToken(): Flow<String>

    suspend fun setUserId(userId: String)

    fun getUserId(): Flow<String>

    suspend fun setUsername(username: String)

    fun getUsername(): Flow<String>

    suspend fun setProfilePhotoUrl(url: String?)

    fun getProfilePhotoUrl(): Flow<String?>

    suspend fun getLastSyncedAt(key: String): Long

    suspend fun setLastSyncedAt(key: String, timestamp: Long)

    suspend fun clearSyncTimestamps()

    suspend fun setFcmToken(token: String)

    fun getFcmToken(): Flow<String>

    suspend fun setBudgetAlertEnabled(enabled: Boolean)

    fun getBudgetAlertEnabled(): Flow<Boolean>

    suspend fun setOnboardingPending(pending: Boolean)

    fun isOnboardingPending(): Flow<Boolean>

}