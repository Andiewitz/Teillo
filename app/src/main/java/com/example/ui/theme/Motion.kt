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
 * Apple-inspired fluid motion tokens for Teilo.
 * Varying physical speeds and controlled overshoot let thumbs, pills, and icons
 * accelerate briskly, travel slightly past rest, and settle back organically.
 */
object TeilloMotion {
    /** Immediate crisp touch-down squash and rebound with minimal wobble. */
    fun <T> pressSpring(): SpringSpec<T> = spring(
        dampingRatio = 0.78f,
        stiffness = 720f,
    )

    /** Signature elastic settle: glides slightly past target and tucks back in. */
    fun <T> overshootSpring(): SpringSpec<T> = spring(
        dampingRatio = 0.56f,
        stiffness = 380f,
    )

    /** Tight dp overshoot curve for sliding toggle thumbs and indicators. */
    fun dpOvershootSpring(): SpringSpec<Dp> = spring(
        dampingRatio = 0.58f,
        stiffness = 380f,
    )

    /** Fast front edge for liquid capsule stretch (Tab Bar & Segmented Bar). */
    fun liquidLeadSpring(): SpringSpec<Dp> = spring(
        dampingRatio = 0.66f,
        stiffness = 480f,
    )

    /** Slightly slower trailing edge so capsules elongate smoothly mid-flight. */
    fun liquidTrailSpring(): SpringSpec<Dp> = spring(
        dampingRatio = 0.68f,
        stiffness = 220f,
    )

    /** Playful elastic micro-pop for newly selected tab icons and badges. */
    fun <T> popSpring(): SpringSpec<T> = spring(
        dampingRatio = 0.48f,
        stiffness = 440f,
    )

    fun <T> snappySpring(): SpringSpec<T> = spring(
        dampingRatio = 0.76f,
        stiffness = Spring.StiffnessMedium,
    )

    fun <T> interactiveSpring(): SpringSpec<T> = spring(
        dampingRatio = 0.66f,
        stiffness = Spring.StiffnessMediumLow,
    )

    fun <T> gentleSpring(): SpringSpec<T> = spring(
        dampingRatio = 0.88f,
        stiffness = Spring.StiffnessLow,
    )

    fun dpSpring(): SpringSpec<Dp> = spring(
        dampingRatio = 0.64f,
        stiffness = Spring.StiffnessMedium,
    )

    fun offsetSpring(): SpringSpec<IntOffset> = spring(
        dampingRatio = 0.72f,
        stiffness = Spring.StiffnessMediumLow,
    )

    /**
     * Strictly reserved for progress bars, spinners, and ambient breathing loops.
     */
    fun progressTween(
        durationMillis: Int = 550,
        easing: Easing = FastOutSlowInEasing,
    ): TweenSpec<Float> = tween(
        durationMillis = durationMillis,
        easing = easing,
    )
}
