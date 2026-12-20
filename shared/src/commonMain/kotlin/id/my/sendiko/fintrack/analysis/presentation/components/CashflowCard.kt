package id.my.sendiko.fintrack.analysis.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fintrack.composeapp.generated.resources.Res
import fintrack.composeapp.generated.resources.analysis_cashflow_empty
import fintrack.composeapp.generated.resources.analysis_cashflow_title
import fintrack.composeapp.generated.resources.summary_in_label
import fintrack.composeapp.generated.resources.summary_net_label
import fintrack.composeapp.generated.resources.summary_out_label
import id.my.sendiko.fintrack.analysis.domain.model.CashflowSummary
import id.my.sendiko.fintrack.core.presentation.rupiah.toCompactRupiah
import id.my.sendiko.fintrack.core.presentation.theme.aliceBlue
import id.my.sendiko.fintrack.core.presentation.theme.greenApproved
import id.my.sendiko.fintrack.core.presentation.theme.icon
import id.my.sendiko.fintrack.core.presentation.theme.redError
import id.my.sendiko.fintrack.core.presentation.theme.secondaryBlue
import id.my.sendiko.fintrack.core.presentation.theme.utilityBlack
import org.jetbrains.compose.resources.stringResource

@Composable
fun CashflowCard(
    cashflow: CashflowSummary,
    modifier: Modifier = Modifier,
) {
    val maxBucketValue = cashflow.buckets.maxOfOrNull { maxOf(it.income, it.expense) } ?: 0.0
    val hasActivity = cashflow.totalIncome > 0.0 || cashflow.totalExpense > 0.0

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(Res.string.analysis_cashflow_title),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = utilityBlack,
                    ),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    LegendDot(color = greenApproved, label = stringResource(Res.string.summary_in_label))
                    LegendDot(color = redError, label = stringResource(Res.string.summary_out_label))
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CashflowKpiTile(
                    modifier = Modifier.weight(1f),
                    label = stringResource(Res.string.summary_in_label),
                    value = cashflow.totalIncome.toCompactRupiah(),
                    containerColor = greenApproved.copy(alpha = 0.1f),
                    valueColor = greenApproved,
                )
                CashflowKpiTile(
                    modifier = Modifier.weight(1f),
                    label = stringResource(Res.string.summary_out_label),
                    value = cashflow.totalExpense.toCompactRupiah(),
                    containerColor = redError.copy(alpha = 0.08f),
                    valueColor = redError,
                )
                CashflowKpiTile(
                    modifier = Modifier.weight(1f),
                    label = stringResource(Res.string.summary_net_label),
                    value = cashflow.netAmount.toCompactRupiah(showPositiveSign = true),
                    containerColor = aliceBlue,
                    valueColor = if (cashflow.netAmount >= 0.0) secondaryBlue else redError,
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (!hasActivity || cashflow.buckets.isEmpty() || maxBucketValue <= 0.0) {
                Text(
                    text = stringResource(Res.string.analysis_cashflow_empty),
                    style = MaterialTheme.typography.bodyMedium.copy(color = icon),
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                )
            } else {
                val count = cashflow.buckets.size
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(136.dp),
                ) {
                    val slotWidth = size.width / count
                    val gap = 2.dp.toPx()
                    val singleBarWidth = ((slotWidth * 0.62f - gap) / 2f)
                        .coerceIn(4.dp.toPx(), 16.dp.toPx())
                    val groupWidth = singleBarWidth * 2f + gap
                    val chartHeight = size.height
                    val corner = CornerRadius(4.dp.toPx(), 4.dp.toPx())

                    drawLine(
                        color = Color(0xFFE2E8F0),
                        start = Offset(0f, chartHeight),
                        end = Offset(size.width, chartHeight),
                        strokeWidth = 1.dp.toPx(),
                    )

                    cashflow.buckets.forEachIndexed { index, bucket ->
                        val groupStart = index * slotWidth + (slotWidth - groupWidth) / 2f

                        val incomeHeight = if (bucket.income > 0.0) {
                            ((bucket.income / maxBucketValue).toFloat() * chartHeight)
                                .coerceAtLeast(6.dp.toPx())
                        } else {
                            3.dp.toPx()
                        }
                        drawRoundRect(
                            color = if (bucket.income > 0.0) greenApproved else Color(0xFFE2E8F0),
                            topLeft = Offset(groupStart, chartHeight - incomeHeight),
                            size = Size(singleBarWidth, incomeHeight),
                            cornerRadius = corner,
                        )

                        val expenseHeight = if (bucket.expense > 0.0) {
                            ((bucket.expense / maxBucketValue).toFloat() * chartHeight)
                                .coerceAtLeast(6.dp.toPx())
                        } else {
                            3.dp.toPx()
                        }
                        drawRoundRect(
                            color = if (bucket.expense > 0.0) redError else Color(0xFFE2E8F0),
                            topLeft = Offset(
                                groupStart + singleBarWidth + gap,
                                chartHeight - expenseHeight,
                            ),
                            size = Size(singleBarWidth, expenseHeight),
                            cornerRadius = corner,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                val labelStep = when {
                    count > 10 -> 2
                    else -> 1
                }
                Row(modifier = Modifier.fillMaxWidth()) {
                    cashflow.buckets.forEachIndexed { index, bucket ->
                        Text(
                            text = if (index % labelStep == 0 || index == cashflow.buckets.lastIndex) {
                                bucket.label
                            } else {
                                ""
                            },
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = icon,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendDot(
    color: Color,
    label: String,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(color = color, shape = CircleShape),
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = icon,
        )
    }
}

@Composable
private fun CashflowKpiTile(
    label: String,
    value: String,
    containerColor: Color,
    valueColor: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .background(containerColor, RoundedCornerShape(14.dp))
            .padding(horizontal = 10.dp, vertical = 10.dp),
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = icon,
            maxLines = 1,
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = value,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
