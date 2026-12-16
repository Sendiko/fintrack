package id.my.sendiko.fintrack.budget.detail.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CalendarMonth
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fintrack.composeapp.generated.resources.Res
import fintrack.composeapp.generated.resources.budget_period_section
import fintrack.composeapp.generated.resources.budget_total_limit
import fintrack.composeapp.generated.resources.budget_total_progress
import fintrack.composeapp.generated.resources.budget_total_remaining
import fintrack.composeapp.generated.resources.budget_total_spent
import fintrack.composeapp.generated.resources.days_left_text
import id.my.sendiko.fintrack.budget.core.domain.model.Budget
import id.my.sendiko.fintrack.budget.core.domain.model.Summary
import id.my.sendiko.fintrack.budget.core.presentation.util.formatDate
import id.my.sendiko.fintrack.core.presentation.rupiah.toCompactRupiah
import id.my.sendiko.fintrack.core.presentation.theme.FinTrackTheme
import id.my.sendiko.fintrack.core.presentation.theme.icon
import id.my.sendiko.fintrack.core.presentation.theme.redError
import id.my.sendiko.fintrack.core.presentation.theme.secondaryBlue
import id.my.sendiko.fintrack.core.presentation.theme.surface
import id.my.sendiko.fintrack.core.presentation.theme.utilityBlack
import org.jetbrains.compose.resources.stringResource

private val burntOrangeAccent = Color(0xFF9C4018)
private val warmPeachSurface = Color(0xFFFFF1EA)

@Composable
fun BudgetPeriodOverviewCard(
    budget: Budget,
    limitAmount: Double,
    remainingPercentage: Int,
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
                Text(
                    text = stringResource(Res.string.budget_period_section),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = utilityBlack,
                    ),
                )
                BudgetStatusChip(isActive = budget.summary.isActive)
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = surface,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CalendarMonth,
                            contentDescription = null,
                            tint = burntOrangeAccent,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${budget.startDate.formatDate()} – ${budget.endDate.formatDate()}",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = utilityBlack,
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = stringResource(Res.string.days_left_text, budget.summary.remainingDays),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = burntOrangeAccent,
                        ),
                        maxLines = 1,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                DetailMetricTile(
                    modifier = Modifier.weight(1f),
                    label = stringResource(Res.string.budget_total_limit),
                    amountText = limitAmount.toCompactRupiah(),
                    icon = Icons.Outlined.AccountBalanceWallet,
                    iconColor = secondaryBlue,
                    labelColor = icon,
                    amountColor = utilityBlack,
                    containerColor = surface,
                )
                DetailMetricTile(
                    modifier = Modifier.weight(1f),
                    label = stringResource(Res.string.budget_total_spent),
                    amountText = budget.summary.spent.toDouble().toCompactRupiah(),
                    icon = Icons.Rounded.NorthEast,
                    iconColor = redError,
                    labelColor = icon,
                    amountColor = redError,
                    containerColor = surface,
                )
                DetailMetricTile(
                    modifier = Modifier.weight(1f),
                    label = stringResource(Res.string.budget_total_remaining),
                    amountText = budget.summary.remainingAmount.toDouble().toCompactRupiah(),
                    icon = Icons.Outlined.Savings,
                    iconColor = burntOrangeAccent,
                    labelColor = burntOrangeAccent,
                    amountColor = burntOrangeAccent,
                    containerColor = warmPeachSurface,
                )
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(Res.string.budget_total_progress),
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = icon,
                        ),
                    )
                    Text(
                        text = "${budget.summary.totalPercentageUsed}%",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = utilityBlack,
                        ),
                    )
                }

                BudgetProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    totalPercentageUsed = remainingPercentage,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BudgetPeriodOverviewCardPreview() {
    FinTrackTheme {
        BudgetPeriodOverviewCard(
            modifier = Modifier.padding(16.dp),
            budget = Budget(
                id = "1",
                amount = 2_000_000,
                startDate = "2026-12-01",
                endDate = "2026-12-31",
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
            ),
            limitAmount = 2_000_000.0,
            remainingPercentage = 67,
        )
    }
}
