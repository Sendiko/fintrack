package id.my.sendiko.fintrack.core.notification

import kotlinx.coroutines.suspendCancellableCoroutine
import platform.Foundation.NSProcessInfo
import platform.Foundation.NSURL
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationOpenSettingsURLString
import platform.UIKit.registerForRemoteNotifications
import platform.UserNotifications.UNAuthorizationOptionAlert
import platform.UserNotifications.UNAuthorizationOptionBadge
import platform.UserNotifications.UNAuthorizationOptionSound
import platform.UserNotifications.UNAuthorizationStatus
import platform.UserNotifications.UNAuthorizationStatusAuthorized
import platform.UserNotifications.UNAuthorizationStatusEphemeral
import platform.UserNotifications.UNAuthorizationStatusNotDetermined
import platform.UserNotifications.UNAuthorizationStatusProvisional
import platform.UserNotifications.UNUserNotificationCenter
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue
import kotlin.coroutines.resume

class IosNotificationPermissionController : NotificationPermissionController {

    override suspend fun isPermissionGranted(): Boolean {
        val status = getAuthorizationStatus()
        return status == UNAuthorizationStatusAuthorized ||
            status == UNAuthorizationStatusProvisional ||
            status == UNAuthorizationStatusEphemeral
    }

    override suspend fun requestPermission(): Boolean {
        return when (getAuthorizationStatus()) {
            UNAuthorizationStatusAuthorized,
            UNAuthorizationStatusProvisional,
            UNAuthorizationStatusEphemeral -> true

            UNAuthorizationStatusNotDetermined -> {
                val granted = requestAuthorization()
                // TODO(ios-signing): Remove simulator guard once a paid Apple Developer account with APNs is configured.
                if (granted && !isRunningOnSimulator()) {
                    dispatch_async(dispatch_get_main_queue()) {
                        UIApplication.sharedApplication.registerForRemoteNotifications()
                    }
                }
                granted
            }

            else -> {
                openNotificationSettings()
                false
            }
        }
    }

    override fun openNotificationSettings() {
        dispatch_async(dispatch_get_main_queue()) {
            val settingsUrl = NSURL.URLWithString(UIApplicationOpenSettingsURLString) ?: return@dispatch_async
            if (UIApplication.sharedApplication.canOpenURL(settingsUrl)) {
                UIApplication.sharedApplication.openURL(
                    url = settingsUrl,
                    options = emptyMap<Any?, Any>(),
                    completionHandler = null,
                )
            }
        }
    }

    private suspend fun getAuthorizationStatus(): UNAuthorizationStatus {
        return suspendCancellableCoroutine { continuation ->
            UNUserNotificationCenter.currentNotificationCenter()
                .getNotificationSettingsWithCompletionHandler { settings ->
                    if (continuation.isActive) {
                        continuation.resume(settings?.authorizationStatus ?: UNAuthorizationStatusNotDetermined)
                    }
                }
        }
    }

    private suspend fun requestAuthorization(): Boolean {
        return suspendCancellableCoroutine { continuation ->
            val options = UNAuthorizationOptionAlert or
                UNAuthorizationOptionBadge or
                UNAuthorizationOptionSound
            UNUserNotificationCenter.currentNotificationCenter()
                .requestAuthorizationWithOptions(options) { granted, _ ->
                    if (continuation.isActive) {
                        continuation.resume(granted)
                    }
                }
        }
    }

    private fun isRunningOnSimulator(): Boolean {
        return NSProcessInfo.processInfo.environment["SIMULATOR_DEVICE_NAME"] != null
    }
}
