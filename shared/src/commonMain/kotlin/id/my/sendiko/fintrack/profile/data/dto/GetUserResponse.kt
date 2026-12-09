package id.my.sendiko.fintrack.profile.data.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class GetUserResponse(

	@SerialName("message")
	val message: String,

	@SerialName("user")
	val user: User,

	@SerialName("status")
	val status: Int
)