package id.my.sendiko.fintrack.onboarding.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import fintrack.composeapp.generated.resources.Res
import fintrack.composeapp.generated.resources.choose_icon_label
import fintrack.composeapp.generated.resources.form_category_name_hint
import fintrack.composeapp.generated.resources.form_category_name_label
import fintrack.composeapp.generated.resources.onboarding_category_add_custom
import fintrack.composeapp.generated.resources.onboarding_category_custom_add
import fintrack.composeapp.generated.resources.onboarding_category_custom_dialog_title
import fintrack.composeapp.generated.resources.onboarding_category_selected_count
import fintrack.composeapp.generated.resources.onboarding_category_subtitle
import fintrack.composeapp.generated.resources.onboarding_category_title
import id.my.sendiko.fintrack.category.form.presentation.allCategoryIcons
import id.my.sendiko.fintrack.category.form.presentation.components.CategoryIconTile
import id.my.sendiko.fintrack.core.presentation.buttons.PrimaryButton
import id.my.sendiko.fintrack.core.presentation.icon.CategoryIcon
import id.my.sendiko.fintrack.core.presentation.textfields.BaseTextField
import id.my.sendiko.fintrack.core.presentation.theme.aliceBlue
import id.my.sendiko.fintrack.core.presentation.theme.icon
import id.my.sendiko.fintrack.core.presentation.theme.primaryOrange
import id.my.sendiko.fintrack.core.presentation.theme.redError
import id.my.sendiko.fintrack.core.presentation.theme.secondaryBlue
import id.my.sendiko.fintrack.core.presentation.theme.surface
import id.my.sendiko.fintrack.core.presentation.theme.utilityBlack
import id.my.sendiko.fintrack.core.presentation.theme.utilityWhite
import id.my.sendiko.fintrack.onboarding.domain.CategoryPreset
import id.my.sendiko.fintrack.onboarding.presentation.OnboardingEvent
import id.my.sendiko.fintrack.onboarding.presentation.OnboardingState
import org.jetbrains.compose.resources.stringResource

@Composable
fun CategorySetupStep(
    state: OnboardingState,
    onEvent: (OnboardingEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = stringResource(Res.string.onboarding_category_title),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = secondaryBlue,
            )
            Text(
                text = stringResource(Res.string.onboarding_category_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = icon,
            )
        }

        Surface(
            shape = RoundedCornerShape(999.dp),
            color = aliceBlue,
        ) {
            Text(
                text = stringResource(
                    Res.string.onboarding_category_selected_count,
                    state.selectedCategoriesCount,
                ),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = secondaryBlue,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            val rows = state.categoryPresets.chunked(2)
            rows.forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    rowItems.forEach { preset ->
                        val isSelected = preset.id in state.selectedCategoryIds
                        CategoryPresetCard(
                            preset = preset,
                            isSelected = isSelected,
                            onClick = { onEvent(OnboardingEvent.OnToggleCategoryPreset(preset.id)) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (rowItems.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onEvent(OnboardingEvent.OnOpenCustomCategorySheet) },
                shape = RoundedCornerShape(16.dp),
                color = utilityWhite,
                border = BorderStroke(1.2.dp, primaryOrange.copy(alpha = 0.55f)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        tint = primaryOrange,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(Res.string.onboarding_category_add_custom),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = primaryOrange,
                    )
                }
            }
        }
    }

    if (state.showCustomCategorySheet) {
        CustomCategoryBottomSheet(
            name = state.customCategoryName,
            selectedIcon = state.customCategoryIcon,
            error = state.customCategoryError,
            onNameChange = { onEvent(OnboardingEvent.OnCustomCategoryNameChanged(it)) },
            onIconSelect = { onEvent(OnboardingEvent.OnCustomCategoryIconSelected(it)) },
            onConfirm = { onEvent(OnboardingEvent.OnConfirmCustomCategory) },
            onDismiss = { onEvent(OnboardingEvent.OnDismissCustomCategorySheet) },
        )
    }
}

@Composable
private fun CategoryPresetCard(
    preset: CategoryPreset,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) primaryOrange.copy(alpha = 0.12f) else surface,
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) primaryOrange else icon.copy(alpha = 0.12f),
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isSelected) primaryOrange else utilityWhite),
                contentAlignment = Alignment.Center,
            ) {
                CategoryIcon(
                    iconKey = preset.iconKey,
                    contentDescription = preset.name,
                    tint = if (isSelected) utilityWhite else secondaryBlue,
                    modifier = Modifier.size(18.dp),
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = preset.name,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = secondaryBlue,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (isSelected) {
                Spacer(modifier = Modifier.width(4.dp))
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(primaryOrange),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = utilityWhite,
                        modifier = Modifier.size(13.dp),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CustomCategoryBottomSheet(
    name: String,
    selectedIcon: String,
    error: String?,
    onNameChange: (String) -> Unit,
    onIconSelect: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = utilityWhite,
        contentColor = secondaryBlue,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = stringResource(Res.string.onboarding_category_custom_dialog_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = utilityBlack,
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(Res.string.form_category_name_label),
                    style = MaterialTheme.typography.labelLarge,
                    color = utilityBlack,
                )
                BaseTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = name,
                    onValueChange = onNameChange,
                    hint = stringResource(Res.string.form_category_name_hint),
                    imeAction = ImeAction.Done,
                    onImeAction = onConfirm,
                )
                if (!error.isNullOrBlank()) {
                    Text(
                        text = error,
                        style = MaterialTheme.typography.bodySmall,
                        color = redError,
                    )
                }
            }

            Text(
                text = stringResource(Res.string.choose_icon_label),
                style = MaterialTheme.typography.labelLarge,
                color = utilityBlack,
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(6),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 180.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(allCategoryIcons.take(24)) { iconKey ->
                    CategoryIconTile(
                        iconKey = iconKey,
                        isSelected = iconKey == selectedIcon,
                        onClick = { onIconSelect(iconKey) },
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            PrimaryButton(
                modifier = Modifier.fillMaxWidth(),
                onClick = onConfirm,
                text = stringResource(Res.string.onboarding_category_custom_add),
            )
        }
    }
}
