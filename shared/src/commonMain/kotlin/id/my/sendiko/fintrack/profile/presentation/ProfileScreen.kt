package id.my.sendiko.fintrack.profile.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import fintrack.composeapp.generated.resources.Res
import fintrack.composeapp.generated.resources.cancel
import fintrack.composeapp.generated.resources.google_unlink_action
import fintrack.composeapp.generated.resources.unlink_google_dialog_message
import fintrack.composeapp.generated.resources.unlink_google_dialog_title
import id.my.sendiko.fintrack.core.navigation.ChangePasswordDestination
import id.my.sendiko.fintrack.core.navigation.DashboardDestination
import id.my.sendiko.fintrack.core.navigation.ListBudgetDestination
import id.my.sendiko.fintrack.core.navigation.ListCategoryDestination
import id.my.sendiko.fintrack.core.navigation.ListWalletDestination
import id.my.sendiko.fintrack.core.navigation.SplashDestination
import id.my.sendiko.fintrack.core.presentation.NotificationBox
import id.my.sendiko.fintrack.core.presentation.theme.FinTrackTheme
import id.my.sendiko.fintrack.core.presentation.theme.redError
import id.my.sendiko.fintrack.core.presentation.theme.secondaryBlue
import id.my.sendiko.fintrack.core.presentation.theme.utilityWhite
import id.my.sendiko.fintrack.profile.domain.model.UserWithCategoriesWallets
import id.my.sendiko.fintrack.profile.presentation.components.ConnectedAccountsSection
import id.my.sendiko.fintrack.profile.presentation.components.EditProfileBottomSheet
import id.my.sendiko.fintrack.profile.presentation.components.FinancePreferencesSection
import id.my.sendiko.fintrack.profile.presentation.components.NotificationPreferencesSection
import id.my.sendiko.fintrack.profile.presentation.components.ProfileLogoutButton
import id.my.sendiko.fintrack.profile.presentation.components.ProfilePhotoActionSheet
import id.my.sendiko.fintrack.profile.presentation.components.ProfileTopBar
import id.my.sendiko.fintrack.profile.presentation.components.ProfileUserCard
import id.my.sendiko.fintrack.wallet.core.domain.Wallet
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Duration.Companion.seconds

