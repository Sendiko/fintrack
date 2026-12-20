package id.my.sendiko.fintrack.auth.core.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class FirebaseAuthRequest(
    @SerialName("idToken")
    val idToken: String,
)

@Serializable
data class FirebaseAuthResponse(
    @SerialName("status")
    val status: Int,
    @SerialName("message")
    val message: String,
    @SerialName("isNewUser")
    val isNewUser: Boolean = false,
    @SerialName("user")
    val user: UserDto,
)

@Serializable
data class FirebaseLinkUserDto(
    @SerialName("id")
    val id: String,
    @SerialName("name")
    val name: String,
    @SerialName("email")
    val email: String,
    @SerialName("profilePhotoUrl")
    val profilePhotoUrl: String? = null,
    @SerialName("hasPassword")
    val hasPassword: Boolean = true,
    @SerialName("firebaseLinked")
    val firebaseLinked: Boolean = false,
    @SerialName("linkedProviders")
    val linkedProviders: List<String> = emptyList(),
    @SerialName("createdAt")
    val createdAt: String,
    @SerialName("updatedAt")
    val updatedAt: String,
)

@Serializable
data class FirebaseLinkResponse(
    @SerialName("status")
    val status: Int,
    @SerialName("message")
    val message: String,
    @SerialName("user")
    val user: FirebaseLinkUserDto,
)
