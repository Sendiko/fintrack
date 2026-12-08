package id.my.sendiko.fintrack.core.notification.data.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class GetNotificationPreferencesResponse(

	@SerialName("preferences")
	val notificationPrefDto: NotificationPrefDto,

	@SerialName("message")
	val message: String,

	@SerialName("status")
	val status: Int
)