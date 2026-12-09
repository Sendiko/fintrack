package id.my.sendiko.fintrack.profile.data.dto

import id.my.sendiko.fintrack.budget.core.data.dto.BudgetsDto
import id.my.sendiko.fintrack.category.core.data.dto.CategoryDto
import id.my.sendiko.fintrack.profile.domain.model.UserWithCategoriesWallets
import id.my.sendiko.fintrack.wallet.core.data.dto.WalletDto
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class User(

	@SerialName("createdAt")
	val createdAt: String,

	@SerialName("budgets")
	val budgets: List<BudgetsDto>,

	@SerialName("name")
	val name: String,

	@SerialName("wallets")
	val wallets: List<WalletDto>,

	@SerialName("id")
	val id: String,

	@SerialName("categories")
	val categories: List<CategoryDto>,

	@SerialName("email")
	val email: String,

	@SerialName("updatedAt")
	val updatedAt: String
) {
	fun toDomain() = UserWithCategoriesWallets(
        userId = id,
        name = name,
        email = email,
        wallets = wallets.map { it.toDomain() },
        categories = categories.map { it.toDomain() },
        budgets = budgets.map { it.toDomain() }
    )
}