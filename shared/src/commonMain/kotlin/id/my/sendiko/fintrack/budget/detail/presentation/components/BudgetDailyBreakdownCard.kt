package id.my.sendiko.fintrack.budget.detail.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fintrack.composeapp.generated.resources.Res
import fintrack.composeapp.generated.resources.budget_daily_limit_label
import fintrack.composeapp.generated.resources.budget_daily_remaining_label
import fintrack.composeapp.generated.resources.budget_daily_section
import fintrack.composeapp.generated.resources.budget_daily_spent_label
import id.my.sendiko.fintrack.budget.core.domain.model.Summary
import id.my.sendiko.fintrack.core.presentation.rupiah.toCompactRupiah
import id.my.sendiko.fintrack.core.presentation.theme.FinTrackTheme
import id.my.sendiko.fintrack.core.presentation.theme.icon
import id.my.sendiko.fintrack.core.presentation.theme.primaryOrange
import id.my.sendiko.fintrack.core.presentation.theme.redError
import id.my.sendiko.fintrack.core.presentation.theme.secondaryBlue
import id.my.sendiko.fintrack.core.presentation.theme.surface
import id.my.sendiko.fintrack.core.presentation.theme.utilityBlack
import org.jetbrains.compose.resources.stringResource

private val burntOrangeAccent = Color(0xFF9C4018)
private val warmPeachSurface = Color(0xFFFFF1EA)

@Composable
fun BudgetDailyBreakdownCard(
    summary: Summary,
    dailyRemainingPercentage: Int,
    modifier: Modifier = Modifier,
) {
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
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .background(
                                color = primaryOrange.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(10.dp),
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Today,
                            contentDescription = null,
                            tint = primaryOrange,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = stringResource(Res.string.budget_daily_section),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = utilityBlack,
                        ),
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = warmPeachSurface,
                ) {
                    Text(
                        text = "${summary.dailyPercentageUsed}%",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = burntOrangeAccent,
                        ),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                DetailMetricTile(
                    modifier = Modifier.weight(1f),
                    label = stringResource(Res.string.budget_daily_limit_label),
                    amountText = summary.todayBudget.toCompactRupiah(),
                    icon = Icons.Outlined.Today,
                    iconColor = secondaryBlue,
                    labelColor = icon,
                    amountColor = utilityBlack,
                    containerColor = surface,
                )
                DetailMetricTile(
                    modifier = Modifier.weight(1f),
                    label = stringResource(Res.string.budget_daily_spent_label),
                    amountText = summary.spentToday.toDouble().toCompactRupiah(),
                    icon = Icons.Rounded.NorthEast,
                    iconColor = redError,
                    labelColor = icon,
                    amountColor = redError,
                    containerColor = surface,
                )
                DetailMetricTile(
                    modifier = Modifier.weight(1f),
                    label = stringResource(Res.string.budget_daily_remaining_label),
                    amountText = summary.remainingToday.toCompactRupiah(),
                    icon = Icons.Outlined.Savings,
                    iconColor = burntOrangeAccent,
                    labelColor = burntOrangeAccent,
                    amountColor = burntOrangeAccent,
                    containerColor = warmPeachSurface,
                )
            }

            BudgetProgressIndicator(
                modifier = Modifier.fillMaxWidth(),
                totalPercentageUsed = dailyRemainingPercentage,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BudgetDailyBreakdownCardPreview() {
    FinTrackTheme {
        BudgetDailyBreakdownCard(
            modifier = Modifier.padding(16.dp),
            summary = Summary(
                totalAmount = 2_000_000,
                remainingAmount = 1_350_000,
                spent = 650_000,
                remainingDays = 15,
                spentToday = 45_000,
                remainingToday = 45_000.0,
                isActive = true,
                todayBudget = 90_000.0,
                dailyPercentageUsed = 50,
                totalPercentageUsed = 33,
            ),
            dailyRemainingPercentage = 50,
        )
    }
}
