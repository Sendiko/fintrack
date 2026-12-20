package id.my.sendiko.fintrack.core.notification.data.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class NotificationPrefDto(

	@SerialName("breakfastTime")
	val breakfastTime: String,

	@SerialName("lunchTime")
	val lunchTime: String,

	@SerialName("createdAt")
	val createdAt: String? = null,

	@SerialName("timezone")
	val timezone: String,

	@SerialName("mealRemindersEnabled")
	val mealRemindersEnabled: Boolean,

	@SerialName("dinnerTime")
	val dinnerTime: String,

	@SerialName("monthlyAnalysisEnabled")
	val monthlyAnalysisEnabled: Boolean,

	@SerialName("id")
	val id: String? = null,

	@SerialName("userId")
	val userId: String = "",

	@SerialName("monthlyAnalysisTime")
	val monthlyAnalysisTime: String,

	@SerialName("updatedAt")
	val updatedAt: String? = null
)