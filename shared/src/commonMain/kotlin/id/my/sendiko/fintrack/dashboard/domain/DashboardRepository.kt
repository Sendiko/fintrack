package id.my.sendiko.fintrack.dashboard.domain

import id.my.sendiko.fintrack.auth.core.domain.User
import id.my.sendiko.fintrack.budget.core.domain.model.Summary
import id.my.sendiko.fintrack.category.core.domain.model.CategoryWithTransactions
import id.my.sendiko.fintrack.core.network.utils.DataError
import id.my.sendiko.fintrack.core.network.utils.Result
import id.my.sendiko.fintrack.transaction.core.domain.model.TransactionWithCategoryAndWallet
import id.my.sendiko.fintrack.wallet.core.domain.Wallet
import kotlinx.coroutines.flow.Flow

interface DashboardRepository {

    fun observeWallets(): Flow<List<Wallet>>

    fun observeCategories(): Flow<List<CategoryWithTransactions>>

    fun observeTodayBudget(): Flow<Summary?>

    fun observeTransactions(): Flow<List<TransactionWithCategoryAndWallet>>

    suspend fun syncDashboard(force: Boolean = false): Result<Unit, DataError.Remote>

    fun getUser(): Flow<User>

    suspend fun logout()

}