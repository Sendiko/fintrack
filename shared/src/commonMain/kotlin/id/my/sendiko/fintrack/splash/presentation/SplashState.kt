package id.my.sendiko.fintrack.splash.presentation

data class SplashState(
    val token: String = "",
    val isOnboardingPending: Boolean = false,
    val isLoaded: Boolean = false,
)
