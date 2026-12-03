package id.my.sendiko.fintrack.wallet.form.presentation.components

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import fintrack.composeapp.generated.resources.Res
import fintrack.composeapp.generated.resources.back
import id.my.sendiko.fintrack.core.presentation.buttons.RoundedIconButton
import id.my.sendiko.fintrack.core.presentation.theme.FinTrackTheme
import id.my.sendiko.fintrack.core.presentation.theme.icon
import id.my.sendiko.fintrack.core.presentation.theme.utilityWhite
import org.jetbrains.compose.resources.stringResource

@Composable
fun FormWalletTopBar(
    title: String,
    onNavigate: () -> Unit,
    actions: @Composable RowScope.() -> Unit = {}
) {
    CenterAlignedTopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = utilityWhite,
            actionIconContentColor = icon
        ),
        title = {
            Text(
                text = title,
                fontWeight = FontWeight.Bold
            )
        },
        navigationIcon = {
            RoundedIconButton(
                icon = Icons.AutoMirrored.Default.ArrowBack,
                onClick = onNavigate,
                contentDescription = stringResource(Res.string.back)
            )
        },
        actions = actions
    )
}

@Preview
@Composable
fun FormWalletTopBarPrev() {
    FinTrackTheme {
        FormWalletTopBar(
            title = "Dompet Anda",
            onNavigate = {  }
        )
    }
}