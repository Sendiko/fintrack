package id.my.sendiko.fintrack.transaction.list.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import fintrack.composeapp.generated.resources.Res
import fintrack.composeapp.generated.resources.all_wallets_filter
import id.my.sendiko.fintrack.core.presentation.theme.FinTrackTheme
import id.my.sendiko.fintrack.core.presentation.theme.greenApproved
import id.my.sendiko.fintrack.core.presentation.theme.primaryOrange
import id.my.sendiko.fintrack.core.presentation.theme.secondaryBlue
import id.my.sendiko.fintrack.core.presentation.theme.utilityWhite
import id.my.sendiko.fintrack.wallet.core.domain.Wallet
import id.my.sendiko.fintrack.wallet.core.domain.WalletType
import org.jetbrains.compose.resources.stringResource

@Composable
fun TransactionWalletFilter(
    wallets: List<Wallet>,
    selectedWalletId: String?,
    onWalletSelected: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item(key = "all_wallets") {
            WalletFilterChip(
                label = stringResource(Res.string.all_wallets_filter),
                icon = Icons.Rounded.AccountBalanceWallet,
                iconAccent = secondaryBlue,
                isSelected = selectedWalletId == null,
                onClick = { onWalletSelected(null) },
            )
        }
        items(
            items = wallets,
            key = { it.id },
        ) { wallet ->
            val walletType = wallet.toWalletType()
            val isSelected = selectedWalletId == wallet.id
            WalletFilterChip(
                label = wallet.name,
                icon = walletType.filterIcon(),
                iconAccent = walletType.filterAccentColor(),
                isSelected = isSelected,
                onClick = {
                    onWalletSelected(if (isSelected) null else wallet.id)
                },
            )
        }
    }
}

@Composable
private fun WalletFilterChip(
    label: String,
    icon: ImageVector,
    iconAccent: Color,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val containerColor by animateColorAsState(
        targetValue = if (isSelected) secondaryBlue else Color.White,
        animationSpec = tween(durationMillis = 200),
    )
    val contentColor by animateColorAsState(
        targetValue = if (isSelected) utilityWhite else secondaryBlue,
        animationSpec = tween(durationMillis = 200),
    )
    val iconTint by animateColorAsState(
        targetValue = if (isSelected) utilityWhite else iconAccent,
        animationSpec = tween(durationMillis = 200),
    )
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) secondaryBlue else Color(0xFFE2E8F0),
        animationSpec = tween(durationMillis = 200),
    )

    Surface(
        modifier = modifier,
        onClick = onClick,
        shape = CircleShape,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = contentColor,
                ),
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

private fun Wallet.toWalletType(): WalletType {
    return WalletType.entries.find {
        it.name.equals(type, ignoreCase = true) ||
            it.name.replace("_", "-").equals(type, ignoreCase = true)
    } ?: WalletType.CARD
}

private fun WalletType.filterIcon(): ImageVector = when (this) {
    WalletType.CARD -> Icons.Rounded.CreditCard
    WalletType.E_MONEY -> Icons.Rounded.AccountBalanceWallet
    WalletType.CASH -> Icons.Rounded.Payments
}

private fun WalletType.filterAccentColor(): Color = when (this) {
    WalletType.CARD -> secondaryBlue
    WalletType.E_MONEY -> primaryOrange
    WalletType.CASH -> greenApproved
}

@Preview
@Composable
private fun TransactionWalletFilterPreview() {
    val sampleWallets = listOf(
        Wallet(
            id = "w1",
            name = "Jago Main",
            purpose = "Daily",
            type = WalletType.CARD.name,
            amount = 12_500_000.0,
            number = "1023243545",
        ),
        Wallet(
            id = "w2",
            name = "GoPay",
            purpose = "Spending",
            type = WalletType.E_MONEY.name,
            amount = 850_000.0,
            number = "08123456789",
        ),
        Wallet(
            id = "w3",
            name = "Cash",
            purpose = "Pocket",
            type = WalletType.CASH.name,
            amount = 300_000.0,
            number = "",
        ),
    )

    FinTrackTheme {
        Box(
            modifier = Modifier
                .background(utilityWhite)
                .padding(vertical = 12.dp),
        ) {
            TransactionWalletFilter(
                wallets = sampleWallets,
                selectedWalletId = "w2",
                onWalletSelected = {},
            )
        }
    }
}
