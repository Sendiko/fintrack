package id.my.sendiko.fintrack.core.presentation

import android.content.ClipData
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import kotlinx.coroutines.launch

@Composable
actual fun rememberClipboardCopy(label: String): (String) -> Unit {
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    return remember(clipboard, scope, label) {
        { text ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.HONEYCOMB) {
                scope.launch {
                    clipboard.setClipEntry(
                        ClipEntry(ClipData.newPlainText(label, text)),
                    )
                }
            }
        }
    }
}
