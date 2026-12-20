package id.my.sendiko.fintrack.core.auth

import id.my.sendiko.fintrack.core.network.utils.Error
import id.my.sendiko.fintrack.core.network.utils.Result

enum class SocialAuthProvider(val raw: String) {
    GOOGLE("google.com"),
    FACEBOOK("facebook.com"),
}

sealed interface SocialAuthError : Error {
    data object Cancelled : SocialAuthError
    data object NotConfigured : SocialAuthError
    data class Failed(val message: String) : SocialAuthError
}

interface SocialAuthService {
    suspend fun signInAndGetIdToken(provider: SocialAuthProvider): Result<String, SocialAuthError>
    suspend fun signOut()
}
