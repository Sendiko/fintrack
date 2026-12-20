package id.my.sendiko.fintrack.dashboard.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Person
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
import fintrack.composeapp.generated.resources.profile_title
import id.my.sendiko.fintrack.core.navigation.ProfileDestination
import id.my.sendiko.fintrack.core.presentation.buttons.RoundedIconButton
import id.my.sendiko.fintrack.core.presentation.theme.FinTrackTheme
import id.my.sendiko.fintrack.core.presentation.theme.secondaryBlue
import id.my.sendiko.fintrack.profile.presentation.components.ProfileAvatar
import org.jetbrains.compose.resources.stringResource

@Composable
fun DashboardTopBar(
    modifier: Modifier = Modifier,
    username: String,
    profilePhotoUrl: String? = null,
    onNavigate: (Any) -> Unit
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ProfileAvatar(
            name = username,
            profilePhotoUrl = profilePhotoUrl,
            size = 44.dp,
            borderColor = secondaryBlue.copy(alpha = 0.2f),
            backgroundColor = secondaryBlue.copy(alpha = 0.12f),
            initialsColor = secondaryBlue,
            onClick = { onNavigate(ProfileDestination) },
        )
        Spacer(modifier = Modifier.width(12.dp))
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
            icon = Icons.Outlined.Person,
            onClick = { onNavigate(ProfileDestination) },
            contentDescription = stringResource(Res.string.profile_title)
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
