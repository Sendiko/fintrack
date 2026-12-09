package id.my.sendiko.fintrack.profile.domain.model

import id.my.sendiko.fintrack.budget.core.domain.model.Budget
import id.my.sendiko.fintrack.category.core.domain.model.Category
import id.my.sendiko.fintrack.wallet.core.domain.Wallet

data class UserWithCategoriesWallets(
    val userId: String,
    val name: String,
    val email: String,
    val wallets: List<Wallet>,
    val categories: List<Category>,
    val budgets: List<Budget>
)
