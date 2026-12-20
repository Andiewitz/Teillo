package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.domain.attendance.RoomAccent
import com.example.ui.icons.TeilloIcons
import com.example.ui.theme.TeilloTheme

/**
 * Soft tonal pastel rounded-square icon tile pairing airy pastel fills
 * with deep, crisp matching icon inks for inviting iOS-style readability.
 */
@Composable
fun SystemIconTile(
    icon: ImageVector,
    backgroundColor: Color,
    iconTint: Color,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 30.dp,
    iconSize: Dp = 16.dp,
    cornerRadius: Dp = 8.dp,
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(backgroundColor),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = iconTint,
            modifier = Modifier.size(iconSize),
        )
    }
}

@Composable
fun RoomAccent.tileBackgroundColor(): Color {
    val colors = TeilloTheme.colors
    return when (this) {
        RoomAccent.BLUE -> colors.tileBlueBg
        RoomAccent.TEAL -> colors.tileTealBg
        RoomAccent.INDIGO -> colors.tileIndigoBg
        RoomAccent.ORANGE -> colors.tileOrangeBg
    }
}

@Composable
fun RoomAccent.systemColor(): Color {
    val colors = TeilloTheme.colors
    return when (this) {
        RoomAccent.BLUE -> colors.systemCyan
        RoomAccent.TEAL -> colors.systemTeal
        RoomAccent.INDIGO -> colors.systemIndigo
        RoomAccent.ORANGE -> colors.systemOrange
    }
}

fun RoomAccent.systemIcon(): ImageVector = when (this) {
    RoomAccent.BLUE -> TeilloIcons.Room
    RoomAccent.TEAL -> TeilloIcons.Building
    RoomAccent.INDIGO -> TeilloIcons.Sparkles
    RoomAccent.ORANGE -> TeilloIcons.Location
}
