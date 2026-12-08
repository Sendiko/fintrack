package id.my.sendiko.fintrack

import androidx.compose.ui.window.ComposeUIViewController
import id.my.sendiko.fintrack.core.App
import id.my.sendiko.fintrack.core.di.initKoin
import id.my.sendiko.fintrack.core.notification.IosPushNotificationBridge

fun MainViewController() = ComposeUIViewController(
    configure = {
        initKoin()
        IosPushNotificationBridge.flushPendingEvents()
    }
) { App() }
