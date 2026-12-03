package id.my.sendiko.fintrack.category.form.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import id.my.sendiko.fintrack.core.presentation.icon.CategoryIcon
import id.my.sendiko.fintrack.core.presentation.theme.FinTrackTheme
import id.my.sendiko.fintrack.core.presentation.theme.icon
import id.my.sendiko.fintrack.core.presentation.theme.primaryOrange
import id.my.sendiko.fintrack.core.presentation.theme.surface

@Composable
fun CategoryIconTile(
    modifier: Modifier = Modifier,
    iconKey: String,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val containerColor = if (isSelected) primaryOrange.copy(alpha = 0.14f) else surface
    val iconTint = if (isSelected) primaryOrange else icon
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
                        color = primaryOrange,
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

@Preview(showBackground = true)
@Composable
private fun CategoryIconTilePreview() {
    FinTrackTheme {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            CategoryIconTile(
                modifier = Modifier.size(48.dp),
                iconKey = "restaurant",
                isSelected = true,
                onClick = {},
            )
            CategoryIconTile(
                modifier = Modifier.size(48.dp),
                iconKey = "local_cafe",
                isSelected = false,
                onClick = {},
            )
        }
    }
}
