package id.my.sendiko.fintrack.onboarding.presentation

import id.my.sendiko.fintrack.budget.form.presentation.components.BudgetDurationPreset
import id.my.sendiko.fintrack.onboarding.domain.WalletQuickPreset
import id.my.sendiko.fintrack.wallet.core.domain.WalletType

sealed interface OnboardingEvent {
    // Global navigation
    data object OnBackStep : OnboardingEvent
    data object OnSkipAll : OnboardingEvent
    data object OnSkipCurrentStep : OnboardingEvent
    data object OnGoToWalletStep : OnboardingEvent
    data object OnClearMessage : OnboardingEvent

    // Step 1: Wallet
    data class OnWalletQuickPresetSelected(val preset: WalletQuickPreset) : OnboardingEvent
    data class OnWalletNameChanged(val name: String) : OnboardingEvent
    data class OnWalletTypeChanged(val type: WalletType) : OnboardingEvent
    data class OnWalletPurposeChanged(val purpose: String) : OnboardingEvent
    data class OnWalletBalanceChanged(val balance: String) : OnboardingEvent
    data object OnAddWallet : OnboardingEvent
    data object OnWalletNext : OnboardingEvent

    // Step 2: Category
    data class OnToggleCategoryPreset(val id: String) : OnboardingEvent
    data object OnOpenCustomCategorySheet : OnboardingEvent
    data object OnDismissCustomCategorySheet : OnboardingEvent
    data class OnCustomCategoryNameChanged(val name: String) : OnboardingEvent
    data class OnCustomCategoryIconSelected(val iconKey: String) : OnboardingEvent
    data object OnConfirmCustomCategory : OnboardingEvent
    data object OnCategoryNext : OnboardingEvent

    // Step 3: Budget (Optional)
    data class OnBudgetWalletSelected(val walletId: String) : OnboardingEvent
    data class OnBudgetAmountChanged(val amount: String) : OnboardingEvent
    data class OnBudgetQuickAmountSelected(val amount: Int) : OnboardingEvent
    data class OnBudgetDurationPresetSelected(val preset: BudgetDurationPreset) : OnboardingEvent
    data object OnSaveBudgetAndFinish : OnboardingEvent
}
