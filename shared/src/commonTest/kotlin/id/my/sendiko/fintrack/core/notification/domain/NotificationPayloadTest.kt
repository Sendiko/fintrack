package id.my.sendiko.fintrack.core.notification.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

class NotificationPayloadTest {

    @Test
    fun parsesMealReminderPayload() {
        val payload = NotificationPayload.fromData(
            mapOf(
                "type" to "meal_reminder",
                "meal" to "breakfast",
                "route" to "/transactions/new",
            )
        )

        val reminder = assertIs<NotificationPayload.MealReminder>(payload)
        assertEquals(MealType.BREAKFAST, reminder.meal)
        assertEquals("breakfast", reminder.rawMeal)
        assertEquals("Breakfast", reminder.meal.displayLabel())
        assertEquals("/transactions/new", reminder.route)
    }

    @Test
    fun parsesMonthlyAnalysisPayload() {
        val payload = NotificationPayload.fromData(
            mapOf(
                "type" to "monthly_analysis",
                "month" to "2026-11",
                "year" to "2026",
                "monthNumber" to "11",
                "route" to "/analysis",
            )
        )

        val analysis = assertIs<NotificationPayload.MonthlyAnalysis>(payload)
        assertEquals("2026-11", analysis.month)
        assertEquals(2026, analysis.year)
        assertEquals(11, analysis.monthNumber)
        assertEquals("/analysis", analysis.route)
    }

    @Test
    fun parsesMonthlyAnalysisYearAndMonthFromMonthFallback() {
        val payload = NotificationPayload.fromData(
            mapOf(
                "type" to "monthly_analysis",
                "month" to "2026-09",
                "route" to "/analysis",
            )
        )

        val analysis = assertIs<NotificationPayload.MonthlyAnalysis>(payload)
        assertEquals(2026, analysis.year)
        assertEquals(9, analysis.monthNumber)
    }

    @Test
    fun returnsNullWhenNoTypeOrRoutePresent() {
        val payload = NotificationPayload.fromData(
            mapOf("google.sent_time" to "123456789")
        )

        assertNull(payload)
    }
}
