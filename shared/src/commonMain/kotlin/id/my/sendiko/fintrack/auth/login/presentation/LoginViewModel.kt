package id.my.sendiko.fintrack.auth.login.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fintrack.composeapp.generated.resources.Res
import fintrack.composeapp.generated.resources.google_sign_in_not_configured
import fintrack.composeapp.generated.resources.welcome_user
import fintrack.composeapp.generated.resources.welcome_user_google_linked
import id.my.sendiko.fintrack.auth.login.domain.LoginRepository
import id.my.sendiko.fintrack.core.auth.SocialAuthError
import id.my.sendiko.fintrack.core.auth.SocialAuthProvider
import id.my.sendiko.fintrack.core.auth.SocialAuthService
import id.my.sendiko.fintrack.core.network.utils.DataError
import id.my.sendiko.fintrack.core.network.utils.Result
import id.my.sendiko.fintrack.core.network.utils.asUiText
import id.my.sendiko.fintrack.core.network.utils.onError
import id.my.sendiko.fintrack.core.network.utils.onSuccess
import id.my.sendiko.fintrack.core.notification.PushNotificationManager
import id.my.sendiko.fintrack.core.notification.getDeviceInfo
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import kotlin.time.Duration.Companion.seconds

class LoginViewModel(
    private val repository: LoginRepository,
    private val pushNotificationManager: PushNotificationManager,
    private val socialAuthService: SocialAuthService,
) : ViewModel() {

    private val _state = MutableStateFlow(LoginState())
    val state = _state.asStateFlow()

    fun onEvent(event: LoginEvent) {
        when (event) {
            is LoginEvent.OnUsernameChanged -> changeUsername(event.username)
            is LoginEvent.OnPasswordChanged -> changePassword(event.password)
            is LoginEvent.OnPasswordVisibilityChanged -> changePasswordVisibility(event.isVisible)
            LoginEvent.OnLogin -> login()
            LoginEvent.OnGoogleSignIn -> loginWithGoogle()
            LoginEvent.OnDismissLinkAccountDialog -> _state.update {
                it.copy(showLinkAccountDialog = false)
            }
        }
    }

    private suspend fun clearState() {
        delay(2.seconds)
        _state.update {
            it.copy(
                usernameError = "",
                passwordError = "",
                isLoading = false,
                isSuccess = false,
                navigateToOnboarding = false,
                isError = false,
                message = ""
            )
        }
    }

    fun changeUsername(username: String) {
        _state.update {
            it.copy(username = username)
        }
    }

    fun changePassword(password: String) {
        _state.update {
            it.copy(password = password)
        }
    }

    fun changePasswordVisibility(isVisible: Boolean) {
        _state.update {
            it.copy(isPasswordVisible = isVisible)
        }
    }

    fun login() {
        _state.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            repository.login(
                username = state.value.username,
                password = state.value.password
            ).onSuccess { result ->
                repository.saveUser(
                    userId = result.data.userId,
                    token = result.token,
                    username = result.data.name,
                    profilePhotoUrl = result.data.profilePhotoUrl,
                )
                repository.setOnboardingPending(false)
                val pendingToken = state.value.pendingLinkIdToken
                val linkedMessage = if (!pendingToken.isNullOrBlank()) {
                    var linked = false
                    repository.linkFirebaseAccount(pendingToken)
                        .onSuccess { linked = true }
                    linked
                } else {
                    false
                }
                registerFcmToken()
                _state.update {
                    it.copy(
                        isLoading = false,
                        isSuccess = true,
                        pendingLinkIdToken = if (!pendingToken.isNullOrBlank()) null else it.pendingLinkIdToken,
                        showLinkAccountDialog = false,
                        message = if (linkedMessage) {
                            getString(Res.string.welcome_user_google_linked, result.data.name)
                        } else {
                            getString(Res.string.welcome_user, result.data.name)
                        }
                    )
                }
            }.onError { error ->
                _state.update {
                    it.copy(
                        isLoading = false,
                        isError = true,
                        message = error.asUiText().asString()
                    )
                }
            }
            clearState()
        }
    }

    private fun loginWithGoogle() {
        _state.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            when (val tokenResult = socialAuthService.signInAndGetIdToken(SocialAuthProvider.GOOGLE)) {
                is Result.Success -> {
                    val idToken = tokenResult.data
                    repository.loginWithFirebase(idToken)
                        .onSuccess { (result, isNewUser) ->
                            repository.saveUser(
                                userId = result.data.userId,
                                token = result.token,
                                username = result.data.name,
                                profilePhotoUrl = result.data.profilePhotoUrl,
                            )
                            repository.setOnboardingPending(isNewUser)
                            registerFcmToken()
                            _state.update {
                                it.copy(
                                    isLoading = false,
                                    isSuccess = !isNewUser,
                                    navigateToOnboarding = isNewUser,
                                    pendingLinkIdToken = null,
                                    showLinkAccountDialog = false,
                                    message = getString(Res.string.welcome_user, result.data.name),
                                )
                            }
                        }
                        .onError { error ->
                            val isConflict = error == DataError.Remote.Conflict ||
                                (error is DataError.Remote.ApiErrorMessage && error.statusCode == 409)
                            if (isConflict) {
                                val conflictMessage = if (error is DataError.Remote.ApiErrorMessage) {
                                    error.message
                                } else {
                                    error.asUiText().asString()
                                }
                                _state.update {
                                    it.copy(
                                        isLoading = false,
                                        isError = true,
                                        pendingLinkIdToken = idToken,
                                        showLinkAccountDialog = true,
                                        message = conflictMessage,
                                    )
                                }
                            } else {
                                _state.update {
                                    it.copy(
                                        isLoading = false,
                                        isError = true,
                                        message = error.asUiText().asString(),
                                    )
                                }
                            }
                        }
                }

                is Result.Error -> {
                    val error = tokenResult.error
                    if (error is SocialAuthError.Cancelled) {
                        _state.update { it.copy(isLoading = false) }
                        return@launch
                    }
                    val message = when (error) {
                        SocialAuthError.NotConfigured ->
                            getString(Res.string.google_sign_in_not_configured)
                        is SocialAuthError.Failed -> error.message
                        SocialAuthError.Cancelled -> ""
                    }
                    _state.update {
                        it.copy(
                            isLoading = false,
                            isError = true,
                            message = message,
                        )
                    }
                }
            }
            clearState()
        }
    }

    private suspend fun registerFcmToken() {
        val fcmToken = pushNotificationManager.token.first()
            .ifBlank { pushNotificationManager.syncToken().orEmpty() }
        if (fcmToken.isBlank()) return

        val (deviceName, platform, timezone) = getDeviceInfo()
        repository.postFcmToken(
            token = fcmToken,
            deviceName = deviceName,
            platform = platform,
            timezone = timezone,
        )
    }

}
