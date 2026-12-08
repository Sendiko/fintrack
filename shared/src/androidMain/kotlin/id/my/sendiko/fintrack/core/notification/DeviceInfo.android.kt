package id.my.sendiko.fintrack.core.notification

import android.os.Build

actual fun getDeviceInfo(): DeviceInfo {
    val manufacturer = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.DONUT) {
        Build.MANUFACTURER.orEmpty().trim()
    } else {
        ""
    }
    val model = Build.MODEL.orEmpty().trim()
    val deviceName = when {
        model.isBlank() -> manufacturer.ifBlank { "Android" }
        manufacturer.isBlank() || model.startsWith(manufacturer, ignoreCase = true) -> model
        else -> "$manufacturer $model"
    }
    return DeviceInfo(
        deviceName = deviceName,
        platform = "android",
    )
}
