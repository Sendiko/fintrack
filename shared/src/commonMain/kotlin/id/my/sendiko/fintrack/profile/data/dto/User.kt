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
	val budgets: List<BudgetsDto> = emptyList(),

	@SerialName("name")
	val name: String,

	@SerialName("wallets")
	val wallets: List<WalletDto> = emptyList(),

	@SerialName("id")
	val id: String,

	@SerialName("categories")
	val categories: List<CategoryDto> = emptyList(),

	@SerialName("email")
	val email: String,

	@SerialName("updatedAt")
	val updatedAt: String,

	@SerialName("profilePhotoUrl")
	val profilePhotoUrl: String? = null,

	@SerialName("hasPassword")
	val hasPassword: Boolean = true,

	@SerialName("firebaseLinked")
	val firebaseLinked: Boolean = false,

	@SerialName("linkedProviders")
	val linkedProviders: List<String> = emptyList(),
) {
	fun toDomain() = UserWithCategoriesWallets(
        userId = id,
        name = name,
        email = email,
        profilePhotoUrl = profilePhotoUrl,
        hasPassword = hasPassword,
        firebaseLinked = firebaseLinked,
        linkedProviders = linkedProviders,
        wallets = wallets.map { it.toDomain() },
        categories = categories.map { it.toDomain() },
        budgets = budgets.map { it.toDomain() }
    )
}