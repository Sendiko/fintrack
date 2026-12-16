package id.my.sendiko.fintrack.wallet.list.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import fintrack.composeapp.generated.resources.wallet_action_copy_number
import fintrack.composeapp.generated.resources.wallet_action_delete
import fintrack.composeapp.generated.resources.wallet_action_edit
import fintrack.composeapp.generated.resources.wallet_options_desc
import id.my.sendiko.fintrack.core.presentation.rememberClipboardCopy
import id.my.sendiko.fintrack.core.presentation.rupiah.toRupiah
import id.my.sendiko.fintrack.core.presentation.theme.FinTrackTheme
import id.my.sendiko.fintrack.core.presentation.theme.greenApproved
import id.my.sendiko.fintrack.core.presentation.theme.icon
import id.my.sendiko.fintrack.core.presentation.theme.primaryOrange
import id.my.sendiko.fintrack.core.presentation.theme.redError
import id.my.sendiko.fintrack.core.presentation.theme.surface
import id.my.sendiko.fintrack.core.presentation.theme.utilityBlack
import id.my.sendiko.fintrack.core.presentation.theme.utilityWhite
import id.my.sendiko.fintrack.wallet.core.domain.Wallet
import id.my.sendiko.fintrack.wallet.core.domain.WalletType
import id.my.sendiko.fintrack.wallet.core.domain.WalletType.CARD
import id.my.sendiko.fintrack.wallet.core.domain.WalletType.CASH
import id.my.sendiko.fintrack.wallet.core.domain.WalletType.E_MONEY
import org.jetbrains.compose.resources.stringResource

@Composable
fun EditableWalletCard(
    wallet: Wallet,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    onCopyNumber: (String) -> Unit = {},
) {
    val copyToClipboard = rememberClipboardCopy()
    var menuExpanded by remember { mutableStateOf(value = false) }

    val walletType = wallet.toWalletType()
    val hasNumber = wallet.number.isNotBlank()
    val maskedNumber = remember(wallet.number, walletType) {
        formatMaskedWalletNumber(
            number = wallet.number,
            walletType = walletType,
        )
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = surface,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, top = 14.dp, bottom = 14.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        color = walletType.badgeColor(),
                        shape = RoundedCornerShape(14.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = walletType.badgeIcon(),
                    contentDescription = wallet.name,
                    tint = utilityWhite,
                    modifier = Modifier.size(24.dp),
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = wallet.name,
                        modifier = Modifier.weight(1f, fill = false),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = utilityBlack,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (maskedNumber.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = maskedNumber,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Normal,
                                color = icon,
                            ),
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = wallet.amount.toRupiah(),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = utilityBlack,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(modifier = Modifier.width(4.dp))

            Box {
                IconButton(
                    onClick = { menuExpanded = true },
                ) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = stringResource(Res.string.wallet_options_desc),
                        tint = icon,
                        modifier = Modifier.size(20.dp),
                    )
                }

                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    containerColor = Color.White,
                    shape = RoundedCornerShape(16.dp),
                ) {
                    DropdownMenuItem(
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = null,
                                tint = icon,
                                modifier = Modifier.size(18.dp),
                            )
                        },
                        text = {
                            Text(
                                text = stringResource(Res.string.wallet_action_edit),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Medium,
                                    color = utilityBlack,
                                ),
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onEdit()
                        },
                    )

                    if (hasNumber) {
                        DropdownMenuItem(
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.ContentCopy,
                                    contentDescription = null,
                                    tint = icon,
                                    modifier = Modifier.size(18.dp),
                                )
                            },
                            text = {
                                Text(
                                    text = stringResource(Res.string.wallet_action_copy_number),
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Medium,
                                        color = utilityBlack,
                                    ),
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                copyToClipboard(wallet.number)
                                onCopyNumber(wallet.number)
                            },
                        )
                    }

                    DropdownMenuItem(
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Delete,
                                contentDescription = null,
                                tint = redError,
                                modifier = Modifier.size(18.dp),
                            )
                        },
                        text = {
                            Text(
                                text = stringResource(Res.string.wallet_action_delete),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Medium,
                                    color = redError,
                                ),
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onDelete()
                        },
                    )
                }
            }
        }
    }
}

private fun Wallet.toWalletType(): WalletType {
    return WalletType.entries.find {
        it.name.equals(type, ignoreCase = true) ||
            it.name.replace("_", "-").equals(type, ignoreCase = true)
    } ?: CARD
}

private fun WalletType.badgeIcon(): ImageVector = when (this) {
    CARD -> Icons.Outlined.CreditCard
    E_MONEY -> Icons.Outlined.AccountBalanceWallet
    CASH -> Icons.Outlined.Payments
}

private fun WalletType.badgeColor(): Color = when (this) {
    CARD -> icon
    E_MONEY -> primaryOrange
    CASH -> greenApproved
}

private fun formatMaskedWalletNumber(
    number: String,
    walletType: WalletType,
): String {
    val trimmed = number.trim()
    if (trimmed.isEmpty()) return ""

    val digits = trimmed.filter { it.isDigit() }
    return when (walletType) {
        E_MONEY -> {
            val localDigits = when {
                digits.startsWith("0") && (digits.length >= 9) -> digits.drop(1)
                digits.startsWith("62") && (digits.length >= 10) -> digits.drop(2)
                else -> null
            }
            if (localDigits != null) {
                "+62 ${localDigits.take(3)}-••••-${localDigits.takeLast(4)}"
            } else if (digits.length >= 4) {
                "•••• ${digits.takeLast(4)}"
            } else {
                trimmed
            }
        }
        CARD, CASH -> {
            if (digits.length >= 4) {
                "•••• ${digits.takeLast(4)}"
            } else {
                trimmed
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun EditableWalletCardPreview() {
    FinTrackTheme {
        Column(
            modifier = Modifier
                .background(utilityWhite)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            EditableWalletCard(
                wallet = Wallet(
                    id = "1",
                    name = "Bank Mandiri",
                    purpose = "Savings",
                    type = CARD.name,
                    amount = 2_000_000.0,
                    number = "4152881299004152",
                ),
                onEdit = {},
                onDelete = {},
            )
            EditableWalletCard(
                wallet = Wallet(
                    id = "2",
                    name = "OVO Cash",
                    purpose = "Daily",
                    type = E_MONEY.name,
                    amount = 350_000.0,
                    number = "081234569921",
                ),
                onEdit = {},
                onDelete = {},
            )
            EditableWalletCard(
                wallet = Wallet(
                    id = "3",
                    name = "Pocket Cash",
                    purpose = "Cash",
                    type = CASH.name,
                    amount = 400_000.0,
                    number = "",
                ),
                onEdit = {},
                onDelete = {},
            )
        }
    }
}
