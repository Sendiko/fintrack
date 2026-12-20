package id.my.sendiko.fintrack.core.media

class PickedPhoto(
    val bytes: ByteArray,
    val fileName: String,
    val mimeType: String,
) {
    companion object {
        const val MAX_SIZE_BYTES = 5 * 1024 * 1024
        val SUPPORTED_MIME_TYPES = setOf("image/jpeg", "image/png", "image/webp")
    }
}

interface ProfilePhotoPicker {
    suspend fun pickPhoto(): PickedPhoto?
}
