package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.R
import com.example.domain.attendance.AttendeeProfile
import com.example.domain.attendance.AttendeeUiState
import com.example.domain.attendance.RoomInfo
import com.example.domain.attendance.RoomLogEntry
import com.example.domain.attendance.TimeFormatters
import com.example.ui.components.AmbientTintBackground
import com.example.ui.components.CheckInPulseButton
import com.example.ui.components.InsetGroupedSection
import com.example.ui.components.InsetHairlineDivider
import com.example.ui.components.RoomLogRowCard
import com.example.ui.components.RoomPickerSheet
import com.example.ui.components.RoomSelectorPill
import com.example.ui.components.WeeklyActivityCard
import com.example.ui.icons.TeilloIcons
import com.example.ui.theme.TeilloMotion
import com.example.ui.theme.TeilloTheme
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    uiState: AttendeeUiState,
    nowMillis: Long,
    isDarkActive: Boolean,
    onToggleCheckIn: () -> Unit,
    onSelectRoom: (String) -> Unit,
    onSwitchActiveRoom: (String) -> Unit,
    onOpenLogDetail: (String) -> Unit,
    onNavigateToLogs: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onClearFeedback: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showRoomSheet by remember { mutableStateOf(false) }

    val activeLog = uiState.activeLog
    val displayRoom = activeLog?.room ?: uiState.selectedRoom
    val elapsedSeconds = activeLog?.durationSeconds(nowMillis) ?: 0L
    val todayMinutes = uiState.todayMinutesLogged(nowMillis)
    val goalProgress = uiState.todayGoalProgress(nowMillis)
    val weeklyBars = remember(uiState.logs, nowMillis / 60_000L) {
        uiState.weeklyActivityBars(nowMillis)
    }
    val recentLogs = remember(uiState.logs) { uiState.logs.take(3) }

    LaunchedEffect(uiState.lastFeedbackMessage) {
        if (uiState.lastFeedbackMessage != null) {
            delay(2400L)
            onClearFeedback()
        }
    }

    AmbientTintBackground(
        isCheckedIn = uiState.isCheckedIn,
        isDark = isDarkActive,
        modifier = modifier.testTag("home_screen"),
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWide = maxWidth >= 680.dp
            val buttonSize = when {
                maxWidth >= 680.dp -> 182.dp
                maxWidth < 360.dp -> 156.dp
                else -> 172.dp
            }

            if (isWide) {
                Row(
                    modifier = Modifier
                        .widthIn(max = 1060.dp)
                        .fillMaxSize()
                        .align(Alignment.Center)
                        .statusBarsPadding()
                        .padding(horizontal = 32.dp)
                        .padding(top = 20.dp, bottom = 110.dp),
                    horizontalArrangement = Arrangement.spacedBy(28.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PrecisionDialHeroCard(
                        displayRoom = displayRoom,
                        isCheckedIn = uiState.isCheckedIn,
                        activeLog = activeLog,
                        elapsedSeconds = elapsedSeconds,
                        todayMinutes = todayMinutes,
                        goalProgress = goalProgress,
                        streakDays = uiState.streakDays,
                        hapticsEnabled = uiState.preferences.hapticsEnabled,
                        feedbackMessage = uiState.lastFeedbackMessage,
                        buttonSize = buttonSize,
                        onOpenRoomPicker = { showRoomSheet = true },
                        onToggleCheckIn = onToggleCheckIn,
                        modifier = Modifier.weight(1f),
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(20.dp),
                    ) {
                        HomeHeader(
                            profile = uiState.profile,
                            nowMillis = nowMillis,
                            onAvatarClick = onNavigateToProfile,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        WeeklyActivityCard(
                            bars = weeklyBars,
                            dailyGoalMinutes = uiState.preferences.dailyGoalMinutes,
                            isCheckedIn = uiState.isCheckedIn,
                        )
                        RecentRoomsSection(
                            recentLogs = recentLogs,
                            nowMillis = nowMillis,
                            onOpenLogDetail = onOpenLogDetail,
                            onNavigateToLogs = onNavigateToLogs,
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .widthIn(max = 520.dp)
                        .fillMaxSize()
                        .align(Alignment.TopCenter)
                        .verticalScroll(rememberScrollState())
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp)
                        .padding(top = 14.dp, bottom = 116.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    HomeHeader(
                        profile = uiState.profile,
                        nowMillis = nowMillis,
                        onAvatarClick = onNavigateToProfile,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    PrecisionDialHeroCard(
                        displayRoom = displayRoom,
                        isCheckedIn = uiState.isCheckedIn,
                        activeLog = activeLog,
                        elapsedSeconds = elapsedSeconds,
                        todayMinutes = todayMinutes,
                        goalProgress = goalProgress,
                        streakDays = uiState.streakDays,
                        hapticsEnabled = uiState.preferences.hapticsEnabled,
                        feedbackMessage = uiState.lastFeedbackMessage,
                        buttonSize = buttonSize,
                        onOpenRoomPicker = { showRoomSheet = true },
                        onToggleCheckIn = onToggleCheckIn,
                    )

                    WeeklyActivityCard(
                        bars = weeklyBars,
                        dailyGoalMinutes = uiState.preferences.dailyGoalMinutes,
                        isCheckedIn = uiState.isCheckedIn,
                    )

                    RecentRoomsSection(
                        recentLogs = recentLogs,
                        nowMillis = nowMillis,
                        onOpenLogDetail = onOpenLogDetail,
                        onNavigateToLogs = onNavigateToLogs,
                    )
                }
            }
        }
    }

    if (showRoomSheet) {
        RoomPickerSheet(
            rooms = uiState.rooms,
            selectedRoomId = displayRoom.id,
            isCheckedIn = uiState.isCheckedIn,
            onSelectRoom = { chosen ->
                if (uiState.isCheckedIn) {
                    onSwitchActiveRoom(chosen.id)
                } else {
                    onSelectRoom(chosen.id)
                }
            },
            onDismiss = { showRoomSheet = false },
        )
    }
}

@Composable
private fun HomeHeader(
    profile: AttendeeProfile,
    nowMillis: Long,
    onAvatarClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = TeilloTheme.colors
    val firstName = profile.fullName.substringBefore(" ")

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = TimeFormatters.formatFullDate(nowMillis).uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 12.sp,
                    letterSpacing = 0.55.sp,
                ),
                color = colors.textSecondary,
            )
            Text(
                text = "Hi, $firstName",
                style = MaterialTheme.typography.displaySmall,
                color = colors.textPrimary,
            )
        }

        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .clickable(onClick = onAvatarClick)
                .testTag("home_profile_avatar"),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(colors.accentBlueSoft)
                    .border(
                        width = 0.75.dp,
                        color = colors.cardSpecularBorder,
                        shape = CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (!profile.avatarUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = profile.avatarUrl,
                        contentDescription = profile.fullName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize(),
                    )
                } else {
                    Text(
                        text = profile.initials,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = colors.accentBlue,
                    )
                }
            }
        }
    }
}

