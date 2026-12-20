package id.my.sendiko.fintrack.dashboard.presentation

import id.my.sendiko.fintrack.budget.core.domain.model.Summary
import id.my.sendiko.fintrack.category.core.domain.model.Category
import id.my.sendiko.fintrack.category.core.domain.model.TopCategory
import id.my.sendiko.fintrack.transaction.core.domain.model.TransactionWithCategoryAndWallet
import id.my.sendiko.fintrack.wallet.core.domain.Wallet

data class DashboardState(
    val token: String = "",
    val isLoading: Boolean = false,
    val message: String = "",
    val logoutSuccess: Boolean = false,
    val userId: String = "",
    val username: String = "",
    val email: String = "",
    val profilePhotoUrl: String? = null,
    val totalBalance: Double = 0.0,
    val topCategory: List<TopCategory> = emptyList(),
    val wallets: List<Wallet> = emptyList(),
    val categories: List<Category> = emptyList(),
    val transactions: List<TransactionWithCategoryAndWallet> = emptyList(),
    val balanceVisible: Boolean = false,
    val summary: Summary? = null
)
