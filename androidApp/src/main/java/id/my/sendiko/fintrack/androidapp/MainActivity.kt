package id.my.sendiko.fintrack.androidapp

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import id.my.sendiko.fintrack.androidapp.notification.FinTrackNotificationHelper
import id.my.sendiko.fintrack.core.App
import id.my.sendiko.fintrack.core.notification.AndroidNotificationPermissionBridge
import id.my.sendiko.fintrack.core.notification.PushNotificationManager
import id.my.sendiko.fintrack.core.notification.domain.NotificationPayload
import id.my.sendiko.fintrack.transaction.form.presentation.FormTransactionEvent
import id.my.sendiko.fintrack.transaction.form.presentation.ReceiptViewModel
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.get

class MainActivity : ComponentActivity(), KoinComponent {

    private val receiptViewModel: ReceiptViewModel = get()
    private val pushNotificationManager: PushNotificationManager = get()
    private var pendingPermissionResult: CompletableDeferred<Boolean>? = null

    private val requestNotificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        pendingPermissionResult?.complete(granted)
        pendingPermissionResult = null
        syncFcmToken()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        AndroidNotificationPermissionBridge.requestPermission = ::requestNotificationPermissionSuspend
        FinTrackNotificationHelper.createNotificationChannel(this)
        askNotificationPermission()
        syncFcmToken()
        handleIncomingIntent(intent)

        setContent {
            App()
        }
    }

    override fun onDestroy() {
        pendingPermissionResult?.complete(false)
        pendingPermissionResult = null
        AndroidNotificationPermissionBridge.requestPermission = null
        super.onDestroy()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIncomingIntent(intent)
    }

    private suspend fun requestNotificationPermissionSuspend(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        val alreadyGranted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
        if (alreadyGranted) return true

        pendingPermissionResult?.complete(false)
        val deferred = CompletableDeferred<Boolean>()
        pendingPermissionResult = deferred
        requestNotificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        return deferred.await()
    }

    private fun askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                requestNotificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    private fun syncFcmToken() {
        lifecycleScope.launch {
            pushNotificationManager.syncToken()
        }
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent == null) return

        val notificationData = extractNotificationPayload(intent)
        if (notificationData.isNotEmpty()) {
            val handled = pushNotificationManager.handleNotificationPayload(notificationData)
            if (handled != null) {
                clearNotificationExtras(intent)
            }
        }

        if (intent.action == Intent.ACTION_SEND && intent.type?.startsWith("image/") == true) {
            val uri = intent.getParcelableExtra<android.net.Uri>(Intent.EXTRA_STREAM)
            uri?.let { targetUri ->
                contentResolver.openInputStream(targetUri)?.use { inputStream ->
                    val imageBytes = inputStream.readBytes()
                    receiptViewModel.onEvent(FormTransactionEvent.ProcessSharedImage(imageBytes))
                }
            }
        }
    }

    private fun extractNotificationPayload(intent: Intent): Map<String, String> {
        val extras = intent.extras ?: return emptyMap()
        val data = mutableMapOf<String, String>()
        for (key in extras.keySet()) {
            val value = extras.getString(key)
            if (value != null) {
                data[key] = value
            }
        }
        return data
    }

    private fun clearNotificationExtras(intent: Intent) {
        listOf(
            NotificationPayload.KEY_TYPE,
            NotificationPayload.KEY_ROUTE,
            NotificationPayload.KEY_MEAL,
            NotificationPayload.KEY_MONTH,
            NotificationPayload.KEY_YEAR,
            NotificationPayload.KEY_MONTH_NUMBER,
        ).forEach { key ->
            intent.removeExtra(key)
        }
    }

}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}