@Composable
private fun PrecisionDialHeroCard(
    displayRoom: RoomInfo,
    isCheckedIn: Boolean,
    activeLog: RoomLogEntry?,
    elapsedSeconds: Long,
    todayMinutes: Long,
    goalProgress: Float,
    streakDays: Int,
    hapticsEnabled: Boolean,
    feedbackMessage: String?,
    buttonSize: Dp,
    onOpenRoomPicker: () -> Unit,
    onToggleCheckIn: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = TeilloTheme.colors
    val statusColor = if (isCheckedIn) colors.statusPresent else colors.accentBlue
    val goalPercent = (goalProgress * 100f).toInt().coerceIn(0, 100)

    InsetGroupedSection(
        modifier = modifier.testTag("home_dial_hero_card"),
        cornerRadius = 22.dp,
    ) {
        // Top row: Plain room switcher + quiet status dot
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(top = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RoomSelectorPill(
                room = displayRoom,
                isCheckedIn = isCheckedIn,
                onClick = onOpenRoomPicker,
                modifier = Modifier.weight(1f, fill = false),
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(if (isCheckedIn) colors.statusPresent else colors.textTertiary),
                )
                Text(
                    text = if (isCheckedIn) "Active" else "Ready",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Medium,
                    ),
                    color = if (isCheckedIn) colors.statusPresent else colors.textSecondary,
                )
            }
        }

        // Precision 60-tick chronograph dial
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp, bottom = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            CheckInPulseButton(
                isCheckedIn = isCheckedIn,
                elapsedSeconds = elapsedSeconds,
                dailyGoalProgress = goalProgress,
                hapticsEnabled = hapticsEnabled,
                onToggle = onToggleCheckIn,
                buttonSize = buttonSize,
            )

            Spacer(modifier = Modifier.height(6.dp))

            StatusCaption(
                isCheckedIn = isCheckedIn,
                activeLog = activeLog,
                selectedRoomName = displayRoom.name,
            )

            Box(
                modifier = Modifier
                    .heightIn(min = 24.dp)
                    .padding(top = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                PlainFeedbackLine(
                    message = feedbackMessage,
                    isCheckedIn = isCheckedIn,
                )
            }
        }

        InsetHairlineDivider(startPadding = 0.dp)

        // 3-column hairline-separated live readout: Today | Goal | Streak
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HeroMetricColumn(
                label = "Today",
                value = TimeFormatters.formatMinutesSummary(todayMinutes),
                valueColor = colors.textPrimary,
                modifier = Modifier.weight(1f),
            )
            Box(
                modifier = Modifier
                    .width(0.5.dp)
                    .height(32.dp)
                    .background(colors.separator),
            )
            HeroMetricColumn(
                label = "Goal",
                value = "$goalPercent%",
                valueColor = statusColor,
                modifier = Modifier.weight(1f),
            )
            Box(
                modifier = Modifier
                    .width(0.5.dp)
                    .height(32.dp)
                    .background(colors.separator),
            )
            HeroMetricColumn(
                label = "Streak",
                value = "${streakDays}d",
                valueColor = colors.textPrimary,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun HeroMetricColumn(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier,
) {
    val colors = TeilloTheme.colors
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.SemiBold,
                fontFeatureSettings = "tnum",
            ),
            color = valueColor,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = colors.textSecondary,
        )
    }
}

