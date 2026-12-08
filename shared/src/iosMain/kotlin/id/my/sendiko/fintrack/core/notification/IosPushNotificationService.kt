package id.my.sendiko.fintrack.core.notification

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.mp.KoinPlatform

object IosPushNotificationBridge {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    var currentToken: String? = null
    var onSubscribeToTopic: ((String) -> Unit)? = null
    var onUnsubscribeFromTopic: ((String) -> Unit)? = null

    fun onNewToken(token: String) {
        currentToken = token
        scope.launch {
            runCatching {
                val manager = KoinPlatform.getKoin().get<PushNotificationManager>()
                manager.onNewToken(token)
            }
        }
    }
}

class IosPushNotificationService : PushNotificationService {

    override suspend fun fetchToken(): String? = IosPushNotificationBridge.currentToken

    override suspend fun subscribeToTopic(topic: String) {
        IosPushNotificationBridge.onSubscribeToTopic?.invoke(topic)
    }

    override suspend fun unsubscribeFromTopic(topic: String) {
        IosPushNotificationBridge.onUnsubscribeFromTopic?.invoke(topic)
    }
}
