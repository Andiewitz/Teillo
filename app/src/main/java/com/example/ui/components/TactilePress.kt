package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import com.example.ui.theme.TeilloMotion

/**
 * Apple-style tactile press compression with crisp spring rebound.
 * Gives every button, card, and row an immediate physical response under touch.
 */
fun Modifier.tactileClickable(
    pressedScale: Float = 0.965f,
    pressedAlpha: Float = 0.92f,
    enabled: Boolean = true,
    onClick: () -> Unit,
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) pressedScale else 1f,
        animationSpec = if (isPressed) TeilloMotion.pressSpring() else TeilloMotion.overshootSpring(),
        label = "tactile_scale",
    )
    val alpha by animateFloatAsState(
        targetValue = if (isPressed && enabled) pressedAlpha else 1f,
        animationSpec = TeilloMotion.pressSpring(),
        label = "tactile_alpha",
    )

    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
            this.alpha = alpha
        }
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            enabled = enabled,
            onClick = onClick,
        )
}

/**
 * Lightweight Apple nav-link press feedback: instant soft alpha dim on touch,
 * silky spring fade-back on release (zero jarring scale jitter on inline text).
 */
fun Modifier.iosLinkClickable(
    pressedAlpha: Float = 0.44f,
    enabled: Boolean = true,
    onClick: () -> Unit,
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val alpha by animateFloatAsState(
        targetValue = if (isPressed && enabled) pressedAlpha else 1f,
        animationSpec = if (isPressed) TeilloMotion.pressSpring() else TeilloMotion.snappySpring(),
        label = "ios_link_alpha",
    )

    this
        .graphicsLayer { this.alpha = alpha }
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            enabled = enabled,
            onClick = onClick,
        )
}
