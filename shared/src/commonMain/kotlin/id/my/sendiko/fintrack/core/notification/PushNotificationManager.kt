package id.my.sendiko.fintrack.core.notification

import id.my.sendiko.fintrack.core.preferences.PreferenceRepository
import kotlinx.coroutines.flow.Flow

interface PushNotificationService {
    suspend fun fetchToken(): String?
    suspend fun subscribeToTopic(topic: String)
    suspend fun unsubscribeFromTopic(topic: String)
}

class PushNotificationManager(
    private val service: PushNotificationService,
    private val preferences: PreferenceRepository,
) {
    val token: Flow<String> = preferences.getFcmToken()

    suspend fun syncToken(): String? {
        val fetched = service.fetchToken()
        if (!fetched.isNullOrBlank()) {
            preferences.setFcmToken(fetched)
        }
        return fetched
    }

    suspend fun onNewToken(token: String) {
        if (token.isNotBlank()) {
            preferences.setFcmToken(token)
        }
    }

    suspend fun subscribeToTopic(topic: String) {
        service.subscribeToTopic(topic)
    }

    suspend fun unsubscribeFromTopic(topic: String) {
        service.unsubscribeFromTopic(topic)
    }
}
