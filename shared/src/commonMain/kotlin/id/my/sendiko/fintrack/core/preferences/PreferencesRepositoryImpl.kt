package id.my.sendiko.fintrack.core.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class PreferencesRepositoryImpl(
    private val dataStore: DataStore<Preferences>
) : PreferenceRepository {

    private val tokenKey = stringPreferencesKey("token")
    private val userIdKey = stringPreferencesKey("user_id")
    private val usernameKey = stringPreferencesKey("user_name")
    private val profilePhotoUrlKey = stringPreferencesKey("profile_photo_url")
    private val fcmTokenKey = stringPreferencesKey("fcm_token")
    private val budgetAlertEnabledKey = booleanPreferencesKey("budget_alert_enabled")
    private val onboardingPendingKey = booleanPreferencesKey("onboarding_pending")

    override suspend fun setToken(token: String) {
        dataStore.edit { prefs ->
            prefs[tokenKey] = token
        }
    }

    override fun getToken(): Flow<String> {
        return dataStore.data.map { prefs ->
            prefs[tokenKey] ?: ""
        }
    }

    override suspend fun setUserId(userId: String) {
        dataStore.edit { prefs ->
            prefs[userIdKey] = userId
        }
    }

    override fun getUserId(): Flow<String> {
        return dataStore.data.map { prefs ->
            prefs[userIdKey] ?: ""
        }
    }

    override suspend fun setUsername(username: String) {
        dataStore.edit { prefs ->
            prefs[usernameKey] = username
        }
    }

    override fun getUsername(): Flow<String> {
        return dataStore.data.map { prefs ->
            prefs[usernameKey] ?: ""
        }
    }

    override suspend fun setProfilePhotoUrl(url: String?) {
        dataStore.edit { prefs ->
            if (url.isNullOrBlank()) {
                prefs.remove(profilePhotoUrlKey)
            } else {
                prefs[profilePhotoUrlKey] = url
            }
        }
    }

    override fun getProfilePhotoUrl(): Flow<String?> {
        return dataStore.data.map { prefs ->
            prefs[profilePhotoUrlKey]?.takeIf { it.isNotBlank() }
        }
    }

    override suspend fun getLastSyncedAt(key: String): Long {
        val prefKey = longPreferencesKey("last_sync_$key")
        return dataStore.data.map { prefs -> prefs[prefKey] ?: 0L }.first()
    }

    override suspend fun setLastSyncedAt(key: String, timestamp: Long) {
        val prefKey = longPreferencesKey("last_sync_$key")
        dataStore.edit { prefs ->
            prefs[prefKey] = timestamp
        }
    }

    override suspend fun clearSyncTimestamps() {
        dataStore.edit { prefs ->
            val keysToRemove = prefs.asMap().keys.filter { it.name.startsWith("last_sync_") }
            keysToRemove.forEach { prefs.remove(it) }
        }
    }

    override suspend fun setFcmToken(token: String) {
        dataStore.edit { prefs ->
            prefs[fcmTokenKey] = token
        }
    }

    override fun getFcmToken(): Flow<String> {
        return dataStore.data.map { prefs ->
            prefs[fcmTokenKey] ?: ""
        }
    }

    override suspend fun setBudgetAlertEnabled(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[budgetAlertEnabledKey] = enabled
        }
    }

    override fun getBudgetAlertEnabled(): Flow<Boolean> {
        return dataStore.data.map { prefs ->
            prefs[budgetAlertEnabledKey] ?: false
        }
    }

    override suspend fun setOnboardingPending(pending: Boolean) {
        dataStore.edit { prefs ->
            prefs[onboardingPendingKey] = pending
        }
    }

    override fun isOnboardingPending(): Flow<Boolean> {
        return dataStore.data.map { prefs ->
            prefs[onboardingPendingKey] ?: false
        }
    }

}