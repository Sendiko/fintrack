package id.my.sendiko.fintrack.category.core.data.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class SaveCategoryRequest(

	@SerialName("name")
	val name: String,

	@SerialName("userId")
	val userId: String,

	@SerialName("icon")
	val icon: String? = null,

	@SerialName("color")
	val color: String? = null,

	@SerialName("description")
	val description: String? = null,
)
