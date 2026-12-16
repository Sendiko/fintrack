package id.my.sendiko.fintrack.budget.detail.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fintrack.composeapp.generated.resources.Res
import fintrack.composeapp.generated.resources.budget_active
import fintrack.composeapp.generated.resources.budget_expired
import id.my.sendiko.fintrack.core.presentation.theme.FinTrackTheme
import id.my.sendiko.fintrack.core.presentation.theme.icon
import id.my.sendiko.fintrack.core.presentation.theme.primaryOrange
import id.my.sendiko.fintrack.core.presentation.theme.surface
import org.jetbrains.compose.resources.stringResource

@Composable
fun BudgetStatusChip(
    modifier: Modifier = Modifier,
    isActive: Boolean,
) {
    val containerColor = if (isActive) primaryOrange.copy(alpha = 0.14f) else surface
    val contentColor = if (isActive) primaryOrange else icon

    Surface(
        modifier = modifier,
        color = containerColor,
        shape = CircleShape,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(contentColor),
            )
            Text(
                text = stringResource(
                    resource = if (isActive) Res.string.budget_active else Res.string.budget_expired,
                ),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = contentColor,
                ),
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

@Preview
@Composable
fun BudgetStatusChipPrev() {
    FinTrackTheme {
        Surface {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                BudgetStatusChip(isActive = true)
                BudgetStatusChip(isActive = false)
            }
        }
    }
}
