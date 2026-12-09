package id.my.sendiko.fintrack.profile.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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

class ProfileViewModel(
    private val repository: ProfileRepository,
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

            val userId = repository.getUserId().first()
            if (userId.isNotBlank()) {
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
