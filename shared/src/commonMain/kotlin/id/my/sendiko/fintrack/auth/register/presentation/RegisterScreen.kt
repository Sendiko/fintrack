package id.my.sendiko.fintrack.auth.register.presentation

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
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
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
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import fintrack.composeapp.generated.resources.Res
import fintrack.composeapp.generated.resources.app_name
import fintrack.composeapp.generated.resources.counts
import fintrack.composeapp.generated.resources.create_password_hint
import fintrack.composeapp.generated.resources.create_username_hint
import fintrack.composeapp.generated.resources.email_hint
import fintrack.composeapp.generated.resources.email_label
import fintrack.composeapp.generated.resources.every_transaction
import fintrack.composeapp.generated.resources.fintrack_white
import fintrack.composeapp.generated.resources.loading
import fintrack.composeapp.generated.resources.login_hint
import fintrack.composeapp.generated.resources.or
import fintrack.composeapp.generated.resources.password_label
import fintrack.composeapp.generated.resources.register_hint
import fintrack.composeapp.generated.resources.register_title
import fintrack.composeapp.generated.resources.terms_and_condition_agreement
import fintrack.composeapp.generated.resources.username_label
import id.my.sendiko.fintrack.auth.core.presentation.components.GoogleSignInButton
import id.my.sendiko.fintrack.core.navigation.DashboardDestination
import id.my.sendiko.fintrack.core.navigation.LoginDestination
import id.my.sendiko.fintrack.core.navigation.OnboardingDestination
import id.my.sendiko.fintrack.core.presentation.NotificationBox
import id.my.sendiko.fintrack.core.presentation.textfields.BaseTextField
import id.my.sendiko.fintrack.core.presentation.textfields.SecureTextField
import id.my.sendiko.fintrack.core.presentation.theme.FinTrackTheme
import id.my.sendiko.fintrack.core.presentation.theme.icon
import id.my.sendiko.fintrack.core.presentation.theme.primaryOrange
import id.my.sendiko.fintrack.core.presentation.theme.secondaryBlue
import id.my.sendiko.fintrack.core.presentation.theme.utilityWhite
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Duration.Companion.seconds

@Composable
fun RegisterScreen(
    state: RegisterState,
    onEvent: (RegisterEvent) -> Unit,
    onNavigate: (Any) -> Unit,
) {
    val focusManager = LocalFocusManager.current
    val uriHandler = LocalUriHandler.current

    LaunchedEffect(state.isSuccess) {
        if (state.isSuccess) {
            delay(1.seconds)
            onNavigate(LoginDestination)
        }
    }

    LaunchedEffect(state.navigateToDashboard) {
        if (state.navigateToDashboard) {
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

    NotificationBox(
        message = state.message,
        isLoading = state.isLoading,
        content = {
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
                            text = stringResource(Res.string.every_transaction),
                            style = MaterialTheme.typography.displaySmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = stringResource(Res.string.counts),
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
                                    text = stringResource(Res.string.register_title),
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = stringResource(Res.string.register_hint),
                                    style = MaterialTheme.typography.bodyMedium
                                )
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
                                    onValueChange = { onEvent(RegisterEvent.OnUsernameChanged(it)) },
                                    hint = stringResource(Res.string.create_username_hint),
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
                                    text = stringResource(Res.string.email_label),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                BaseTextField(
                                    modifier = Modifier.fillMaxWidth(),
                                    value = state.email,
                                    onValueChange = { onEvent(RegisterEvent.OnEmailChanged(it)) },
                                    hint = stringResource(Res.string.email_hint),
                                    keyboardType = KeyboardType.Email,
                                    imeAction = ImeAction.Next,
                                    onImeAction = { focusManager.moveFocus(FocusDirection.Down) },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.Email,
                                            contentDescription = stringResource(Res.string.email_label)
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
                                    onValueChange = { onEvent(RegisterEvent.OnPasswordChanged(it)) },
                                    hint = stringResource(Res.string.create_password_hint),
                                    onVisibilityChanged = {
                                        onEvent(
                                            RegisterEvent.OnPasswordVisibilityChanged(
                                                it
                                            )
                                        )
                                    },
                                    isVisible = state.passwordVisible,
                                    imeAction = ImeAction.Done,
                                    onImeAction = { onEvent(RegisterEvent.OnRegisterClicked) }
                                )
                            }
                            Surface(
                                onClick = { onEvent(RegisterEvent.OnTermsCheckChanged(!state.termsChecked)) }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = state.termsChecked,
                                        onCheckedChange = {
                                            onEvent(
                                                RegisterEvent.OnTermsCheckChanged(
                                                    !state.termsChecked
                                                )
                                            )
                                        },
                                        colors = CheckboxDefaults.colors(
                                            checkedColor = secondaryBlue,
                                            checkmarkColor = utilityWhite,
                                        )
                                    )
                                    Surface(
                                        onClick = { uriHandler.openUri("https://fintrack.sendiko.dev") }
                                    ) {
                                        Text(
                                            text = stringResource(Res.string.terms_and_condition_agreement),
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                            }
                            Button(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                contentPadding = PaddingValues(vertical = 16.dp),
                                enabled = !state.isLoading,
                                onClick = {
                                    onEvent(RegisterEvent.OnRegisterClicked)
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = secondaryBlue,
                                )
                            ) {
                                Text(
                                    text = if (state.isLoading)
                                        stringResource(Res.string.loading)
                                    else stringResource(Res.string.register_title),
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
                                    style = MaterialTheme.typography.labelMedium,
                                )
                                HorizontalDivider(
                                    modifier = Modifier.weight(1f),
                                    color = icon.copy(alpha = 0.2f),
                                )
                            }
                            GoogleSignInButton(
                                onClick = { onEvent(RegisterEvent.OnGoogleSignIn) },
                                enabled = !state.isLoading,
                            )
                            TextButton(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                contentPadding = PaddingValues(vertical = 12.dp),
                                onClick = { onNavigate(LoginDestination) },
                                colors = ButtonDefaults.textButtonColors(
                                    contentColor = secondaryBlue
                                )
                            ) {
                                Text(
                                    text = stringResource(Res.string.login_hint),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    )

}

@Preview
@Composable
fun RegisterScreenPrev() {
    FinTrackTheme {
        RegisterScreen(
            state = RegisterState(),
            onEvent = { },
            onNavigate = { }
        )
    }
}
