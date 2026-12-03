package id.my.sendiko.fintrack.transaction.list.presentation.components

import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlinx.datetime.TimeZone
import kotlinx.datetime.format
import kotlinx.datetime.format.MonthNames
import kotlinx.datetime.format.char
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

data class TransactionMonth(
    val year: Int,
    val month: Month,
) : Comparable<TransactionMonth> {

    override fun compareTo(other: TransactionMonth): Int {
        val yearComparison = year.compareTo(other.year)
        return if (yearComparison != 0) {
            yearComparison
        } else {
            month.ordinal.compareTo(other.month.ordinal)
        }
    }

    fun formatLabel(): String = LocalDate(year, month, 1).format(monthYearFormat)

    companion object {
        private val monthYearFormat = LocalDate.Format {
            monthName(MonthNames.ENGLISH_FULL)
            char(' ')
            year()
        }

        fun current(): TransactionMonth {
            val today = Clock.System.now()
                .toLocalDateTime(TimeZone.currentSystemDefault())
                .date
            return TransactionMonth(year = today.year, month = today.month)
        }
    }
}

fun LocalDate.toTransactionMonth(): TransactionMonth = TransactionMonth(year = year, month = month)
