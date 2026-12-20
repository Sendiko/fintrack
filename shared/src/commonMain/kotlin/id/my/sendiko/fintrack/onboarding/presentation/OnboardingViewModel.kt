package id.my.sendiko.fintrack.onboarding.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fintrack.composeapp.generated.resources.Res
import fintrack.composeapp.generated.resources.form_category_name_error
import fintrack.composeapp.generated.resources.onboarding_budget_amount_required
import fintrack.composeapp.generated.resources.onboarding_budget_wallet_required
import fintrack.composeapp.generated.resources.onboarding_wallet_created
import fintrack.composeapp.generated.resources.onboarding_wallet_name_required
import id.my.sendiko.fintrack.budget.core.domain.BudgetRepository
import id.my.sendiko.fintrack.budget.form.presentation.components.BudgetDurationPreset
import id.my.sendiko.fintrack.category.core.domain.CategoryRepository
import id.my.sendiko.fintrack.core.network.utils.asUiText
import id.my.sendiko.fintrack.core.network.utils.onError
import id.my.sendiko.fintrack.core.network.utils.onSuccess
import id.my.sendiko.fintrack.core.preferences.PreferenceRepository
import id.my.sendiko.fintrack.onboarding.domain.CategoryPreset
import id.my.sendiko.fintrack.onboarding.domain.OnboardingPresets
import id.my.sendiko.fintrack.onboarding.domain.OnboardingStep
import id.my.sendiko.fintrack.wallet.core.domain.Wallet
import id.my.sendiko.fintrack.wallet.core.domain.WalletRepository
import id.my.sendiko.fintrack.wallet.core.domain.WalletType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.getString
import kotlin.time.Clock

