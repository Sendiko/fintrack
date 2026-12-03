package id.my.sendiko.fintrack.core.presentation

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.Instant

fun convertStringToDateTime(dateStr: String): LocalDateTime {
    return runCatching {
        Instant.parse(dateStr).toLocalDateTime(TimeZone.currentSystemDefault())
    }.recoverCatching {
        LocalDateTime.parse(dateStr)
    }.getOrElse {
        Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
    }
}