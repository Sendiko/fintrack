package id.my.sendiko.fintrack.core.presentation

import androidx.compose.ui.graphics.Color

fun String.toComposeColor(): Color {
    val cleanHex = removePrefix("#")
    val colorLong = when (cleanHex.length) {
        6 -> cleanHex.toLong(16) or 0xFF000000L // Adds 100% alpha (FF)
        8 -> cleanHex.toLong(16)
        else -> throw IllegalArgumentException("Invalid hex color: $this")
    }
    return Color(colorLong)
}