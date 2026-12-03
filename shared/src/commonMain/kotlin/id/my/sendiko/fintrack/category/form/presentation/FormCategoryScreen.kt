package id.my.sendiko.fintrack.category.form.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fintrack.composeapp.generated.resources.Res
import fintrack.composeapp.generated.resources.category_description_hint
import fintrack.composeapp.generated.resources.category_description_label
import fintrack.composeapp.generated.resources.choose_icon_group_lifestyle
import fintrack.composeapp.generated.resources.choose_icon_label
import fintrack.composeapp.generated.resources.clear_category_name
import fintrack.composeapp.generated.resources.create_category_button
import fintrack.composeapp.generated.resources.create_category_title
import fintrack.composeapp.generated.resources.delete_category_button
import fintrack.composeapp.generated.resources.edit_category_title
import fintrack.composeapp.generated.resources.form_category_name_hint
import fintrack.composeapp.generated.resources.form_category_name_label
import fintrack.composeapp.generated.resources.save_category_changes
import id.my.sendiko.fintrack.category.core.presentation.components.CategoryTopBar
import id.my.sendiko.fintrack.category.form.presentation.components.CategoryIconTile
import id.my.sendiko.fintrack.category.form.presentation.components.CategoryIconsBottomSheet
import id.my.sendiko.fintrack.category.form.presentation.components.DeleteCategoryDialog
import id.my.sendiko.fintrack.category.form.presentation.components.MoreIconsTile
import id.my.sendiko.fintrack.core.presentation.NotificationBox
import id.my.sendiko.fintrack.core.presentation.buttons.PrimaryButton
import id.my.sendiko.fintrack.core.presentation.buttons.RoundedIconButton
import id.my.sendiko.fintrack.core.presentation.textfields.BaseTextField
import id.my.sendiko.fintrack.core.presentation.theme.FinTrackTheme
import id.my.sendiko.fintrack.core.presentation.theme.surface
import id.my.sendiko.fintrack.core.presentation.theme.utilityBlack
import id.my.sendiko.fintrack.core.presentation.theme.utilityWhite
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Duration.Companion.seconds

private const val ICON_GRID_COLUMNS = 6
private const val MAX_VISIBLE_ICONS = 17

private sealed interface IconGridSlot {
    data class IconItem(val iconKey: String) : IconGridSlot
    data object More : IconGridSlot
}

