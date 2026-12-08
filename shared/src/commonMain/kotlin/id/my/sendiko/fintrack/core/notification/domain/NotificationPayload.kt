package id.my.sendiko.fintrack.core.notification.domain

enum class MealType(val rawValue: String) {
    BREAKFAST("breakfast"),
    LUNCH("lunch"),
    DINNER("dinner"),
    UNKNOWN("");

    fun displayLabel(): String = when (this) {
        BREAKFAST -> "Breakfast"
        LUNCH -> "Lunch"
        DINNER -> "Dinner"
        UNKNOWN -> ""
    }

    companion object {
        fun fromValue(value: String?): MealType {
            return entries.firstOrNull {
                it.rawValue.isNotEmpty() && it.rawValue.equals(value?.trim(), ignoreCase = true)
            } ?: UNKNOWN
        }
    }
}

sealed interface NotificationPayload {
    val route: String

    data class MealReminder(
        val meal: MealType,
        val rawMeal: String,
        override val route: String = ROUTE_NEW_TRANSACTION,
    ) : NotificationPayload

    data class MonthlyAnalysis(
        val month: String,
        val year: Int?,
        val monthNumber: Int?,
        override val route: String = ROUTE_ANALYSIS,
    ) : NotificationPayload

    data class Unknown(
        val type: String?,
        override val route: String,
        val rawData: Map<String, String> = emptyMap(),
    ) : NotificationPayload

    companion object {
        const val KEY_TYPE = "type"
        const val KEY_ROUTE = "route"
        const val KEY_MEAL = "meal"
        const val KEY_MONTH = "month"
        const val KEY_YEAR = "year"
        const val KEY_MONTH_NUMBER = "monthNumber"

        const val TYPE_MEAL_REMINDER = "meal_reminder"
        const val TYPE_MONTHLY_ANALYSIS = "monthly_analysis"

        const val ROUTE_NEW_TRANSACTION = "/transactions/new"
        const val ROUTE_ANALYSIS = "/analysis"

        fun fromData(data: Map<String, String>): NotificationPayload? {
            val type = data[KEY_TYPE]?.trim()?.lowercase()?.takeIf { it.isNotEmpty() }
            val route = data[KEY_ROUTE]?.trim()?.takeIf { it.isNotEmpty() }

            if (type == null && route == null) return null

            return when {
                type == TYPE_MEAL_REMINDER || route == ROUTE_NEW_TRANSACTION -> {
                    val rawMeal = data[KEY_MEAL]?.trim().orEmpty()
                    MealReminder(
                        meal = MealType.fromValue(rawMeal),
                        rawMeal = rawMeal,
                        route = route ?: ROUTE_NEW_TRANSACTION,
                    )
                }

                type == TYPE_MONTHLY_ANALYSIS || route == ROUTE_ANALYSIS -> {
                    val month = data[KEY_MONTH]?.trim().orEmpty()
                    val monthParts = month.split("-")
                    val year = data[KEY_YEAR]?.trim()?.toIntOrNull()
                        ?: monthParts.getOrNull(0)?.toIntOrNull()
                    val monthNumber = (
                        data[KEY_MONTH_NUMBER]?.trim()?.toIntOrNull()
                            ?: monthParts.getOrNull(1)?.toIntOrNull()
                        )?.takeIf { it in 1..12 }

                    MonthlyAnalysis(
                        month = month,
                        year = year,
                        monthNumber = monthNumber,
                        route = route ?: ROUTE_ANALYSIS,
                    )
                }

                else -> Unknown(
                    type = type,
                    route = route.orEmpty(),
                    rawData = data,
                )
            }
        }
    }
}
