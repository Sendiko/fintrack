package id.my.sendiko.fintrack.profile.domain.model

import id.my.sendiko.fintrack.budget.core.domain.model.Budget
import id.my.sendiko.fintrack.category.core.domain.model.Category
import id.my.sendiko.fintrack.wallet.core.domain.Wallet

data class UserWithCategoriesWallets(
    val userId: String,
    val name: String,
    val email: String,
    val profilePhotoUrl: String? = null,
    val hasPassword: Boolean = true,
    val firebaseLinked: Boolean = false,
    val linkedProviders: List<String> = emptyList(),
    val wallets: List<Wallet>,
    val categories: List<Category>,
    val budgets: List<Budget>
)
