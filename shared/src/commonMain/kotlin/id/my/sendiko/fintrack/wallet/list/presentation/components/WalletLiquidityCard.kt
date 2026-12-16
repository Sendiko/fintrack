package id.my.sendiko.fintrack.wallet.list.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fintrack.composeapp.generated.resources.Res
import fintrack.composeapp.generated.resources.wallet_asset_distribution
import fintrack.composeapp.generated.resources.wallet_asset_distribution_summary
import fintrack.composeapp.generated.resources.wallet_consolidated_liquidity
import fintrack.composeapp.generated.resources.wallet_hidden_balance
import fintrack.composeapp.generated.resources.wallet_monthly_change
import fintrack.composeapp.generated.resources.wallet_toggle_balance_visibility
import fintrack.composeapp.generated.resources.wallet_total_balance_label
import id.my.sendiko.fintrack.core.presentation.rupiah.toRupiah
import id.my.sendiko.fintrack.core.presentation.theme.FinTrackTheme
import id.my.sendiko.fintrack.core.presentation.theme.greenApproved
import id.my.sendiko.fintrack.core.presentation.theme.primaryOrange
import id.my.sendiko.fintrack.core.presentation.theme.utilityWhite
import id.my.sendiko.fintrack.core.presentation.theme.variantBrown
import id.my.sendiko.fintrack.wallet.list.presentation.WalletAssetAllocation
import org.jetbrains.compose.resources.stringResource
import kotlin.math.abs
import kotlin.math.roundToInt

private val liquidityCardContainer = Color(0xFF425E6E)
private val positiveAccent = Color(0xFF56D349)
private val negativeAccent = Color(0xFFFF8A65)
private val otherAssetSegment = Color(0xFFD2EAF8)

@Composable
fun WalletLiquidityCard(
    totalBalance: Double,
    balanceVisible: Boolean,
    monthlyChangePercentage: Double?,
    assetAllocation: WalletAssetAllocation,
    onToggleBalanceVisibility: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val segments = buildList {
        if (assetAllocation.bankFraction > 0f) {
            add(assetAllocation.bankFraction to primaryOrange)
        }
        if (assetAllocation.eWalletFraction > 0f) {
            add(assetAllocation.eWalletFraction to greenApproved)
        }
        if (assetAllocation.otherFraction > 0f) {
            add(assetAllocation.otherFraction to otherAssetSegment)
        }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = liquidityCardContainer,
            contentColor = utilityWhite,
        ),
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Canvas(modifier = Modifier.matchParentSize()) {
                drawCircle(
                    color = Color.White.copy(alpha = 0.07f),
                    radius = 46.dp.toPx(),
                    center = Offset(x = size.width * 0.76f, y = size.height * 0.14f),
                )
                drawCircle(
                    color = variantBrown.copy(alpha = 0.26f),
                    radius = 74.dp.toPx(),
                    center = Offset(x = size.width * 0.92f, y = size.height * 0.85f),
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(Res.string.wallet_consolidated_liquidity),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = utilityWhite.copy(alpha = 0.82f),
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable(onClick = onToggleBalanceVisibility)
                                .padding(4.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = if (balanceVisible) {
                                    Icons.Outlined.Visibility
                                } else {
                                    Icons.Outlined.VisibilityOff
                                },
                                contentDescription = stringResource(Res.string.wallet_toggle_balance_visibility),
                                tint = utilityWhite.copy(alpha = 0.88f),
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }

                    if (monthlyChangePercentage != null) {
                        Spacer(modifier = Modifier.width(8.dp))
                        val isPositive = monthlyChangePercentage >= 0.0
                        val badgeAccent = if (isPositive) positiveAccent else negativeAccent
                        val badgeContainer = if (isPositive) {
                            greenApproved.copy(alpha = 0.22f)
                        } else {
                            primaryOrange.copy(alpha = 0.22f)
                        }

                        Surface(
                            shape = CircleShape,
                            color = badgeContainer,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .background(color = badgeAccent, shape = CircleShape),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(
                                        Res.string.wallet_monthly_change,
                                        formatSignedPercentage(monthlyChangePercentage),
                                    ),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = badgeAccent,
                                    ),
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = stringResource(Res.string.wallet_total_balance_label),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Normal,
                        color = utilityWhite.copy(alpha = 0.78f),
                    ),
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = if (balanceVisible) {
                        totalBalance.toRupiah()
                    } else {
                        stringResource(Res.string.wallet_hidden_balance)
                    },
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        color = utilityWhite,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                ) {
                    Text(
                        text = stringResource(Res.string.wallet_asset_distribution),
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            color = utilityWhite.copy(alpha = 0.72f),
                        ),
                    )
                    Spacer(modifier = Modifier.width(20.dp))
                    Text(
                        text = stringResource(
                            Res.string.wallet_asset_distribution_summary,
                            "${assetAllocation.bankPercentage}%",
                            "${assetAllocation.eWalletPercentage}%",
                            "${assetAllocation.otherPercentage}%",
                        ),
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = utilityWhite,
                        ),
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(CircleShape)
                        .background(utilityWhite.copy(alpha = 0.14f)),
                ) {
                    if (segments.isNotEmpty()) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            segments.forEach { (fraction, color) ->
                                Box(
                                    modifier = Modifier
                                        .weight(fraction)
                                        .fillMaxHeight()
                                        .background(color = color, shape = CircleShape),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatSignedPercentage(value: Double): String {
    val tenths = (abs(value) * 10.0).roundToInt()
    val whole = tenths / 10
    val decimal = tenths % 10
    val prefix = when {
        tenths == 0 -> ""
        value > 0.0 -> "+"
        else -> "-"
    }
    return "$prefix$whole.$decimal%"
}

@Preview
@Composable
private fun WalletLiquidityCardPreview() {
    FinTrackTheme {
        Box(
            modifier = Modifier
                .background(utilityWhite)
                .padding(16.dp),
        ) {
            WalletLiquidityCard(
                totalBalance = 19_200_000.0,
                balanceVisible = true,
                monthlyChangePercentage = 4.8,
                assetAllocation = WalletAssetAllocation(
                    bankPercentage = 64,
                    eWalletPercentage = 22,
                    otherPercentage = 14,
                    bankFraction = 0.64f,
                    eWalletFraction = 0.22f,
                    otherFraction = 0.14f,
                ),
                onToggleBalanceVisibility = {},
            )
        }
    }
}