class OnboardingViewModel(
    private val walletRepository: WalletRepository,
    private val categoryRepository: CategoryRepository,
    private val budgetRepository: BudgetRepository,
    private val preferenceRepository: PreferenceRepository,
) : ViewModel() {

    private val initialBudgetRange = OnboardingPresets.computeBudgetDateRange(
        preset = BudgetDurationPreset.THIS_MONTH,
        today = currentLocalDate(),
    )

    private val _state = MutableStateFlow(
        OnboardingState(
            budgetStartDate = initialBudgetRange.startDate,
            budgetEndDate = initialBudgetRange.endDate,
            budgetDurationDays = initialBudgetRange.durationDays,
        )
    )

    val state = combine(
        _state,
        walletRepository.observeWallets(),
        categoryRepository.observeCategories(),
        preferenceRepository.getUsername(),
    ) { state, wallets, categories, username ->
        val effectiveWalletId = state.selectedBudgetWalletId
            ?.takeIf { id -> wallets.any { it.id == id } }
            ?: wallets.firstOrNull()?.id

        state.copy(
            username = username,
            createdWallets = wallets,
            savedCategories = categories,
            selectedBudgetWalletId = effectiveWalletId,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), _state.value)

    fun onEvent(event: OnboardingEvent) {
        when (event) {
            OnboardingEvent.OnBackStep -> goBackStep()
            OnboardingEvent.OnSkipAll -> completeOnboarding()
            OnboardingEvent.OnSkipCurrentStep -> skipCurrentStep()
            OnboardingEvent.OnGoToWalletStep -> _state.update {
                it.copy(currentStep = OnboardingStep.WALLET)
            }
            OnboardingEvent.OnClearMessage -> _state.update { it.copy(message = "") }

            is OnboardingEvent.OnWalletQuickPresetSelected -> {
                _state.update {
                    it.copy(
                        walletName = event.preset.defaultName,
                        walletType = event.preset.type,
                        walletPurpose = event.preset.defaultPurpose,
                        walletNameError = null,
                    )
                }
            }
            is OnboardingEvent.OnWalletNameChanged -> {
                _state.update { it.copy(walletName = event.name, walletNameError = null) }
            }
            is OnboardingEvent.OnWalletTypeChanged -> {
                _state.update { it.copy(walletType = event.type) }
            }
            is OnboardingEvent.OnWalletPurposeChanged -> {
                _state.update { it.copy(walletPurpose = event.purpose) }
            }
            is OnboardingEvent.OnWalletBalanceChanged -> {
                val digitsOnly = event.balance.filter { it.isDigit() }.take(13)
                _state.update { it.copy(walletBalance = digitsOnly) }
            }
            OnboardingEvent.OnAddWallet -> addWallet(advanceOnSuccess = false)
            OnboardingEvent.OnWalletNext -> handleWalletNext()

            is OnboardingEvent.OnToggleCategoryPreset -> toggleCategory(event.id)
            OnboardingEvent.OnOpenCustomCategorySheet -> {
                _state.update {
                    it.copy(
                        showCustomCategorySheet = true,
                        customCategoryName = "",
                        customCategoryIcon = "category",
                        customCategoryError = null,
                    )
                }
            }
            OnboardingEvent.OnDismissCustomCategorySheet -> {
                _state.update { it.copy(showCustomCategorySheet = false) }
            }
            is OnboardingEvent.OnCustomCategoryNameChanged -> {
                _state.update { it.copy(customCategoryName = event.name, customCategoryError = null) }
            }
            is OnboardingEvent.OnCustomCategoryIconSelected -> {
                _state.update { it.copy(customCategoryIcon = event.iconKey) }
            }
            OnboardingEvent.OnConfirmCustomCategory -> addCustomCategory()
            OnboardingEvent.OnCategoryNext -> saveSelectedCategoriesAndNext()

            is OnboardingEvent.OnBudgetWalletSelected -> {
                _state.update { it.copy(selectedBudgetWalletId = event.walletId, budgetError = null) }
            }
            is OnboardingEvent.OnBudgetAmountChanged -> {
                val digitsOnly = event.amount.filter { it.isDigit() }.take(10)
                _state.update { it.copy(budgetAmount = digitsOnly, budgetError = null) }
            }
            is OnboardingEvent.OnBudgetQuickAmountSelected -> {
                _state.update {
                    it.copy(budgetAmount = event.amount.toString(), budgetError = null)
                }
            }
            is OnboardingEvent.OnBudgetDurationPresetSelected -> selectBudgetDuration(event.preset)
            OnboardingEvent.OnSaveBudgetAndFinish -> saveBudgetAndFinish()
        }
    }

    private fun goBackStep() {
        val prev = _state.value.currentStep.previous ?: return
        _state.update { it.copy(currentStep = prev) }
    }

    private fun skipCurrentStep() {
        val next = _state.value.currentStep.next
        if (next != null) {
            _state.update { it.copy(currentStep = next, walletNameError = null, budgetError = null) }
        } else {
            completeOnboarding()
        }
    }

    private fun handleWalletNext() {
        val current = state.value
        val hasTypedWallet = current.walletName.trim().isNotEmpty()
        when {
            hasTypedWallet -> addWallet(advanceOnSuccess = true)
            current.createdWallets.isNotEmpty() -> {
                _state.update { it.copy(currentStep = OnboardingStep.CATEGORY) }
            }
            else -> {
                viewModelScope.launch {
                    val errorMsg = getString(Res.string.onboarding_wallet_name_required)
                    _state.update { it.copy(walletNameError = errorMsg) }
                }
            }
        }
    }

    private fun addWallet(advanceOnSuccess: Boolean) {
        viewModelScope.launch {
            val current = _state.value
            val trimmedName = current.walletName.trim()
            if (trimmedName.isEmpty()) {
                _state.update {
                    it.copy(walletNameError = getString(Res.string.onboarding_wallet_name_required))
                }
                return@launch
            }

            val userId = preferenceRepository.getUserId().first()
            if (userId.isBlank()) return@launch

            _state.update { it.copy(isLoading = true, walletNameError = null) }
            val balance = current.walletBalance.toDoubleOrNull() ?: 0.0
            val purpose = current.walletPurpose.trim().ifBlank { "Harian" }
            val wallet = Wallet(
                id = "",
                name = trimmedName,
                purpose = purpose,
                type = WalletType.toRaw(current.walletType),
                amount = balance,
                number = "",
            )

            walletRepository.createWallet(userId = userId, wallet = wallet)
                .onSuccess { created ->
                    val successMsg = getString(Res.string.onboarding_wallet_created, created.name)
                    _state.update {
                        it.copy(
                            isLoading = false,
                            walletName = "",
                            walletBalance = "",
                            walletPurpose = "Harian",
                            walletNameError = null,
                            selectedBudgetWalletId = it.selectedBudgetWalletId ?: created.id,
                            currentStep = if (advanceOnSuccess) OnboardingStep.CATEGORY else it.currentStep,
                            message = if (advanceOnSuccess) "" else successMsg,
                        )
                    }
                }
                .onError { error ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            message = error.asUiText().asString(),
                        )
                    }
                }
        }
    }

    private fun toggleCategory(id: String) {
        _state.update { current ->
            val updated = if (id in current.selectedCategoryIds) {
                current.selectedCategoryIds - id
            } else {
                current.selectedCategoryIds + id
            }
            current.copy(selectedCategoryIds = updated)
        }
    }

    private fun addCustomCategory() {
        viewModelScope.launch {
            val current = _state.value
            val trimmedName = current.customCategoryName.trim()
            if (trimmedName.isEmpty()) {
                _state.update {
                    it.copy(customCategoryError = getString(Res.string.form_category_name_error))
                }
                return@launch
            }

            val existing = current.categoryPresets.firstOrNull {
                it.name.equals(trimmedName, ignoreCase = true)
            }
            if (existing != null) {
                _state.update {
                    it.copy(
                        selectedCategoryIds = it.selectedCategoryIds + existing.id,
                        showCustomCategorySheet = false,
                        customCategoryName = "",
                        customCategoryError = null,
                    )
                }
                return@launch
            }

            val customId = "custom_${Clock.System.now().toEpochMilliseconds()}"
            val newPreset = CategoryPreset(
                id = customId,
                name = trimmedName,
                iconKey = current.customCategoryIcon,
                description = "",
                defaultSelected = true,
                isCustom = true,
            )
            _state.update {
                it.copy(
                    categoryPresets = it.categoryPresets + newPreset,
                    selectedCategoryIds = it.selectedCategoryIds + customId,
                    showCustomCategorySheet = false,
                    customCategoryName = "",
                    customCategoryError = null,
                )
            }
        }
    }

    private fun saveSelectedCategoriesAndNext() {
        viewModelScope.launch {
            val current = state.value
            val selectedPresets = current.categoryPresets.filter { it.id in current.selectedCategoryIds }
            if (selectedPresets.isEmpty()) {
                _state.update { it.copy(currentStep = OnboardingStep.BUDGET) }
                return@launch
            }

            val userId = preferenceRepository.getUserId().first()
            if (userId.isBlank()) {
                _state.update { it.copy(currentStep = OnboardingStep.BUDGET) }
                return@launch
            }

            val existingNames = current.savedCategories
                .map { it.name.trim().lowercase() }
                .toSet()

            val toCreate = selectedPresets.filter { preset ->
                preset.name.trim().lowercase() !in existingNames
            }

            if (toCreate.isEmpty()) {
                _state.update { it.copy(currentStep = OnboardingStep.BUDGET) }
                return@launch
            }

            _state.update { it.copy(isLoading = true) }
            var firstErrorMessage: String? = null

            for (preset in toCreate) {
                categoryRepository.saveCategory(
                    id = "",
                    userId = userId,
                    name = preset.name,
                    icon = preset.iconKey,
                    color = null,
                    description = preset.description.ifBlank { null },
                ).onError { error ->
                    if (firstErrorMessage == null) {
                        firstErrorMessage = error.asUiText().asString()
                    }
                }
            }

            val errorMessage = firstErrorMessage
            if (errorMessage != null) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        message = errorMessage,
                    )
                }
            } else {
                _state.update {
                    it.copy(
                        isLoading = false,
                        currentStep = OnboardingStep.BUDGET,
                    )
                }
            }
        }
    }

    private fun selectBudgetDuration(preset: BudgetDurationPreset) {
        val range = OnboardingPresets.computeBudgetDateRange(
            preset = preset,
            today = currentLocalDate(),
        )
        _state.update {
            it.copy(
                budgetPreset = preset,
                budgetStartDate = range.startDate,
                budgetEndDate = range.endDate,
                budgetDurationDays = range.durationDays,
            )
        }
    }

    private fun saveBudgetAndFinish() {
        viewModelScope.launch {
            val current = state.value
            val walletId = current.selectedBudgetWalletId
            if (walletId.isNullOrBlank()) {
                _state.update {
                    it.copy(budgetError = getString(Res.string.onboarding_budget_wallet_required))
                }
                return@launch
            }

            val amount = current.budgetAmount.toIntOrNull() ?: 0
            if (amount <= 0) {
                _state.update {
                    it.copy(budgetError = getString(Res.string.onboarding_budget_amount_required))
                }
                return@launch
            }

            _state.update { it.copy(isLoading = true, budgetError = null) }
            budgetRepository.postBudget(
                amount = amount,
                startDate = current.budgetStartDate,
                endDate = current.budgetEndDate,
                walletId = walletId,
            ).onSuccess {
                preferenceRepository.setOnboardingPending(false)
                _state.update {
                    it.copy(
                        isLoading = false,
                        isCompleted = true,
                    )
                }
            }.onError { error ->
                _state.update {
                    it.copy(
                        isLoading = false,
                        message = error.asUiText().asString(),
                    )
                }
            }
        }
    }

    private fun completeOnboarding() {
        viewModelScope.launch {
            preferenceRepository.setOnboardingPending(false)
            _state.update { it.copy(isCompleted = true) }
        }
    }

    private fun currentLocalDate() = Clock.System.now()
        .toLocalDateTime(TimeZone.currentSystemDefault())
        .date
}
