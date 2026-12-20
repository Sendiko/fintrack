package id.my.sendiko.fintrack.profile.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fintrack.composeapp.generated.resources.Res
import fintrack.composeapp.generated.resources.google_sign_in_not_configured
import fintrack.composeapp.generated.resources.link_account_success
import fintrack.composeapp.generated.resources.profile_photo_removed
import fintrack.composeapp.generated.resources.profile_photo_updated
import fintrack.composeapp.generated.resources.unlink_google_success
import id.my.sendiko.fintrack.core.auth.SocialAuthError
import id.my.sendiko.fintrack.core.auth.SocialAuthProvider
import id.my.sendiko.fintrack.core.auth.SocialAuthService
import id.my.sendiko.fintrack.core.media.ProfilePhotoPicker
import id.my.sendiko.fintrack.core.network.utils.Result
import id.my.sendiko.fintrack.core.network.utils.asUiText
import id.my.sendiko.fintrack.core.network.utils.onError
import id.my.sendiko.fintrack.core.network.utils.onSuccess
import id.my.sendiko.fintrack.core.notification.domain.model.NotificationPreferences
import id.my.sendiko.fintrack.profile.domain.ProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString

class ProfileViewModel(
    private val repository: ProfileRepository,
    private val photoPicker: ProfilePhotoPicker,
    private val socialAuthService: SocialAuthService,
) : ViewModel() {

    private val _state = MutableStateFlow(ProfileState())
    val state = _state.asStateFlow()

    fun onEvent(event: ProfileEvent) {
        when (event) {
            ProfileEvent.OnLoadData -> loadData()
            ProfileEvent.OnSyncNotificationPermission -> syncNotificationPermission()
            is ProfileEvent.SetNotificationPermission -> setNotificationPermission(event.allowed)
            is ProfileEvent.SetBudgetAlert -> setBudgetAlert(event.allowed)
            is ProfileEvent.SetMealTimeReminder -> setMealTimeReminder(event.allowed)
            is ProfileEvent.SetMonthlyAnalysisReminder -> setMonthlyAnalysisReminder(event.allowed)
            ProfileEvent.OnOpenPhotoActionSheet -> _state.update { it.copy(showPhotoActionSheet = true) }
            ProfileEvent.OnDismissPhotoActionSheet -> _state.update { it.copy(showPhotoActionSheet = false) }
            ProfileEvent.OnChooseProfilePhoto -> chooseAndUploadProfilePhoto()
            ProfileEvent.OnRemoveProfilePhoto -> removeProfilePhoto()
            ProfileEvent.OnLinkGoogleAccount -> linkGoogleAccount()
            ProfileEvent.OnRequestUnlinkGoogleAccount -> _state.update { it.copy(showUnlinkGoogleDialog = true) }
            ProfileEvent.OnDismissUnlinkGoogleDialog -> _state.update { it.copy(showUnlinkGoogleDialog = false) }
            ProfileEvent.OnConfirmUnlinkGoogleAccount -> unlinkGoogleAccount()
            ProfileEvent.OnOpenEditProfileSheet -> openEditProfileSheet()
            ProfileEvent.OnDismissEditProfileSheet -> dismissEditProfileSheet()
            is ProfileEvent.OnEditNameChanged -> updateEditName(event.name)
            is ProfileEvent.OnEditEmailChanged -> updateEditEmail(event.email)
            ProfileEvent.OnSaveProfile -> saveProfile()
            ProfileEvent.OnLogout -> logout()
            ProfileEvent.ClearMessage -> clearMessage()
        }
    }

    private fun loadData() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, isError = false) }
            val isPermissionGranted = repository.isNotificationPermissionGranted()
            _state.update { it.copy(isNotificationAllowed = isPermissionGranted) }

            refreshUser()

            repository.getNotificationPreferences()
                .onSuccess { preferences ->
                    _state.update {
                        it.copy(
                            notificationPreferences = preferences,
                            isBudgetAlert = preferences.budgetAlertEnabled,
                            isMealtimeReminder = preferences.mealRemindersEnabled,
                            isMonthlyAnalysis = preferences.monthlyAnalysisEnabled,
                        )
                    }
                }
                .onError { error ->
                    val message = error.asUiText().asString()
                    _state.update {
                        it.copy(
                            isError = true,
                            message = message,
                        )
                    }
                }

            _state.update { it.copy(isLoading = false) }
        }
    }

    private suspend fun refreshUser() {
        val userId = repository.getUserId().first()
        if (userId.isBlank()) return
        repository.getUser(userId)
            .onSuccess { user ->
                _state.update {
                    it.copy(
                        isSuccess = true,
                        isError = false,
                        user = user,
                    )
                }
            }
            .onError { error ->
                val message = error.asUiText().asString()
                _state.update {
                    it.copy(
                        isError = true,
                        isSuccess = false,
                        message = message,
                    )
                }
            }
    }

    private fun chooseAndUploadProfilePhoto() {
        viewModelScope.launch {
            _state.update { it.copy(showPhotoActionSheet = false) }
            val userId = repository.getUserId().first()
            if (userId.isBlank()) return@launch

            val picked = photoPicker.pickPhoto() ?: return@launch
            _state.update { it.copy(isUploadingPhoto = true) }
            repository.uploadProfilePhoto(userId, picked)
                .onSuccess { updatedUser ->
                    _state.update {
                        it.copy(
                            isUploadingPhoto = false,
                            user = updatedUser,
                            message = getString(Res.string.profile_photo_updated),
                        )
                    }
                }
                .onError { error ->
                    _state.update {
                        it.copy(
                            isUploadingPhoto = false,
                            isError = true,
                            message = error.asUiText().asString(),
                        )
                    }
                }
        }
    }

    private fun removeProfilePhoto() {
        viewModelScope.launch {
            _state.update { it.copy(showPhotoActionSheet = false) }
            val userId = repository.getUserId().first()
            if (userId.isBlank()) return@launch

            _state.update { it.copy(isUploadingPhoto = true) }
            repository.deleteProfilePhoto(userId)
                .onSuccess { updatedUser ->
                    _state.update {
                        it.copy(
                            isUploadingPhoto = false,
                            user = updatedUser,
                            message = getString(Res.string.profile_photo_removed),
                        )
                    }
                }
                .onError { error ->
                    _state.update {
                        it.copy(
                            isUploadingPhoto = false,
                            isError = true,
                            message = error.asUiText().asString(),
                        )
                    }
                }
        }
    }

    private fun linkGoogleAccount() {
        viewModelScope.launch {
            _state.update { it.copy(isUpdatingSocialLink = true) }
            when (val tokenResult = socialAuthService.signInAndGetIdToken(SocialAuthProvider.GOOGLE)) {
                is Result.Success -> {
                    repository.linkFirebaseAccount(tokenResult.data)
                        .onSuccess {
                            refreshUser()
                            _state.update {
                                it.copy(
                                    isUpdatingSocialLink = false,
                                    message = getString(Res.string.link_account_success),
                                )
                            }
                        }
                        .onError { error ->
                            _state.update {
                                it.copy(
                                    isUpdatingSocialLink = false,
                                    isError = true,
                                    message = error.asUiText().asString(),
                                )
                            }
                        }
                }

                is Result.Error -> {
                    val error = tokenResult.error
                    if (error is SocialAuthError.Cancelled) {
                        _state.update { it.copy(isUpdatingSocialLink = false) }
                    } else {
                        val msg = when (error) {
                            SocialAuthError.NotConfigured ->
                                getString(Res.string.google_sign_in_not_configured)
                            is SocialAuthError.Failed -> error.message
                            SocialAuthError.Cancelled -> ""
                        }
                        _state.update {
                            it.copy(
                                isUpdatingSocialLink = false,
                                isError = true,
                                message = msg,
                            )
                        }
                    }
                }
            }
        }
    }

    private fun unlinkGoogleAccount() {
        viewModelScope.launch {
            _state.update { it.copy(showUnlinkGoogleDialog = false, isUpdatingSocialLink = true) }
            repository.unlinkFirebaseAccount()
                .onSuccess {
                    runCatching { socialAuthService.signOut() }
                    refreshUser()
                    _state.update {
                        it.copy(
                            isUpdatingSocialLink = false,
                            message = getString(Res.string.unlink_google_success),
                        )
                    }
                }
                .onError { error ->
                    _state.update {
                        it.copy(
                            isUpdatingSocialLink = false,
                            isError = true,
                            message = error.asUiText().asString(),
                        )
                    }
                }
        }
    }

    private fun syncNotificationPermission() {
        viewModelScope.launch {
            val wasAllowed = _state.value.isNotificationAllowed
            val isGranted = repository.isNotificationPermissionGranted()
            _state.update { it.copy(isNotificationAllowed = isGranted) }
            if (!wasAllowed && isGranted) {
                repository.registerNotificationDevice()
            }
        }
    }

    private fun setNotificationPermission(allowed: Boolean) {
        viewModelScope.launch {
            if (allowed) {
                val granted = repository.requestNotificationPermission()
                _state.update { it.copy(isNotificationAllowed = granted) }
                if (granted) {
                    repository.registerNotificationDevice()
                        .onError { error ->
                            val message = error.asUiText().asString()
                            _state.update { it.copy(isError = true, message = message) }
                        }
                }
            } else {
                _state.update { it.copy(isNotificationAllowed = false) }
                repository.unregisterNotificationDevice()
                    .onError { error ->
                        val message = error.asUiText().asString()
                        _state.update { it.copy(isError = true, message = message) }
                    }
                repository.openNotificationSettings()
            }
        }
    }

    private fun setBudgetAlert(allowed: Boolean) {
        val previous = _state.value.notificationPreferences
        val updated = previous.copy(budgetAlertEnabled = allowed)
        _state.update {
            it.copy(
                isBudgetAlert = allowed,
                notificationPreferences = updated,
            )
        }
        updateNotificationPreferences(
            updated = updated,
            previous = previous,
        )
    }

    private fun setMealTimeReminder(allowed: Boolean) {
        val previous = _state.value.notificationPreferences
        val updated = previous.copy(mealRemindersEnabled = allowed)
        _state.update {
            it.copy(
                isMealtimeReminder = allowed,
                notificationPreferences = updated,
            )
        }
        updateNotificationPreferences(
            updated = updated,
            previous = previous,
        )
    }

    private fun setMonthlyAnalysisReminder(allowed: Boolean) {
        val previous = _state.value.notificationPreferences
        val updated = previous.copy(monthlyAnalysisEnabled = allowed)
        _state.update {
            it.copy(
                isMonthlyAnalysis = allowed,
                notificationPreferences = updated,
            )
        }
        updateNotificationPreferences(
            updated = updated,
            previous = previous,
        )
    }

    private fun updateNotificationPreferences(
        updated: NotificationPreferences,
        previous: NotificationPreferences,
    ) {
        viewModelScope.launch {
            repository.updateNotificationPreferences(updated)
                .onSuccess { synced ->
                    _state.update {
                        it.copy(
                            isError = false,
                            notificationPreferences = synced,
                            isBudgetAlert = synced.budgetAlertEnabled,
                            isMealtimeReminder = synced.mealRemindersEnabled,
                            isMonthlyAnalysis = synced.monthlyAnalysisEnabled,
                        )
                    }
                }
                .onError { error ->
                    val message = error.asUiText().asString()
                    _state.update {
                        it.copy(
                            isError = true,
                            message = message,
                            notificationPreferences = previous,
                            isBudgetAlert = previous.budgetAlertEnabled,
                            isMealtimeReminder = previous.mealRemindersEnabled,
                            isMonthlyAnalysis = previous.monthlyAnalysisEnabled,
                        )
                    }
                }
        }
    }

    private fun openEditProfileSheet() {
        _state.update {
            it.copy(
                showEditProfileSheet = true,
                editName = it.user?.name.orEmpty(),
                editEmail = it.user?.email.orEmpty(),
            )
        }
    }

    private fun dismissEditProfileSheet() {
        _state.update { it.copy(showEditProfileSheet = false) }
    }

    private fun updateEditName(name: String) {
        _state.update { it.copy(editName = name) }
    }

    private fun updateEditEmail(email: String) {
        _state.update { it.copy(editEmail = email) }
    }

    private fun saveProfile() {
        _state.update { currentState ->
            val updatedUser = currentState.user?.copy(
                name = currentState.editName.trim().ifBlank { currentState.user.name },
                email = currentState.editEmail.trim().ifBlank { currentState.user.email },
            )
            currentState.copy(
                user = updatedUser,
                showEditProfileSheet = false,
            )
        }
    }

    private fun logout() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            repository.logout()
            _state.update { it.copy(isLoading = false, logoutSuccess = true) }
        }
    }

    private fun clearMessage() {
        _state.update { it.copy(message = "", isError = false, isSuccess = false) }
    }

}
