package id.my.sendiko.fintrack.core.presentation.rupiah

import kotlin.math.abs
import kotlin.math.roundToLong

fun Double.toRupiah(): String {
    val rounded = this.toLong()  // Assuming no decimals needed
    val isNegative = rounded < 0
    val reversed = abs(rounded).toString().reversed()
    val grouped = reversed.chunked(3).joinToString(".")
    val formatted = grouped.reversed()
    return if (isNegative) "-Rp$formatted" else "Rp$formatted"
}

fun Double.toCompactRupiah(showPositiveSign: Boolean = false): String {
    val absValue = abs(this)
    val sign = when {
        this < 0 -> "-"
        showPositiveSign && this > 0 -> "+"
        else -> ""
    }
    val formatted = when {
        absValue >= 1_000_000_000.0 -> "${formatCompactDecimal(absValue / 1_000_000_000.0)}B"
        absValue >= 1_000_000.0 -> "${formatCompactDecimal(absValue / 1_000_000.0)}M"
        absValue >= 1_000.0 -> "${formatCompactDecimal(absValue / 1_000.0)}K"
        else -> absValue.roundToLong().toString()
    }
    return "${sign}Rp $formatted"
}

private fun formatCompactDecimal(value: Double): String {
    val scaled = (value * 100.0).roundToLong()
    val whole = scaled / 100
    val hundredths = scaled % 100
    return when {
        hundredths == 0L && whole >= 100 -> "$whole"
        hundredths == 0L -> "$whole.0"
        hundredths % 10L == 0L -> "$whole.${hundredths / 10}"
        else -> "$whole.${hundredths.toString().padStart(2, '0')}"
    }
}
