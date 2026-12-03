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

    suspend fun getWallets(): Result<List<Wallet>, DataError.Remote>

    suspend fun getCategories(): Result<List<CategoryWithTransactions>, DataError.Remote>

    suspend fun getTodayBudget(): Result<Summary, DataError.Remote>

    suspend fun getTransactions(): Result<List<TransactionWithCategoryAndWallet>, DataError.Remote>

    fun getUser(): Flow<User>

    suspend fun logout()

}