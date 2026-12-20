package com.example.ui.theme

import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset

/**
 * Motion tokens for Teillo.
 * Rule: Use Compose spring() everywhere for UI motion.
 * Rule: Only use tween() for progress bars and spinners.
 */
object TeilloMotion {
    fun <T> snappySpring(): SpringSpec<T> = spring(
        dampingRatio = 0.82f,
        stiffness = Spring.StiffnessMedium,
    )

    fun <T> interactiveSpring(): SpringSpec<T> = spring(
        dampingRatio = 0.72f,
        stiffness = Spring.StiffnessMediumLow,
    )

    fun <T> gentleSpring(): SpringSpec<T> = spring(
        dampingRatio = 0.90f,
        stiffness = Spring.StiffnessLow,
    )

    fun dpSpring(): SpringSpec<Dp> = spring(
        dampingRatio = 0.82f,
        stiffness = Spring.StiffnessMedium,
    )

    fun offsetSpring(): SpringSpec<IntOffset> = spring(
        dampingRatio = 0.85f,
        stiffness = Spring.StiffnessMediumLow,
    )

    /**
     * Strictly reserved for progress bars and loading spinners.
     */
    fun progressTween(
        durationMillis: Int = 550,
        easing: Easing = FastOutSlowInEasing,
    ): TweenSpec<Float> = tween(
        durationMillis = durationMillis,
        easing = easing,
    )
}
