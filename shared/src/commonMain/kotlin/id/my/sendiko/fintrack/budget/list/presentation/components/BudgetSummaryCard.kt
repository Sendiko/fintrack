package id.my.sendiko.fintrack.budget.list.presentation.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import fintrack.composeapp.generated.resources.budget_active_count
import fintrack.composeapp.generated.resources.budget_summary_title
import fintrack.composeapp.generated.resources.budget_total_limit
import fintrack.composeapp.generated.resources.budget_total_remaining
import fintrack.composeapp.generated.resources.budget_total_spent
import id.my.sendiko.fintrack.core.presentation.rupiah.toCompactRupiah
import id.my.sendiko.fintrack.core.presentation.theme.FinTrackTheme
import id.my.sendiko.fintrack.core.presentation.theme.icon
import id.my.sendiko.fintrack.core.presentation.theme.redError
import id.my.sendiko.fintrack.core.presentation.theme.secondaryBlue
import id.my.sendiko.fintrack.core.presentation.theme.surface
import id.my.sendiko.fintrack.core.presentation.theme.utilityBlack
import id.my.sendiko.fintrack.core.presentation.theme.utilityWhite
import org.jetbrains.compose.resources.stringResource

private val burntOrangeAccent = Color(0xFF9C4018)
private val warmPeachSurface = Color(0xFFFFF1EA)

@Composable
fun BudgetSummaryCard(
    activeCount: Int,
    totalLimit: Double,
    totalSpent: Double,
    totalRemaining: Double,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        shadowElevation = 1.dp,
        border = BorderStroke(1.dp, Color(0xFFF1F5F9)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = CircleShape,
                    color = surface,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Savings,
                            contentDescription = null,
                            tint = burntOrangeAccent,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(Res.string.budget_summary_title),
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = utilityBlack,
                            ),
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = if (activeCount > 0) warmPeachSurface else surface,
                ) {
                    Text(
                        text = stringResource(Res.string.budget_active_count, activeCount),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (activeCount > 0) burntOrangeAccent else icon,
                        ),
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                BudgetMetricTile(
                    modifier = Modifier.weight(1f),
                    label = stringResource(Res.string.budget_total_limit),
                    amountText = totalLimit.toCompactRupiah(),
                    icon = Icons.Outlined.AccountBalanceWallet,
                    iconColor = secondaryBlue,
                    labelColor = icon,
                    amountColor = utilityBlack,
                    containerColor = surface,
                )
                BudgetMetricTile(
                    modifier = Modifier.weight(1f),
                    label = stringResource(Res.string.budget_total_spent),
                    amountText = totalSpent.toCompactRupiah(),
                    icon = Icons.Rounded.NorthEast,
                    iconColor = redError,
                    labelColor = icon,
                    amountColor = redError,
                    containerColor = surface,
                )
                BudgetMetricTile(
                    modifier = Modifier.weight(1f),
                    label = stringResource(Res.string.budget_total_remaining),
                    amountText = totalRemaining.toCompactRupiah(),
                    icon = Icons.Outlined.Savings,
                    iconColor = burntOrangeAccent,
                    labelColor = burntOrangeAccent,
                    amountColor = burntOrangeAccent,
                    containerColor = warmPeachSurface,
                )
            }
        }
    }
}

@Composable
private fun BudgetMetricTile(
    label: String,
    amountText: String,
    icon: ImageVector,
    iconColor: Color,
    labelColor: Color,
    amountColor: Color,
    containerColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(14.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Medium,
                        color = labelColor,
                    ),
                    maxLines = 1,
                    softWrap = false,
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = amountText,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = amountColor,
                ),
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Preview
@Composable
private fun BudgetSummaryCardPreview() {
    FinTrackTheme {
        Box(
            modifier = Modifier
                .background(utilityWhite)
                .padding(16.dp),
        ) {
            BudgetSummaryCard(
                activeCount = 2,
                totalLimit = 3_500_000.0,
                totalSpent = 1_250_000.0,
                totalRemaining = 2_250_000.0,
            )
        }
    }
}
