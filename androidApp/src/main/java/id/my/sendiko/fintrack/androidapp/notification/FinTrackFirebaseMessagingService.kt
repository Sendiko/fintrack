package id.my.sendiko.fintrack.androidapp.notification

import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import id.my.sendiko.fintrack.androidApp.R
import id.my.sendiko.fintrack.core.notification.PushNotificationManager
import id.my.sendiko.fintrack.core.notification.domain.NotificationPayload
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
        Log.d(TAG, "FCM message received from: ${message.from}, data: ${message.data}")

        val payload = NotificationPayload.fromData(message.data)
        val (fallbackTitle, fallbackBody) = fallbackContentFor(payload)

        val title = message.notification?.title
            ?: message.data["title"]
            ?: fallbackTitle
            ?: getString(R.string.app_name)
        val body = message.notification?.body
            ?: message.data["body"]
            ?: message.data["message"]
            ?: fallbackBody

        if (!body.isNullOrBlank()) {
            FinTrackNotificationHelper.showNotification(
                context = applicationContext,
                title = title,
                body = body,
                data = message.data,
            )
        }
    }

    private fun fallbackContentFor(payload: NotificationPayload?): Pair<String?, String?> {
        return when (payload) {
            is NotificationPayload.MealReminder -> {
                val mealLabel = payload.meal.displayLabel().ifBlank {
                    payload.rawMeal.replaceFirstChar { it.uppercase() }
                }
                val body = if (mealLabel.isNotBlank()) {
                    "Don't forget to record your ${mealLabel.lowercase()} transaction."
                } else {
                    "Don't forget to record your meal transaction."
                }
                "Meal Reminder" to body
            }

            is NotificationPayload.MonthlyAnalysis -> {
                val body = if (payload.month.isNotBlank()) {
                    "Your monthly analysis for ${payload.month} is ready."
                } else {
                    "Your monthly spending analysis is ready."
                }
                "Monthly Analysis" to body
            }

            is NotificationPayload.Unknown, null -> null to null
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
