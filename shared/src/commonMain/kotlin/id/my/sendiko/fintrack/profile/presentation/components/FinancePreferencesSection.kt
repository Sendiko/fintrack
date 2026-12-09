package id.my.sendiko.fintrack.profile.presentation.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import fintrack.composeapp.generated.resources.Res
import fintrack.composeapp.generated.resources.active_budgets_count
import fintrack.composeapp.generated.resources.active_categories_count
import fintrack.composeapp.generated.resources.active_wallets_subtitle
import fintrack.composeapp.generated.resources.finance_preferences
import fintrack.composeapp.generated.resources.manage_budgets
import fintrack.composeapp.generated.resources.manage_categories
import fintrack.composeapp.generated.resources.manage_wallets
import id.my.sendiko.fintrack.core.presentation.theme.FinTrackTheme
import org.jetbrains.compose.resources.stringResource

@Composable
fun FinancePreferencesSection(
    modifier: Modifier = Modifier,
    activeCategoriesCount: Int,
    activeWalletsCount: Int,
    activeBudgetsCount: Int,
    onManageCategoriesClick: () -> Unit,
    onManageWalletsClick: () -> Unit,
    onManageBudgetsClick: () -> Unit,
) {
    ProfileSectionCard(
        modifier = modifier,
        title = stringResource(Res.string.finance_preferences),
    ) {
        ProfileNavigationItem(
            leadingIcon = Icons.Outlined.Category,
            title = stringResource(Res.string.manage_categories),
            subtitle = stringResource(Res.string.active_categories_count, activeCategoriesCount),
            onClick = onManageCategoriesClick,
        )
        ProfileNavigationItem(
            leadingIcon = Icons.Outlined.AccountBalanceWallet,
            title = stringResource(Res.string.manage_wallets),
            subtitle = stringResource(Res.string.active_wallets_subtitle, activeWalletsCount),
            onClick = onManageWalletsClick,
        )
        ProfileNavigationItem(
            leadingIcon = Icons.Outlined.PieChart,
            title = stringResource(Res.string.manage_budgets),
            subtitle = stringResource(Res.string.active_budgets_count, activeBudgetsCount),
            onClick = onManageBudgetsClick,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun FinancePreferencesSectionPrev() {
    FinTrackTheme {
        FinancePreferencesSection(
            modifier = Modifier.padding(16.dp),
            activeCategoriesCount = 12,
            activeWalletsCount = 12,
            activeBudgetsCount = 12,
            onManageCategoriesClick = {},
            onManageWalletsClick = {},
            onManageBudgetsClick = {},
        )
    }
}
