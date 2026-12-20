package id.my.sendiko.fintrack.analysis.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fintrack.composeapp.generated.resources.Res
import fintrack.composeapp.generated.resources.analysis_wallet_balance
import fintrack.composeapp.generated.resources.analysis_wallet_empty
import fintrack.composeapp.generated.resources.analysis_wallet_share
import fintrack.composeapp.generated.resources.analysis_wallet_title
import id.my.sendiko.fintrack.analysis.domain.model.WalletBreakdownItem
import id.my.sendiko.fintrack.core.presentation.rupiah.toCompactRupiah
import id.my.sendiko.fintrack.core.presentation.rupiah.toRupiah
import id.my.sendiko.fintrack.core.presentation.theme.greenApproved
import id.my.sendiko.fintrack.core.presentation.theme.icon
import id.my.sendiko.fintrack.core.presentation.theme.primaryOrange
import id.my.sendiko.fintrack.core.presentation.theme.redError
import id.my.sendiko.fintrack.core.presentation.theme.secondaryBlue
import id.my.sendiko.fintrack.core.presentation.theme.utilityBlack
import id.my.sendiko.fintrack.wallet.core.domain.WalletType
import org.jetbrains.compose.resources.stringResource

@Composable
fun WalletBreakdownCard(
    items: List<WalletBreakdownItem>,
    modifier: Modifier = Modifier,
) {
    val activeItems = items.filter { it.income > 0.0 || it.expense > 0.0 }
    val displayed = activeItems.ifEmpty { items }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFF1F5F9)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            Text(
                text = stringResource(Res.string.analysis_wallet_title),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = utilityBlack,
                ),
            )

            Spacer(modifier = Modifier.height(14.dp))

            if (displayed.isEmpty()) {
                Text(
                    text = stringResource(Res.string.analysis_wallet_empty),
                    style = MaterialTheme.typography.bodyMedium.copy(color = icon),
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 20.dp),
                )
            } else {
                displayed.forEachIndexed { index, item ->
                    WalletBreakdownRow(item = item)
                    if (index < displayed.lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 12.dp),
                            color = Color(0xFFF1F5F9),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WalletBreakdownRow(
    item: WalletBreakdownItem,
) {
    val walletType = WalletType.fromRaw(item.wallet.type)
    val walletIcon = when (walletType) {
        WalletType.CARD -> Icons.Rounded.CreditCard
        WalletType.E_MONEY -> Icons.Rounded.AccountBalanceWallet
        WalletType.CASH -> Icons.Rounded.Payments
    }
    val accent = when (walletType) {
        WalletType.CARD -> primaryOrange
        WalletType.E_MONEY -> secondaryBlue
        WalletType.CASH -> greenApproved
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(accent.copy(alpha = 0.14f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = walletIcon,
                    contentDescription = item.wallet.name,
                    tint = accent,
                    modifier = Modifier.size(20.dp),
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.wallet.name,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = utilityBlack,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(
                        Res.string.analysis_wallet_balance,
                        item.wallet.amount.toCompactRupiah(),
                    ),
                    fontSize = 12.sp,
                    color = icon,
                    maxLines = 1,
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = item.expense.toRupiah(),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (item.expense > 0.0) redError else secondaryBlue,
                    maxLines = 1,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (item.income > 0.0) {
                        Text(
                            text = "+${item.income.toCompactRupiah()}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = greenApproved,
                        )
                    }
                    Text(
                        text = stringResource(
                            Res.string.analysis_wallet_share,
                            item.shareOfExpensePercentage.formatPercentage(),
                        ),
                        fontSize = 11.sp,
                        color = icon,
                    )
                }
            }
        }

        if (item.shareOfExpensePercentage > 0.0) {
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFF1F5F9)),
            ) {
                val fraction = (item.shareOfExpensePercentage / 100.0).toFloat().coerceIn(0f, 1f)
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(fraction)
                        .clip(CircleShape)
                        .background(accent),
                )
            }
        }
    }
}
