package id.my.sendiko.fintrack.core.notification

interface NotificationPermissionController {
    suspend fun isPermissionGranted(): Boolean
    suspend fun requestPermission(): Boolean
    fun openNotificationSettings()
}
