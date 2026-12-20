package id.my.sendiko.fintrack.auth.core.data.dto

import id.my.sendiko.fintrack.auth.core.domain.User
import id.my.sendiko.fintrack.auth.login.domain.model.UserWithToken
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserDto(

	@SerialName("createdAt")
	val createdAt: String,

	@SerialName("name")
	val name: String,

	@SerialName("id")
	val id: String,

	@SerialName("email")
	val email: String,

	@SerialName("token")
	val token: String,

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

	fun toDomain() = User(
        userId = id,
        name = name,
        email = email,
        profilePhotoUrl = profilePhotoUrl,
        hasPassword = hasPassword,
        firebaseLinked = firebaseLinked,
        linkedProviders = linkedProviders,
    )

	fun toDomainWithToken() = UserWithToken(
        data = this.toDomain(),
        token = token
    )

}