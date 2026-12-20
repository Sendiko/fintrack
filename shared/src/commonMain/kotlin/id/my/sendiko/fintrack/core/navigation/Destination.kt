package id.my.sendiko.fintrack.core.navigation

import kotlinx.serialization.Serializable

@Serializable
data object SplashDestination

@Serializable
data object RegisterDestination

@Serializable
data object LoginDestination

@Serializable
data object OnboardingDestination

@Serializable
data object ChangePasswordDestination

@Serializable
data object ListCategoryDestination

@Serializable
data class FormCategoryDestination(val id: String = "")

@Serializable
data object DashboardDestination

@Serializable
data class FormWalletDestination(val id: String = "")

@Serializable
data object ListWalletDestination

@Serializable
data class FormTransactionDestination(
    val type: String,
    val id: String = "",
    val initialDescription: String = "",
)

@Serializable
data class ListTransactionDestination(
    val year: Int? = null,
    val month: Int? = null,
)

@Serializable
data object FormBudgetDestination

@Serializable
data object ListBudgetDestination

@Serializable
data class DetailBudgetDestination(val budgetId: String)

@Serializable
data object ProfileDestination

@Serializable
data object AnalysisDestination