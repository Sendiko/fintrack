package id.my.sendiko.fintrack.category.core.domain

import id.my.sendiko.fintrack.category.core.domain.model.Category
import id.my.sendiko.fintrack.category.core.domain.model.CategoryWithTransactions
import id.my.sendiko.fintrack.core.network.utils.DataError
import id.my.sendiko.fintrack.core.network.utils.Result
import kotlinx.coroutines.flow.Flow

interface CategoryRepository {

    fun observeCategories(): Flow<List<CategoryWithTransactions>>

    suspend fun syncCategories(force: Boolean = false): Result<Unit, DataError.Remote>

    suspend fun getCategories(): Result<List<CategoryWithTransactions>, DataError.Remote>

    suspend fun getCategory(id: String): Result<CategoryWithTransactions, DataError.Remote>

    suspend fun saveCategory(
        id: String,
        userId: String,
        name: String,
        icon: String? = null,
        color: String? = null,
        description: String? = null,
    ): Result<Category, DataError.Remote>

    suspend fun deleteCategory(id: String): Result<String, DataError.Remote>

    fun getUserId(): Flow<String>

}