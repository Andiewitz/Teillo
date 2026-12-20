package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.domain.attendance.RoomAccent
import com.example.ui.icons.TeilloIcons
import com.example.ui.theme.CandyGradient
import com.example.ui.theme.TeilloTheme

/**
 * Glossy Apple-style squircle icon tile with dual-stop candy-pastel gradient,
 * colored drop-shadow glow, top glass sheen highlight, luminous rim border,
 * and crisp pure-white rounded artwork.
 */
@Composable
fun SystemIconTile(
    icon: ImageVector,
    gradient: CandyGradient,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
    iconSize: Dp = 19.dp,
    cornerRadius: Dp = 11.dp,
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .size(size)
            .shadow(
                elevation = 5.dp,
                shape = shape,
                ambientColor = gradient.glow.copy(alpha = 0.55f),
                spotColor = gradient.glow.copy(alpha = 0.55f),
            )
            .clip(shape)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(gradient.top, gradient.bottom),
                    start = Offset(0f, 0f),
                    end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
                ),
            )
            .border(
                width = 0.8.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.62f),
                        Color.White.copy(alpha = 0.12f),
                    ),
                ),
                shape = shape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        // Curved-feel upper specular glass sheen
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.52f)
                .align(Alignment.TopCenter)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.36f),
                            Color.White.copy(alpha = 0.04f),
                        ),
                    ),
                ),
        )
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier.size(iconSize),
        )
    }
}

/**
 * Glossy multi-pastel gradient avatar badge with subtle sheen and crisp white initials.
 */
@Composable
fun GlossyAvatarBadge(
    initials: String,
    fullName: String,
    avatarUrl: String?,
    size: Dp,
    modifier: Modifier = Modifier,
) {
    val colors = TeilloTheme.colors
    Box(
        modifier = modifier
            .size(size)
            .shadow(
                elevation = 6.dp,
                shape = CircleShape,
                ambientColor = colors.candyLavender.glow.copy(alpha = 0.5f),
                spotColor = colors.candySky.glow.copy(alpha = 0.5f),
            )
            .clip(CircleShape)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        colors.candySky.top,
                        colors.candyLavender.top,
                        colors.candyMint.top,
                    ),
                ),
            )
            .border(
                width = 1.25.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.72f),
                        Color.White.copy(alpha = 0.18f),
                    ),
                ),
                shape = CircleShape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (!avatarUrl.isNullOrBlank()) {
            AsyncImage(
                model = avatarUrl,
                contentDescription = fullName,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            // Subtle glossy top highlight over gradient
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.5f)
                    .align(Alignment.TopCenter)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.30f),
                                Color.Transparent,
                            ),
                        ),
                    ),
            )
            Text(
                text = initials,
                style = if (size >= 48.dp) {
                    MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                } else {
                    MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                },
                color = Color.White,
            )
        }
    }
}

@Composable
fun RoomAccent.candyGradient(): CandyGradient {
    val colors = TeilloTheme.colors
    return when (this) {
        RoomAccent.BLUE -> colors.candySky
        RoomAccent.TEAL -> colors.candyMint
        RoomAccent.INDIGO -> colors.candyLavender
        RoomAccent.ORANGE -> colors.candyCoral
    }
}

@Composable
fun RoomAccent.systemColor(): Color = candyGradient().textInk

fun RoomAccent.systemIcon(): ImageVector = when (this) {
    RoomAccent.BLUE -> TeilloIcons.Room
    RoomAccent.TEAL -> TeilloIcons.Building
    RoomAccent.INDIGO -> TeilloIcons.Sparkles
    RoomAccent.ORANGE -> TeilloIcons.Location
}
