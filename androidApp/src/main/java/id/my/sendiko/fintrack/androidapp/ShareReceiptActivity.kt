package id.my.sendiko.fintrack.androidapp

import android.content.ContentResolver
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.IntentCompat
import androidx.lifecycle.lifecycleScope
import id.my.sendiko.fintrack.core.ShareReceiptApp
import id.my.sendiko.fintrack.core.preferences.PreferenceRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.core.component.KoinComponent
import org.koin.core.component.get

class ShareReceiptActivity : ComponentActivity(), KoinComponent {

    private val preferenceRepository: PreferenceRepository = get()

    private var imageBytes by mutableStateOf<ByteArray?>(null)
    private var isPreparingImage by mutableStateOf(true)

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        handleShareIntent(intent)

        setContent {
            ShareReceiptApp(
                imageBytes = imageBytes,
                isPreparingImage = isPreparingImage,
                onNavigateBack = { finish() },
                onOcrTextCopied = {
                    Toast.makeText(
                        this,
                        "Raw OCR text copied to clipboard",
                        Toast.LENGTH_SHORT,
                    ).show()
                },
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleShareIntent(intent)
    }

    private fun handleShareIntent(intent: Intent?) {
        val uri = extractSharedImageUri(intent)
        if (uri == null) {
            finish()
            return
        }

        isPreparingImage = true
        lifecycleScope.launch {
            val token = preferenceRepository.getToken().first()
            if (token.isBlank()) {
                Toast.makeText(
                    this@ShareReceiptActivity,
                    "Please log in to record a receipt.",
                    Toast.LENGTH_SHORT,
                ).show()
                startActivity(
                    Intent(this@ShareReceiptActivity, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    }
                )
                finish()
                return@launch
            }

            val bytes = withContext(Dispatchers.IO) {
                runCatching {
                    contentResolver.openInputStream(uri)?.use { it.readBytes() }
                }.getOrNull()
            }

            if (bytes == null || bytes.isEmpty()) {
                Toast.makeText(
                    this@ShareReceiptActivity,
                    "Unable to read shared image.",
                    Toast.LENGTH_SHORT,
                ).show()
                finish()
                return@launch
            }

            imageBytes = bytes
            isPreparingImage = false
        }
    }

    private fun extractSharedImageUri(intent: Intent?): Uri? {
        if (intent == null) return null
        if (intent.action != Intent.ACTION_SEND) return null
        if (intent.type?.startsWith("image/") != true) return null

        val streamUri = IntentCompat.getParcelableExtra(
            intent,
            Intent.EXTRA_STREAM,
            Uri::class.java,
        ) ?: intent.clipData?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.uri

        return streamUri?.takeIf { it.scheme == ContentResolver.SCHEME_CONTENT }
    }
}
