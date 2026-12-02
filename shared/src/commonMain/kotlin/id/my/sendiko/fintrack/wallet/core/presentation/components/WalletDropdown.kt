package id.my.sendiko.fintrack.wallet.core.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.UnfoldMore
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fintrack.composeapp.generated.resources.Res
import fintrack.composeapp.generated.resources.available_balance
import fintrack.composeapp.generated.resources.choose_wallet_hint
import fintrack.composeapp.generated.resources.choose_wallet_label
import fintrack.composeapp.generated.resources.empty_wallet
import id.my.sendiko.fintrack.core.presentation.rupiah.toRupiah
import id.my.sendiko.fintrack.core.presentation.theme.FinTrackTheme
import id.my.sendiko.fintrack.core.presentation.theme.greenApproved
import id.my.sendiko.fintrack.core.presentation.theme.icon
import id.my.sendiko.fintrack.core.presentation.theme.primaryOrange
import id.my.sendiko.fintrack.core.presentation.theme.secondaryBlue
import id.my.sendiko.fintrack.core.presentation.theme.surface
import id.my.sendiko.fintrack.core.presentation.theme.utilityBlack
import id.my.sendiko.fintrack.wallet.core.domain.Wallet
import id.my.sendiko.fintrack.wallet.core.domain.WalletType
import id.my.sendiko.fintrack.wallet.core.domain.WalletType.CARD
import id.my.sendiko.fintrack.wallet.core.domain.WalletType.CASH
import id.my.sendiko.fintrack.wallet.core.domain.WalletType.E_MONEY
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletDropdown(
    modifier: Modifier = Modifier,
    wallet: Wallet?,
    wallets: List<Wallet>,
    onWalletSelected: (Wallet) -> Unit,
) {
    var expanded by rememberSaveable { mutableStateOf(value = false) }

    ExposedDropdownMenuBox(
        modifier = modifier,
        expanded = expanded,
        onExpandedChange = { expanded = it },
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White,
            ),
            border = BorderStroke(1.dp, Color(0xFFF1F5F9)),
        ) {
            WalletItemContent(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                wallet = wallet,
                trailingContent = {
                    Icon(
                        imageVector = Icons.Rounded.UnfoldMore,
                        contentDescription = null,
                        tint = icon,
                        modifier = Modifier.size(22.dp),
                    )
                },
            )
        }

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = Color.White,
            shape = RoundedCornerShape(20.dp),
        ) {
            if (wallets.isEmpty()) {
                DropdownMenuItem(
                    text = {
                        Text(
                            text = stringResource(Res.string.empty_wallet),
                            style = MaterialTheme.typography.bodyMedium,
                            color = icon,
                        )
                    },
                    onClick = { expanded = false },
                    enabled = false,
                )
            } else {
                wallets.forEach { item ->
                    val isSelected = item.id == wallet?.id
                    DropdownMenuItem(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        text = {
                            WalletItemContent(
                                modifier = Modifier.fillMaxWidth(),
                                wallet = item,
                                trailingContent = if (isSelected) {
                                    {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = item.toWalletType().accentColor(),
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                } else {
                                    null
                                },
                            )
                        },
                        onClick = {
                            onWalletSelected(item)
                            expanded = false
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun WalletItemContent(
    modifier: Modifier = Modifier,
    wallet: Wallet?,
    trailingContent: (@Composable () -> Unit)? = null,
) {
    val walletType = wallet?.toWalletType()
    val iconVector = walletType?.icon() ?: Icons.Rounded.AccountBalanceWallet
    val iconColor = walletType?.accentColor() ?: icon
    val iconBackground = if (walletType != null) {
        iconColor.copy(alpha = 0.14f)
    } else {
        surface
    }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(
                    color = iconBackground,
                    shape = RoundedCornerShape(14.dp),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = iconVector,
                contentDescription = wallet?.name ?: stringResource(Res.string.choose_wallet_label),
                tint = iconColor,
                modifier = Modifier.size(24.dp),
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = wallet?.name ?: stringResource(Res.string.choose_wallet_label),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = utilityBlack,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = if (wallet != null) {
                    stringResource(Res.string.available_balance, wallet.amount.toRupiah())
                } else {
                    stringResource(Res.string.choose_wallet_hint)
                },
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 13.sp,
                    color = icon,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        if (trailingContent != null) {
            Spacer(modifier = Modifier.width(12.dp))
            trailingContent()
        }
    }
}

private fun Wallet.toWalletType(): WalletType {
    return WalletType.entries.find {
        it.name.equals(type, ignoreCase = true) ||
            it.name.replace("_", "-").equals(type, ignoreCase = true)
    } ?: CARD
}

private fun WalletType.icon(): ImageVector = when (this) {
    CARD -> Icons.Rounded.CreditCard
    E_MONEY -> Icons.Rounded.AccountBalanceWallet
    CASH -> Icons.Rounded.Payments
}

private fun WalletType.accentColor(): Color = when (this) {
    CARD -> secondaryBlue
    E_MONEY -> primaryOrange
    CASH -> greenApproved
}

@Preview
@Composable
private fun WalletDropdownPreview() {
    val sampleWallets = listOf(
        Wallet(
            id = "1",
            name = "GoPay Wallet",
            purpose = "Daily",
            type = E_MONEY.name,
            amount = 4_200_000.0,
            number = "08123456789",
        ),
        Wallet(
            id = "2",
            name = "Main Jago",
            purpose = "Spending",
            type = CARD.name,
            amount = 12_000_000.0,
            number = "707022680004",
        ),
        Wallet(
            id = "3",
            name = "Cash",
            purpose = "Pocket",
            type = CASH.name,
            amount = 500_000.0,
            number = "",
        ),
    )

    FinTrackTheme {
        Column(
            modifier = Modifier
                .background(Color(0xFFF8FAFC))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            sampleWallets.forEach { sample ->
                WalletDropdown(
                    wallet = sample,
                    wallets = sampleWallets,
                    onWalletSelected = {},
                )
            }
        }
    }
}
