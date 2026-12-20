package id.my.sendiko.fintrack.profile.presentation

sealed interface ProfileEvent {
    data object OnLoadData : ProfileEvent
    data object OnSyncNotificationPermission : ProfileEvent
    data class SetNotificationPermission(val allowed: Boolean) : ProfileEvent
    data class SetBudgetAlert(val allowed: Boolean) : ProfileEvent
    data class SetMealTimeReminder(val allowed: Boolean) : ProfileEvent
    data class SetMonthlyAnalysisReminder(val allowed: Boolean) : ProfileEvent
    data object OnOpenPhotoActionSheet : ProfileEvent
    data object OnDismissPhotoActionSheet : ProfileEvent
    data object OnChooseProfilePhoto : ProfileEvent
    data object OnRemoveProfilePhoto : ProfileEvent
    data object OnLinkGoogleAccount : ProfileEvent
    data object OnRequestUnlinkGoogleAccount : ProfileEvent
    data object OnDismissUnlinkGoogleDialog : ProfileEvent
    data object OnConfirmUnlinkGoogleAccount : ProfileEvent
    data object OnOpenEditProfileSheet : ProfileEvent
    data object OnDismissEditProfileSheet : ProfileEvent
    data class OnEditNameChanged(val name: String) : ProfileEvent
    data class OnEditEmailChanged(val email: String) : ProfileEvent
    data object OnSaveProfile : ProfileEvent
    data object OnLogout : ProfileEvent
    data object ClearMessage : ProfileEvent
}
