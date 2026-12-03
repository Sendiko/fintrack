package id.my.sendiko.fintrack.category.form.presentation

sealed interface FormCategoryEvent {
    data object OnLoadCategory : FormCategoryEvent
    data class OnNameChanged(val name: String) : FormCategoryEvent
    data class OnDescriptionChanged(val description: String) : FormCategoryEvent
    data class OnIconSelected(
        val icon: String,
        val moveToFirst: Boolean = false,
    ) : FormCategoryEvent
    data object OnShowIconsBottomSheet : FormCategoryEvent
    data object OnDismissIconsBottomSheet : FormCategoryEvent
    data object OnSave : FormCategoryEvent
    data object OnShowDeleteDialog : FormCategoryEvent
    data object OnDismissDeleteDialog : FormCategoryEvent
    data object OnDelete : FormCategoryEvent
}
