package id.my.sendiko.fintrack.category.form.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fintrack.composeapp.generated.resources.Res
import fintrack.composeapp.generated.resources.cancel
import fintrack.composeapp.generated.resources.category_description_hint
import fintrack.composeapp.generated.resources.category_description_label
import fintrack.composeapp.generated.resources.choose_icon_group_lifestyle
import fintrack.composeapp.generated.resources.choose_icon_label
import fintrack.composeapp.generated.resources.clear_category_name
import fintrack.composeapp.generated.resources.confirm
import fintrack.composeapp.generated.resources.create_category_button
import fintrack.composeapp.generated.resources.create_category_title
import fintrack.composeapp.generated.resources.delete_category_body
import fintrack.composeapp.generated.resources.delete_category_button
import fintrack.composeapp.generated.resources.delete_category_headline
import fintrack.composeapp.generated.resources.edit_category_title
import fintrack.composeapp.generated.resources.form_category_name_hint
import fintrack.composeapp.generated.resources.form_category_name_label
import fintrack.composeapp.generated.resources.more_icons
import fintrack.composeapp.generated.resources.save_category_changes
import id.my.sendiko.fintrack.category.core.presentation.components.CategoryTopBar
import id.my.sendiko.fintrack.core.presentation.NotificationBox
import id.my.sendiko.fintrack.core.presentation.icon.CategoryIcon
import id.my.sendiko.fintrack.core.presentation.theme.FinTrackTheme
import id.my.sendiko.fintrack.core.presentation.theme.icon
import id.my.sendiko.fintrack.core.presentation.theme.primaryOrange
import id.my.sendiko.fintrack.core.presentation.theme.redError
import id.my.sendiko.fintrack.core.presentation.theme.secondaryBlue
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

