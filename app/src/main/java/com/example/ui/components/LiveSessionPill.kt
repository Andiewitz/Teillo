package com.example.ui.components

import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.attendance.TimeFormatters
import com.example.ui.icons.TeilloIcons
import com.example.ui.theme.TeilloTheme

/**
 * Dynamic Island–inspired floating sea-glass capsule displayed on Logs & Profile
 * while a visit is live. Tapping glides smoothly back to Home.
 */
@Composable
fun LiveSessionPill(
    roomName: String,
    elapsedSeconds: Long,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = TeilloTheme.colors
    val pulseTransition = rememberInfiniteTransition(label = "live_pill_dot")
    val dotScale by pulseTransition.animateFloat(
        initialValue = 0.86f,
        targetValue = 1.24f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "live_pill_dot_scale",
    )
    val haloAlpha by pulseTransition.animateFloat(
        initialValue = 0.18f,
        targetValue = 0.44f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "live_pill_dot_alpha",
    )

    // Reserve a 48.dp touch target around the visually compact floating pill
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .tactileClickable(pressedScale = 0.94f, onClick = onClick)
            .testTag("live_session_pill"),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier
                .widthIn(max = 288.dp)
                .shadow(
                    elevation = 12.dp,
                    shape = CircleShape,
                    ambientColor = colors.heroGlowActive.copy(alpha = 0.34f),
                    spotColor = colors.heroGlowActive.copy(alpha = 0.30f),
                )
                .clip(CircleShape)
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(colors.seaGlassTint, colors.cardFrosted),
                    ),
                )
                .border(
                    width = 1.dp,
                    color = colors.glassBorder,
                    shape = CircleShape,
                )
                .padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier.size(14.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .graphicsLayer {
                            scaleX = dotScale
                            scaleY = dotScale
                            alpha = haloAlpha
                        }
                        .clip(CircleShape)
                        .background(colors.statusPresent),
                )
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(colors.statusPresent),
                )
            }

            Text(
                text = roomName,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )

            Box(
                modifier = Modifier
                    .size(3.dp)
                    .clip(CircleShape)
                    .background(colors.textTertiary.copy(alpha = 0.65f)),
            )

            Text(
                text = TimeFormatters.formatElapsedTimer(elapsedSeconds),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFeatureSettings = "tnum",
                ),
                color = colors.statusPresent,
                maxLines = 1,
            )

            Icon(
                imageVector = TeilloIcons.ChevronRight,
                contentDescription = "Return to live session",
                tint = colors.statusPresent.copy(alpha = 0.8f),
                modifier = Modifier.size(14.dp),
            )
        }
    }
}
