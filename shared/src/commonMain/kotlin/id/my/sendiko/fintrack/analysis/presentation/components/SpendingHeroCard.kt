package id.my.sendiko.fintrack.analysis.presentation.components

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.automirrored.rounded.TrendingFlat
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fintrack.composeapp.generated.resources.Res
import fintrack.composeapp.generated.resources.analysis_mom_flat
import fintrack.composeapp.generated.resources.analysis_mom_new
import fintrack.composeapp.generated.resources.analysis_mom_vs_last_month
import fintrack.composeapp.generated.resources.analysis_total_spending
import fintrack.composeapp.generated.resources.summary_in_label
import fintrack.composeapp.generated.resources.summary_net_label
import fintrack.composeapp.generated.resources.summary_out_label
import id.my.sendiko.fintrack.analysis.domain.model.CashflowSummary
import id.my.sendiko.fintrack.analysis.domain.model.SpendingAnalysis
import id.my.sendiko.fintrack.core.presentation.rupiah.toCompactRupiah
import id.my.sendiko.fintrack.core.presentation.rupiah.toRupiah
import id.my.sendiko.fintrack.core.presentation.theme.utilityWhite
import id.my.sendiko.fintrack.core.presentation.theme.variantBrown
import org.jetbrains.compose.resources.stringResource

private val heroCardContainer = Color(0xFF425E6E)
private val positiveTrendGreen = Color(0xFF56D349)
private val negativeTrendCoral = Color(0xFFFF8A65)

@Composable
fun SpendingHeroCard(
    spending: SpendingAnalysis?,
    cashflow: CashflowSummary,
    modifier: Modifier = Modifier,
) {
    val totalSpending = spending?.totalSpending ?: cashflow.totalExpense
    val momPercentage = spending?.history?.momChangePercentage
    val previousMonthAmount = spending?.history?.months?.getOrNull(4)?.amount
    val currentMonthAmount = spending?.history?.months?.getOrNull(5)?.amount

    val isNewSpending = previousMonthAmount == 0.0 && (currentMonthAmount ?: 0.0) > 0.0
    val trendColor = when {
        momPercentage == null || momPercentage == 0.0 -> utilityWhite
        momPercentage < 0.0 -> positiveTrendGreen
        else -> negativeTrendCoral
    }
    val trendIcon = when {
        momPercentage == null || momPercentage == 0.0 -> Icons.AutoMirrored.Rounded.TrendingFlat
        momPercentage < 0.0 -> Icons.AutoMirrored.Rounded.TrendingDown
        else -> Icons.AutoMirrored.Rounded.TrendingUp
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = heroCardContainer,
            contentColor = utilityWhite,
        ),
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Canvas(modifier = Modifier.matchParentSize()) {
                drawCircle(
                    color = Color.White.copy(alpha = 0.07f),
                    radius = 48.dp.toPx(),
                    center = Offset(x = size.width * 0.78f, y = size.height * 0.16f),
                )
                drawCircle(
                    color = variantBrown.copy(alpha = 0.24f),
                    radius = 78.dp.toPx(),
                    center = Offset(x = size.width * 0.94f, y = size.height * 0.88f),
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
            ) {
                Text(
                    text = stringResource(Res.string.analysis_total_spending),
                    color = utilityWhite.copy(alpha = 0.72f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.6.sp,
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = totalSpending.toRupiah(),
                    color = utilityWhite,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                if (momPercentage != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    val label = when {
                        isNewSpending -> stringResource(Res.string.analysis_mom_new)
                        momPercentage == 0.0 -> stringResource(Res.string.analysis_mom_flat)
                        else -> stringResource(
                            Res.string.analysis_mom_vs_last_month,
                            momPercentage.formatPercentage(showSign = true),
                        )
                    }
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = trendIcon,
                            contentDescription = null,
                            tint = trendColor,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = label,
                            color = utilityWhite,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))
                HorizontalDivider(color = Color.White.copy(alpha = 0.14f))
                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    HeroMiniMetric(
                        modifier = Modifier.weight(1f),
                        label = stringResource(Res.string.summary_in_label),
                        value = cashflow.totalIncome.toCompactRupiah(),
                        valueColor = positiveTrendGreen,
                    )
                    HeroMiniMetric(
                        modifier = Modifier.weight(1f),
                        label = stringResource(Res.string.summary_out_label),
                        value = cashflow.totalExpense.toCompactRupiah(),
                        valueColor = negativeTrendCoral,
                    )
                    HeroMiniMetric(
                        modifier = Modifier.weight(1f),
                        label = stringResource(Res.string.summary_net_label),
                        value = cashflow.netAmount.toCompactRupiah(showPositiveSign = true),
                        valueColor = utilityWhite,
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroMiniMetric(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            color = utilityWhite.copy(alpha = 0.68f),
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            color = valueColor,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
