package id.my.sendiko.fintrack.profile.presentation.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.AttachMoney
import androidx.compose.material.icons.outlined.Fastfood
import androidx.compose.material.icons.outlined.FoodBank
import androidx.compose.material.icons.outlined.Money
import androidx.compose.material.icons.outlined.MoneyOff
import androidx.compose.material.icons.outlined.MoneyOffCsred
import androidx.compose.material.icons.outlined.NoMeals
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.SetMeal
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import fintrack.composeapp.generated.resources.Res
import fintrack.composeapp.generated.resources.budget_limit_alerts_subtitle
import fintrack.composeapp.generated.resources.budget_limit_alerts_title
import fintrack.composeapp.generated.resources.meal_time_reminder_subtitle
import fintrack.composeapp.generated.resources.meal_time_reminder_title
import fintrack.composeapp.generated.resources.monthly_analysis_reminder_subtitle
import fintrack.composeapp.generated.resources.monthly_analysis_reminder_title
import fintrack.composeapp.generated.resources.notification_permission_subtitle
import fintrack.composeapp.generated.resources.notification_permission_title
import fintrack.composeapp.generated.resources.notifications_section
import id.my.sendiko.fintrack.core.presentation.theme.FinTrackTheme
import org.jetbrains.compose.resources.stringResource

@Composable
fun NotificationPreferencesSection(
    modifier: Modifier = Modifier,
    isNotificationAllowed: Boolean,
    isBudgetAlert: Boolean,
    isMealtimeReminder: Boolean,
    isMonthlyAnalysis: Boolean,
    onNotificationPermissionChanged: (Boolean) -> Unit,
    onBudgetAlertChanged: (Boolean) -> Unit,
    onMealTimeReminderChanged: (Boolean) -> Unit,
    onMonthlyAnalysisChanged: (Boolean) -> Unit,
) {
    ProfileSectionCard(
        modifier = modifier,
        title = stringResource(Res.string.notifications_section),
    ) {
        ProfileToggleItem(
            leadingIcon = Icons.Outlined.NotificationsActive,
            title = stringResource(Res.string.notification_permission_title),
            subtitle = stringResource(Res.string.notification_permission_subtitle),
            checked = isNotificationAllowed,
            onCheckedChange = onNotificationPermissionChanged,
        )
        ProfileToggleItem(
            leadingIcon = Icons.Outlined.Money,
            title = stringResource(Res.string.budget_limit_alerts_title),
            subtitle = stringResource(Res.string.budget_limit_alerts_subtitle),
            checked = isBudgetAlert,
            onCheckedChange = onBudgetAlertChanged,
        )
        ProfileToggleItem(
            leadingIcon = Icons.Outlined.Fastfood,
            title = stringResource(Res.string.meal_time_reminder_title),
            subtitle = stringResource(Res.string.meal_time_reminder_subtitle),
            checked = isMealtimeReminder,
            onCheckedChange = onMealTimeReminderChanged,
        )
        ProfileToggleItem(
            leadingIcon = Icons.Outlined.Analytics,
            title = stringResource(Res.string.monthly_analysis_reminder_title),
            subtitle = stringResource(Res.string.monthly_analysis_reminder_subtitle),
            checked = isMonthlyAnalysis,
            onCheckedChange = onMonthlyAnalysisChanged,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun NotificationPreferencesSectionPrev() {
    FinTrackTheme {
        NotificationPreferencesSection(
            modifier = Modifier.padding(16.dp),
            isNotificationAllowed = true,
            isBudgetAlert = true,
            isMealtimeReminder = true,
            isMonthlyAnalysis = true,
            onNotificationPermissionChanged = {},
            onBudgetAlertChanged = {},
            onMealTimeReminderChanged = {},
            onMonthlyAnalysisChanged = {},
        )
    }
}
