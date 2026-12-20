package id.my.sendiko.fintrack.analysis.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fintrack.composeapp.generated.resources.Res
import fintrack.composeapp.generated.resources.analysis_history_empty
import fintrack.composeapp.generated.resources.analysis_history_title
import id.my.sendiko.fintrack.analysis.domain.model.MonthlySpendingPoint
import id.my.sendiko.fintrack.core.presentation.rupiah.toCompactRupiah
import id.my.sendiko.fintrack.core.presentation.theme.aliceBlue
import id.my.sendiko.fintrack.core.presentation.theme.icon
import id.my.sendiko.fintrack.core.presentation.theme.primaryOrange
import id.my.sendiko.fintrack.core.presentation.theme.secondaryBlue
import id.my.sendiko.fintrack.core.presentation.theme.utilityBlack
import org.jetbrains.compose.resources.stringResource

@Composable
fun MonthlyHistoryChartCard(
    months: List<MonthlySpendingPoint>,
    modifier: Modifier = Modifier,
) {
    var selectedIndex by remember(months) {
        mutableIntStateOf(months.lastIndex.coerceAtLeast(0))
    }

    val maxAmount = months.maxOfOrNull { it.amount } ?: 0.0
    val selectedPoint = months.getOrNull(selectedIndex)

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
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(Res.string.analysis_history_title),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = utilityBlack,
                    ),
                )
                if (selectedPoint != null && maxAmount > 0.0) {
                    Text(
                        text = "${selectedPoint.month} · ${selectedPoint.amount.toCompactRupiah()}",
                        color = secondaryBlue,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(aliceBlue)
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (months.isEmpty() || maxAmount <= 0.0) {
                Text(
                    text = stringResource(Res.string.analysis_history_empty),
                    style = MaterialTheme.typography.bodyMedium.copy(color = icon),
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 28.dp),
                )
            } else {
                val barCount = months.size
                val currentMonthIndex = months.lastIndex
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(148.dp)
                        .pointerInput(months) {
                            detectTapGestures { offset ->
                                val slotWidth = size.width.toFloat() / barCount.coerceAtLeast(1)
                                val tapped = (offset.x / slotWidth).toInt()
                                    .coerceIn(0, barCount - 1)
                                selectedIndex = tapped
                            }
                        },
                ) {
                    val slotWidth = size.width / barCount
                    val barWidth = (slotWidth * 0.52f).coerceAtMost(32.dp.toPx())
                    val corner = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                    val chartHeight = size.height

                    // Subtle baseline
                    drawLine(
                        color = Color(0xFFE2E8F0),
                        start = Offset(0f, chartHeight),
                        end = Offset(size.width, chartHeight),
                        strokeWidth = 1.dp.toPx(),
                    )

                    months.forEachIndexed { index, point ->
                        val ratio = (point.amount / maxAmount).toFloat().coerceIn(0f, 1f)
                        val barHeight = if (point.amount > 0.0) {
                            (ratio * chartHeight).coerceAtLeast(8.dp.toPx())
                        } else {
                            4.dp.toPx()
                        }
                        val left = index * slotWidth + (slotWidth - barWidth) / 2f
                        val top = chartHeight - barHeight

                        val color = when {
                            index == selectedIndex && index == currentMonthIndex -> primaryOrange
                            index == selectedIndex -> secondaryBlue
                            index == currentMonthIndex -> primaryOrange.copy(alpha = 0.65f)
                            point.amount <= 0.0 -> Color(0xFFE2E8F0)
                            else -> Color(0xFF94A3B8).copy(alpha = 0.55f)
                        }

                        drawRoundRect(
                            color = color,
                            topLeft = Offset(left, top),
                            size = Size(barWidth, barHeight),
                            cornerRadius = corner,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    months.forEachIndexed { index, point ->
                        val isHighlighted = index == selectedIndex
                        Text(
                            text = point.month,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            fontSize = 11.sp,
                            fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.Medium,
                            color = when {
                                isHighlighted && index == months.lastIndex -> primaryOrange
                                isHighlighted -> secondaryBlue
                                else -> icon
                            },
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}
