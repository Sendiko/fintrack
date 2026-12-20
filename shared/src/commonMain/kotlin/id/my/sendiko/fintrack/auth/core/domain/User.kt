package id.my.sendiko.fintrack.auth.core.domain


data class User(
    val userId: String,
    val name: String,
    val email: String,
    val profilePhotoUrl: String? = null,
    val hasPassword: Boolean = true,
    val firebaseLinked: Boolean = false,
    val linkedProviders: List<String> = emptyList(),
)
