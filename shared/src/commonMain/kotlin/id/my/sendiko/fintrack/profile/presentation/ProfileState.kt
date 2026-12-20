package id.my.sendiko.fintrack.profile.presentation

import id.my.sendiko.fintrack.core.notification.domain.model.NotificationPreferences
import id.my.sendiko.fintrack.profile.domain.model.UserWithCategoriesWallets

data class ProfileState(
    val isSuccess: Boolean = false,
    val isError: Boolean = false,
    val isLoading: Boolean = false,
    val isUploadingPhoto: Boolean = false,
    val isUpdatingSocialLink: Boolean = false,
    val showPhotoActionSheet: Boolean = false,
    val showUnlinkGoogleDialog: Boolean = false,
    val message: String = "",
    val user: UserWithCategoriesWallets? = null,
    val isNotificationAllowed: Boolean = false,
    val isBudgetAlert: Boolean = false,
    val isMealtimeReminder: Boolean = false,
    val isMonthlyAnalysis: Boolean = false,
    val notificationPreferences: NotificationPreferences = NotificationPreferences(),
    val showEditProfileSheet: Boolean = false,
    val editName: String = "",
    val editEmail: String = "",
    val logoutSuccess: Boolean = false,
) {
    val usernameHandle: String
        get() = user?.name
            ?.trim()
            ?.lowercase()
            ?.replace(Regex("\\s+"), "")
            ?.takeIf { it.isNotEmpty() }
            ?.let { "@$it" }
            .orEmpty()

    val totalNetWorth: Double
        get() = user?.wallets?.sumOf { it.amount } ?: 0.0

    val activeWalletsCount: Int
        get() = user?.wallets?.size ?: 0

    val activeCategoriesCount: Int
        get() = user?.categories?.size ?: 0

    val activeBudgetsCount: Int
        get() = user?.budgets?.size ?: 0
}
