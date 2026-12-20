package id.my.sendiko.fintrack.core.media

import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

object IosProfilePhotoPickerBridge {
    /**
     * Hooked from Swift (`iOSApp.swift`) to present `PHPickerViewController` and return
     * compressed JPEG/PNG/WebP bytes plus fileName and mimeType (or null if cancelled).
     */
    var pickPhoto: (((PickedPhoto?) -> Unit) -> Unit)? = null
}

class IosProfilePhotoPicker : ProfilePhotoPicker {
    override suspend fun pickPhoto(): PickedPhoto? {
        val launcher = IosProfilePhotoPickerBridge.pickPhoto ?: return null
        return suspendCancellableCoroutine { continuation ->
            launcher.invoke { photo ->
                if (continuation.isActive) {
                    continuation.resume(photo)
                }
            }
        }
    }
}
