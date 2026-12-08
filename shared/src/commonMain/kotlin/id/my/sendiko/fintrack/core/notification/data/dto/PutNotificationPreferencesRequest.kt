package id.my.sendiko.fintrack.core.notification.data.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class PutNotificationPreferencesRequest(

	@SerialName("breakfastTime")
	val breakfastTime: String,

	@SerialName("lunchTime")
	val lunchTime: String,

	@SerialName("timezone")
	val timezone: String,

	@SerialName("mealRemindersEnabled")
	val mealRemindersEnabled: Boolean,

	@SerialName("dinnerTime")
	val dinnerTime: String,

	@SerialName("monthlyAnalysisEnabled")
	val monthlyAnalysisEnabled: Boolean,

	@SerialName("monthlyAnalysisTime")
	val monthlyAnalysisTime: String
)