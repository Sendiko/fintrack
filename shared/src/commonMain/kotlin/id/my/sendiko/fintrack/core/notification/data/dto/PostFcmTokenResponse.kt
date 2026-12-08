package id.my.sendiko.fintrack.core.notification.data.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class PostFcmTokenResponse(

	@SerialName("message")
	val message: String,

	@SerialName("device")
	val deviceDto: DeviceDto,

	@SerialName("status")
	val status: Int
)
