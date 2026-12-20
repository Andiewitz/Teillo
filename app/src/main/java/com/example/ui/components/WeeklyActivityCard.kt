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
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.attendance.DailyActivityBar
import com.example.domain.attendance.TimeFormatters
import com.example.ui.theme.TeilloMotion
import com.example.ui.theme.TeilloTheme

/**
 * Apple Health / Fitness inspired interactive 7-day bar chart.
 * Displays a dashed daily goal line and lets the user tap any day to inspect hours & visits.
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
        maxOf(peak, dailyGoalMinutes.toLong(), 60L) * 1.15f
    }
    val goalFraction = (dailyGoalMinutes.toFloat() / maxScaleMinutes).coerceIn(0.1f, 0.95f)
    val selectedBar = selectedDayIndex?.let { bars.getOrNull(it) }
    val activeAccentText = if (isCheckedIn) colors.statusPresent else colors.accentBlue
    val activeBarBottom = if (isCheckedIn) colors.dialSageEnd else colors.dialSkyEnd
    val activeBarTop = if (isCheckedIn) colors.dialSageStart else colors.dialSkyStart

    InsetGroupedSection(
        modifier = modifier.testTag("weekly_activity_card"),
        header = "Weekly Activity",
        cornerRadius = 18.dp,
        headerTrailing = {
            Text(
                text = "Goal ${TimeFormatters.formatMinutesSummary(dailyGoalMinutes.toLong())}",
                style = MaterialTheme.typography.labelSmall,
                color = colors.textTertiary,
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            AnimatedContent(
                targetState = selectedBar,
                transitionSpec = {
                    fadeIn(TeilloMotion.snappySpring()) togetherWith fadeOut(TeilloMotion.snappySpring())
                },
                label = "weekly_readout_swap",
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
                                color = activeAccentText,
                            )
                            Text(
                                text = TimeFormatters.formatMinutesSummary(bar.totalMinutes),
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = (-0.5).sp,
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
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = (-0.5).sp,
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
                            color = colors.textSecondary,
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(106.dp),
            ) {
                val guideColor = colors.separator
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 24.dp),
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
                        val targetRatio = (bar.totalMinutes.toFloat() / maxScaleMinutes).coerceIn(0.06f, 1f)
                        val animatedRatio by animateFloatAsState(
                            targetValue = targetRatio,
                            animationSpec = TeilloMotion.snappySpring(),
                            label = "bar_height_$index",
                        )
                        val metGoal = bar.totalMinutes >= dailyGoalMinutes

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                ) {
                                    selectedDayIndex = if (selectedDayIndex == index) null else index
                                }
                                .testTag("weekly_bar_$index"),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom,
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(16.dp)
                                    .height((78f * animatedRatio).dp)
                                    .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 3.dp, bottomEnd = 3.dp))
                                    .background(
                                        brush = when {
                                            isHighlighted -> Brush.verticalGradient(
                                                colors = listOf(activeBarTop, activeBarBottom),
                                            )
                                            metGoal -> Brush.verticalGradient(
                                                colors = listOf(
                                                    colors.ambientButterGlow.copy(alpha = 0.9f),
                                                    colors.tileHoneyBg,
                                                ),
                                            )
                                            else -> Brush.verticalGradient(
                                                colors = listOf(
                                                    colors.segmentedTrack,
                                                    colors.separator.copy(alpha = 0.85f),
                                                ),
                                            )
                                        },
                                    ),
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = bar.dayInitial,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.Medium,
                                ),
                                color = if (isHighlighted) colors.textPrimary else colors.textTertiary,
                            )
                        }
                    }
                }
            }
        }
    }
}
