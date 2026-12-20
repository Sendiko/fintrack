package id.my.sendiko.fintrack.core.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import kotlin.math.max
import kotlin.math.roundToInt

object AndroidProfilePhotoPickerBridge {
    var pickImageUri: (suspend () -> Uri?)? = null
}

class AndroidProfilePhotoPicker(
    private val context: Context,
) : ProfilePhotoPicker {

    override suspend fun pickPhoto(): PickedPhoto? {
        val launcher = AndroidProfilePhotoPickerBridge.pickImageUri ?: return null
        val uri = launcher.invoke() ?: return null
        return withContext(Dispatchers.IO) {
            readAndNormalizePhoto(uri)
        }
    }

    private fun readAndNormalizePhoto(uri: Uri): PickedPhoto? {
        val contentResolver = context.contentResolver
        val rawMimeType = contentResolver.getType(uri)?.lowercase()
        val rawBytes = contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return null
        if (rawBytes.isEmpty()) return null

        val isSupported = rawMimeType in PickedPhoto.SUPPORTED_MIME_TYPES
        if (isSupported && rawBytes.size <= PickedPhoto.MAX_SIZE_BYTES) {
            val fileName = resolveFileName(uri, rawMimeType)
            return PickedPhoto(
                bytes = rawBytes,
                fileName = fileName,
                mimeType = rawMimeType!!,
            )
        }

        // Convert unsupported formats (e.g. HEIC) or oversize photos into JPEG under 5 MB.
        val compressed = compressToJpegUnderLimit(rawBytes) ?: return null
        val baseName = resolveFileName(uri, "image/jpeg").substringBeforeLast('.')
        return PickedPhoto(
            bytes = compressed,
            fileName = "$baseName.jpg",
            mimeType = "image/jpeg",
        )
    }

    private fun compressToJpegUnderLimit(rawBytes: ByteArray): ByteArray? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, bounds)
        val maxDimension = 1280
        val sampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, maxDimension)

        val decoded = BitmapFactory.decodeByteArray(
            rawBytes,
            0,
            rawBytes.size,
            BitmapFactory.Options().apply { inSampleSize = sampleSize },
        ) ?: return null

        val resized = resizeIfNeeded(decoded, maxDimension)
        val output = ByteArrayOutputStream()
        var quality = 88
        do {
            output.reset()
            resized.compress(Bitmap.CompressFormat.JPEG, quality, output)
            quality -= 10
        } while (output.size() > PickedPhoto.MAX_SIZE_BYTES && quality >= 40)

        if (resized !== decoded) resized.recycle()
        decoded.recycle()

        val result = output.toByteArray()
        return result.takeIf { it.isNotEmpty() && it.size <= PickedPhoto.MAX_SIZE_BYTES }
    }

    private fun calculateInSampleSize(width: Int, height: Int, maxDimension: Int): Int {
        var sampleSize = 1
        var largest = max(width, height)
        while (largest / sampleSize > maxDimension * 2) {
            sampleSize *= 2
        }
        return sampleSize
    }

    private fun resizeIfNeeded(bitmap: Bitmap, maxDimension: Int): Bitmap {
        val largest = max(bitmap.width, bitmap.height)
        if (largest <= maxDimension) return bitmap
        val ratio = maxDimension.toFloat() / largest.toFloat()
        val newWidth = (bitmap.width * ratio).roundToInt().coerceAtLeast(1)
        val newHeight = (bitmap.height * ratio).roundToInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true)
    }

    private fun resolveFileName(uri: Uri, mimeType: String?): String {
        val queriedName = runCatching {
            context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null,
            )?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            }
        }.getOrNull()

        if (!queriedName.isNullOrBlank()) return queriedName

        val extension = when (mimeType) {
            "image/png" -> "png"
            "image/webp" -> "webp"
            else -> "jpg"
        }
        return "avatar.$extension"
    }
}
