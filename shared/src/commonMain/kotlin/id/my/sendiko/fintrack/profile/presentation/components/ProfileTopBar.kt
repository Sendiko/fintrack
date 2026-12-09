package id.my.sendiko.fintrack.profile.presentation.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import fintrack.composeapp.generated.resources.Res
import fintrack.composeapp.generated.resources.back
import fintrack.composeapp.generated.resources.edit_profile
import fintrack.composeapp.generated.resources.profile_title
import id.my.sendiko.fintrack.core.presentation.buttons.RoundedIconButton
import id.my.sendiko.fintrack.core.presentation.theme.FinTrackTheme
import id.my.sendiko.fintrack.core.presentation.theme.icon
import id.my.sendiko.fintrack.core.presentation.theme.utilityBlack
import id.my.sendiko.fintrack.core.presentation.theme.utilityWhite
import org.jetbrains.compose.resources.stringResource

@Composable
fun ProfileTopBar(
    modifier: Modifier = Modifier,
    title: String = stringResource(Res.string.profile_title),
    onBackClick: () -> Unit,
    onEditClick: () -> Unit,
) {
    CenterAlignedTopAppBar(
        modifier = modifier,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = utilityWhite,
            titleContentColor = utilityBlack,
            actionIconContentColor = icon,
        ),
        title = {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
            )
        },
        navigationIcon = {
            RoundedIconButton(
                modifier = Modifier.padding(start = 8.dp),
                icon = Icons.AutoMirrored.Default.ArrowBack,
                onClick = onBackClick,
                contentDescription = stringResource(Res.string.back),
            )
        },
        actions = {
            RoundedIconButton(
                modifier = Modifier.padding(end = 8.dp),
                icon = Icons.Outlined.Edit,
                onClick = onEditClick,
                contentDescription = stringResource(Res.string.edit_profile),
            )
        },
    )
}

@Preview
@Composable
private fun ProfileTopBarPrev() {
    FinTrackTheme {
        ProfileTopBar(
            onBackClick = {},
            onEditClick = {},
        )
    }
}