@OptIn(ExperimentalMaterial3Api::class)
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
        BasicAlertDialog(
            onDismissRequest = { onEvent(FormCategoryEvent.OnDismissDeleteDialog) },
            content = {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = stringResource(Res.string.delete_category_headline),
                            style = MaterialTheme.typography.headlineMedium,
                        )
                        Text(
                            text = stringResource(Res.string.delete_category_body),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            OutlinedButton(
                                shape = RoundedCornerShape(
                                    topEnd = 4.dp,
                                    topStart = 8.dp,
                                    bottomEnd = 4.dp,
                                    bottomStart = 8.dp,
                                ),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = secondaryBlue,
                                ),
                                border = BorderStroke(1.dp, secondaryBlue),
                                onClick = { onEvent(FormCategoryEvent.OnDismissDeleteDialog) },
                                modifier = Modifier.weight(2f),
                            ) {
                                Text(stringResource(Res.string.cancel))
                            }
                            Spacer(Modifier.width(2.dp))
                            Button(
                                modifier = Modifier.weight(3f),
                                shape = RoundedCornerShape(
                                    topStart = 4.dp,
                                    topEnd = 8.dp,
                                    bottomStart = 4.dp,
                                    bottomEnd = 8.dp,
                                ),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = redError,
                                    contentColor = utilityWhite,
                                ),
                                onClick = { onEvent(FormCategoryEvent.OnDelete) },
                            ) {
                                Text(stringResource(Res.string.confirm))
                            }
                        }
                    }
                }
            },
        )
    }

    if (state.showIconsBottomSheet) {
        ModalBottomSheet(
            onDismissRequest = { onEvent(FormCategoryEvent.OnDismissIconsBottomSheet) },
            containerColor = utilityWhite,
            contentColor = secondaryBlue,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
            ) {
                Text(
                    text = stringResource(Res.string.choose_icon_label),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = utilityBlack,
                    ),
                )
                Spacer(modifier = Modifier.height(16.dp))
                LazyVerticalGrid(
                    columns = GridCells.Fixed(ICON_GRID_COLUMNS),
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 28.dp),
                ) {
                    items(
                        items = state.availableIcons,
                        key = { it },
                    ) { iconKey ->
                        CategoryIconTile(
                            modifier = Modifier.fillMaxWidth(),
                            iconKey = iconKey,
                            isSelected = iconKey == state.selectedIcon,
                            onClick = {
                                onEvent(
                                    FormCategoryEvent.OnIconSelected(
                                        icon = iconKey,
                                        moveToFirst = true,
                                    ),
                                )
                            },
                        )
                    }
                }
            }
        }
    }

    NotificationBox(
        message = state.message,
        isLoading = state.isLoading,
    ) {
        Scaffold(
            containerColor = Color(0xFFF8FAFC),
            topBar = {
                Column {
                    CategoryTopBar(
                        title = stringResource(
                            if (state.isEditMode) {
                                Res.string.edit_category_title
                            } else {
                                Res.string.create_category_title
                            },
                        ),
                        onNavigate = onNavigateBack,
                    )
                    HorizontalDivider(color = Color(0xFFF1F5F9))
                }
            },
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
                CategoryFormTextField(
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
                CategoryFormTextField(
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
                        color = Color(0xFFF1ECE9),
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
                                            val isSelected = slot.iconKey == state.selectedIcon
                                            CategoryIconTile(
                                                modifier = Modifier.weight(1f),
                                                iconKey = slot.iconKey,
                                                isSelected = isSelected,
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

                Spacer(modifier = Modifier.height(28.dp))

                Button(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(vertical = 16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = primaryOrange,
                        contentColor = utilityWhite,
                    ),
                    onClick = { onEvent(FormCategoryEvent.OnSave) },
                ) {
                    Text(
                        text = stringResource(
                            if (state.isEditMode) {
                                Res.string.save_category_changes
                            } else {
                                Res.string.create_category_button
                            },
                        ),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                        ),
                    )
                }

                if (state.isEditMode) {
                    Spacer(modifier = Modifier.height(10.dp))
                    TextButton(
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                        onClick = { onEvent(FormCategoryEvent.OnShowDeleteDialog) },
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Delete,
                            contentDescription = null,
                            tint = redError,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(Res.string.delete_category_button),
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = redError,
                                fontSize = 15.sp,
                            ),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryFormTextField(
    value: String,
    onValueChange: (String) -> Unit,
    hint: String,
    supportingText: String? = null,
    imeAction: ImeAction = ImeAction.Default,
    onImeAction: () -> Unit = {},
    trailingIcon: @Composable (() -> Unit)? = null,
) {
    OutlinedTextField(
        modifier = Modifier.fillMaxWidth(),
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        textStyle = MaterialTheme.typography.bodyMedium.copy(
            fontSize = 15.sp,
            color = utilityBlack,
        ),
        placeholder = {
            Text(
                text = hint,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 15.sp,
                    color = icon.copy(alpha = 0.65f),
                ),
            )
        },
        trailingIcon = trailingIcon,
        isError = !supportingText.isNullOrBlank(),
        supportingText = if (supportingText.isNullOrBlank()) null else {
            { Text(text = supportingText) }
        },
        keyboardOptions = KeyboardOptions(imeAction = imeAction),
        keyboardActions = KeyboardActions(onAny = { onImeAction() }),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            errorContainerColor = Color.White,
            focusedBorderColor = primaryOrange.copy(alpha = 0.6f),
            unfocusedBorderColor = Color.White,
            errorBorderColor = redError,
            cursorColor = primaryOrange,
        ),
    )
}

@Composable
private fun CategoryIconTile(
    modifier: Modifier = Modifier,
    iconKey: String,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val containerColor = if (isSelected) Color(0xFFFEF0E7) else Color(0xFFF4F6F8)
    val iconTint = if (isSelected) Color(0xFFC2592B) else icon
    val shape = RoundedCornerShape(14.dp)

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(shape)
            .background(containerColor)
            .then(
                if (isSelected) {
                    Modifier.border(
                        width = 1.5.dp,
                        color = Color(0xFFD96A3A),
                        shape = shape,
                    )
                } else {
                    Modifier
                },
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        CategoryIcon(
            iconKey = iconKey,
            contentDescription = iconKey,
            tint = iconTint,
            modifier = Modifier.size(22.dp),
        )
    }
}

@Composable
private fun MoreIconsTile(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(14.dp)

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(shape)
            .background(Color(0xFFF4F6F8))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Rounded.MoreHoriz,
            contentDescription = stringResource(Res.string.more_icons),
            tint = icon,
            modifier = Modifier.size(22.dp),
        )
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
