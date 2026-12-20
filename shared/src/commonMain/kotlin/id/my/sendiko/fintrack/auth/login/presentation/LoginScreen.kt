package id.my.sendiko.fintrack.auth.login.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import fintrack.composeapp.generated.resources.Res
import fintrack.composeapp.generated.resources.app_name
import fintrack.composeapp.generated.resources.fintrack_white
import fintrack.composeapp.generated.resources.forgot_password
import fintrack.composeapp.generated.resources.link_account_banner
import fintrack.composeapp.generated.resources.link_account_dismiss
import fintrack.composeapp.generated.resources.link_account_message
import fintrack.composeapp.generated.resources.link_account_title
import fintrack.composeapp.generated.resources.login_hint_2
import fintrack.composeapp.generated.resources.login_title
import fintrack.composeapp.generated.resources.or
import fintrack.composeapp.generated.resources.password_hint
import fintrack.composeapp.generated.resources.password_label
import fintrack.composeapp.generated.resources.register_hint_2
import fintrack.composeapp.generated.resources.track_save_grow
import fintrack.composeapp.generated.resources.username_hint
import fintrack.composeapp.generated.resources.username_label
import fintrack.composeapp.generated.resources.youre_in_charge
import id.my.sendiko.fintrack.auth.core.presentation.components.GoogleSignInButton
import id.my.sendiko.fintrack.core.navigation.ChangePasswordDestination
import id.my.sendiko.fintrack.core.navigation.DashboardDestination
import id.my.sendiko.fintrack.core.navigation.OnboardingDestination
import id.my.sendiko.fintrack.core.navigation.RegisterDestination
import id.my.sendiko.fintrack.core.presentation.NotificationBox
import id.my.sendiko.fintrack.core.presentation.textfields.BaseTextField
import id.my.sendiko.fintrack.core.presentation.textfields.SecureTextField
import id.my.sendiko.fintrack.core.presentation.theme.FinTrackTheme
import id.my.sendiko.fintrack.core.presentation.theme.aliceBlue
import id.my.sendiko.fintrack.core.presentation.theme.icon
import id.my.sendiko.fintrack.core.presentation.theme.primaryOrange
import id.my.sendiko.fintrack.core.presentation.theme.secondaryBlue
import id.my.sendiko.fintrack.core.presentation.theme.utilityWhite
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Duration.Companion.seconds

