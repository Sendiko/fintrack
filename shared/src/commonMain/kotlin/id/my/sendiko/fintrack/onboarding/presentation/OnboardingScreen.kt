package id.my.sendiko.fintrack.onboarding.presentation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import fintrack.composeapp.generated.resources.Res
import fintrack.composeapp.generated.resources.onboarding_category_save_and_next
import fintrack.composeapp.generated.resources.onboarding_finish
import fintrack.composeapp.generated.resources.onboarding_next
import fintrack.composeapp.generated.resources.onboarding_save_and_start
import fintrack.composeapp.generated.resources.onboarding_skip_and_start
import fintrack.composeapp.generated.resources.onboarding_skip_step
import fintrack.composeapp.generated.resources.onboarding_wallet_add_and_next
import id.my.sendiko.fintrack.core.navigation.DashboardDestination
import id.my.sendiko.fintrack.core.presentation.NotificationBox
import id.my.sendiko.fintrack.core.presentation.theme.FinTrackTheme
import id.my.sendiko.fintrack.core.presentation.theme.icon
import id.my.sendiko.fintrack.core.presentation.theme.primaryOrange
import id.my.sendiko.fintrack.core.presentation.theme.secondaryBlue
import id.my.sendiko.fintrack.core.presentation.theme.utilityWhite
import id.my.sendiko.fintrack.onboarding.domain.OnboardingStep
import id.my.sendiko.fintrack.onboarding.presentation.components.BudgetSetupStep
import id.my.sendiko.fintrack.onboarding.presentation.components.CategorySetupStep
import id.my.sendiko.fintrack.onboarding.presentation.components.OnboardingHeader
import id.my.sendiko.fintrack.onboarding.presentation.components.WalletSetupStep
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Duration.Companion.seconds

@Composable
fun OnboardingScreen(
    state: OnboardingState,
    onEvent: (OnboardingEvent) -> Unit,
    onNavigate: (Any) -> Unit,
) {
    LaunchedEffect(state.isCompleted) {
        if (state.isCompleted) {
            onNavigate(DashboardDestination)
        }
    }

    LaunchedEffect(state.message) {
        if (state.message.isNotBlank()) {
            delay(2.seconds)
            onEvent(OnboardingEvent.OnClearMessage)
        }
    }

    NotificationBox(
        message = state.message,
        isLoading = state.isLoading,
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = utilityWhite,
            topBar = {
                OnboardingHeader(
                    currentStep = state.currentStep,
                    onBackClick = { onEvent(OnboardingEvent.OnBackStep) },
                    onSkipClick = { onEvent(OnboardingEvent.OnSkipAll) },
                )
            },
            bottomBar = {
                OnboardingBottomBar(
                    state = state,
                    onEvent = onEvent,
                )
            },
        ) { innerPadding ->
            AnimatedContent(
                targetState = state.currentStep,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                transitionSpec = {
                    val forward = targetState.stepNumber >= initialState.stepNumber
                    if (forward) {
                        (slideInHorizontally { it / 3 } + fadeIn()) togetherWith
                            (slideOutHorizontally { -it / 3 } + fadeOut())
                    } else {
                        (slideInHorizontally { -it / 3 } + fadeIn()) togetherWith
                            (slideOutHorizontally { it / 3 } + fadeOut())
                    }
                },
            ) { step ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                ) {
                    when (step) {
                        OnboardingStep.WALLET -> WalletSetupStep(
                            state = state,
                            onEvent = onEvent,
                        )
                        OnboardingStep.CATEGORY -> CategorySetupStep(
                            state = state,
                            onEvent = onEvent,
                        )
                        OnboardingStep.BUDGET -> BudgetSetupStep(
                            state = state,
                            onEvent = onEvent,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OnboardingBottomBar(
    state: OnboardingState,
    onEvent: (OnboardingEvent) -> Unit,
) {
    Surface(
        color = utilityWhite,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding(),
        ) {
            HorizontalDivider(color = icon.copy(alpha = 0.12f))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                when (state.currentStep) {
                    OnboardingStep.WALLET -> {
                        val primaryLabel = if (state.walletName.isNotBlank()) {
                            stringResource(Res.string.onboarding_wallet_add_and_next)
                        } else {
                            stringResource(Res.string.onboarding_next)
                        }
                        Button(
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !state.isLoading,
                            shape = RoundedCornerShape(16.dp),
                            contentPadding = PaddingValues(vertical = 15.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = primaryOrange,
                                contentColor = utilityWhite,
                            ),
                            onClick = { onEvent(OnboardingEvent.OnWalletNext) },
                        ) {
                            Text(
                                text = primaryLabel,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        if (state.createdWallets.isEmpty()) {
                            TextButton(
                                modifier = Modifier.fillMaxWidth(),
                                enabled = !state.isLoading,
                                onClick = { onEvent(OnboardingEvent.OnSkipCurrentStep) },
                            ) {
                                Text(
                                    text = stringResource(Res.string.onboarding_skip_step),
                                    color = icon,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }

                    OnboardingStep.CATEGORY -> {
                        val primaryLabel = if (state.selectedCategoriesCount > 0) {
                            stringResource(
                                Res.string.onboarding_category_save_and_next,
                                state.selectedCategoriesCount,
                            )
                        } else {
                            stringResource(Res.string.onboarding_next)
                        }
                        Button(
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !state.isLoading,
                            shape = RoundedCornerShape(16.dp),
                            contentPadding = PaddingValues(vertical = 15.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = primaryOrange,
                                contentColor = utilityWhite,
                            ),
                            onClick = { onEvent(OnboardingEvent.OnCategoryNext) },
                        ) {
                            Text(
                                text = primaryLabel,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }

                    OnboardingStep.BUDGET -> {
                        if (state.createdWallets.isNotEmpty()) {
                            Button(
                                modifier = Modifier.fillMaxWidth(),
                                enabled = !state.isLoading,
                                shape = RoundedCornerShape(16.dp),
                                contentPadding = PaddingValues(vertical = 15.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = primaryOrange,
                                    contentColor = utilityWhite,
                                ),
                                onClick = { onEvent(OnboardingEvent.OnSaveBudgetAndFinish) },
                            ) {
                                Text(
                                    text = stringResource(Res.string.onboarding_save_and_start),
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            TextButton(
                                modifier = Modifier.fillMaxWidth(),
                                enabled = !state.isLoading,
                                onClick = { onEvent(OnboardingEvent.OnSkipAll) },
                            ) {
                                Text(
                                    text = stringResource(Res.string.onboarding_skip_and_start),
                                    color = secondaryBlue,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        } else {
                            Button(
                                modifier = Modifier.fillMaxWidth(),
                                enabled = !state.isLoading,
                                shape = RoundedCornerShape(16.dp),
                                contentPadding = PaddingValues(vertical = 15.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = secondaryBlue,
                                    contentColor = utilityWhite,
                                ),
                                onClick = { onEvent(OnboardingEvent.OnSkipAll) },
                            ) {
                                Text(
                                    text = stringResource(Res.string.onboarding_finish),
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun OnboardingScreenPreview() {
    FinTrackTheme {
        OnboardingScreen(
            state = OnboardingState(),
            onEvent = {},
            onNavigate = {},
        )
    }
}
