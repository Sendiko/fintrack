package id.my.sendiko.fintrack.auth.register.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fintrack.composeapp.generated.resources.Res
import fintrack.composeapp.generated.resources.google_sign_in_not_configured
import fintrack.composeapp.generated.resources.hello_user
import fintrack.composeapp.generated.resources.welcome_user
import id.my.sendiko.fintrack.auth.login.domain.LoginRepository
import id.my.sendiko.fintrack.auth.register.domain.RegisterRepository
import id.my.sendiko.fintrack.core.auth.SocialAuthError
import id.my.sendiko.fintrack.core.auth.SocialAuthProvider
import id.my.sendiko.fintrack.core.auth.SocialAuthService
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

class RegisterViewModel(
    val repository: RegisterRepository,
    private val loginRepository: LoginRepository,
    private val pushNotificationManager: PushNotificationManager,
    private val socialAuthService: SocialAuthService,
) : ViewModel() {

    private val _state = MutableStateFlow(RegisterState())
    val state = _state.asStateFlow()

    fun onEvent(event: RegisterEvent) {
        when (event) {
            is RegisterEvent.OnUsernameChanged -> changeUsername(event.username)
            is RegisterEvent.OnEmailChanged -> changeEmail(event.email)
            is RegisterEvent.OnPasswordChanged -> changePassword(event.password)
            is RegisterEvent.OnPasswordVisibilityChanged -> changePasswordVisibility(event.isVisible)
            is RegisterEvent.OnTermsCheckChanged -> changeTermsCheck(event.isChecked)
            RegisterEvent.OnRegisterClicked -> register()
            RegisterEvent.OnGoogleSignIn -> loginWithGoogle()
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
                navigateToDashboard = false,
                navigateToOnboarding = false,
                isError = false,
                message = ""
            )
        }
    }

    private fun register() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            repository.register(
                name = state.value.username,
                email = state.value.email,
                password = state.value.password
            )
                .onSuccess { result ->
                    loginRepository.login(
                        username = state.value.username,
                        password = state.value.password,
                    ).onSuccess { loginResult ->
                        loginRepository.saveUser(
                            userId = loginResult.data.userId,
                            token = loginResult.token,
                            username = loginResult.data.name,
                            profilePhotoUrl = loginResult.data.profilePhotoUrl,
                        )
                        loginRepository.setOnboardingPending(true)
                        registerFcmToken()
                        _state.update {
                            it.copy(
                                isLoading = false,
                                navigateToOnboarding = true,
                                message = getString(Res.string.welcome_user, loginResult.data.name),
                            )
                        }
                    }.onError {
                        _state.update {
                            it.copy(
                                isLoading = false,
                                isSuccess = true,
                                message = getString(Res.string.hello_user, result.name),
                            )
                        }
                    }
                }
                .onError { error ->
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
                    loginRepository.loginWithFirebase(tokenResult.data)
                        .onSuccess { (result, isNewUser) ->
                            loginRepository.saveUser(
                                userId = result.data.userId,
                                token = result.token,
                                username = result.data.name,
                                profilePhotoUrl = result.data.profilePhotoUrl,
                            )
                            loginRepository.setOnboardingPending(isNewUser)
                            registerFcmToken()
                            _state.update {
                                it.copy(
                                    isLoading = false,
                                    navigateToDashboard = !isNewUser,
                                    navigateToOnboarding = isNewUser,
                                    message = getString(Res.string.welcome_user, result.data.name),
                                )
                            }
                        }
                        .onError { error ->
                            _state.update {
                                it.copy(
                                    isLoading = false,
                                    isError = true,
                                    message = error.asUiText().asString(),
                                )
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
        loginRepository.postFcmToken(
            token = fcmToken,
            deviceName = deviceName,
            platform = platform,
            timezone = timezone,
        )
    }

    private fun changeTermsCheck(isChecked: Boolean) {
        _state.update { it.copy(termsChecked = isChecked) }
    }

    private fun changePasswordVisibility(isVisible: Boolean) {
        _state.update { it.copy(passwordVisible = isVisible) }
    }

    private fun changePassword(password: String) {
        _state.update { it.copy(password = password) }
    }

    private fun changeUsername(username: String) {
        _state.update { it.copy(username = username) }
    }

    private fun changeEmail(email: String) {
        _state.update { it.copy(email = email) }
    }

}
