package id.my.sendiko.fintrack.dashboard.data

import id.my.sendiko.fintrack.auth.core.domain.User
import id.my.sendiko.fintrack.budget.core.domain.BudgetRepository
import id.my.sendiko.fintrack.budget.core.domain.model.Summary
import id.my.sendiko.fintrack.category.core.domain.CategoryRepository
import id.my.sendiko.fintrack.category.core.domain.model.CategoryWithTransactions
import id.my.sendiko.fintrack.core.network.utils.DataError
import id.my.sendiko.fintrack.core.network.utils.Result
import id.my.sendiko.fintrack.core.preferences.PreferenceRepository
import id.my.sendiko.fintrack.core.sync.SyncManager
import id.my.sendiko.fintrack.dashboard.domain.DashboardRepository
import id.my.sendiko.fintrack.transaction.core.domain.TransactionRepository
import id.my.sendiko.fintrack.transaction.core.domain.model.TransactionWithCategoryAndWallet
import id.my.sendiko.fintrack.wallet.core.domain.Wallet
import id.my.sendiko.fintrack.wallet.core.domain.WalletRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class DashboardRepositoryImpl(
    private val transactionRepository: TransactionRepository,
    private val categoryRepository: CategoryRepository,
    private val walletRepository: WalletRepository,
    private val budgetRepository: BudgetRepository,
    private val syncManager: SyncManager,
    private val prefs: PreferenceRepository,
) : DashboardRepository {

    override fun observeWallets(): Flow<List<Wallet>> = walletRepository.observeWallets()

    override fun observeCategories(): Flow<List<CategoryWithTransactions>> =
        categoryRepository.observeCategories()

    override fun observeTodayBudget(): Flow<Summary?> = budgetRepository.observeTodayBudget()

    override fun observeTransactions(): Flow<List<TransactionWithCategoryAndWallet>> =
        transactionRepository.observeTransactions()

    override suspend fun syncDashboard(force: Boolean): Result<Unit, DataError.Remote> {
        return syncManager.syncAll(force)
    }

    override fun getUser(): Flow<User> {
        return combine(
            prefs.getUserId(),
            prefs.getUsername(),
            prefs.getProfilePhotoUrl(),
        ) { userId, username, profilePhotoUrl ->
            User(
                userId = userId,
                name = username,
                email = "",
                profilePhotoUrl = profilePhotoUrl,
            )
        }
    }

    override suspend fun logout() {
        syncManager.clearAllLocalData()
        prefs.setToken("")
        prefs.setUserId("")
        prefs.setUsername("")
        prefs.setProfilePhotoUrl(null)
        prefs.setOnboardingPending(false)
    }

}