package id.my.sendiko.fintrack.core.notification

import id.my.sendiko.fintrack.core.notification.domain.NotificationPayload
import id.my.sendiko.fintrack.core.preferences.PreferenceRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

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

    private val _pendingNotification = MutableStateFlow<NotificationPayload?>(null)
    val pendingNotification: StateFlow<NotificationPayload?> = _pendingNotification.asStateFlow()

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

    fun handleNotificationPayload(data: Map<String, String>): NotificationPayload? {
        val payload = NotificationPayload.fromData(data) ?: return null
        _pendingNotification.value = payload
        return payload
    }

    fun consumePendingNotification() {
        _pendingNotification.value = null
    }

    suspend fun subscribeToTopic(topic: String) {
        service.subscribeToTopic(topic)
    }

    suspend fun unsubscribeFromTopic(topic: String) {
        service.unsubscribeFromTopic(topic)
    }
}
