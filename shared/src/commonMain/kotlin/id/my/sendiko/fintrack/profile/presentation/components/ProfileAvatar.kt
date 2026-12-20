package id.my.sendiko.fintrack.profile.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.SubcomposeAsyncImage
import id.my.sendiko.fintrack.core.network.HttpClientFactory
import id.my.sendiko.fintrack.core.presentation.theme.primaryOrange
import id.my.sendiko.fintrack.core.presentation.theme.secondaryBlue
import id.my.sendiko.fintrack.core.presentation.theme.utilityWhite

@Composable
fun ProfileAvatar(
    name: String,
    profilePhotoUrl: String?,
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    isUploading: Boolean = false,
    showCameraBadge: Boolean = false,
    borderColor: Color = utilityWhite.copy(alpha = 0.25f),
    backgroundColor: Color = utilityWhite.copy(alpha = 0.14f),
    initialsColor: Color = utilityWhite,
    onClick: (() -> Unit)? = null,
) {
    val resolvedUrl = HttpClientFactory.resolveProfilePhotoUrl(profilePhotoUrl)
    val initials = name
        .trim()
        .split(Regex("\\s+"))
        .filter { it.isNotEmpty() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifEmpty { "?" }

    Box(
        modifier = modifier
            .size(size)
            .let { base ->
                if (onClick != null) base.clickable(enabled = !isUploading, onClick = onClick) else base
            },
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(backgroundColor)
                .border(width = 2.dp, color = borderColor, shape = CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (resolvedUrl != null) {
                SubcomposeAsyncImage(
                    model = resolvedUrl,
                    contentDescription = name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    loading = {
                        InitialsFallback(initials = initials, color = initialsColor, size = size)
                    },
                    error = {
                        InitialsFallback(initials = initials, color = initialsColor, size = size)
                    },
                )
            } else {
                InitialsFallback(initials = initials, color = initialsColor, size = size)
            }

            if (isUploading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.45f)),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(size * 0.36f),
                        strokeWidth = 2.dp,
                        color = utilityWhite,
                    )
                }
            }
        }

        if (showCameraBadge) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 2.dp, y = 2.dp)
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(primaryOrange)
                    .border(2.dp, secondaryBlue, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.CameraAlt,
                    contentDescription = null,
                    tint = utilityWhite,
                    modifier = Modifier.size(13.dp),
                )
            }
        }
    }
}

@Composable
private fun InitialsFallback(
    initials: String,
    color: Color,
    size: Dp,
) {
    Text(
        text = initials,
        color = color,
        fontSize = (size.value * 0.34f).sp,
        fontWeight = FontWeight.Bold,
    )
}
