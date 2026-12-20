package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.attendance.RoomLogEntry
import com.example.ui.icons.TeilloIcons
import com.example.ui.theme.TeilloMotion
import com.example.ui.theme.TeilloTheme
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Elastic iOS-style swipe-to-reveal delete wrapper for completed attendance logs.
 * Active sessions stay protected and non-swipeable so live visits are never orphaned.
 */
@Composable
fun SwipeableLogRow(
    entry: RoomLogEntry,
    nowMillis: Long,
    hapticsEnabled: Boolean,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (entry.isActive) {
        RoomLogRowCard(
            entry = entry,
            nowMillis = nowMillis,
            onClick = onClick,
            modifier = modifier,
        )
        return
    }

    val colors = TeilloTheme.colors
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val revealWidthDp = 84.dp
    val revealPx = remember(density) { with(density) { revealWidthDp.toPx() } }
    val offsetX = remember(entry.id) { Animatable(0f) }
    var crossedThreshold by remember(entry.id) { mutableStateOf(false) }

    val revealFraction = (-offsetX.value / revealPx).coerceIn(0f, 1.25f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .background(colors.cardSurface),
    ) {
        // Soft muted-coral delete action tucked behind the right edge
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .width(revealWidthDp)
                .fillMaxHeight()
                .padding(end = 8.dp, top = 6.dp, bottom = 6.dp)
                .graphicsLayer {
                    val scale = (0.72f + (revealFraction.coerceAtMost(1f) * 0.28f))
                    scaleX = scale
                    scaleY = scale
                    alpha = (revealFraction * 1.1f).coerceIn(0f, 1f)
                }
                .clip(RoundedCornerShape(16.dp))
                .background(colors.statusAbsentSoft)
                .tactileClickable(pressedScale = 0.92f) {
                    if (hapticsEnabled) {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                    scope.launch {
                        offsetX.animateTo(0f, TeilloMotion.pressSpring())
                    }
                    onDelete()
                }
                .testTag("delete_log_button_${entry.id}"),
            contentAlignment = Alignment.Center,
        ) {
            androidx.compose.foundation.layout.Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Icon(
                    imageVector = TeilloIcons.Trash,
                    contentDescription = "Delete visit",
                    tint = colors.statusAbsent,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = "Delete",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = colors.statusAbsent,
                )
            }
        }

        // Foreground row slides left smoothly with soft rubber-band resistance
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                .background(colors.cardSurface)
                .pointerInput(entry.id, revealPx, hapticsEnabled) {
                    detectHorizontalDragGestures(
                        onDragStart = {
                            crossedThreshold = offsetX.value <= -revealPx * 0.45f
                        },
                        onHorizontalDrag = { change, dragAmount ->
                            val rawNext = offsetX.value + dragAmount
                            val clamped = when {
                                rawNext > 0f -> rawNext * 0.14f // subtle right bumper resistance
                                rawNext < -revealPx -> -revealPx + (rawNext + revealPx) * 0.25f
                                else -> rawNext
                            }
                            if (offsetX.value != 0f || dragAmount < -1f) {
                                change.consume()
                            }
                            scope.launch {
                                offsetX.snapTo(clamped)
                            }
                            val nowPast = clamped <= -revealPx * 0.48f
                            if (nowPast != crossedThreshold) {
                                crossedThreshold = nowPast
                                if (hapticsEnabled) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                            }
                        },
                        onDragEnd = {
                            val shouldReveal = offsetX.value <= -revealPx * 0.42f
                            scope.launch {
                                offsetX.animateTo(
                                    targetValue = if (shouldReveal) -revealPx else 0f,
                                    animationSpec = if (shouldReveal) {
                                        TeilloMotion.overshootSpring()
                                    } else {
                                        TeilloMotion.snappySpring()
                                    },
                                )
                            }
                        },
                        onDragCancel = {
                            scope.launch {
                                offsetX.animateTo(0f, TeilloMotion.snappySpring())
                            }
                        },
                    )
                },
        ) {
            RoomLogRowCard(
                entry = entry,
                nowMillis = nowMillis,
                onClick = {
                    if (offsetX.value < -8f) {
                        scope.launch {
                            offsetX.animateTo(0f, TeilloMotion.snappySpring())
                        }
                    } else {
                        onClick()
                    }
                },
            )
        }
    }
}
