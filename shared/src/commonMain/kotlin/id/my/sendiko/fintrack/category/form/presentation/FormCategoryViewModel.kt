package id.my.sendiko.fintrack.category.form.presentation

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fintrack.composeapp.generated.resources.Res
import fintrack.composeapp.generated.resources.category_created_message
import fintrack.composeapp.generated.resources.category_updated_message
import fintrack.composeapp.generated.resources.form_category_name_error
import id.my.sendiko.fintrack.category.core.domain.CategoryRepository
import id.my.sendiko.fintrack.core.network.utils.asUiText
import id.my.sendiko.fintrack.core.network.utils.onError
import id.my.sendiko.fintrack.core.network.utils.onSuccess
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString

class FormCategoryViewModel(
    private val repository: CategoryRepository,
) : ViewModel() {

    private val _userId = repository.getUserId()
    private val _state = MutableStateFlow(FormCategoryState())
    val state = combine(_state, _userId) { state, userId ->
        state.copy(userId = userId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), FormCategoryState())

    fun setId(id: String) {
        if (_state.value.categoryId != id) {
            _state.update {
                it.copy(
                    categoryId = id,
                    isEditMode = id.isNotBlank(),
                )
            }
        }
    }

    fun onEvent(event: FormCategoryEvent) {
        when (event) {
            FormCategoryEvent.OnLoadCategory -> loadCategory()
            is FormCategoryEvent.OnNameChanged -> _state.update {
                it.copy(name = event.name, nameError = null)
            }

            is FormCategoryEvent.OnDescriptionChanged -> _state.update {
                it.copy(description = event.description)
            }

            is FormCategoryEvent.OnIconSelected -> selectIcon(
                icon = event.icon,
                moveToFirst = event.moveToFirst,
            )

            FormCategoryEvent.OnShowIconsBottomSheet -> _state.update {
                it.copy(showIconsBottomSheet = true)
            }

            FormCategoryEvent.OnDismissIconsBottomSheet -> _state.update {
                it.copy(showIconsBottomSheet = false)
            }

            FormCategoryEvent.OnSave -> saveCategory()
            FormCategoryEvent.OnShowDeleteDialog -> _state.update {
                it.copy(showDeleteDialog = true)
            }

            FormCategoryEvent.OnDismissDeleteDialog -> _state.update {
                it.copy(showDeleteDialog = false)
            }

            FormCategoryEvent.OnDelete -> deleteCategory()
        }
    }

    private fun selectIcon(icon: String, moveToFirst: Boolean) {
        _state.update { currentState ->
            val updatedIcons = if (moveToFirst) {
                listOf(icon) + currentState.availableIcons.filterNot { it == icon }
            } else {
                currentState.availableIcons
            }
            currentState.copy(
                selectedIcon = icon,
                availableIcons = updatedIcons,
                showIconsBottomSheet = false,
            )
        }
    }

    private fun loadCategory() {
        val current = _state.value
        if (!current.isEditMode || current.categoryId.isBlank()) return

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            repository.getCategory(current.categoryId)
                .onSuccess { category ->
                    val loadedIcon = category.icon.ifBlank { "restaurant" }
                    _state.update { currentState ->
                        val visibleLimit = 17
                        val updatedIcons = if (loadedIcon in currentState.availableIcons.take(visibleLimit)) {
                            currentState.availableIcons
                        } else {
                            listOf(loadedIcon) + currentState.availableIcons.filterNot { it == loadedIcon }
                        }
                        currentState.copy(
                            name = category.name,
                            description = category.description,
                            selectedIcon = loadedIcon,
                            availableIcons = updatedIcons,
                            colorHex = category.color.toHexString(),
                        )
                    }
                }
                .onError { error ->
                    _state.update { it.copy(message = error.asUiText().asString()) }
                }
            _state.update { it.copy(isLoading = false) }
        }
    }

    private fun saveCategory() {
        val current = state.value
        val trimmedName = current.name.trim()
        if (trimmedName.isBlank()) {
            viewModelScope.launch {
                val errorMessage = getString(Res.string.form_category_name_error)
                _state.update { it.copy(nameError = errorMessage) }
            }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, message = "") }
            val isEditing = current.isEditMode
            repository.saveCategory(
                id = current.categoryId,
                userId = current.userId,
                name = trimmedName,
                icon = current.selectedIcon,
                color = current.colorHex,
                description = current.description.trim(),
            )
                .onSuccess {
                    val successMsg = getString(
                        if (isEditing) {
                            Res.string.category_updated_message
                        } else {
                            Res.string.category_created_message
                        },
                    )
                    _state.update {
                        it.copy(
                            isLoading = false,
                            isSuccess = true,
                            message = successMsg,
                        )
                    }
                }
                .onError { error ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            message = error.asUiText().asString(),
                        )
                    }
                }
        }
    }

    private fun deleteCategory() {
        val categoryId = state.value.categoryId
        if (categoryId.isBlank()) return

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, showDeleteDialog = false) }
            repository.deleteCategory(categoryId)
                .onSuccess { result ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            isSuccess = true,
                            message = result,
                        )
                    }
                }
                .onError { error ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            message = error.asUiText().asString(),
                        )
                    }
                }
        }
    }

    private fun Color.toHexString(): String {
        val red = (red * 255).toInt().coerceIn(0, 255)
        val green = (green * 255).toInt().coerceIn(0, 255)
        val blue = (blue * 255).toInt().coerceIn(0, 255)
        return "#" + listOf(red, green, blue).joinToString("") { component ->
            component.toString(16).uppercase().padStart(2, '0')
        }
    }
}
