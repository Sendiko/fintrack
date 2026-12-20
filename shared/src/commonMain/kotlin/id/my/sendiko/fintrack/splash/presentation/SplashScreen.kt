package id.my.sendiko.fintrack.splash.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import fintrack.composeapp.generated.resources.Res
import fintrack.composeapp.generated.resources.app_name
import fintrack.composeapp.generated.resources.fintrack_blue
import id.my.sendiko.fintrack.core.navigation.DashboardDestination
import id.my.sendiko.fintrack.core.navigation.LoginDestination
import id.my.sendiko.fintrack.core.navigation.OnboardingDestination
import id.my.sendiko.fintrack.core.presentation.theme.FinTrackTheme
import id.my.sendiko.fintrack.core.presentation.theme.utilityWhite
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Duration.Companion.seconds

@Composable
fun SplashScreen(
    modifier: Modifier = Modifier,
    state: SplashState,
    onNavigate: (Any) -> Unit
) {

    LaunchedEffect(state.isLoaded) {
        if (!state.isLoaded) return@LaunchedEffect
        delay(1.seconds)
        when {
            state.token.isBlank() -> onNavigate(LoginDestination)
            state.isOnboardingPending -> onNavigate(OnboardingDestination)
            else -> onNavigate(DashboardDestination)
        }
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = utilityWhite
    ) {
        Box(
            contentAlignment = Alignment.Center
        ) {
            Image(
                modifier = Modifier.padding(64.dp),
                painter = painterResource(Res.drawable.fintrack_blue),
                contentDescription = stringResource(Res.string.app_name)
            )
        }
    }
}

@Preview
@Composable
fun SplashScreenPrev() {
    FinTrackTheme {
        SplashScreen(
            state = SplashState(),
            modifier = Modifier,
            onNavigate = {}
        )
    }
}