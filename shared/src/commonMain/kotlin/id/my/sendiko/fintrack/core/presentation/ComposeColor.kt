package id.my.sendiko.fintrack.core.presentation

import androidx.compose.ui.graphics.Color

fun String.toComposeColor(fallback: Color = Color(0xFFFF6B35)): Color {
    val cleanHex = removePrefix("#").trim()
    val colorLong = when (cleanHex.length) {
        6 -> cleanHex.toLongOrNull(16)?.or(0xFF000000L)
        8 -> cleanHex.toLongOrNull(16)
        else -> null
    } ?: return fallback
    return Color(colorLong)
}

fun Color.toHexString(): String {
    val red = (red * 255).toInt().coerceIn(0, 255)
    val green = (green * 255).toInt().coerceIn(0, 255)
    val blue = (blue * 255).toInt().coerceIn(0, 255)
    return "#" + listOf(red, green, blue).joinToString("") { component ->
        component.toString(16).uppercase().padStart(2, '0')
    }
}