package com.example.ui.screens

import android.content.Context
import android.content.Intent
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.attendance.AttendeeUiState
import com.example.domain.attendance.LogFilter
import com.example.domain.attendance.RoomLogEntry
import com.example.domain.attendance.TimeFormatters
import com.example.ui.components.AmbientTintBackground
import com.example.ui.components.CupertinoSegmentedBar
import com.example.ui.components.InsetGroupedSection
import com.example.ui.components.InsetHairlineDivider
import com.example.ui.components.SwipeableLogRow
import com.example.ui.components.WeeklyActivityCard
import com.example.ui.components.iosLinkClickable
import com.example.ui.components.tactileClickable
import com.example.ui.icons.TeilloIcons
import com.example.ui.theme.TeilloMotion
import com.example.ui.theme.TeilloTheme

/**
 * Aeolia Logs (Tide Log): serene sky-washed history screen holding the calm
 * coastal Weekly Breeze chart, room/status filters, and spacious daily groups.
 */
@Composable
fun LogsScreen(
    uiState: AttendeeUiState,
    nowMillis: Long,
    isDarkActive: Boolean,
    selectedFilter: LogFilter,
    selectedRoomFilterId: String?,
    onSelectFilter: (LogFilter) -> Unit,
    onSelectRoomFilter: (String?) -> Unit,
    onClearFilters: () -> Unit,
    onOpenLogDetail: (String) -> Unit,
    onDeleteLog: (String) -> Unit,
    showTopPillClearance: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val colors = TeilloTheme.colors
    val context = LocalContext.current
    var roomMenuExpanded by remember { mutableStateOf(false) }
    val topClearance by animateDpAsState(
        targetValue = if (showTopPillClearance) 64.dp else 12.dp,
        animationSpec = TeilloMotion.dpSpring(),
        label = "logs_top_pill_clearance",
    )

    val weeklyBars = remember(uiState.logs, nowMillis / 60_000L) {
        uiState.weeklyActivityBars(nowMillis)
    }

    val filteredLogs = remember(uiState.logs, selectedFilter, selectedRoomFilterId) {
        uiState.logs.filter { entry ->
            val matchesStatus = when (selectedFilter) {
                LogFilter.ALL -> true
                LogFilter.ACTIVE -> entry.isActive
                LogFilter.COMPLETED -> !entry.isActive
            }
            val matchesRoom = selectedRoomFilterId == null || entry.room.id == selectedRoomFilterId
            matchesStatus && matchesRoom
        }
    }

    val filteredMinutes = remember(filteredLogs, nowMillis / 60_000L) {
        filteredLogs.sumOf { it.durationSeconds(nowMillis) } / 60L
    }

    val groupedLogs = remember(filteredLogs, nowMillis) {
        filteredLogs.groupBy { it.dateGroupLabel(nowMillis) }
    }

    val activeRoomFilterName = remember(uiState.rooms, selectedRoomFilterId) {
        uiState.rooms.find { it.id == selectedRoomFilterId }?.name ?: "All Rooms"
    }

    val visitsPrefix = if (filteredLogs.size == 1) "1 visit" else "${filteredLogs.size} visits"
    val summaryText = "$visitsPrefix · ${TimeFormatters.formatMinutesSummary(filteredMinutes)}"

    AmbientTintBackground(
        isCheckedIn = uiState.isCheckedIn,
        isDark = isDarkActive,
        modifier = modifier,
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 620.dp)
                .fillMaxSize()
                .align(Alignment.TopCenter)
                .testTag("logs_list"),
            contentPadding = PaddingValues(
                start = 22.dp,
                end = 22.dp,
                top = topClearance,
                bottom = 112.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            item(key = "logs_header") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Text(
                                text = stringResource(R.string.logs_title),
                                style = MaterialTheme.typography.displaySmall.copy(
                                    fontSize = 31.sp,
                                    letterSpacing = (-0.5).sp,
                                ),
                                color = colors.textPrimary,
                            )
                            Text(
                                text = summaryText,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFeatureSettings = "tnum",
                                ),
                                color = colors.textSecondary,
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Box {
                                Row(
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .iosLinkClickable { roomMenuExpanded = true }
                                        .padding(horizontal = 6.dp)
                                        .testTag("logs_room_filter_trigger"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                ) {
                                    Text(
                                        text = activeRoomFilterName,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = FontWeight.SemiBold,
                                        ),
                                        color = colors.accentBlue,
                                    )
                                    Icon(
                                        imageVector = TeilloIcons.ChevronDown,
                                        contentDescription = "Filter by room",
                                        tint = colors.accentBlue,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }

                                DropdownMenu(
                                    expanded = roomMenuExpanded,
                                    onDismissRequest = { roomMenuExpanded = false },
                                    containerColor = colors.cardSurface,
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("All Rooms", color = colors.textPrimary) },
                                        trailingIcon = if (selectedRoomFilterId == null) {
                                            {
                                                Icon(
                                                    imageVector = TeilloIcons.Check,
                                                    contentDescription = "Selected",
                                                    tint = colors.accentBlue,
                                                    modifier = Modifier.size(16.dp),
                                                )
                                            }
                                        } else null,
                                        onClick = {
                                            onSelectRoomFilter(null)
                                            roomMenuExpanded = false
                                        },
                                    )
                                    uiState.rooms.forEach { room ->
                                        val selected = selectedRoomFilterId == room.id
                                        DropdownMenuItem(
                                            text = { Text(room.name, color = colors.textPrimary) },
                                            trailingIcon = if (selected) {
                                                {
                                                    Icon(
                                                        imageVector = TeilloIcons.Check,
                                                        contentDescription = "Selected",
                                                        tint = colors.accentBlue,
                                                        modifier = Modifier.size(16.dp),
                                                    )
                                                }
                                            } else null,
                                            onClick = {
                                                onSelectRoomFilter(room.id)
                                                roomMenuExpanded = false
                                            },
                                        )
                                    }
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .iosLinkClickable {
                                        shareLogsSummary(
                                            context = context,
                                            entries = filteredLogs,
                                            filterLabel = selectedFilter.label,
                                            roomLabel = activeRoomFilterName,
                                            nowMillis = nowMillis,
                                            totalMinutes = filteredMinutes,
                                        )
                                    }
                                    .testTag("logs_share_button"),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = TeilloIcons.Share,
                                    contentDescription = "Share attendance summary",
                                    tint = colors.accentBlue,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }

                    CupertinoSegmentedBar(
                        items = LogFilter.entries,
                        selectedItem = selectedFilter,
                        itemLabel = { it.label },
                        onItemSelected = onSelectFilter,
                        testTagPrefix = "log_filter",
                    )
                }
            }

            // Calm coastal Weekly Breeze chart lives peacefully here instead of crowding Home
            item(key = "logs_weekly_chart") {
                WeeklyActivityCard(
                    bars = weeklyBars,
                    dailyGoalMinutes = uiState.preferences.dailyGoalMinutes,
                    isCheckedIn = uiState.isCheckedIn,
                )
            }

            if (filteredLogs.isEmpty()) {
                item(key = "logs_empty") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_mascot_idle_1797746321724),
                            contentDescription = "Quiet cloud buddy",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(144.dp)
                                .graphicsLayer {
                                    compositingStrategy = CompositingStrategy.Offscreen
                                }
                                .drawWithContent {
                                    drawContent()
                                    val radius = size.minDimension * 0.48f
                                    drawRect(
                                        brush = Brush.radialGradient(
                                            0.0f to Color.Black,
                                            0.60f to Color.Black,
                                            0.88f to Color.Black.copy(alpha = 0.4f),
                                            1.0f to Color.Transparent,
                                            center = Offset(size.width / 2f, size.height / 2f),
                                            radius = radius,
                                        ),
                                        blendMode = BlendMode.DstIn,
                                    )
                                },
                        )
                        Text(
                            text = "Quiet tide right now",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = colors.textPrimary,
                        )
                        Text(
                            text = stringResource(R.string.logs_empty_body),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .tactileClickable(pressedScale = 0.94f, onClick = onClearFilters)
                                .clip(CircleShape)
                                .background(colors.accentBlueSoft)
                                .padding(horizontal = 22.dp)
                                .testTag("logs_clear_filters_button"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = stringResource(R.string.logs_clear_filters),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.SemiBold,
                                ),
                                color = colors.accentBlue,
                            )
                        }
                    }
                }
            } else {
                groupedLogs.forEach { (dateLabel, entries) ->
                    item(key = "group_$dateLabel") {
                        InsetGroupedSection(
                            header = dateLabel,
                            cornerRadius = 22.dp,
                            headerTrailing = {
                                Text(
                                    text = if (entries.size == 1) "1 visit" else "${entries.size} visits",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textTertiary,
                                )
                            },
                        ) {
                            entries.forEachIndexed { index, entry ->
                                SwipeableLogRow(
                                    entry = entry,
                                    nowMillis = nowMillis,
                                    hapticsEnabled = uiState.preferences.hapticsEnabled,
                                    onClick = { onOpenLogDetail(entry.id) },
                                    onDelete = { onDeleteLog(entry.id) },
                                )
                                if (index < entries.lastIndex) {
                                    InsetHairlineDivider(startPadding = 64.dp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun shareLogsSummary(
    context: Context,
    entries: List<RoomLogEntry>,
    filterLabel: String,
    roomLabel: String,
    nowMillis: Long,
    totalMinutes: Long,
) {
    val header = "Teilo Attendance Summary"
    val scopeLine = "Filter: $filterLabel · $roomLabel"
    val totalLine = "Total: ${if (entries.size == 1) "1 visit" else "${entries.size} visits"} · ${TimeFormatters.formatMinutesSummary(totalMinutes)}"
    val body = if (entries.isEmpty()) {
        "No matching visits to share yet."
    } else {
        entries.joinToString(separator = "\n") { entry ->
            val date = TimeFormatters.formatShortDate(entry.checkInEpochMillis)
            val start = TimeFormatters.formatClockTime(entry.checkInEpochMillis)
            val end = entry.checkOutEpochMillis?.let(TimeFormatters::formatClockTime) ?: "Now"
            val duration = if (entry.isActive) {
                "${TimeFormatters.formatElapsedTimer(entry.durationSeconds(nowMillis))} (active)"
            } else {
                TimeFormatters.formatDurationSummary(entry.durationSeconds(nowMillis))
            }
            val notePart = entry.note?.takeIf { it.isNotBlank() }?.let { " — $it" }.orEmpty()
            "• $date · ${entry.room.name} ($start–$end, $duration)$notePart"
        }
    }
    val report = "$header\n$scopeLine\n$totalLine\n\n$body"
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, header)
        putExtra(Intent.EXTRA_TEXT, report)
    }
    val chooser = Intent.createChooser(sendIntent, "Share attendance summary").apply {
        if (context !is android.app.Activity) {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }
    context.startActivity(chooser)
}
