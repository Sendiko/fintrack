package id.my.sendiko.fintrack.budget.core.presentation.components

import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.outlined.CalendarMonth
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fintrack.composeapp.generated.resources.Res
import fintrack.composeapp.generated.resources.budget_daily_allowance
import fintrack.composeapp.generated.resources.days_left_text
import fintrack.composeapp.generated.resources.of_left
import fintrack.composeapp.generated.resources.of_limit
import id.my.sendiko.fintrack.budget.core.domain.model.Summary
import id.my.sendiko.fintrack.budget.core.presentation.util.formatDate
import id.my.sendiko.fintrack.core.presentation.rupiah.toCompactRupiah
import id.my.sendiko.fintrack.core.presentation.rupiah.toRupiah
import id.my.sendiko.fintrack.core.presentation.theme.FinTrackTheme
import id.my.sendiko.fintrack.core.presentation.theme.primaryOrange
import id.my.sendiko.fintrack.core.presentation.theme.utilityWhite
import org.jetbrains.compose.resources.stringResource

@Composable
fun BudgetLimitCard(
    modifier: Modifier = Modifier,
    summary: Summary,
    startDate: String? = null,
    endDate: String? = null,
    onClick: (() -> Unit)? = null,
) {
    val cardShape = RoundedCornerShape(24.dp)
    val cardColors = CardDefaults.cardColors(
        containerColor = primaryOrange,
        contentColor = utilityWhite,
    )

    if (onClick != null) {
        Card(
            onClick = onClick,
            modifier = modifier.fillMaxWidth(),
            shape = cardShape,
            colors = cardColors,
        ) {
            BudgetLimitCardContent(
                summary = summary,
                startDate = startDate,
                endDate = endDate,
            )
        }
    } else {
        Card(
            modifier = modifier.fillMaxWidth(),
            shape = cardShape,
            colors = cardColors,
        ) {
            BudgetLimitCardContent(
                summary = summary,
                startDate = startDate,
                endDate = endDate,
            )
        }
    }
}

@Composable
private fun BudgetLimitCardContent(
    summary: Summary,
    startDate: String?,
    endDate: String?,
) {
    val formattedSpent = summary.spent.toDouble().toRupiah()
    val formattedLimit = summary.totalAmount.toDouble().toRupiah()
    val formattedRemaining = summary.remainingAmount.toDouble().toCompactRupiah()
    val hasDateRange = !startDate.isNullOrBlank() && !endDate.isNullOrBlank()
    val remainingFraction = (1f - (summary.totalPercentageUsed.coerceIn(0, 100) / 100f)).coerceIn(0f, 1f)

    Box(modifier = Modifier.fillMaxWidth()) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawCircle(
                color = utilityWhite.copy(alpha = 0.08f),
                radius = 74.dp.toPx(),
                center = Offset(x = size.width * 0.96f, y = size.height * 0.06f),
            )
            drawCircle(
                color = utilityWhite.copy(alpha = 0.06f),
                radius = 46.dp.toPx(),
                center = Offset(x = size.width * 0.06f, y = size.height * 0.96f),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (hasDateRange) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = CircleShape,
                        color = utilityWhite.copy(alpha = 0.2f),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CalendarMonth,
                                contentDescription = null,
                                tint = utilityWhite,
                                modifier = Modifier.size(14.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${startDate.formatDate()} – ${endDate.formatDate()}",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                                color = utilityWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = utilityWhite.copy(alpha = 0.25f),
                    ) {
                        Text(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            text = "${summary.totalPercentageUsed}%",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = utilityWhite,
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = formattedSpent,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold,
                        ),
                        color = utilityWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = stringResource(Res.string.of_limit, formattedLimit),
                        style = MaterialTheme.typography.bodyMedium,
                        color = utilityWhite.copy(alpha = 0.88f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (!hasDateRange) {
                        Surface(
                            shape = CircleShape,
                            color = utilityWhite.copy(alpha = 0.25f),
                        ) {
                            Text(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                text = "${summary.totalPercentageUsed}%",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = utilityWhite,
                            )
                        }
                    }

                    Text(
                        text = stringResource(Res.string.days_left_text, summary.remainingDays),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = utilityWhite,
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(CircleShape)
                    .background(color = utilityWhite.copy(alpha = 0.35f)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction = remainingFraction)
                        .fillMaxHeight()
                        .background(
                            color = utilityWhite,
                            shape = CircleShape,
                        ),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(Res.string.of_left, formattedRemaining),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = utilityWhite.copy(alpha = 0.92f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                if (summary.todayBudget > 0.0) {
                    Surface(
                        shape = CircleShape,
                        color = utilityWhite.copy(alpha = 0.18f),
                    ) {
                        Text(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            text = stringResource(
                                Res.string.budget_daily_allowance,
                                summary.todayBudget.toCompactRupiah(),
                            ),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = utilityWhite,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Preview
@Composable
fun BudgetLimitCardPreview() {
    FinTrackTheme {
        BudgetLimitCard(
            modifier = Modifier.padding(16.dp),
            summary = Summary(
                totalAmount = 1_000_000,
                remainingAmount = 700_000,
                spent = 300_000,
                remainingDays = 5,
                spentToday = 100_000,
                remainingToday = 50_000.0,
                isActive = true,
                todayBudget = 142_857.0,
                dailyPercentageUsed = 70,
                totalPercentageUsed = 30,
            ),
            startDate = "2026-12-01",
            endDate = "2026-12-31",
            onClick = {},
        )
    }
}
