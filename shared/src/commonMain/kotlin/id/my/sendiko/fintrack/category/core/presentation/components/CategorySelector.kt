package id.my.sendiko.fintrack.category.core.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fintrack.composeapp.generated.resources.Res
import fintrack.composeapp.generated.resources.more_categories
import id.my.sendiko.fintrack.category.core.domain.model.Category
import id.my.sendiko.fintrack.core.presentation.icon.CategoryIcon
import id.my.sendiko.fintrack.core.presentation.theme.FinTrackTheme
import id.my.sendiko.fintrack.core.presentation.theme.greenApproved
import id.my.sendiko.fintrack.core.presentation.theme.icon
import id.my.sendiko.fintrack.core.presentation.theme.surface
import id.my.sendiko.fintrack.core.presentation.theme.utilityBlack
import id.my.sendiko.fintrack.core.presentation.theme.utilityWhite
import org.jetbrains.compose.resources.stringResource

private const val MAX_VISIBLE_CATEGORIES = 5
private const val COLUMNS_PER_ROW = 3

private sealed interface CategorySlot {
    data class Item(val category: Category) : CategorySlot
    data object More : CategorySlot
}

@Composable
fun CategorySelector(
    modifier: Modifier = Modifier,
    categories: List<Category>,
    selectedCategory: Category? = null,
    onCategorySelected: (Category) -> Unit,
    onMoreCategories: () -> Unit,
) {
    val visibleCategories = categories.take(MAX_VISIBLE_CATEGORIES)
    val slots = visibleCategories.map { CategorySlot.Item(it) } + CategorySlot.More
    val rows = slots.chunked(COLUMNS_PER_ROW)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        rows.forEach { rowSlots ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                rowSlots.forEach { slot ->
                    when (slot) {
                        is CategorySlot.Item -> {
                            val isSelected = slot.category.id == selectedCategory?.id
                            CategoryOptionItem(
                                modifier = Modifier.weight(1f),
                                label = slot.category.name,
                                isSelected = isSelected,
                                onClick = { onCategorySelected(slot.category) },
                                iconContent = {
                                    CategoryIcon(
                                        iconKey = slot.category.icon,
                                        contentDescription = slot.category.name,
                                        tint = if (isSelected) greenApproved else icon,
                                        modifier = Modifier.size(24.dp),
                                    )
                                },
                            )
                        }

                        CategorySlot.More -> {
                            val moreLabel = stringResource(Res.string.more_categories)
                            CategoryOptionItem(
                                modifier = Modifier.weight(1f),
                                label = moreLabel,
                                isSelected = false,
                                onClick = onMoreCategories,
                                iconContent = {
                                    Icon(
                                        imageVector = Icons.Rounded.Category,
                                        contentDescription = moreLabel,
                                        tint = icon,
                                        modifier = Modifier.size(24.dp),
                                    )
                                },
                            )
                        }
                    }
                }

                repeat(COLUMNS_PER_ROW - rowSlots.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
fun CategoryOptionItem(
    modifier: Modifier = Modifier,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    iconContent: @Composable () -> Unit,
) {
    val containerColor = if (isSelected) surface else Color.Transparent
    val circleColor = if (isSelected) utilityWhite else surface
    val labelColor = if (isSelected) utilityBlack else icon

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(containerColor)
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 8.dp),
    ) {
        if (isSelected) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(20.dp)
                    .background(color = greenApproved, shape = CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(13.dp),
                )
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(color = circleColor, shape = CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                iconContent()
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 14.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                    color = labelColor,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Preview
@Composable
private fun CategorySelectorPreview() {
    val sampleCategories = listOf(
        Category(id = "1", name = "Salary", icon = "payments", color = Color.Magenta),
        Category(id = "2", name = "Freelance", icon = "devices", color = Color.Magenta),
        Category(id = "4", name = "Bonus", icon = "redeem", color = Color.Magenta),
        Category(id = "5", name = "Gift", icon = "card_giftcard", color = Color.Magenta),
        Category(id = "6", name = "Savings", icon = "savings", color = Color.Magenta),
    )

    FinTrackTheme {
        Box(
            modifier = Modifier
                .background(utilityWhite)
                .padding(16.dp),
        ) {
            CategorySelector(
                categories = sampleCategories,
                selectedCategory = sampleCategories.first(),
                onCategorySelected = {  },
                onMoreCategories = {  },
            )
        }
    }
}
