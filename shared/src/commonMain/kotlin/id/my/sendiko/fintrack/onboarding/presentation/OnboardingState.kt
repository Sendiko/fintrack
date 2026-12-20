package id.my.sendiko.fintrack.onboarding.presentation

import id.my.sendiko.fintrack.budget.form.presentation.components.BudgetDurationPreset
import id.my.sendiko.fintrack.category.core.domain.model.CategoryWithTransactions
import id.my.sendiko.fintrack.onboarding.domain.CategoryPreset
import id.my.sendiko.fintrack.onboarding.domain.OnboardingPresets
import id.my.sendiko.fintrack.onboarding.domain.OnboardingStep
import id.my.sendiko.fintrack.wallet.core.domain.Wallet
import id.my.sendiko.fintrack.wallet.core.domain.WalletType

data class OnboardingState(
    val currentStep: OnboardingStep = OnboardingStep.WALLET,
    val username: String = "",
    val isLoading: Boolean = false,
    val message: String = "",
    val isCompleted: Boolean = false,

    // Step 1: Wallet
    val createdWallets: List<Wallet> = emptyList(),
    val walletName: String = "",
    val walletType: WalletType = WalletType.CASH,
    val walletPurpose: String = "Harian",
    val walletBalance: String = "",
    val walletNameError: String? = null,

    // Step 2: Category
    val categoryPresets: List<CategoryPreset> = OnboardingPresets.starterCategories,
    val selectedCategoryIds: Set<String> = OnboardingPresets.starterCategories
        .filter { it.defaultSelected }
        .map { it.id }
        .toSet(),
    val savedCategories: List<CategoryWithTransactions> = emptyList(),
    val showCustomCategorySheet: Boolean = false,
    val customCategoryName: String = "",
    val customCategoryIcon: String = "category",
    val customCategoryError: String? = null,

    // Step 3: Budget (Optional)
    val selectedBudgetWalletId: String? = null,
    val budgetAmount: String = "",
    val budgetPreset: BudgetDurationPreset = BudgetDurationPreset.THIS_MONTH,
    val budgetStartDate: String = "",
    val budgetEndDate: String = "",
    val budgetDurationDays: Int = 30,
    val budgetError: String? = null,
) {
    val selectedCategoriesCount: Int
        get() = selectedCategoryIds.size

    val budgetAmountValue: Double
        get() = budgetAmount.toDoubleOrNull() ?: 0.0

    val dailyAllowanceEstimate: Double
        get() = OnboardingPresets.calculateDailyAllowance(budgetAmountValue, budgetDurationDays)
}
