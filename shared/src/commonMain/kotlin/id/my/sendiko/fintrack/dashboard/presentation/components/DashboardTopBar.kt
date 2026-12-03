package id.my.sendiko.fintrack.dashboard.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import fintrack.composeapp.generated.resources.Res
import fintrack.composeapp.generated.resources.greeting
import fintrack.composeapp.generated.resources.notifications
import id.my.sendiko.fintrack.core.navigation.ListCategoryDestination
import id.my.sendiko.fintrack.core.presentation.buttons.RoundedIconButton
import id.my.sendiko.fintrack.core.presentation.theme.FinTrackTheme
import org.jetbrains.compose.resources.stringResource

@Composable
fun DashboardTopBar(
    modifier: Modifier = Modifier,
    username: String,
    onNavigate: (Any) -> Unit
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(Res.string.greeting),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = username,
                style = MaterialTheme.typography.titleLarge
            )
        }
        RoundedIconButton(
            icon = Icons.Default.Category,
            onClick = { onNavigate(ListCategoryDestination) },
            contentDescription = stringResource(Res.string.notifications)
        )
    }
}

@Preview
@Composable
fun DashboardTopBarPrev() {
    FinTrackTheme {
        Surface {
            DashboardTopBar(
                modifier = Modifier.fillMaxWidth(),
                username = "Sendiko",
                onNavigate = { }
            )
        }
    }
}