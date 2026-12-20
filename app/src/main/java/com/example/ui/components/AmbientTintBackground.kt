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
 * Serene Aeolia horizon wash: transitions gently from sunlit sky-mist (#EAF6FB)
 * when idle to soft seafoam breeze (#E6F6F6) when checked in, with subtle
 * sunbeam warmth and coastal mist. In dark mode becomes moonlit Twilight Cove.
 */
@Composable
fun AmbientTintBackground(
    isCheckedIn: Boolean,
    isDark: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = TeilloTheme.colors
    val topBase by animateColorAsState(
        targetValue = if (isCheckedIn) colors.canvasBackgroundActive else colors.canvasBackground,
        animationSpec = TeilloMotion.gentleSpring(),
        label = "aeolia_top_base",
    )
    val breezeTint by animateColorAsState(
        targetValue = if (isCheckedIn) colors.ambientMint else colors.ambientSky,
        animationSpec = TeilloMotion.gentleSpring(),
        label = "aeolia_breeze_tint",
    )
    val sunAlpha = if (isDark) 0.08f else 0.22f
    val mistAlpha = if (isDark) 0.14f else 0.26f

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        topBase,
                        topBase,
                        colors.canvasHorizonBottom,
                    ),
                ),
            )
            .drawBehind {
                // Soft coastal breeze halo at upper horizon
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            breezeTint.copy(alpha = mistAlpha),
                            Color.Transparent,
                        ),
                        center = Offset(size.width * 0.50f, size.height * 0.26f),
                        radius = size.width * 0.95f,
                    ),
                )
                // Whisper of sunlit sand warmth at upper-right
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            colors.ambientCoral.copy(alpha = sunAlpha),
                            Color.Transparent,
                        ),
                        center = Offset(size.width * 0.92f, size.height * 0.08f),
                        radius = size.width * 0.72f,
                    ),
                )
                // Gentle periwinkle cloud drift at lower-left
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            colors.ambientLavender.copy(alpha = mistAlpha * 0.65f),
                            Color.Transparent,
                        ),
                        center = Offset(size.width * 0.08f, size.height * 0.88f),
                        radius = size.width * 0.82f,
                    ),
                )
            },
        content = content,
    )
}
