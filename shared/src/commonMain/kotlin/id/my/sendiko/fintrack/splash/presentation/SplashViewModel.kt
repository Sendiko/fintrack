package id.my.sendiko.fintrack.splash.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.my.sendiko.fintrack.splash.domain.SplashRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class SplashViewModel(
    repository: SplashRepository
) : ViewModel() {

    private val _token = repository.getToken()
    private val _onboardingPending = repository.isOnboardingPending()
    private val _state = MutableStateFlow(SplashState())
    val state = combine(_token, _onboardingPending, _state) { token, isOnboardingPending, state ->
        state.copy(
            token = token,
            isOnboardingPending = isOnboardingPending,
            isLoaded = true,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SplashState())

}
