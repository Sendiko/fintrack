package id.my.sendiko.fintrack.core.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import platform.UIKit.UIPasteboard

@Composable
actual fun rememberClipboardCopy(label: String): (String) -> Unit {
    return remember {
        { text ->
            UIPasteboard.generalPasteboard.string = text
        }
    }
}
