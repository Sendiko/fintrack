package id.my.sendiko.fintrack.dashboard.data

import id.my.sendiko.fintrack.auth.core.domain.User
import id.my.sendiko.fintrack.budget.core.data.datasource.BudgetRemoteDataSource
import id.my.sendiko.fintrack.budget.core.domain.model.Summary
import id.my.sendiko.fintrack.category.core.data.datasource.CategoryDataSource
import id.my.sendiko.fintrack.category.core.domain.model.CategoryWithTransactions
import id.my.sendiko.fintrack.core.network.utils.DataError
import id.my.sendiko.fintrack.core.network.utils.Result
import id.my.sendiko.fintrack.core.preferences.PreferenceRepository
import id.my.sendiko.fintrack.dashboard.domain.DashboardRepository
import id.my.sendiko.fintrack.transaction.core.data.datasource.TransactionDataSource
import id.my.sendiko.fintrack.transaction.core.domain.model.TransactionWithCategoryAndWallet
import id.my.sendiko.fintrack.wallet.core.data.datasource.WalletDataSource
import id.my.sendiko.fintrack.wallet.core.domain.Wallet
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class DashboardRepositoryImpl(
    private val transactionDataSource: TransactionDataSource,
    private val categoryDataSource: CategoryDataSource,
    private val walletDataSource: WalletDataSource,
    private val budgetRemoteDataSource: BudgetRemoteDataSource,
    private val prefs: PreferenceRepository
) : DashboardRepository {

    override suspend fun getWallets(): Result<List<Wallet>, DataError.Remote> {
        return when (val response = walletDataSource.getWallets()) {
            is Result.Success -> Result.Success(response.data.wallets.map { it.toDomain() })
            is Result.Error -> Result.Error(response.error)
        }
    }

    override suspend fun getCategories(): Result<List<CategoryWithTransactions>, DataError.Remote> {
        return when (val response = categoryDataSource.getCategories()) {
            is Result.Success -> Result.Success(response.data.categories.map { it.toDomainWithTransaction() })
            is Result.Error -> Result.Error(response.error)
        }
    }

    override suspend fun getTodayBudget(): Result<Summary, DataError.Remote> {
        return when (val response = budgetRemoteDataSource.getTodayBudget()) {
            is Result.Success -> Result.Success(response.data.summaryItem.toDomain())
            is Result.Error -> Result.Error(response.error)
        }
    }

    override suspend fun getTransactions(): Result<List<TransactionWithCategoryAndWallet>, DataError.Remote> {
        return when (val response = transactionDataSource.getTransactions()) {
            is Result.Success -> Result.Success(response.data.transactions.map { it.toDomainWithCategoryAndWallet() })
            is Result.Error -> Result.Error(response.error)
        }
    }

    override fun getUser(): Flow<User> {
        return combine(prefs.getUserId(), prefs.getUsername()) { userId, username ->
            User(
                userId = userId,
                name = username,
                email = ""
            )
        }
    }

    override suspend fun logout() {
        prefs.setToken("")
        prefs.setUserId("")
        prefs.setUsername("")
    }

}