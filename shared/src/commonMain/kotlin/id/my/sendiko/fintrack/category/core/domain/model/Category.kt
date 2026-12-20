package id.my.sendiko.fintrack.category.core.domain.model

import androidx.compose.ui.graphics.Color

data class Category(
    val id: String,
    val name: String,
    val icon: String,
    val color: Color,
    val description: String = "",
    val budget: Double = 0.0,
) {
    override fun toString(): String {
        return name
    }
}