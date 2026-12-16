package id.my.sendiko.fintrack.budget.detail.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import id.my.sendiko.fintrack.core.presentation.getColorAtPercentage
import id.my.sendiko.fintrack.core.presentation.theme.FinTrackTheme
import id.my.sendiko.fintrack.core.presentation.theme.surface

@Composable
fun BudgetProgressIndicator(
    modifier: Modifier = Modifier,
    totalPercentageUsed: Int,
) {
    val clampedRemaining = totalPercentageUsed.coerceIn(0, 100)
    val barColor = getColorAtPercentage(clampedRemaining)

    Box(
        modifier = modifier
            .height(10.dp)
            .clip(CircleShape)
            .background(surface),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(fraction = clampedRemaining / 100f)
                .fillMaxHeight()
                .background(
                    color = barColor,
                    shape = CircleShape,
                ),
        )
    }
}

@Preview
@Composable
fun BudgetProgressIndicatorPrev() {
    FinTrackTheme {
        Surface {
            BudgetProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                totalPercentageUsed = 100 - 35,
            )
        }
    }
}
