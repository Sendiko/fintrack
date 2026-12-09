package id.my.sendiko.fintrack.core.notification.domain.model

import id.my.sendiko.fintrack.core.notification.data.dto.NotificationPrefDto
import id.my.sendiko.fintrack.core.notification.data.dto.Preferences
import id.my.sendiko.fintrack.core.notification.data.dto.PutNotificationPreferencesRequest
import kotlinx.datetime.TimeZone

data class NotificationPreferences(
    val breakfastTime: String = "07:00",
    val lunchTime: String = "12:00",
    val dinnerTime: String = "18:00",
    val monthlyAnalysisTime: String = "09:00",
    val timezone: String = TimeZone.currentSystemDefault().id,
    val mealRemindersEnabled: Boolean = false,
    val monthlyAnalysisEnabled: Boolean = false,
    val budgetAlertEnabled: Boolean = false,
) {
    fun toPutRequest(): PutNotificationPreferencesRequest {
        return PutNotificationPreferencesRequest(
            breakfastTime = breakfastTime,
            lunchTime = lunchTime,
            dinnerTime = dinnerTime,
            monthlyAnalysisTime = monthlyAnalysisTime,
            timezone = timezone,
            mealRemindersEnabled = mealRemindersEnabled,
            monthlyAnalysisEnabled = monthlyAnalysisEnabled,
        )
    }
}

fun NotificationPrefDto.toDomain(budgetAlertEnabled: Boolean): NotificationPreferences {
    return NotificationPreferences(
        breakfastTime = breakfastTime,
        lunchTime = lunchTime,
        dinnerTime = dinnerTime,
        monthlyAnalysisTime = monthlyAnalysisTime,
        timezone = timezone,
        mealRemindersEnabled = mealRemindersEnabled,
        monthlyAnalysisEnabled = monthlyAnalysisEnabled,
        budgetAlertEnabled = budgetAlertEnabled,
    )
}

fun Preferences.toDomain(budgetAlertEnabled: Boolean): NotificationPreferences {
    return NotificationPreferences(
        breakfastTime = breakfastTime,
        lunchTime = lunchTime,
        dinnerTime = dinnerTime,
        monthlyAnalysisTime = monthlyAnalysisTime,
        timezone = timezone,
        mealRemindersEnabled = mealRemindersEnabled,
        monthlyAnalysisEnabled = monthlyAnalysisEnabled,
        budgetAlertEnabled = budgetAlertEnabled,
    )
}
