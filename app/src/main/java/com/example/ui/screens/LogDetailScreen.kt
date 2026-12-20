package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.domain.attendance.TimeFormatters
import com.example.navigation.LogDetailComponent
import com.example.ui.components.AmbientTintBackground
import com.example.ui.components.InsetGroupedSection
import com.example.ui.components.InsetHairlineDivider
import com.example.ui.components.SystemIconTile
import com.example.ui.components.systemColor
import com.example.ui.components.systemIcon
import com.example.ui.components.tileBackgroundColor
import com.example.ui.icons.TeilloIcons
import com.example.ui.theme.TeilloTheme
import kotlinx.coroutines.delay

@Composable
fun LogDetailScreen(
    component: LogDetailComponent,
    isDarkActive: Boolean,
    modifier: Modifier = Modifier,
) {
    val uiState by component.uiState.collectAsStateWithLifecycle()
    val colors = TeilloTheme.colors
    val haptics = LocalHapticFeedback.current
    val entry = uiState.logs.find { it.id == component.logId }

    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(entry?.isActive) {
        if (entry?.isActive != true) return@LaunchedEffect
        while (true) {
            delay(1000L)
            nowMillis = System.currentTimeMillis()
        }
    }

    AmbientTintBackground(
        isCheckedIn = uiState.isCheckedIn,
        isDark = isDarkActive,
        modifier = modifier,
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .align(Alignment.TopCenter)
                .navigationBarsPadding()
                .testTag("log_detail_list"),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 12.dp,
                bottom = 32.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            item(key = "detail_top_bar") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .heightIn(min = 48.dp)
                        .clickable(onClick = component::onBackClicked)
                        .testTag("log_detail_back_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Icon(
                        imageVector = TeilloIcons.ChevronLeft,
                        contentDescription = stringResource(R.string.detail_back),
                        tint = colors.accentBlue,
                        modifier = Modifier.size(22.dp),
                    )
                    Text(
                        text = stringResource(R.string.detail_back),
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.accentBlue,
                    )
                }
            }

            if (entry != null) {
                val durationText = if (entry.isActive) {
                    TimeFormatters.formatElapsedTimer(entry.durationSeconds(nowMillis))
                } else {
                    TimeFormatters.formatDurationSummary(entry.durationSeconds(nowMillis))
                }

                item(key = "detail_title") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        SystemIconTile(
                            icon = entry.room.accent.systemIcon(),
                            backgroundColor = entry.room.accent.tileBackgroundColor(),
                            iconTint = entry.room.accent.systemColor(),
                            contentDescription = entry.room.name,
                            size = 48.dp,
                            iconSize = 24.dp,
                            cornerRadius = 12.dp,
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(if (entry.isActive) colors.statusPresent else colors.textTertiary),
                                )
                                Text(
                                    text = "${if (entry.isActive) "Active" else "Completed"} · ${TimeFormatters.formatFullDate(entry.checkInEpochMillis)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (entry.isActive) colors.statusPresent else colors.textSecondary,
                                )
                            }
                            Text(
                                text = entry.room.name,
                                style = MaterialTheme.typography.headlineLarge,
                                color = colors.textPrimary,
                            )
                            Text(
                                text = "${entry.room.building} · ${entry.room.floor}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textSecondary,
                            )
                        }
                    }
                }

                item(key = "detail_timeline") {
                    InsetGroupedSection(
                        header = "Visit Timeline",
                        cornerRadius = 18.dp,
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            TimelineStepRow(
                                title = "Checked In",
                                time = TimeFormatters.formatClockTime(entry.checkInEpochMillis),
                                dotColor = colors.statusPresent,
                                showConnector = true,
                            )
                            TimelineStepRow(
                                title = if (entry.isActive) "Active now" else "Checked Out",
                                time = entry.checkOutEpochMillis?.let(TimeFormatters::formatClockTime) ?: "—",
                                dotColor = if (entry.isActive) colors.accentBlue else colors.textTertiary,
                                showConnector = false,
                            )
                        }

                        InsetHairlineDivider(startPadding = 16.dp)

                        DetailKeyValueRow(
                            label = "Duration",
                            value = durationText,
                            valueColor = if (entry.isActive) colors.statusPresent else colors.textPrimary,
                        )

                        InsetHairlineDivider(startPadding = 16.dp)

                        DetailKeyValueRow(
                            label = "Method",
                            value = entry.methodLabel,
                        )

                        if (!entry.note.isNullOrBlank()) {
                            InsetHairlineDivider(startPadding = 16.dp)
                            DetailKeyValueRow(
                                label = "Note",
                                value = entry.note,
                            )
                        }
                    }
                }

                if (entry.isActive) {
                    item(key = "detail_checkout_action") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(
                                            colors.dialSageStart,
                                            colors.dialSageEnd,
                                        ),
                                    ),
                                )
                                .clickable {
                                    if (uiState.preferences.hapticsEnabled) {
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    }
                                    component.onToggleCheckIn()
                                }
                                .padding(vertical = 14.dp)
                                .testTag("log_detail_checkout_button"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "Check Out of ${entry.room.name}",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                ),
                                color = colors.onDialActive,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailKeyValueRow(
    label: String,
    value: String,
    valueColor: Color = TeilloTheme.colors.textSecondary,
) {
    val colors = TeilloTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = colors.textPrimary,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFeatureSettings = "tnum",
            ),
            color = valueColor,
        )
    }
}

@Composable
private fun TimelineStepRow(
    title: String,
    time: String,
    dotColor: Color,
    showConnector: Boolean,
) {
    val colors = TeilloTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .padding(top = 5.dp)
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(dotColor),
            )
            if (showConnector) {
                Box(
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .width(1.dp)
                        .height(26.dp)
                        .background(colors.separator),
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = colors.textPrimary,
            )
            Text(
                text = time,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFeatureSettings = "tnum",
                ),
                color = colors.textSecondary,
            )
        }
    }
}