@Composable
private fun StatusCaption(
    isCheckedIn: Boolean,
    activeLog: RoomLogEntry?,
    selectedRoomName: String,
) {
    val colors = TeilloTheme.colors
    AnimatedContent(
        targetState = isCheckedIn to activeLog?.checkInEpochMillis,
        transitionSpec = {
            fadeIn(TeilloMotion.snappySpring()) togetherWith fadeOut(TeilloMotion.snappySpring())
        },
        label = "home_status_caption",
    ) { (checkedIn, startMillis) ->
        Text(
            text = if (checkedIn && startMillis != null) {
                "Checked in since ${TimeFormatters.formatClockTime(startMillis)}"
            } else {
                "Ready to log into $selectedRoomName"
            },
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp),
        )
    }
}

@Composable
private fun PlainFeedbackLine(
    message: String?,
    isCheckedIn: Boolean,
) {
    val colors = TeilloTheme.colors
    AnimatedVisibility(
        visible = message != null,
        enter = fadeIn(TeilloMotion.snappySpring()) + slideInVertically(TeilloMotion.interactiveSpring()) { it / 2 },
        exit = fadeOut(TeilloMotion.snappySpring()) + slideOutVertically(TeilloMotion.snappySpring()) { -it / 3 },
    ) {
        if (message != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier.testTag("home_feedback_banner"),
            ) {
                Icon(
                    imageVector = TeilloIcons.Check,
                    contentDescription = null,
                    tint = if (isCheckedIn) colors.statusPresent else colors.accentBlue,
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isCheckedIn) colors.statusPresent else colors.accentBlue,
                )
            }
        }
    }
}

@Composable
private fun RecentRoomsSection(
    recentLogs: List<RoomLogEntry>,
    nowMillis: Long,
    onOpenLogDetail: (String) -> Unit,
    onNavigateToLogs: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = TeilloTheme.colors
    InsetGroupedSection(
        modifier = modifier,
        header = "Recent Rooms",
        cornerRadius = 18.dp,
        headerTrailing = {
            Text(
                text = "See All",
                style = MaterialTheme.typography.labelMedium,
                color = colors.accentBlue,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clickable(onClick = onNavigateToLogs)
                    .padding(horizontal = 4.dp, vertical = 2.dp)
                    .testTag("home_view_all_logs_button"),
            )
        },
    ) {
        if (recentLogs.isNotEmpty()) {
            recentLogs.forEachIndexed { index, entry ->
                RoomLogRowCard(
                    entry = entry,
                    nowMillis = nowMillis,
                    onClick = { onOpenLogDetail(entry.id) },
                )
                if (index < recentLogs.lastIndex) {
                    InsetHairlineDivider(startPadding = 60.dp)
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = "No check-ins yet",
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.textPrimary,
                )
                Text(
                    text = "Tap the dial above to record your first room visit.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                )
            }
        }
    }
}
