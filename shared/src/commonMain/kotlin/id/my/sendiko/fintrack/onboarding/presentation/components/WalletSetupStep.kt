package id.my.sendiko.fintrack.onboarding.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Smartphone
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
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import fintrack.composeapp.generated.resources.Res
import fintrack.composeapp.generated.resources.initial_balance
import fintrack.composeapp.generated.resources.onboarding_wallet_add_another
import fintrack.composeapp.generated.resources.onboarding_wallet_add_button
import fintrack.composeapp.generated.resources.onboarding_wallet_added_title
import fintrack.composeapp.generated.resources.onboarding_wallet_preset_bank
import fintrack.composeapp.generated.resources.onboarding_wallet_preset_cash
import fintrack.composeapp.generated.resources.onboarding_wallet_preset_ewallet
import fintrack.composeapp.generated.resources.onboarding_wallet_quick_pick
import fintrack.composeapp.generated.resources.onboarding_wallet_subtitle
import fintrack.composeapp.generated.resources.onboarding_wallet_title
import fintrack.composeapp.generated.resources.wallet_name_hint
import fintrack.composeapp.generated.resources.wallet_name_label
import fintrack.composeapp.generated.resources.wallet_purpose_hint
import fintrack.composeapp.generated.resources.wallet_purpose_label
import fintrack.composeapp.generated.resources.wallet_type_label
import id.my.sendiko.fintrack.core.presentation.rupiah.toRupiah
import id.my.sendiko.fintrack.core.presentation.textfields.BaseTextField
import id.my.sendiko.fintrack.core.presentation.theme.aliceBlue
import id.my.sendiko.fintrack.core.presentation.theme.greenApproved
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
import id.my.sendiko.fintrack.wallet.core.domain.Wallet
import id.my.sendiko.fintrack.wallet.core.domain.WalletType
import org.jetbrains.compose.resources.stringResource

@Composable
fun WalletSetupStep(
    state: OnboardingState,
    onEvent: (OnboardingEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current
    val balancePreview = state.walletBalance.toDoubleOrNull()

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = stringResource(Res.string.onboarding_wallet_title),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = secondaryBlue,
            )
            Text(
                text = stringResource(Res.string.onboarding_wallet_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = icon,
            )
        }

        if (state.createdWallets.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(Res.string.onboarding_wallet_added_title, state.createdWallets.size),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = secondaryBlue,
                )
                state.createdWallets.forEach { wallet ->
                    SavedWalletRow(wallet = wallet)
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = if (state.createdWallets.isEmpty()) {
                    stringResource(Res.string.onboarding_wallet_quick_pick)
                } else {
                    stringResource(Res.string.onboarding_wallet_add_another)
                },
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = secondaryBlue,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OnboardingPresets.walletQuickPresets.forEach { preset ->
                    val isSelected = state.walletType == preset.type &&
                        state.walletName.equals(preset.defaultName, ignoreCase = true)
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onEvent(OnboardingEvent.OnWalletQuickPresetSelected(preset)) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) primaryOrange.copy(alpha = 0.14f) else surface,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isSelected) primaryOrange else icon.copy(alpha = 0.14f),
                        ),
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                imageVector = walletTypeIcon(preset.type),
                                contentDescription = null,
                                tint = if (isSelected) primaryOrange else secondaryBlue,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = preset.label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isSelected) primaryOrange else secondaryBlue,
                            )
                        }
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(Res.string.wallet_name_label),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = utilityBlack,
                )
                BaseTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = state.walletName,
                    onValueChange = { onEvent(OnboardingEvent.OnWalletNameChanged(it)) },
                    hint = stringResource(Res.string.wallet_name_hint),
                    imeAction = ImeAction.Next,
                    onImeAction = { focusManager.moveFocus(FocusDirection.Down) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.AccountBalanceWallet,
                            contentDescription = null,
                        )
                    },
                )
                if (!state.walletNameError.isNullOrBlank()) {
                    Text(
                        text = state.walletNameError,
                        style = MaterialTheme.typography.bodySmall,
                        color = redError,
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(Res.string.wallet_type_label),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = utilityBlack,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    WalletType.entries.forEach { type ->
                        val selected = state.walletType == type
                        val label = when (type) {
                            WalletType.CASH -> stringResource(Res.string.onboarding_wallet_preset_cash)
                            WalletType.CARD -> stringResource(Res.string.onboarding_wallet_preset_bank)
                            WalletType.E_MONEY -> stringResource(Res.string.onboarding_wallet_preset_ewallet)
                        }
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onEvent(OnboardingEvent.OnWalletTypeChanged(type)) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) secondaryBlue else surface,
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (selected) utilityWhite else secondaryBlue,
                                )
                            }
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(Res.string.wallet_purpose_label),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = utilityBlack,
                )
                BaseTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = state.walletPurpose,
                    onValueChange = { onEvent(OnboardingEvent.OnWalletPurposeChanged(it)) },
                    hint = stringResource(Res.string.wallet_purpose_hint),
                    imeAction = ImeAction.Next,
                    onImeAction = { focusManager.moveFocus(FocusDirection.Down) },
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(Res.string.initial_balance),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = utilityBlack,
                )
                BaseTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = state.walletBalance,
                    onValueChange = { onEvent(OnboardingEvent.OnWalletBalanceChanged(it)) },
                    hint = "0",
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
                    supportingText = if (balancePreview != null && balancePreview > 0.0) {
                        balancePreview.toRupiah()
                    } else {
                        null
                    },
                )
            }

            if (state.walletName.isNotBlank()) {
                OutlinedButton(
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !state.isLoading,
                    onClick = { onEvent(OnboardingEvent.OnAddWallet) },
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(vertical = 12.dp),
                    border = BorderStroke(1.dp, secondaryBlue.copy(alpha = 0.35f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = secondaryBlue,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(Res.string.onboarding_wallet_add_button),
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun SavedWalletRow(
    wallet: Wallet,
) {
    val type = WalletType.fromRaw(wallet.type)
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
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(secondaryBlue.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = walletTypeIcon(type),
                    contentDescription = null,
                    tint = secondaryBlue,
                    modifier = Modifier.size(18.dp),
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = wallet.name,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = secondaryBlue,
                )
                Text(
                    text = wallet.amount.toRupiah(),
                    style = MaterialTheme.typography.bodySmall,
                    color = icon,
                )
            }
            Icon(
                imageVector = Icons.Outlined.CheckCircle,
                contentDescription = null,
                tint = greenApproved,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

private fun walletTypeIcon(type: WalletType) = when (type) {
    WalletType.CASH -> Icons.Outlined.Payments
    WalletType.CARD -> Icons.Outlined.AccountBalance
    WalletType.E_MONEY -> Icons.Outlined.Smartphone
}