@Composable
fun FormCategoryScreen(
    state: FormCategoryState,
    onEvent: (FormCategoryEvent) -> Unit,
    onNavigateBack: () -> Unit,
) {
    val focusManager = LocalFocusManager.current

    LaunchedEffect(state.categoryId, state.isEditMode) {
        if (state.isEditMode) {
            onEvent(FormCategoryEvent.OnLoadCategory)
        }
    }

    LaunchedEffect(state.isSuccess) {
        if (state.isSuccess) {
            delay(1.seconds)
            onNavigateBack()
        }
    }

    if (state.showDeleteDialog) {
        DeleteCategoryDialog(
            onDismiss = { onEvent(FormCategoryEvent.OnDismissDeleteDialog) },
            onConfirm = { onEvent(FormCategoryEvent.OnDelete) },
        )
    }

    if (state.showIconsBottomSheet) {
        CategoryIconsBottomSheet(
            icons = state.availableIcons,
            selectedIcon = state.selectedIcon,
            columns = ICON_GRID_COLUMNS,
            onIconSelected = { iconKey ->
                onEvent(
                    FormCategoryEvent.OnIconSelected(
                        icon = iconKey,
                        moveToFirst = true,
                    ),
                )
            },
            onDismiss = { onEvent(FormCategoryEvent.OnDismissIconsBottomSheet) },
        )
    }

    NotificationBox(
        message = state.message,
        isLoading = state.isLoading,
    ) {
        Scaffold(
            containerColor = utilityWhite,
            topBar = {
                CategoryTopBar(
                    title = stringResource(
                        if (state.isEditMode) {
                            Res.string.edit_category_title
                        } else {
                            Res.string.create_category_title
                        },
                    ),
                    onNavigate = onNavigateBack,
                    actions = {
                        if (state.isEditMode) {
                            RoundedIconButton(
                                icon = Icons.Outlined.Delete,
                                onClick = { onEvent(FormCategoryEvent.OnShowDeleteDialog) },
                                contentDescription = stringResource(Res.string.delete_category_button),
                            )
                        }
                    },
                )
            },
            bottomBar = {
                PrimaryButton(
                    modifier = Modifier.fillMaxWidth()
                        .padding(16.dp),
                    onClick = { onEvent(FormCategoryEvent.OnSave) },
                    text = stringResource(
                        if (state.isEditMode) {
                            Res.string.save_category_changes
                        } else {
                            Res.string.create_category_button
                        },
                    ),
                )
            }
        ) { paddingValues ->
            val visibleIcons = state.availableIcons.take(MAX_VISIBLE_ICONS)
            val iconSlots = visibleIcons.map { IconGridSlot.IconItem(it) } + IconGridSlot.More

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 20.dp),
            ) {
                Text(
                    text = stringResource(Res.string.form_category_name_label),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = utilityBlack,
                        fontSize = 14.sp,
                    ),
                )
                Spacer(modifier = Modifier.height(8.dp))
                BaseTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = state.name,
                    onValueChange = { onEvent(FormCategoryEvent.OnNameChanged(it)) },
                    hint = stringResource(Res.string.form_category_name_hint),
                    supportingText = state.nameError,
                    imeAction = ImeAction.Next,
                    trailingIcon = if (state.name.isNotEmpty()) {
                        {
                            IconButton(
                                onClick = { onEvent(FormCategoryEvent.OnNameChanged("")) },
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Cancel,
                                    contentDescription = stringResource(Res.string.clear_category_name),
                                    tint = Color(0xFF94A3B8),
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    } else null,
                )

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = stringResource(Res.string.category_description_label),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = utilityBlack,
                        fontSize = 14.sp,
                    ),
                )
                Spacer(modifier = Modifier.height(8.dp))
                BaseTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = state.description,
                    onValueChange = { onEvent(FormCategoryEvent.OnDescriptionChanged(it)) },
                    hint = stringResource(Res.string.category_description_hint),
                    imeAction = ImeAction.Done,
                    onImeAction = { focusManager.clearFocus() },
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(Res.string.choose_icon_label),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = utilityBlack,
                            fontSize = 14.sp,
                        ),
                    )
                    Surface(
                        shape = CircleShape,
                        color = surface,
                    ) {
                        Text(
                            text = stringResource(Res.string.choose_icon_group_lifestyle),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp,
                                color = Color(0xFF7D6B65),
                            ),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, Color(0xFFF1F5F9)),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        iconSlots.chunked(ICON_GRID_COLUMNS).forEach { rowSlots ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                rowSlots.forEach { slot ->
                                    when (slot) {
                                        is IconGridSlot.IconItem -> {
                                            CategoryIconTile(
                                                modifier = Modifier.weight(1f),
                                                iconKey = slot.iconKey,
                                                isSelected = slot.iconKey == state.selectedIcon,
                                                onClick = {
                                                    onEvent(
                                                        FormCategoryEvent.OnIconSelected(
                                                            icon = slot.iconKey,
                                                            moveToFirst = false,
                                                        ),
                                                    )
                                                },
                                            )
                                        }

                                        IconGridSlot.More -> {
                                            MoreIconsTile(
                                                modifier = Modifier.weight(1f),
                                                onClick = {
                                                    onEvent(FormCategoryEvent.OnShowIconsBottomSheet)
                                                },
                                            )
                                        }
                                    }
                                }
                                repeat(ICON_GRID_COLUMNS - rowSlots.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun FormCategoryScreenEditPreview() {
    FinTrackTheme {
        FormCategoryScreen(
            state = FormCategoryState(
                categoryId = "1",
                isEditMode = true,
                name = "Food & Drink",
                description = "Dining, coffee, snacks, takeaways",
                selectedIcon = "restaurant",
            ),
            onEvent = {},
            onNavigateBack = {},
        )
    }
}

@Preview
@Composable
private fun FormCategoryScreenCreatePreview() {
    FinTrackTheme {
        FormCategoryScreen(
            state = FormCategoryState(),
            onEvent = {},
            onNavigateBack = {},
        )
    }
}
