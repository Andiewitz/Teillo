package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.attendance.TimeFormatters
import com.example.ui.icons.TeilloIcons
import com.example.ui.theme.TeilloMotion
import com.example.ui.theme.TeilloTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Apple Fitness / Watch-inspired precision attendance dial:
 * - Outer 60-tick chronograph bezel ring
 * - Smooth animated SweepGradient daily-goal progress ring (uses tween())
 * - Leading indicator dot at the tip of the active arc
 * - Tactile inner circular check-in button with spring physics & dual pulse rings
 */
@Composable
fun CheckInPulseButton(
    isCheckedIn: Boolean,
    elapsedSeconds: Long,
    dailyGoalProgress: Float,
    hapticsEnabled: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    buttonSize: Dp = 172.dp,
) {
    val colors = TeilloTheme.colors
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    var pulseTrigger by remember { mutableIntStateOf(0) }
    val ring1Progress = remember { Animatable(0f) }
    val ring2Progress = remember { Animatable(0f) }
    val impactBump = remember { Animatable(1f) }
    val activeBreath = remember { Animatable(0f) }

    LaunchedEffect(pulseTrigger) {
        if (pulseTrigger == 0) return@LaunchedEffect
        launch {
            impactBump.snapTo(0.92f)
            impactBump.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.54f,
                    stiffness = Spring.StiffnessMedium,
                ),
            )
        }
        launch {
            ring1Progress.snapTo(0f)
            ring1Progress.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.94f,
                    stiffness = 115f,
                ),
            )
        }
        launch {
            delay(85L)
            ring2Progress.snapTo(0f)
            ring2Progress.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.94f,
                    stiffness = 95f,
                ),
            )
        }
    }

    LaunchedEffect(isCheckedIn) {
        if (!isCheckedIn) {
            activeBreath.animateTo(0f, TeilloMotion.gentleSpring())
            return@LaunchedEffect
        }
        while (true) {
            activeBreath.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 1f, stiffness = 40f),
            )
            activeBreath.animateTo(
                targetValue = 0f,
                animationSpec = spring(dampingRatio = 1f, stiffness = 40f),
            )
        }
    }

    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessMedium),
        label = "dial_press_scale",
    )

    // Progress ring uses tween() strictly per motion rules
    val animatedGoalProgress by animateFloatAsState(
        targetValue = dailyGoalProgress.coerceIn(0f, 1f),
        animationSpec = TeilloMotion.progressTween(durationMillis = 650),
        label = "dial_goal_progress",
    )

    val dialTopColor by animateColorAsState(
        targetValue = if (isCheckedIn) colors.dialSageStart else colors.dialSkyStart,
        animationSpec = TeilloMotion.snappySpring(),
        label = "dial_top_color",
    )
    val dialBottomColor by animateColorAsState(
        targetValue = if (isCheckedIn) colors.dialSageEnd else colors.dialSkyEnd,
        animationSpec = TeilloMotion.snappySpring(),
        label = "dial_bottom_color",
    )
    val coreColor by animateColorAsState(
        targetValue = if (isCheckedIn) colors.dialSageEnd else colors.dialSkyEnd,
        animationSpec = TeilloMotion.snappySpring(),
        label = "dial_core_color",
    )
    val arcStartColor by animateColorAsState(
        targetValue = if (isCheckedIn) colors.dialSageEnd else colors.dialSkyEnd,
        animationSpec = TeilloMotion.snappySpring(),
        label = "dial_arc_start",
    )
    val arcEndColor by animateColorAsState(
        targetValue = if (isCheckedIn) colors.dialSageStart else colors.dialSkyStart,
        animationSpec = TeilloMotion.snappySpring(),
        label = "dial_arc_end",
    )
    val dialInkColor by animateColorAsState(
        targetValue = if (isCheckedIn) colors.onDialActive else colors.onDialReady,
        animationSpec = TeilloMotion.snappySpring(),
        label = "dial_ink_color",
    )

    val actionLabel = if (isCheckedIn) {
        stringResource(R.string.home_action_check_out)
    } else {
        stringResource(R.string.home_action_check_in)
    }

    val dialStageSize = buttonSize + 84.dp

    Box(
        modifier = modifier.size(dialStageSize),
        contentAlignment = Alignment.Center,
    ) {
        val tickColor = colors.textTertiary
        val trackColor = colors.separator.copy(alpha = 0.55f)
        val surfaceColor = colors.cardSurface

        // Precision 60-tick chronograph bezel + daily goal progress ring + tap pulse rings
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val outerTickRadius = size.minDimension / 2f - 4.dp.toPx()
            val ringRadius = outerTickRadius - 17.dp.toPx()
            val ringStroke = 11.dp.toPx()

            // Outer 60-tick chronograph bezel
            for (i in 0 until 60) {
                val isMajor = i % 5 == 0
                val angleRad = (i * 6f - 90f) * (PI / 180f).toFloat()
                val tickLength = if (isMajor) 7.dp.toPx() else 3.5.dp.toPx()
                val start = Offset(
                    x = center.x + (outerTickRadius - tickLength) * cos(angleRad),
                    y = center.y + (outerTickRadius - tickLength) * sin(angleRad),
                )
                val end = Offset(
                    x = center.x + outerTickRadius * cos(angleRad),
                    y = center.y + outerTickRadius * sin(angleRad),
                )
                val tickFraction = i / 60f
                val isLit = tickFraction <= animatedGoalProgress
                drawLine(
                    color = if (isLit) {
                        arcStartColor.copy(alpha = if (isMajor) 0.72f else 0.36f)
                    } else {
                        tickColor.copy(alpha = if (isMajor) 0.42f else 0.18f)
                    },
                    start = start,
                    end = end,
                    strokeWidth = if (isMajor) 1.6.dp.toPx() else 1.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }

            // Progress ring track groove
            drawCircle(
                color = trackColor,
                radius = ringRadius,
                center = center,
                style = Stroke(width = ringStroke, cap = StrokeCap.Round),
            )

            // Active breathing halo just inside bezel when checked in
            if (isCheckedIn) {
                val breath = activeBreath.value
                drawCircle(
                    color = arcStartColor.copy(alpha = 0.08f + 0.09f * breath),
                    radius = ringRadius - ringStroke * 0.65f,
                    center = center,
                )
            }

            // Sweep gradient progress arc (daily goal completion)
            val sweepAngle = (animatedGoalProgress * 360f).coerceAtLeast(if (animatedGoalProgress > 0f) 4f else 0f)
            if (sweepAngle > 0f) {
                val arcTopLeft = Offset(center.x - ringRadius, center.y - ringRadius)
                val arcSize = Size(ringRadius * 2f, ringRadius * 2f)
                rotate(degrees = -90f, pivot = center) {
                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = listOf(arcStartColor, arcEndColor, arcStartColor),
                            center = center,
                        ),
                        startAngle = 0f,
                        sweepAngle = sweepAngle,
                        useCenter = false,
                        topLeft = arcTopLeft,
                        size = arcSize,
                        style = Stroke(width = ringStroke, cap = StrokeCap.Round),
                    )
                }

                // Crisp Apple Fitness leading-tip indicator dot
                val tipRad = (sweepAngle - 90f) * (PI / 180f).toFloat()
                val tipCenter = Offset(
                    x = center.x + ringRadius * cos(tipRad),
                    y = center.y + ringRadius * sin(tipRad),
                )
                drawCircle(
                    color = surfaceColor,
                    radius = 3.dp.toPx(),
                    center = tipCenter,
                )
            }

            // Instant concentric pulse rings emitted on tap
            val baseBtnRadius = buttonSize.toPx() / 2f
            val maxPulseTravel = outerTickRadius - baseBtnRadius
            val p1 = ring1Progress.value
            if (p1 > 0.01f && p1 < 0.99f) {
                drawCircle(
                    color = coreColor.copy(alpha = (1f - p1) * 0.48f),
                    radius = baseBtnRadius + maxPulseTravel * p1,
                    center = center,
                    style = Stroke(width = 2.dp.toPx() * (1f - p1 * 0.5f)),
                )
            }
            val p2 = ring2Progress.value
            if (p2 > 0.01f && p2 < 0.99f) {
                drawCircle(
                    color = coreColor.copy(alpha = (1f - p2) * 0.30f),
                    radius = baseBtnRadius + maxPulseTravel * p2 * 0.88f,
                    center = center,
                    style = Stroke(width = 1.5.dp.toPx() * (1f - p2 * 0.5f)),
                )
            }
        }

        // Tactile circular center trigger
        Box(
            modifier = Modifier
                .size(buttonSize)
                .graphicsLayer {
                    val combinedScale = pressScale * impactBump.value
                    scaleX = combinedScale
                    scaleY = combinedScale
                }
                .shadow(
                    elevation = if (isPressed) 4.dp else 10.dp,
                    shape = CircleShape,
                    ambientColor = coreColor.copy(alpha = 0.35f),
                    spotColor = coreColor.copy(alpha = 0.35f),
                )
                .clip(CircleShape)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            dialTopColor,
                            dialBottomColor,
                        ),
                    ),
                )
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.65f),
                            Color.White.copy(alpha = 0.14f),
                        ),
                    ),
                    shape = CircleShape,
                )
                .semantics {
                    contentDescription = actionLabel
                }
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    role = Role.Button,
                ) {
                    if (hapticsEnabled) {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                    pulseTrigger += 1
                    onToggle()
                }
                .testTag("home_checkin_button"),
            contentAlignment = Alignment.Center,
        ) {
            AnimatedContent(
                targetState = isCheckedIn,
                transitionSpec = {
                    (fadeIn(TeilloMotion.snappySpring()) + scaleIn(TeilloMotion.interactiveSpring(), initialScale = 0.88f))
                        .togetherWith(
                            fadeOut(TeilloMotion.snappySpring()) + scaleOut(TeilloMotion.snappySpring(), targetScale = 1.06f)
                        )
                },
                label = "dial_button_content",
            ) { checkedIn ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = if (checkedIn) TeilloIcons.CheckOut else TeilloIcons.CheckIn,
                        contentDescription = null,
                        tint = dialInkColor,
                        modifier = Modifier.size(30.dp),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    if (checkedIn) {
                        Text(
                            text = TimeFormatters.formatElapsedTimer(elapsedSeconds),
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = (-0.6).sp,
                                fontFeatureSettings = "tnum",
                            ),
                            color = dialInkColor,
                        )
                        Text(
                            text = stringResource(R.string.home_action_check_out),
                            style = MaterialTheme.typography.labelMedium,
                            color = dialInkColor.copy(alpha = 0.82f),
                        )
                    } else {
                        Text(
                            text = stringResource(R.string.home_action_check_in),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = dialInkColor,
                        )
                        Text(
                            text = "Tap dial",
                            style = MaterialTheme.typography.labelSmall,
                            color = dialInkColor.copy(alpha = 0.72f),
                        )
                    }
                }
            }
        }
    }
}
