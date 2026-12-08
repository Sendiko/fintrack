package id.my.sendiko.fintrack.androidapp.notification

import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import id.my.sendiko.fintrack.androidApp.R
import id.my.sendiko.fintrack.core.notification.PushNotificationManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import org.koin.core.context.GlobalContext

class FinTrackFirebaseMessagingService : FirebaseMessagingService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Suppress("DEPRECATION")
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d(TAG, "FCM token refreshed: $token")
        serviceScope.launch {
            runCatching {
                val manager = GlobalContext.getOrNull()?.get<PushNotificationManager>()
                manager?.onNewToken(token)
            }.onFailure { error ->
                Log.w(TAG, "Failed to persist refreshed FCM token", error)
            }
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        Log.d(TAG, "FCM message received from: ${message.from}")

        val title = message.notification?.title
            ?: message.data["title"]
            ?: getString(R.string.app_name)
        val body = message.notification?.body
            ?: message.data["body"]
            ?: message.data["message"]

        if (!body.isNullOrBlank()) {
            FinTrackNotificationHelper.showNotification(
                context = applicationContext,
                title = title,
                body = body,
                data = message.data,
            )
        }
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        private const val TAG = "FinTrackFcmService"
    }
}
