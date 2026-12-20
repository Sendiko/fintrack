package id.my.sendiko.fintrack.category.core.data.dto

import id.my.sendiko.fintrack.category.core.domain.model.Category
import id.my.sendiko.fintrack.core.presentation.toComposeColor
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CategoryDto(

	@SerialName("createdAt")
	val createdAt: String,

	@SerialName("name")
	val name: String,

	@SerialName("id")
	val id: String,

	@SerialName("userId")
	val userId: String,

	@SerialName("icon")
	val icon: String,

	@SerialName("color")
	val color: String,

	@SerialName("description")
	val description: String? = null,

	@SerialName("updatedAt")
	val updatedAt: String,

	@SerialName("budget")
	val budget: Double = 0.0,
) {
	fun toDomain() = Category(
        id = id,
        name = name,
		icon = icon,
		color = color.toComposeColor(),
		description = description.orEmpty(),
		budget = budget,
    )
}