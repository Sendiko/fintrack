package id.my.sendiko.fintrack.core.notification

import platform.UIKit.UIDevice

actual fun getDeviceInfo(): DeviceInfo {
    val device = UIDevice.currentDevice
    val deviceName = device.name.ifBlank { device.model.ifBlank { "iOS" } }
    return DeviceInfo(
        deviceName = deviceName,
        platform = "ios",
    )
}
