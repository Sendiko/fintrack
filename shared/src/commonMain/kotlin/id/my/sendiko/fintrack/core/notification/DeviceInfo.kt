package id.my.sendiko.fintrack.core.notification

import kotlinx.datetime.TimeZone

data class DeviceInfo(
    val deviceName: String,
    val platform: String,
    val timezone: String = TimeZone.currentSystemDefault().id,
)

expect fun getDeviceInfo(): DeviceInfo
