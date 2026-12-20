package id.my.sendiko.fintrack.core.auth

import id.my.sendiko.fintrack.core.network.utils.Result
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

object IosSocialAuthBridge {
    /**
     * Hooked from Swift (`iOSApp.swift`). Invokes callback with `(idToken, errorMessage, cancelled)`.
     */
    var signInWithGoogle: (((String?, String?, Boolean) -> Unit) -> Unit)? = null
    var signOut: (() -> Unit)? = null
}

class IosSocialAuthService : SocialAuthService {
    override suspend fun signInAndGetIdToken(
        provider: SocialAuthProvider,
    ): Result<String, SocialAuthError> {
        if (provider != SocialAuthProvider.GOOGLE) {
            return Result.Error(SocialAuthError.NotConfigured)
        }
        val launcher = IosSocialAuthBridge.signInWithGoogle
            ?: return Result.Error(SocialAuthError.NotConfigured)

        return suspendCancellableCoroutine { continuation ->
            launcher.invoke { idToken, errorMessage, cancelled ->
                if (!continuation.isActive) return@invoke
                when {
                    cancelled -> continuation.resume(Result.Error(SocialAuthError.Cancelled))
                    !idToken.isNullOrBlank() -> continuation.resume(Result.Success(idToken))
                    else -> continuation.resume(
                        Result.Error(
                            SocialAuthError.Failed(
                                errorMessage?.takeIf { it.isNotBlank() } ?: "Google Sign-In failed."
                            )
                        )
                    )
                }
            }
        }
    }

    override suspend fun signOut() {
        IosSocialAuthBridge.signOut?.invoke()
    }
}
