package id.my.sendiko.fintrack.core.notification.data.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class PostFcmTokenRequest(

	@SerialName("timezone")
	val timezone: String,

	@SerialName("deviceName")
	val deviceName: String,

	@SerialName("platform")
	val platform: String,

	@SerialName("token")
	val token: String
)