@Composable
fun LoginScreen(
    state: LoginState,
    onEvent: (LoginEvent) -> Unit,
    onNavigate: (Any) -> Unit
) {
    val focusManager = LocalFocusManager.current

    LaunchedEffect(state.isSuccess) {
        if (state.isSuccess) {
            delay(1.seconds)
            onNavigate(DashboardDestination)
        }
    }

    LaunchedEffect(state.navigateToOnboarding) {
        if (state.navigateToOnboarding) {
            delay(1.seconds)
            onNavigate(OnboardingDestination)
        }
    }

    if (state.showLinkAccountDialog) {
        AlertDialog(
            onDismissRequest = { onEvent(LoginEvent.OnDismissLinkAccountDialog) },
            title = {
                Text(
                    text = stringResource(Res.string.link_account_title),
                    fontWeight = FontWeight.Bold,
                )
            },
            text = {
                Text(text = stringResource(Res.string.link_account_message))
            },
            confirmButton = {
                TextButton(
                    onClick = { onEvent(LoginEvent.OnDismissLinkAccountDialog) },
                ) {
                    Text(
                        text = stringResource(Res.string.login_title),
                        fontWeight = FontWeight.Bold,
                        color = secondaryBlue,
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { onEvent(LoginEvent.OnDismissLinkAccountDialog) },
                ) {
                    Text(text = stringResource(Res.string.link_account_dismiss))
                }
            },
        )
    }

    NotificationBox(
        message = state.message,
        isLoading = state.isLoading,
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = primaryOrange,
            topBar = {
                TopAppBar(
                    title = {
                        Image(
                            painter = painterResource(Res.drawable.fintrack_white),
                            contentDescription = stringResource(Res.string.app_name)
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = primaryOrange
                    )
                )
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .padding(PaddingValues(top = paddingValues.calculateTopPadding()))
                    .fillMaxSize()
            ) {
                Column(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .fillMaxWidth(),
                ) {
                    Text(
                        text = stringResource(Res.string.track_save_grow),
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = stringResource(Res.string.youre_in_charge),
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                        color = secondaryBlue,
                        textDecoration = TextDecoration.Underline
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Surface(
                    color = utilityWhite,
                    modifier = Modifier.weight(1f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                ) {
                    Column(
                        modifier = Modifier
                            .verticalScroll(rememberScrollState())
                            .padding(32.dp),
                        verticalArrangement = Arrangement.spacedBy(
                            space = 16.dp,
                            alignment = Alignment.Top
                        )
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = stringResource(Res.string.login_title),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = stringResource(Res.string.login_hint_2),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        if (!state.pendingLinkIdToken.isNullOrBlank() && !state.showLinkAccountDialog) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = aliceBlue,
                                border = BorderStroke(1.dp, secondaryBlue.copy(alpha = 0.2f)),
                            ) {
                                Text(
                                    text = stringResource(Res.string.link_account_banner),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = secondaryBlue,
                                    modifier = Modifier.padding(12.dp),
                                )
                            }
                        }
                        Column {
                            Text(
                                text = stringResource(Res.string.username_label),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            BaseTextField(
                                modifier = Modifier.fillMaxWidth(),
                                value = state.username,
                                onValueChange = { onEvent(LoginEvent.OnUsernameChanged(it)) },
                                hint = stringResource(Res.string.username_hint),
                                imeAction = ImeAction.Next,
                                onImeAction = { focusManager.moveFocus(FocusDirection.Down) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = stringResource(Res.string.username_label)
                                    )
                                }
                            )
                        }
                        Column {
                            Text(
                                text = stringResource(Res.string.password_label),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            SecureTextField(
                                modifier = Modifier.fillMaxWidth(),
                                value = state.password,
                                onValueChange = { onEvent(LoginEvent.OnPasswordChanged(it)) },
                                hint = stringResource(Res.string.password_hint),
                                onVisibilityChanged = { onEvent(LoginEvent.OnPasswordVisibilityChanged(it)) },
                                isVisible = state.isPasswordVisible,
                                imeAction = ImeAction.Done,
                                onImeAction = { onEvent(LoginEvent.OnLogin) }
                            )
                        }
                        Button(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            contentPadding = PaddingValues(vertical = 16.dp),
                            enabled = !state.isLoading,
                            onClick = {
                                onEvent(LoginEvent.OnLogin)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = secondaryBlue,
                            )
                        ) {
                            Text(
                                text = stringResource(Res.string.login_title),
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            HorizontalDivider(
                                modifier = Modifier.weight(1f),
                                color = icon.copy(alpha = 0.2f),
                            )
                            Text(
                                text = stringResource(Res.string.or),
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.labelMedium
                            )
                            HorizontalDivider(
                                modifier = Modifier.weight(1f),
                                color = icon.copy(alpha = 0.2f),
                            )
                        }
                        GoogleSignInButton(
                            onClick = { onEvent(LoginEvent.OnGoogleSignIn) },
                            enabled = !state.isLoading,
                        )
                        TextButton(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            contentPadding = PaddingValues(vertical = 12.dp),
                            onClick = {
                                onNavigate(RegisterDestination)
                            },
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = secondaryBlue
                            )
                        ) {
                            Text(
                                text = stringResource(Res.string.register_hint_2),
                                fontWeight = FontWeight.Bold
                            )
                        }
                        TextButton(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            contentPadding = PaddingValues(vertical = 12.dp),
                            onClick = { onNavigate(ChangePasswordDestination) },
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = secondaryBlue
                            )
                        ) {
                            Text(
                                text = stringResource(Res.string.forgot_password),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
fun LoginScreenPrev() {
    FinTrackTheme {
        LoginScreen(
            state = LoginState(),
            onEvent = {  },
            onNavigate = {  }
        )
    }
}
