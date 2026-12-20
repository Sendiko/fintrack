package id.my.sendiko.fintrack.onboarding.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import fintrack.composeapp.generated.resources.Res
import fintrack.composeapp.generated.resources.budget_daily_estimate
import fintrack.composeapp.generated.resources.budget_limit_label
import fintrack.composeapp.generated.resources.budget_period_label
import fintrack.composeapp.generated.resources.chose_wallet
import fintrack.composeapp.generated.resources.for_day
import fintrack.composeapp.generated.resources.onboarding_budget_amount_hint
import fintrack.composeapp.generated.resources.onboarding_budget_create_wallet_cta
import fintrack.composeapp.generated.resources.onboarding_budget_no_wallet_desc
import fintrack.composeapp.generated.resources.onboarding_budget_no_wallet_title
import fintrack.composeapp.generated.resources.onboarding_budget_quick_amounts
import fintrack.composeapp.generated.resources.onboarding_budget_subtitle
import fintrack.composeapp.generated.resources.onboarding_budget_title
import fintrack.composeapp.generated.resources.onboarding_optional_badge
import id.my.sendiko.fintrack.budget.core.presentation.util.formatDate
import id.my.sendiko.fintrack.budget.form.presentation.components.BudgetDurationPreset
import id.my.sendiko.fintrack.core.presentation.rupiah.toRupiah
import id.my.sendiko.fintrack.core.presentation.textfields.BaseTextField
import id.my.sendiko.fintrack.core.presentation.theme.aliceBlue
import id.my.sendiko.fintrack.core.presentation.theme.icon
import id.my.sendiko.fintrack.core.presentation.theme.primaryOrange
import id.my.sendiko.fintrack.core.presentation.theme.redError
import id.my.sendiko.fintrack.core.presentation.theme.secondaryBlue
import id.my.sendiko.fintrack.core.presentation.theme.surface
import id.my.sendiko.fintrack.core.presentation.theme.utilityBlack
import id.my.sendiko.fintrack.core.presentation.theme.utilityWhite
import id.my.sendiko.fintrack.onboarding.domain.OnboardingPresets
import id.my.sendiko.fintrack.onboarding.presentation.OnboardingEvent
import id.my.sendiko.fintrack.onboarding.presentation.OnboardingState
import org.jetbrains.compose.resources.stringResource

@Composable
fun BudgetSetupStep(
    state: OnboardingState,
    onEvent: (OnboardingEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = primaryOrange.copy(alpha = 0.14f),
                ) {
                    Text(
                        text = stringResource(Res.string.onboarding_optional_badge),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = primaryOrange,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }
            Text(
                text = stringResource(Res.string.onboarding_budget_title),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = secondaryBlue,
            )
            Text(
                text = stringResource(Res.string.onboarding_budget_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = icon,
            )
        }

        if (state.createdWallets.isEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = aliceBlue,
                border = BorderStroke(1.dp, secondaryBlue.copy(alpha = 0.14f)),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AccountBalanceWallet,
                        contentDescription = null,
                        tint = secondaryBlue,
                        modifier = Modifier.size(36.dp),
                    )
                    Text(
                        text = stringResource(Res.string.onboarding_budget_no_wallet_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = secondaryBlue,
                    )
                    Text(
                        text = stringResource(Res.string.onboarding_budget_no_wallet_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = icon,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedButton(
                        onClick = { onEvent(OnboardingEvent.OnGoToWalletStep) },
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                        border = BorderStroke(1.dp, secondaryBlue),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = secondaryBlue),
                    ) {
                        Text(
                            text = stringResource(Res.string.onboarding_budget_create_wallet_cta),
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
            return
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = stringResource(Res.string.chose_wallet),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = utilityBlack,
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.createdWallets, key = { it.id }) { wallet ->
                    val selected = wallet.id == state.selectedBudgetWalletId
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onEvent(OnboardingEvent.OnBudgetWalletSelected(wallet.id)) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) secondaryBlue else surface,
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        ) {
                            Text(
                                text = wallet.name,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) utilityWhite else secondaryBlue,
                            )
                            Text(
                                text = wallet.amount.toRupiah(),
                                style = MaterialTheme.typography.bodySmall,
                                color = if (selected) utilityWhite.copy(alpha = 0.78f) else icon,
                            )
                        }
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = stringResource(Res.string.budget_period_label),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = utilityBlack,
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(BudgetDurationPreset.entries) { preset ->
                    val selected = state.budgetPreset == preset
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onEvent(OnboardingEvent.OnBudgetDurationPresetSelected(preset)) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) primaryOrange else surface,
                    ) {
                        Text(
                            text = stringResource(preset.labelRes),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) utilityWhite else secondaryBlue,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        )
                    }
                }
            }
            if (state.budgetStartDate.isNotBlank() && state.budgetEndDate.isNotBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CalendarMonth,
                        contentDescription = null,
                        tint = icon,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = stringResource(
                            Res.string.for_day,
                            state.budgetStartDate.formatDate(),
                            state.budgetEndDate.formatDate(),
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = icon,
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = stringResource(Res.string.budget_limit_label),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = utilityBlack,
            )
            BaseTextField(
                modifier = Modifier.fillMaxWidth(),
                value = state.budgetAmount,
                onValueChange = { onEvent(OnboardingEvent.OnBudgetAmountChanged(it)) },
                hint = stringResource(Res.string.onboarding_budget_amount_hint),
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done,
                onImeAction = { focusManager.clearFocus() },
                leadingIcon = {
                    Text(
                        text = "Rp",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = secondaryBlue,
                    )
                },
                supportingText = if (state.budgetAmountValue > 0.0) {
                    state.budgetAmountValue.toRupiah()
                } else {
                    null
                },
            )
            if (!state.budgetError.isNullOrBlank()) {
                Text(
                    text = state.budgetError,
                    style = MaterialTheme.typography.bodySmall,
                    color = redError,
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = stringResource(Res.string.onboarding_budget_quick_amounts),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = icon,
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(OnboardingPresets.quickBudgetAmounts) { amount ->
                    val selected = state.budgetAmount == amount.toString()
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onEvent(OnboardingEvent.OnBudgetQuickAmountSelected(amount)) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) primaryOrange.copy(alpha = 0.14f) else surface,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (selected) primaryOrange else icon.copy(alpha = 0.14f),
                        ),
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                            Text(
                                text = amount.toDouble().toRupiah(),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = if (selected) primaryOrange else secondaryBlue,
                            )
                        }
                    }
                }
            }
        }

        if (state.dailyAllowanceEstimate > 0.0) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = aliceBlue,
                border = BorderStroke(1.dp, secondaryBlue.copy(alpha = 0.14f)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = stringResource(
                            Res.string.budget_daily_estimate,
                            state.dailyAllowanceEstimate.toRupiah(),
                            state.budgetDurationDays,
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = secondaryBlue,
                    )
                }
            }
        }
    }
}
