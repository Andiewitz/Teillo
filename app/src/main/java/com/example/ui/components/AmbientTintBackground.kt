package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.TeilloMotion
import com.example.ui.theme.TeilloTheme

/**
 * Bright, sunlit ambient pastel wash over the warm buttercream canvas.
 * Cross-fades smoothly between airy sky blue (ready) and botanical sage mint (active),
 * anchored by a soft golden-butter glow along the opposite corner.
 */
@Composable
fun AmbientTintBackground(
    isCheckedIn: Boolean,
    isDark: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = TeilloTheme.colors
    val primaryWash by animateColorAsState(
        targetValue = if (isCheckedIn) colors.ambientGlowActive else colors.ambientGlowReady,
        animationSpec = TeilloMotion.gentleSpring(),
        label = "ambient_primary_wash",
    )
    val primaryAlpha = if (isDark) 0.16f else 0.30f
    val butterAlpha = if (isDark) 0.08f else 0.32f

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvasBackground)
            .drawBehind {
                // Soft sky / sage atmospheric glow top-left/center
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            primaryWash.copy(alpha = primaryAlpha),
                            primaryWash.copy(alpha = primaryAlpha * 0.35f),
                            Color.Transparent,
                        ),
                        center = Offset(size.width * 0.25f, size.height * 0.06f),
                        radius = size.width * 1.1f,
                    ),
                )
                // Warm sunlit buttercream warmth top-right
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            colors.ambientButterGlow.copy(alpha = butterAlpha),
                            colors.ambientButterGlow.copy(alpha = butterAlpha * 0.3f),
                            Color.Transparent,
                        ),
                        center = Offset(size.width * 0.88f, size.height * 0.22f),
                        radius = size.width * 0.95f,
                    ),
                )
            },
        content = content,
    )
}