@Composable
fun ProfileScreen(
    state: ProfileState,
    onEvent: (ProfileEvent) -> Unit,
    onNavigate: (Any) -> Unit,
) {
    LaunchedEffect(Unit) {
        onEvent(ProfileEvent.OnLoadData)
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        onEvent(ProfileEvent.OnSyncNotificationPermission)
    }

    LaunchedEffect(state.message) {
        if (state.message.isNotBlank()) {
            delay(2.seconds)
            onEvent(ProfileEvent.ClearMessage)
        }
    }

    LaunchedEffect(state.logoutSuccess) {
        if (state.logoutSuccess) {
            onNavigate(SplashDestination)
        }
    }

    if (state.showPhotoActionSheet) {
        ProfilePhotoActionSheet(
            hasPhoto = !state.user?.profilePhotoUrl.isNullOrBlank(),
            onChoosePhoto = { onEvent(ProfileEvent.OnChooseProfilePhoto) },
            onRemovePhoto = { onEvent(ProfileEvent.OnRemoveProfilePhoto) },
            onDismiss = { onEvent(ProfileEvent.OnDismissPhotoActionSheet) },
        )
    }

    if (state.showUnlinkGoogleDialog) {
        AlertDialog(
            onDismissRequest = { onEvent(ProfileEvent.OnDismissUnlinkGoogleDialog) },
            containerColor = utilityWhite,
            title = {
                Text(
                    text = stringResource(Res.string.unlink_google_dialog_title),
                    fontWeight = FontWeight.Bold,
                )
            },
            text = {
                Text(text = stringResource(Res.string.unlink_google_dialog_message))
            },
            confirmButton = {
                TextButton(
                    onClick = { onEvent(ProfileEvent.OnConfirmUnlinkGoogleAccount) },
                ) {
                    Text(
                        text = stringResource(Res.string.google_unlink_action),
                        color = redError,
                        fontWeight = FontWeight.Bold,
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { onEvent(ProfileEvent.OnDismissUnlinkGoogleDialog) },
                ) {
                    Text(
                        text = stringResource(Res.string.cancel),
                        color = secondaryBlue,
                    )
                }
            },
        )
    }

    if (state.showEditProfileSheet) {
        EditProfileBottomSheet(
            name = state.editName,
            email = state.editEmail,
            profilePhotoUrl = state.user?.profilePhotoUrl,
            isUploadingPhoto = state.isUploadingPhoto,
            onChangePhotoClick = { onEvent(ProfileEvent.OnChooseProfilePhoto) },
            onRemovePhotoClick = { onEvent(ProfileEvent.OnRemoveProfilePhoto) },
            onNameChange = { onEvent(ProfileEvent.OnEditNameChanged(it)) },
            onEmailChange = { onEvent(ProfileEvent.OnEditEmailChanged(it)) },
            onSaveClick = { onEvent(ProfileEvent.OnSaveProfile) },
            onDismiss = { onEvent(ProfileEvent.OnDismissEditProfileSheet) },
        )
    }

    NotificationBox(
        message = state.message,
        isLoading = state.isLoading || state.isUpdatingSocialLink,
    ) {
        PullToRefreshBox(
            isRefreshing = state.isLoading,
            onRefresh = { onEvent(ProfileEvent.OnLoadData) },
        ) {
            Scaffold(
                containerColor = utilityWhite,
                topBar = {
                    ProfileTopBar(
                        onBackClick = { onNavigate(DashboardDestination) },
                        onEditClick = { onEvent(ProfileEvent.OnOpenEditProfileSheet) },
                    )
                },
            ) { innerPadding ->
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(
                        horizontal = 16.dp,
                        vertical = 12.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    item {
                        ProfileUserCard(
                            name = state.user?.name.orEmpty(),
                            usernameHandle = state.usernameHandle,
                            email = state.user?.email.orEmpty(),
                            totalNetWorth = state.totalNetWorth,
                            activeWalletsCount = state.activeWalletsCount,
                            profilePhotoUrl = state.user?.profilePhotoUrl,
                            isUploadingPhoto = state.isUploadingPhoto,
                            onAvatarClick = { onEvent(ProfileEvent.OnOpenPhotoActionSheet) },
                        )
                    }

                    item {
                        ConnectedAccountsSection(
                            firebaseLinked = state.user?.firebaseLinked ?: false,
                            hasPassword = state.user?.hasPassword ?: true,
                            linkedProviders = state.user?.linkedProviders.orEmpty(),
                            isBusy = state.isUpdatingSocialLink,
                            onLinkGoogleClick = { onEvent(ProfileEvent.OnLinkGoogleAccount) },
                            onUnlinkGoogleClick = { onEvent(ProfileEvent.OnRequestUnlinkGoogleAccount) },
                            onSetPasswordClick = { onNavigate(ChangePasswordDestination) },
                        )
                    }

                    item {
                        FinancePreferencesSection(
                            activeCategoriesCount = state.activeCategoriesCount,
                            activeWalletsCount = state.activeWalletsCount,
                            activeBudgetsCount = state.activeBudgetsCount,
                            onManageCategoriesClick = { onNavigate(ListCategoryDestination) },
                            onManageWalletsClick = { onNavigate(ListWalletDestination) },
                            onManageBudgetsClick = { onNavigate(ListBudgetDestination) },
                        )
                    }

                    item {
                        NotificationPreferencesSection(
                            isNotificationAllowed = state.isNotificationAllowed,
                            isBudgetAlert = state.isBudgetAlert,
                            isMealtimeReminder = state.isMealtimeReminder,
                            isMonthlyAnalysis = state.isMonthlyAnalysis,
                            onNotificationPermissionChanged = {
                                onEvent(ProfileEvent.SetNotificationPermission(it))
                            },
                            onBudgetAlertChanged = {
                                onEvent(ProfileEvent.SetBudgetAlert(it))
                            },
                            onMealTimeReminderChanged = {
                                onEvent(ProfileEvent.SetMealTimeReminder(it))
                            },
                            onMonthlyAnalysisChanged = {
                                onEvent(ProfileEvent.SetMonthlyAnalysisReminder(it))
                            },
                        )
                    }

                    item {
                        ProfileLogoutButton(
                            onClick = { onEvent(ProfileEvent.OnLogout) },
                        )
                    }
                }
            }
        }
    }
}

@Preview
@Composable
fun ProfileScreenPrev() {
    FinTrackTheme {
        ProfileScreen(
            state = ProfileState(
                user = UserWithCategoriesWallets(
                    userId = "1",
                    name = "Alex Morgan",
                    email = "alex.morgan@fintrack.id",
                    wallets = listOf(
                        Wallet(
                            id = "1",
                            name = "BCA",
                            type = "BANK",
                            purpose = "Savings",
                            number = "1234",
                            amount = 10_000_000.0,
                        ),
                    ),
                    categories = emptyList(),
                    budgets = emptyList(),
                ),
                isNotificationAllowed = true,
                isBudgetAlert = true,
                isMealtimeReminder = true,
                isMonthlyAnalysis = true,
            ),
            onEvent = {},
            onNavigate = {},
        )
    }
}
