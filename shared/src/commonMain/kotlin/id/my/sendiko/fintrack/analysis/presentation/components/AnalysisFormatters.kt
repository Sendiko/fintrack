package id.my.sendiko.fintrack.analysis.presentation.components

import id.my.sendiko.fintrack.analysis.domain.model.AnalysisDateRange
import kotlinx.datetime.LocalDate
import kotlinx.datetime.format
import kotlinx.datetime.format.MonthNames
import kotlinx.datetime.format.char
import kotlin.math.abs
import kotlin.math.roundToLong

private val shortDayMonthFormat = LocalDate.Format {
    monthName(MonthNames.ENGLISH_ABBREVIATED)
    char(' ')
    day()
}

private val shortDayMonthYearFormat = LocalDate.Format {
    monthName(MonthNames.ENGLISH_ABBREVIATED)
    char(' ')
    day()
    char(',')
    char(' ')
    year()
}

fun AnalysisDateRange.formatDisplayLabel(): String {
    return if (startDate.year == endDate.year) {
        "${startDate.format(shortDayMonthFormat)} – ${endDate.format(shortDayMonthYearFormat)}"
    } else {
        "${startDate.format(shortDayMonthYearFormat)} – ${endDate.format(shortDayMonthYearFormat)}"
    }
}

fun Double.formatPercentage(showSign: Boolean = false): String {
    val tenths = (abs(this) * 10.0).roundToLong()
    val whole = tenths / 10
    val frac = tenths % 10
    val number = if (frac == 0L) "$whole" else "$whole.$frac"
    val sign = when {
        this < 0.0 && tenths > 0L -> "-"
        showSign && this > 0.0 && tenths > 0L -> "+"
        else -> ""
    }
    return "$sign$number%"
}
