package id.my.sendiko.fintrack.core.notification

import android.util.Log
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.tasks.await

class AndroidPushNotificationService : PushNotificationService {

    @Suppress("DEPRECATION")
    override suspend fun fetchToken(): String? {
        return try {
            FirebaseMessaging.getInstance().token.await()
        } catch (e: Exception) {
            Log.w(TAG, "Failed to fetch FCM token", e)
            null
        }
    }

    override suspend fun subscribeToTopic(topic: String) {
        try {
            FirebaseMessaging.getInstance().subscribeToTopic(topic).await()
        } catch (e: Exception) {
            Log.w(TAG, "Failed to subscribe to topic: $topic", e)
        }
    }

    override suspend fun unsubscribeFromTopic(topic: String) {
        try {
            FirebaseMessaging.getInstance().unsubscribeFromTopic(topic).await()
        } catch (e: Exception) {
            Log.w(TAG, "Failed to unsubscribe from topic: $topic", e)
        }
    }

    companion object {
        private const val TAG = "AndroidPushNotification"
    }
}
