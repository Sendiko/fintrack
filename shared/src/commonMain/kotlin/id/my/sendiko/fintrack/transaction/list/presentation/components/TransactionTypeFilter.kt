package id.my.sendiko.fintrack.transaction.list.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fintrack.composeapp.generated.resources.Res
import fintrack.composeapp.generated.resources.all_label
import fintrack.composeapp.generated.resources.filter_expense_label
import fintrack.composeapp.generated.resources.filter_income_label
import id.my.sendiko.fintrack.core.presentation.theme.FinTrackTheme
import id.my.sendiko.fintrack.core.presentation.theme.greenApproved
import id.my.sendiko.fintrack.core.presentation.theme.primaryOrange
import id.my.sendiko.fintrack.core.presentation.theme.redError
import id.my.sendiko.fintrack.core.presentation.theme.secondaryBlue
import id.my.sendiko.fintrack.core.presentation.theme.utilityWhite
import id.my.sendiko.fintrack.transaction.core.domain.model.TransactionType
import id.my.sendiko.fintrack.transaction.core.domain.model.TransactionType.EXPENSE
import id.my.sendiko.fintrack.transaction.core.domain.model.TransactionType.INCOME
import org.jetbrains.compose.resources.stringResource

private data class FilterOption(
    val type: TransactionType?,
    val label: String,
)

@Composable
fun TransactionTypeFilter(
    modifier: Modifier = Modifier,
    selectedType: TransactionType?,
    onTypeSelected: (TransactionType?) -> Unit,
) {
    val allLabel = stringResource(Res.string.all_label)
    val expenseLabel = stringResource(Res.string.filter_expense_label)
    val incomeLabel = stringResource(Res.string.filter_income_label)
    val options = remember(allLabel, expenseLabel, incomeLabel) {
        listOf(
            FilterOption(type = null, label = allLabel),
            FilterOption(type = EXPENSE, label = expenseLabel),
            FilterOption(type = INCOME, label = incomeLabel),
        )
    }
    val selectedIndex = options.indexOfFirst { it.type == selectedType }.coerceAtLeast(0)
    val targetIndicatorColor = when (selectedType) {
        null -> primaryOrange
        EXPENSE -> redError
        INCOME -> greenApproved
    }
    val indicatorColor by animateColorAsState(
        targetValue = targetIndicatorColor,
        animationSpec = tween(durationMillis = 220),
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(42.dp)
            .clip(CircleShape)
            .background(secondaryBlue)
            .padding(4.dp),
    ) {
        val segmentWidth = maxWidth / options.size
        val indicatorOffset by animateDpAsState(
            targetValue = segmentWidth * selectedIndex,
            animationSpec = tween(durationMillis = 220),
        )

        Box(
            modifier = Modifier
                .offset(x = indicatorOffset)
                .width(segmentWidth)
                .fillMaxHeight()
                .clip(CircleShape)
                .background(indicatorColor),
        )

        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            options.forEach { option ->
                val isSelected = option.type == selectedType
                val textColor by animateColorAsState(
                    targetValue = if (isSelected) utilityWhite else utilityWhite.copy(alpha = 0.7f),
                    animationSpec = tween(durationMillis = 220),
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) {
                            onTypeSelected(option.type)
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = option.label,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.3.sp,
                        ),
                        color = textColor,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun TransactionTypeFilterPreview() {
    FinTrackTheme {
        Box(
            modifier = Modifier
                .background(utilityWhite)
                .padding(16.dp),
        ) {
            TransactionTypeFilter(
                selectedType = null,
                onTypeSelected = {},
            )
        }
    }
}
