package com.example.ui.glass

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.TeilloTheme
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

@Stable
class TeilloGlassState internal constructor(
    internal val layerBackdrop: LayerBackdrop?,
    internal val hazeState: HazeState,
) {
    val supportsLiquidGlass: Boolean
        get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && layerBackdrop != null
}

@Composable
fun rememberTeilloGlassState(): TeilloGlassState {
    val hazeState = rememberHazeState()
    val backdrop = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        rememberLayerBackdrop()
    } else {
        null
    }
    return remember(backdrop, hazeState) {
        TeilloGlassState(
            layerBackdrop = backdrop,
            hazeState = hazeState,
        )
    }
}

fun Modifier.teilloGlassSource(state: TeilloGlassState): Modifier {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && state.layerBackdrop != null) {
        this.layerBackdrop(state.layerBackdrop)
    } else {
        this.hazeSource(state = state.hazeState)
    }
}

/**
 * Renders an Apple-inspired Liquid Glass surface on Android 13+ (API 33+)
 * via `io.github.kyant0:backdrop`, and cleanly falls back to `dev.chrisbanes.haze`
 * on API < 33.
 */
@Composable
fun TeilloGlassSurface(
    state: TeilloGlassState,
    shape: Shape,
    modifier: Modifier = Modifier,
    blurRadius: Dp = 18.dp,
    tintColor: Color = TeilloTheme.colors.glassTint,
    borderColor: Color = TeilloTheme.colors.glassBorder,
    content: @Composable BoxScope.() -> Unit,
) {
    val backdrop = state.layerBackdrop
    val glassModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && backdrop != null) {
        modifier
            .drawBackdrop(
                backdrop = backdrop,
                shape = { shape },
                effects = {
                    vibrancy()
                    blur(blurRadius.toPx())
                    lens(16.dp.toPx(), 32.dp.toPx(), true)
                },
                onDrawSurface = {
                    drawRect(tintColor)
                },
            )
            .border(width = 0.75.dp, color = borderColor, shape = shape)
    } else {
        modifier
            .clip(shape)
            .hazeEffect(state = state.hazeState) {
                this.blurRadius = blurRadius
            }
            .background(tintColor, shape)
            .border(width = 0.75.dp, color = borderColor, shape = shape)
    }

    Box(
        modifier = glassModifier,
        content = content,
    )
}
