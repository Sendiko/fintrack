package id.my.sendiko.fintrack.analysis.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fintrack.composeapp.generated.resources.Res
import fintrack.composeapp.generated.resources.analysis_budget_used
import fintrack.composeapp.generated.resources.analysis_category_empty
import fintrack.composeapp.generated.resources.analysis_category_title
import fintrack.composeapp.generated.resources.analysis_hide_unused_categories
import fintrack.composeapp.generated.resources.analysis_no_budget
import fintrack.composeapp.generated.resources.analysis_of_total
import fintrack.composeapp.generated.resources.analysis_show_unused_categories
import id.my.sendiko.fintrack.analysis.domain.model.CategorySpending
import id.my.sendiko.fintrack.core.presentation.icon.CategoryIcon
import id.my.sendiko.fintrack.core.presentation.rupiah.toCompactRupiah
import id.my.sendiko.fintrack.core.presentation.rupiah.toRupiah
import id.my.sendiko.fintrack.core.presentation.theme.icon
import id.my.sendiko.fintrack.core.presentation.theme.primaryOrange
import id.my.sendiko.fintrack.core.presentation.theme.redError
import id.my.sendiko.fintrack.core.presentation.theme.secondaryBlue
import id.my.sendiko.fintrack.core.presentation.theme.utilityBlack
import id.my.sendiko.fintrack.core.presentation.toComposeColor
import org.jetbrains.compose.resources.stringResource

@Composable
fun CategoryBreakdownCard(
    categories: List<CategorySpending>,
    totalSpending: Double,
    showUnusedCategories: Boolean,
    onToggleUnusedCategories: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeCategories = categories.filter { it.amount > 0.0 }
    val unusedCategories = categories.filter { it.amount <= 0.0 }
    val displayed = if (showUnusedCategories) categories else activeCategories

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
                text = stringResource(Res.string.analysis_category_title),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = utilityBlack,
                ),
            )

            Spacer(modifier = Modifier.height(14.dp))

            if (activeCategories.isEmpty() && !showUnusedCategories) {
                Text(
                    text = stringResource(Res.string.analysis_category_empty),
                    style = MaterialTheme.typography.bodyMedium.copy(color = icon),
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 20.dp),
                )
            } else {
                if (activeCategories.isNotEmpty() && totalSpending > 0.0) {
                    CategoryDonutChart(
                        categories = activeCategories,
                        totalSpending = totalSpending,
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .padding(vertical = 4.dp),
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }

                displayed.forEachIndexed { index, item ->
                    CategoryBreakdownRow(item = item)
                    if (index < displayed.lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 12.dp),
                            color = Color(0xFFF1F5F9),
                        )
                    }
                }
            }

            if (unusedCategories.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                TextButton(
                    onClick = onToggleUnusedCategories,
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                ) {
                    Text(
                        text = if (showUnusedCategories) {
                            stringResource(Res.string.analysis_hide_unused_categories)
                        } else {
                            stringResource(
                                Res.string.analysis_show_unused_categories,
                                unusedCategories.size,
                            )
                        },
                        color = primaryOrange,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryDonutChart(
    categories: List<CategorySpending>,
    totalSpending: Double,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.size(164.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(148.dp)) {
            val strokeWidth = 22.dp.toPx()
            val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
            val gapDegrees = if (categories.size > 1) 2.5f else 0f
            var startAngle = -90f

            categories.forEach { item ->
                val rawSweep = ((item.amount / totalSpending) * 360.0).toFloat()
                val sweep = (rawSweep - gapDegrees).coerceAtLeast(1f)
                drawArc(
                    color = item.colorHex.toComposeColor(),
                    startAngle = startAngle,
                    sweepAngle = sweep,
                    useCenter = false,
                    style = stroke,
                )
                startAngle += rawSweep
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "${categories.size}",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = secondaryBlue,
            )
            Text(
                text = totalSpending.toCompactRupiah(),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = icon,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun CategoryBreakdownRow(
    item: CategorySpending,
) {
    val categoryColor = item.colorHex.toComposeColor()
    val hasBudget = item.budget > 0.0
    val budgetProgressColor = when {
        item.percentageOfBudget > 100.0 -> redError
        item.percentageOfBudget >= 80.0 -> primaryOrange
        else -> categoryColor
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(categoryColor.copy(alpha = 0.14f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                CategoryIcon(
                    iconKey = item.icon,
                    contentDescription = item.name,
                    tint = categoryColor,
                    modifier = Modifier.size(20.dp),
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = utilityBlack,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(
                        Res.string.analysis_of_total,
                        item.percentageOfTotal.formatPercentage(),
                    ),
                    fontSize = 12.sp,
                    color = icon,
                    maxLines = 1,
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = item.amount.toRupiah(),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = secondaryBlue,
                    maxLines = 1,
                )
                Text(
                    text = if (hasBudget) {
                        stringResource(
                            Res.string.analysis_budget_used,
                            item.percentageOfBudget.formatPercentage(),
                            item.budget.toCompactRupiah(),
                        )
                    } else {
                        stringResource(Res.string.analysis_no_budget)
                    },
                    fontSize = 11.sp,
                    fontWeight = if (item.percentageOfBudget > 100.0) {
                        FontWeight.Bold
                    } else {
                        FontWeight.Medium
                    },
                    color = if (item.percentageOfBudget > 100.0) redError else icon,
                    maxLines = 1,
                )
            }
        }

        if (hasBudget) {
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFF1F5F9)),
            ) {
                val fraction = (item.percentageOfBudget / 100.0).toFloat().coerceIn(0f, 1f)
                if (fraction > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(fraction)
                            .clip(CircleShape)
                            .background(budgetProgressColor),
                    )
                }
            }
        }
    }
}
