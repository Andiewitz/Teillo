package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.attendance.DailyActivityBar
import com.example.domain.attendance.TimeFormatters
import com.example.ui.theme.TeilloMotion
import com.example.ui.theme.TeilloTheme

/**
 * Calm coastal Weekly Breeze chart living inside a soft cloud-white card.
 * Uses rounded sky-to-sea-glass columns with a gentle sunlit-sand goal line
 * so data reads effortlessly without breaking Aeolia's airy pastel serenity.
 */
@Composable
fun WeeklyActivityCard(
    bars: List<DailyActivityBar>,
    dailyGoalMinutes: Int,
    isCheckedIn: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = TeilloTheme.colors
    var selectedDayIndex by remember(bars.size) { mutableStateOf<Int?>(null) }

    val totalWeekMinutes = bars.sumOf { it.totalMinutes }
    val activeDaysCount = bars.count { it.totalMinutes > 0L }.coerceAtLeast(1)
    val averageMinutes = totalWeekMinutes / activeDaysCount
    val maxScaleMinutes = remember(bars, dailyGoalMinutes) {
        val peak = bars.maxOfOrNull { it.totalMinutes } ?: 0L
        maxOf(peak, dailyGoalMinutes.toLong(), 60L) * 1.18f
    }
    val goalFraction = (dailyGoalMinutes.toFloat() / maxScaleMinutes).coerceIn(0.1f, 0.95f)
    val selectedBar = selectedDayIndex?.let { bars.getOrNull(it) }

    InsetGroupedSection(
        modifier = modifier.testTag("weekly_activity_card"),
        header = "Weekly Breeze",
        cornerRadius = 22.dp,
        headerTrailing = {
            Text(
                text = "Goal ${TimeFormatters.formatMinutesSummary(dailyGoalMinutes.toLong())}",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFeatureSettings = "tnum",
                ),
                color = colors.candyCoral.textInk,
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            AnimatedContent(
                targetState = selectedBar,
                transitionSpec = {
                    fadeIn(TeilloMotion.snappySpring()) togetherWith fadeOut(TeilloMotion.snappySpring())
                },
                label = "weekly_breeze_readout",
            ) { bar ->
                if (bar != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Text(
                                text = bar.dateLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.candySky.textInk,
                            )
                            Text(
                                text = TimeFormatters.formatMinutesSummary(bar.totalMinutes),
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontSize = 24.sp,
                                    letterSpacing = (-0.4).sp,
                                    fontFeatureSettings = "tnum",
                                ),
                                color = colors.textPrimary,
                            )
                        }
                        Text(
                            text = if (bar.visitCount == 1) "1 visit" else "${bar.visitCount} visits",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.textSecondary,
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Text(
                                text = "Last 7 Days",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.textSecondary,
                            )
                            Text(
                                text = TimeFormatters.formatMinutesSummary(totalWeekMinutes),
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontSize = 24.sp,
                                    letterSpacing = (-0.4).sp,
                                    fontFeatureSettings = "tnum",
                                ),
                                color = colors.textPrimary,
                            )
                        }
                        Text(
                            text = "Avg ${TimeFormatters.formatMinutesSummary(averageMinutes)}/day",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFeatureSettings = "tnum",
                            ),
                            color = colors.candyMint.textInk,
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(102.dp),
            ) {
                val guideColor = colors.candyHoney.bottom.copy(alpha = 0.50f)
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 26.dp),
                ) {
                    val y = size.height * (1f - goalFraction)
                    drawLine(
                        color = guideColor,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom,
                ) {
                    bars.forEachIndexed { index, bar ->
                        val isHighlighted = if (selectedDayIndex != null) {
                            selectedDayIndex == index
                        } else {
                            bar.isToday
                        }
                        val barGradient = if (isHighlighted && isCheckedIn) {
                            colors.candyMint
                        } else if (isHighlighted) {
                            colors.candySky
                        } else {
                            colors.candyTeal
                        }
                        val targetRatio = (bar.totalMinutes.toFloat() / maxScaleMinutes).coerceIn(0.10f, 1f)
                        val animatedRatio by animateFloatAsState(
                            targetValue = targetRatio,
                            animationSpec = TeilloMotion.overshootSpring(),
                            label = "coastal_bar_$index",
                        )
                        val barScaleX by animateFloatAsState(
                            targetValue = if (isHighlighted && selectedDayIndex != null) 1.14f else 1f,
                            animationSpec = TeilloMotion.popSpring(),
                            label = "coastal_bar_scalex_$index",
                        )
                        val barAlpha by animateFloatAsState(
                            targetValue = if (selectedDayIndex == null || isHighlighted) 1f else 0.56f,
                            animationSpec = TeilloMotion.snappySpring(),
                            label = "coastal_bar_alpha_$index",
                        )
                        val pillShape = RoundedCornerShape(10.dp)

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .graphicsLayer { alpha = barAlpha }
                                .tactileClickable(pressedScale = 0.92f, pressedAlpha = 0.9f) {
                                    selectedDayIndex = if (selectedDayIndex == index) null else index
                                }
                                .testTag("weekly_bar_$index"),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom,
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(20.dp)
                                    .height((68f * animatedRatio).dp)
                                    .graphicsLayer { scaleX = barScaleX }
                                    .then(
                                        if (isHighlighted) {
                                            Modifier.shadow(
                                                elevation = 7.dp,
                                                shape = pillShape,
                                                ambientColor = barGradient.glow.copy(alpha = 0.5f),
                                                spotColor = barGradient.glow.copy(alpha = 0.5f),
                                            )
                                        } else {
                                            Modifier
                                        },
                                    )
                                    .clip(pillShape)
                                    .background(
                                        brush = Brush.verticalGradient(
                                            colors = if (isHighlighted) {
                                                listOf(barGradient.top, barGradient.bottom)
                                            } else {
                                                listOf(
                                                    colors.ambientSky.copy(alpha = 0.72f),
                                                    colors.ambientMint.copy(alpha = 0.68f),
                                                )
                                            },
                                        ),
                                    ),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(10.dp)
                                        .align(Alignment.TopCenter)
                                        .background(
                                            brush = Brush.verticalGradient(
                                                colors = listOf(
                                                    Color.White.copy(alpha = 0.35f),
                                                    Color.Transparent,
                                                ),
                                            ),
                                        ),
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = bar.dayInitial,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.Medium,
                                ),
                                color = if (isHighlighted) barGradient.textInk else colors.textTertiary,
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Box(
                                modifier = Modifier
                                    .size(4.dp)
                                    .clip(CircleShape)
                                    .background(if (isHighlighted) barGradient.top else Color.Transparent),
                            )
                        }
                    }
                }
            }
        }
    }
}
