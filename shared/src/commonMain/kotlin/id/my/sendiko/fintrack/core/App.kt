package id.my.sendiko.fintrack.core

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import id.my.sendiko.fintrack.core.notification.PushNotificationManager
import id.my.sendiko.fintrack.core.notification.domain.NotificationPayload
import id.my.sendiko.fintrack.core.preferences.PreferenceRepository
import id.my.sendiko.fintrack.auth.changepassword.presentation.ChangePasswordScreen
import id.my.sendiko.fintrack.auth.changepassword.presentation.ChangePasswordViewModel
import id.my.sendiko.fintrack.auth.login.presentation.LoginScreen
import id.my.sendiko.fintrack.auth.login.presentation.LoginViewModel
import id.my.sendiko.fintrack.auth.register.presentation.RegisterScreen
import id.my.sendiko.fintrack.auth.register.presentation.RegisterViewModel
import id.my.sendiko.fintrack.budget.detail.presentation.DetailBudgetScreen
import id.my.sendiko.fintrack.budget.detail.presentation.DetailBudgetViewModel
import id.my.sendiko.fintrack.budget.form.presentation.FormBudgetScreen
import id.my.sendiko.fintrack.budget.form.presentation.FormBudgetViewModel
import id.my.sendiko.fintrack.budget.list.presentation.ListBudgetScreen
import id.my.sendiko.fintrack.budget.list.presentation.ListBudgetViewModel
import id.my.sendiko.fintrack.category.form.presentation.FormCategoryScreen
import id.my.sendiko.fintrack.category.form.presentation.FormCategoryViewModel
import id.my.sendiko.fintrack.category.list.presentation.ListCategoryScreen
import id.my.sendiko.fintrack.category.list.presentation.ListCategoryViewModel
import id.my.sendiko.fintrack.analysis.presentation.AnalysisScreen
import id.my.sendiko.fintrack.analysis.presentation.AnalysisViewModel
import id.my.sendiko.fintrack.core.navigation.AnalysisDestination
import id.my.sendiko.fintrack.core.navigation.ChangePasswordDestination
import id.my.sendiko.fintrack.core.navigation.DashboardDestination
import id.my.sendiko.fintrack.core.navigation.DetailBudgetDestination
import id.my.sendiko.fintrack.core.navigation.FormBudgetDestination
import id.my.sendiko.fintrack.core.navigation.FormCategoryDestination
import id.my.sendiko.fintrack.core.navigation.FormTransactionDestination
import id.my.sendiko.fintrack.core.navigation.FormWalletDestination
import id.my.sendiko.fintrack.core.navigation.ListBudgetDestination
import id.my.sendiko.fintrack.core.navigation.ListCategoryDestination
import id.my.sendiko.fintrack.core.navigation.ListTransactionDestination
import id.my.sendiko.fintrack.core.navigation.ListWalletDestination
import id.my.sendiko.fintrack.core.navigation.LoginDestination
import id.my.sendiko.fintrack.core.navigation.OnboardingDestination
import id.my.sendiko.fintrack.core.navigation.ProfileDestination
import id.my.sendiko.fintrack.core.navigation.RegisterDestination
import id.my.sendiko.fintrack.core.navigation.SplashDestination
import id.my.sendiko.fintrack.dashboard.presentation.DashboardScreen
import id.my.sendiko.fintrack.dashboard.presentation.DashboardViewModel
import id.my.sendiko.fintrack.onboarding.presentation.OnboardingScreen
import id.my.sendiko.fintrack.onboarding.presentation.OnboardingViewModel
import id.my.sendiko.fintrack.profile.presentation.ProfileScreen
import id.my.sendiko.fintrack.profile.presentation.ProfileViewModel
import id.my.sendiko.fintrack.splash.presentation.SplashScreen
import id.my.sendiko.fintrack.splash.presentation.SplashViewModel
import id.my.sendiko.fintrack.core.presentation.theme.FinTrackTheme
import id.my.sendiko.fintrack.transaction.core.domain.model.TransactionType
import id.my.sendiko.fintrack.transaction.form.presentation.FormTransactionScreen
import id.my.sendiko.fintrack.transaction.form.presentation.FormTransactionViewModel
import id.my.sendiko.fintrack.transaction.list.presentation.ListTransactionScreen
import id.my.sendiko.fintrack.transaction.list.presentation.ListTransactionViewModel
import id.my.sendiko.fintrack.wallet.form.presentation.FormWalletScreen
import id.my.sendiko.fintrack.wallet.form.presentation.FormWalletViewModel
import id.my.sendiko.fintrack.wallet.list.presentation.ListWalletScreen
import id.my.sendiko.fintrack.wallet.list.presentation.ListWalletViewModel
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
@Preview
fun App() {
    FinTrackTheme {
        val dashboardViewModel = koinViewModel<DashboardViewModel>()

        val navController = rememberNavController()

        val preferenceRepository = koinInject<PreferenceRepository>()
        val pushNotificationManager = koinInject<PushNotificationManager>()
        val token by preferenceRepository.getToken().collectAsStateWithLifecycle(initialValue = null)
        val pendingNotification by pushNotificationManager.pendingNotification.collectAsStateWithLifecycle()
        val currentBackStackEntry by navController.currentBackStackEntryAsState()

        LaunchedEffect(token) {
            val currentToken = token ?: return@LaunchedEffect
            if (currentToken.isBlank()) {
                val currentDestination = navController.currentDestination
                val isAuthOrSplash = currentDestination?.hasRoute<SplashDestination>() == true ||
                    currentDestination?.hasRoute<LoginDestination>() == true ||
                    currentDestination?.hasRoute<RegisterDestination>() == true ||
                    currentDestination?.hasRoute<ChangePasswordDestination>() == true
                if (!isAuthOrSplash) {
                    navController.navigate(SplashDestination) {
                        popUpTo(0)
                    }
                }
            }
        }

        LaunchedEffect(pendingNotification, currentBackStackEntry, token) {
            val payload = pendingNotification ?: return@LaunchedEffect
            if (token.isNullOrBlank()) return@LaunchedEffect

            val currentDestination = currentBackStackEntry?.destination ?: return@LaunchedEffect
            val isAuthOrSplash = currentDestination.hasRoute<SplashDestination>() ||
                currentDestination.hasRoute<LoginDestination>() ||
                currentDestination.hasRoute<RegisterDestination>() ||
                currentDestination.hasRoute<OnboardingDestination>() ||
                currentDestination.hasRoute<ChangePasswordDestination>()
            if (isAuthOrSplash) return@LaunchedEffect

            when (payload) {
                is NotificationPayload.MealReminder -> {
                    navController.navigate(
                        FormTransactionDestination(
                            type = TransactionType.EXPENSE.name,
                            initialDescription = payload.meal.displayLabel(),
                        )
                    )
                }

                is NotificationPayload.MonthlyAnalysis -> {
                    navController.navigate(
                        ListTransactionDestination(
                            year = payload.year,
                            month = payload.monthNumber,
                        )
                    )
                }

                is NotificationPayload.Unknown -> Unit
            }
            pushNotificationManager.consumePendingNotification()
        }

        NavHost(
                navController = navController,
                startDestination = SplashDestination,
                enterTransition = {
                    slideIntoContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Left,
                        animationSpec = tween(500)
                    )
                },
                exitTransition = {
                    slideOutOfContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Left,
                        animationSpec = tween(500)
                    )
                },
                popEnterTransition = {
                    slideIntoContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Right,
                        animationSpec = tween(500)
                    )
                },
                popExitTransition = {
                    slideOutOfContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Right,
                        animationSpec = tween(500)
                    )
                }
            ) {
                composable<SplashDestination> {
                    val viewModel = koinViewModel<SplashViewModel>()
                    val state by viewModel.state.collectAsStateWithLifecycle()
                    SplashScreen(
                        state = state,
                        onNavigate = { destination ->
                            navController.navigate(destination) {
                                popUpTo<SplashDestination> { inclusive = true }
                            }
                        }
                    )
                }
                composable<RegisterDestination> {
                    val viewModel = koinViewModel<RegisterViewModel>()
                    val state by viewModel.state.collectAsStateWithLifecycle()

                    RegisterScreen(
                        state = state,
                        onEvent = viewModel::onEvent,
                        onNavigate = { destination ->
                            if (destination is DashboardDestination || destination is OnboardingDestination) {
                                navController.navigate(destination) {
                                    popUpTo(0)
                                }
                            } else {
                                navController.navigate(destination)
                            }
                        }
                    )
                }
                composable<LoginDestination> {
                    val viewModel = koinViewModel<LoginViewModel>()
                    val state by viewModel.state.collectAsStateWithLifecycle()

                    LoginScreen(
                        state = state,
                        onEvent = viewModel::onEvent,
                        onNavigate = { destination ->
                            if (destination is DashboardDestination || destination is OnboardingDestination) {
                                navController.navigate(destination) {
                                    popUpTo(0)
                                }
                            } else {
                                navController.navigate(destination)
                            }
                        }
                    )
                }
                composable<OnboardingDestination> {
                    val viewModel = koinViewModel<OnboardingViewModel>()
                    val state by viewModel.state.collectAsStateWithLifecycle()

                    OnboardingScreen(
                        state = state,
                        onEvent = viewModel::onEvent,
                        onNavigate = { destination ->
                            navController.navigate(destination) {
                                popUpTo(0)
                            }
                        }
                    )
                }
                composable<ChangePasswordDestination> {
                    val viewModel = koinViewModel<ChangePasswordViewModel>()
                    val state by viewModel.state.collectAsStateWithLifecycle()

                    ChangePasswordScreen(
                        state = state,
                        onEvent = viewModel::onEvent,
                        onNavigate = { navController.navigate(it) }
                    )
                }
                composable<DashboardDestination> {
                    val state by dashboardViewModel.state.collectAsStateWithLifecycle()

                    DashboardScreen(
                        state = state,
                        onEvent = dashboardViewModel::onEvent,
                        onNavigate = { destination ->
                            if (destination is SplashDestination) {
                                navController.navigate(SplashDestination) {
                                    popUpTo(0)
                                }
                            } else {
                                navController.navigate(destination)
                            }
                        },
                    )
                }
                composable<ProfileDestination> {
                    val viewModel = koinViewModel<ProfileViewModel>()
                    val state by viewModel.state.collectAsStateWithLifecycle()

                    ProfileScreen(
                        state = state,
                        onEvent = viewModel::onEvent,
                        onNavigate = { destination ->
                            when (destination) {
                                is DashboardDestination -> navController.navigateUp()
                                is SplashDestination -> {
                                    navController.navigate(SplashDestination) {
                                        popUpTo(0)
                                    }
                                }
                                else -> navController.navigate(destination)
                            }
                        },
                    )
                }
                composable<ListCategoryDestination> {
                    val viewModel = koinViewModel<ListCategoryViewModel>()
                    val state by viewModel.state.collectAsStateWithLifecycle()

                    ListCategoryScreen(
                        state = state,
                        onEvent = viewModel::onEvent,
                        onNavigate = { destination ->
                            if (destination == null) {
                                navController.navigateUp()
                            } else {
                                navController.navigate(destination)
                            }
                        },
                    )
                }
                composable<FormCategoryDestination> {
                    val args = it.toRoute<FormCategoryDestination>()
                    val viewModel = koinViewModel<FormCategoryViewModel>()
                    val state by viewModel.state.collectAsStateWithLifecycle()
                    viewModel.setId(args.id)

                    FormCategoryScreen(
                        state = state,
                        onEvent = viewModel::onEvent,
                        onNavigateBack = { navController.navigateUp() },
                    )
                }
                composable<FormWalletDestination> {
                    val args = it.toRoute<FormWalletDestination>()
                    val viewModel = koinViewModel<FormWalletViewModel>()
                    val state by viewModel.state.collectAsStateWithLifecycle()
                    viewModel.setId(args.id)

                    FormWalletScreen(
                        state = state,
                        onEvent = viewModel::onEvent,
                        onNavigate = { destination ->
                            if (destination == null) {
                                navController.navigateUp()
                            }
                        }
                    )
                }
                composable<ListWalletDestination> {
                    val viewModel = koinViewModel<ListWalletViewModel>()
                    val state by viewModel.state.collectAsStateWithLifecycle()

                    ListWalletScreen(
                        state = state,
                        onEvent = viewModel::onEvent,
                        onNavigate = { destination ->
                            if (destination == null)
                                navController.navigateUp()
                            else navController.navigate(destination)
                        }
                    )
                }
                composable<FormTransactionDestination> {
                    val args = it.toRoute<FormTransactionDestination>()
                    val viewModel = koinViewModel<FormTransactionViewModel>()
                    viewModel.initialize(
                        type = args.type,
                        id = args.id,
                        initialDescription = args.initialDescription,
                    )
                    val state by viewModel.state.collectAsStateWithLifecycle()

                    FormTransactionScreen(
                        state = state,
                        onEvent = viewModel::onEvent,
                        onNavigateBack = { navController.navigateUp() }
                    )
                }
                composable<ListTransactionDestination> {
                    val args = it.toRoute<ListTransactionDestination>()
                    val viewModel = koinViewModel<ListTransactionViewModel>()
                    viewModel.initializeMonth(year = args.year, monthNumber = args.month)
                    val state by viewModel.state.collectAsStateWithLifecycle()

                    ListTransactionScreen(
                        state = state,
                        onEvent = viewModel::onEvent,
                        onNavigate = { destination ->
                            if (destination == null)
                                navController.navigateUp()
                            else navController.navigate(destination)
                        }
                    )
                }
                composable<ListBudgetDestination> {
                    val viewModel = koinViewModel<ListBudgetViewModel>()
                    val state by viewModel.state.collectAsStateWithLifecycle()

                    ListBudgetScreen(
                        state = state,
                        onRefresh = viewModel::onRefresh,
                    ) {
                        if (it == null)
                            navController.navigateUp()
                        else
                            navController.navigate(it)
                    }
                }
                composable<FormBudgetDestination> {
                    val viewModel = koinViewModel<FormBudgetViewModel>()
                    val state by viewModel.state.collectAsStateWithLifecycle()

                    FormBudgetScreen(
                        state = state,
                        onEvent = viewModel::onEvent,
                        onNavigateBack = { navController.navigateUp() }
                    )
                }
                composable<DetailBudgetDestination> {
                    val budgetId = it.toRoute<DetailBudgetDestination>().budgetId
                    val viewModel = koinViewModel<DetailBudgetViewModel>()
                    val state by viewModel.state.collectAsStateWithLifecycle()

                    DetailBudgetScreen(
                        budgetId = budgetId,
                        state = state,
                        onEvent = viewModel::onEvent,
                        onNavigateBack = { navController.navigateUp() }
                    )
                }
                composable<AnalysisDestination> {
                    val viewModel = koinViewModel<AnalysisViewModel>()
                    val state by viewModel.state.collectAsStateWithLifecycle()

                    AnalysisScreen(
                        state = state,
                        onEvent = viewModel::onEvent,
                        onNavigateBack = { navController.navigateUp() },
                        onNavigate = { destination -> navController.navigate(destination) },
                    )
                }
            }
    }
}