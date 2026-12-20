package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.dp
import com.example.ui.theme.TeilloMotion
import com.example.ui.theme.TeilloTheme

/**
 * Custom Apple-style fluid toggle switch with jelly thumb elongation on touch,
 * elastic slide-overlap overshoot before settling back into place, smooth
 * color bloom, and horizontal drag-to-toggle support.
 */
@Composable
fun TeiloFluidSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    hapticsEnabled: Boolean = true,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    testTag: String? = null,
) {
    val colors = TeilloTheme.colors
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current

    val isPressed by interactionSource.collectIsPressedAsState()
    var dragAccumulator by remember { mutableFloatStateOf(0f) }

    val trackWidth = 54.dp
    val trackHeight = 32.dp
    val inset = 3.dp
    val baseThumbWidth = 26.dp
    val stretchedThumbWidth = 34.dp
    val thumbHeight = trackHeight - inset * 2

    // Thumb stretches horizontally like jelly under touch-down anticipation
    val thumbWidth by animateDpAsState(
        targetValue = if (isPressed) stretchedThumbWidth else baseThumbWidth,
        animationSpec = if (isPressed) TeilloMotion.pressSpring() else TeilloMotion.dpOvershootSpring(),
        label = "fluid_switch_thumb_width",
    )

    // Slide target anchors inward as the thumb stretches while checked
    val targetOffsetX = if (checked) {
        trackWidth - inset - thumbWidth
    } else {
        inset
    }

    // Elastic overshoot spring: visibly slides past the anchor then settles back cleanly!
    val thumbOffsetX by animateDpAsState(
        targetValue = targetOffsetX,
        animationSpec = TeilloMotion.dpOvershootSpring(),
        label = "fluid_switch_thumb_offset",
    )

    // Tiny vertical squish while held or stretching
    val thumbScaleY by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = TeilloMotion.pressSpring(),
        label = "fluid_switch_thumb_scale_y",
    )

    val trackColorTop by animateColorAsState(
        targetValue = if (checked) colors.heroActiveStart else colors.segmentedTrack,
        animationSpec = TeilloMotion.snappySpring(),
        label = "fluid_switch_track_top",
    )
    val trackColorBottom by animateColorAsState(
        targetValue = if (checked) colors.heroActiveEnd else colors.segmentedTrack.copy(alpha = 0.95f),
        animationSpec = TeilloMotion.snappySpring(),
        label = "fluid_switch_track_bottom",
    )

    val triggerToggle: (Boolean) -> Unit = { next ->
        if (next != checked) {
            if (hapticsEnabled) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
            onCheckedChange(next)
        }
    }

    val dragThresholdPx = with(density) { 10.dp.toPx() }

    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .semantics {
                role = Role.Switch
                toggleableState = if (checked) ToggleableState.On else ToggleableState.Off
            }
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
            ) { triggerToggle(!checked) }
            .draggable(
                orientation = Orientation.Horizontal,
                state = rememberDraggableState { delta ->
                    dragAccumulator += delta
                    if (dragAccumulator > dragThresholdPx && !checked) {
                        triggerToggle(true)
                        dragAccumulator = 0f
                    } else if (dragAccumulator < -dragThresholdPx && checked) {
                        triggerToggle(false)
                        dragAccumulator = 0f
                    }
                },
                onDragStopped = { dragAccumulator = 0f },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .width(trackWidth)
                .height(trackHeight)
                .clip(CircleShape)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(trackColorTop, trackColorBottom),
                    ),
                )
                .border(
                    width = 0.75.dp,
                    color = if (checked) Color.White.copy(alpha = 0.35f) else colors.cardSpecularBorder,
                    shape = CircleShape,
                ),
            contentAlignment = Alignment.CenterStart,
        ) {
            Box(
                modifier = Modifier
                    .offset(x = thumbOffsetX)
                    .width(thumbWidth)
                    .height(thumbHeight)
                    .graphicsLayer { scaleY = thumbScaleY }
                    .shadow(
                        elevation = if (isPressed) 5.dp else 3.dp,
                        shape = CircleShape,
                        ambientColor = Color.Black.copy(alpha = 0.22f),
                        spotColor = Color.Black.copy(alpha = 0.22f),
                    )
                    .clip(CircleShape)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.White, Color(0xFFF3F8FA)),
                        ),
                    )
                    .padding(1.dp),
            )
        }
    }
}
