package id.my.sendiko.fintrack.core.auth

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import id.my.sendiko.fintrack.core.network.utils.Result
import kotlinx.coroutines.tasks.await
import java.lang.ref.WeakReference

private const val TAG = "AndroidSocialAuth"

object AndroidSocialAuthBridge {
    private var activityRef: WeakReference<Activity>? = null

    fun setActivity(activity: Activity?) {
        activityRef = activity?.let { WeakReference(it) }
    }

    fun getActivity(): Activity? = activityRef?.get()
}

class AndroidSocialAuthService(
    private val context: Context,
) : SocialAuthService {

    override suspend fun signInAndGetIdToken(
        provider: SocialAuthProvider,
    ): Result<String, SocialAuthError> {
        return when (provider) {
            SocialAuthProvider.GOOGLE -> signInWithGoogle()
            SocialAuthProvider.FACEBOOK -> Result.Error(SocialAuthError.NotConfigured)
        }
    }

    private suspend fun signInWithGoogle(): Result<String, SocialAuthError> {
        val activity = AndroidSocialAuthBridge.getActivity()
            ?: return Result.Error(SocialAuthError.Failed("Unable to open Google Sign-In right now."))

        val webClientId = resolveWebClientId()
            ?: return Result.Error(SocialAuthError.NotConfigured)

        return try {
            val credentialManager = CredentialManager.create(activity)
            val signInWithGoogleOption = GetSignInWithGoogleOption.Builder(
                serverClientId = webClientId,
            ).build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(signInWithGoogleOption)
                .build()

            val response = credentialManager.getCredential(
                request = request,
                context = activity,
            )

            val credential = response.credential
            if ((credential is CustomCredential) &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleIdToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
                val firebaseCredential = GoogleAuthProvider.getCredential(googleIdToken, null)
                val authResult = FirebaseAuth.getInstance()
                    .signInWithCredential(firebaseCredential)
                    .await()
                val firebaseIdToken = authResult.user
                    ?.getIdToken(true)
                    ?.await()
                    ?.token

                if (firebaseIdToken.isNullOrBlank()) {
                    Result.Error(SocialAuthError.Failed("Failed to obtain Firebase ID token."))
                } else {
                    Result.Success(firebaseIdToken)
                }
            } else {
                Result.Error(SocialAuthError.Failed("Unexpected Google credential type."))
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w(TAG, "Google Sign-In cancelled: ${e.type} - ${e.errorMessage}", e)
            Result.Error(SocialAuthError.Cancelled)
        } catch (e: NoCredentialException) {
            Log.e(TAG, "NoCredentialException: ${e.type} - ${e.errorMessage}", e)
            Result.Error(
                SocialAuthError.Failed(
                    e.errorMessage?.toString()
                        ?: "No Google credential available. Check your Google account and Firebase SHA-1 fingerprint.",
                ),
            )
        } catch (e: GetCredentialException) {
            Log.e(TAG, "GetCredentialException: ${e.type} - ${e.errorMessage}", e)
            Result.Error(
                SocialAuthError.Failed(e.errorMessage?.toString() ?: "Google Sign-In failed."),
            )
        } catch (e: Exception) {
            Log.e(TAG, "Google Sign-In failed: ${e.message}", e)
            Result.Error(
                SocialAuthError.Failed(e.message ?: "Google Sign-In failed."),
            )
        }
    }

    override suspend fun signOut() {
        runCatching { FirebaseAuth.getInstance().signOut() }
        runCatching {
            CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
        }
    }

    private fun resolveWebClientId(): String? {
        val resId = context.resources.getIdentifier(
            "default_web_client_id",
            "string",
            context.packageName,
        )
        if (resId == 0) return null
        return runCatching { context.getString(resId) }
            .getOrNull()
            ?.takeIf { it.isNotBlank() }
    }
}
