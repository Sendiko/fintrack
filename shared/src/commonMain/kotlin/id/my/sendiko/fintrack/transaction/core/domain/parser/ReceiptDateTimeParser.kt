package id.my.sendiko.fintrack.transaction.core.domain.parser

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime

object ReceiptDateTimeParser {

    private val NAMED_DATE_REGEX = Regex(
        """\b(\d{1,2})\s+([A-Za-z]+)\s+(\d{4})\b""",
    )
    private val ISO_DATE_REGEX = Regex(
        """\b(\d{4})[-/](\d{1,2})[-/](\d{1,2})\b""",
    )
    private val DMY_DATE_REGEX = Regex(
        """\b(\d{1,2})[-/](\d{1,2})[-/](\d{4})\b""",
    )
    private val TIME_REGEX = Regex(
        """\b([01]?\d|2[0-3]):([0-5]\d)(?::([0-5]\d))?\b""",
    )
    private val DOT_TIME_WITH_ZONE_REGEX = Regex(
        """\b([01]?\d|2[0-3])\.([0-5]\d)\s*(?:WIB|WITA|WIT)\b""",
        RegexOption.IGNORE_CASE,
    )

    private val MONTH_MAP = mapOf(
        "jan" to 1, "januari" to 1, "january" to 1,
        "feb" to 2, "februari" to 2, "february" to 2,
        "mar" to 3, "maret" to 3, "march" to 3,
        "apr" to 4, "april" to 4,
        "mei" to 5, "may" to 5,
        "jun" to 6, "juni" to 6, "june" to 6,
        "jul" to 7, "juli" to 7, "july" to 7,
        "agu" to 8, "ags" to 8, "agustus" to 8, "aug" to 8, "august" to 8,
        "sep" to 9, "sept" to 9, "september" to 9,
        "okt" to 10, "oktober" to 10, "oct" to 10, "october" to 10,
        "nov" to 11, "november" to 11,
        "des" to 12, "desember" to 12, "dec" to 12, "december" to 12,
    )

    fun parseOrFallback(
        rawDate: String,
        fallback: LocalDateTime,
    ): LocalDateTime {
        val trimmed = rawDate.trim()
        if (trimmed.isBlank() || trimmed.equals("Unknown Date", ignoreCase = true)) {
            return fallback
        }

        val parsedDate = parseDate(trimmed)
        val parsedTime = parseTime(trimmed)

        if (parsedDate == null && parsedTime == null) {
            return fallback
        }

        return LocalDateTime(
            date = parsedDate ?: fallback.date,
            time = parsedTime ?: fallback.time,
        )
    }

    private fun parseDate(text: String): LocalDate? {
        NAMED_DATE_REGEX.find(text)?.let { match ->
            val day = match.groupValues[1].toIntOrNull()
            val month = MONTH_MAP[match.groupValues[2].lowercase()]
            val year = match.groupValues[3].toIntOrNull()
            if (day != null && month != null && year != null) {
                runCatching { LocalDate(year, month, day) }.getOrNull()?.let { return it }
            }
        }

        ISO_DATE_REGEX.find(text)?.let { match ->
            val year = match.groupValues[1].toIntOrNull()
            val month = match.groupValues[2].toIntOrNull()
            val day = match.groupValues[3].toIntOrNull()
            if (year != null && month != null && day != null) {
                runCatching { LocalDate(year, month, day) }.getOrNull()?.let { return it }
            }
        }

        DMY_DATE_REGEX.find(text)?.let { match ->
            val day = match.groupValues[1].toIntOrNull()
            val month = match.groupValues[2].toIntOrNull()
            val year = match.groupValues[3].toIntOrNull()
            if (day != null && month != null && year != null) {
                runCatching { LocalDate(year, month, day) }.getOrNull()?.let { return it }
            }
        }

        return null
    }

    private fun parseTime(text: String): LocalTime? {
        val match = TIME_REGEX.find(text) ?: DOT_TIME_WITH_ZONE_REGEX.find(text) ?: return null
        val hour = match.groupValues[1].toIntOrNull() ?: return null
        val minute = match.groupValues[2].toIntOrNull() ?: return null
        val second = match.groupValues.getOrNull(3)?.toIntOrNull() ?: 0
        return runCatching { LocalTime(hour, minute, second) }.getOrNull()
    }
}
