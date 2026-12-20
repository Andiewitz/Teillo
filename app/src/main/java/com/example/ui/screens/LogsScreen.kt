package com.example.ui.screens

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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.attendance.AttendeeUiState
import com.example.domain.attendance.LogFilter
import com.example.domain.attendance.TimeFormatters
import com.example.ui.components.AmbientTintBackground
import com.example.ui.components.CupertinoSegmentedBar
import com.example.ui.components.InsetGroupedSection
import com.example.ui.components.InsetHairlineDivider
import com.example.ui.components.RoomLogRowCard
import com.example.ui.icons.TeilloIcons
import com.example.ui.theme.TeilloTheme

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
    modifier: Modifier = Modifier,
) {
    val colors = TeilloTheme.colors
    var roomMenuExpanded by remember { mutableStateOf(false) }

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
                start = 20.dp,
                end = 20.dp,
                top = 14.dp,
                bottom = 116.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            item(key = "logs_header") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding(),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Text(
                        text = stringResource(R.string.logs_title),
                        style = MaterialTheme.typography.displaySmall,
                        color = colors.textPrimary,
                    )

                    CupertinoSegmentedBar(
                        items = LogFilter.entries,
                        selectedItem = selectedFilter,
                        itemLabel = { it.label },
                        onItemSelected = onSelectFilter,
                        testTagPrefix = "log_filter",
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = summaryText,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFeatureSettings = "tnum",
                            ),
                            color = colors.textSecondary,
                        )

                        Box {
                            Row(
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clickable { roomMenuExpanded = true }
                                    .padding(horizontal = 4.dp)
                                    .testTag("logs_room_filter_trigger"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Text(
                                    text = activeRoomFilterName,
                                    style = MaterialTheme.typography.labelLarge,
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
                                    text = {
                                        Text(
                                            text = "All Rooms",
                                            color = colors.textPrimary,
                                        )
                                    },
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
                                        text = {
                                            Text(
                                                text = room.name,
                                                color = colors.textPrimary,
                                            )
                                        },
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
                    }
                }
            }

            if (filteredLogs.isEmpty()) {
                item(key = "logs_empty") {
                    InsetGroupedSection {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = TeilloIcons.Logs,
                                contentDescription = null,
                                tint = colors.textTertiary,
                                modifier = Modifier.size(24.dp),
                            )
                            Text(
                                text = stringResource(R.string.logs_empty_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.textPrimary,
                            )
                            Text(
                                text = stringResource(R.string.logs_empty_body),
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clickable(onClick = onClearFilters)
                                    .padding(horizontal = 12.dp)
                                    .testTag("logs_clear_filters_button"),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = stringResource(R.string.logs_clear_filters),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.accentBlue,
                                )
                            }
                        }
                    }
                }
            } else {
                groupedLogs.forEach { (dateLabel, entries) ->
                    item(key = "group_$dateLabel") {
                        InsetGroupedSection(
                            header = dateLabel,
                            cornerRadius = 18.dp,
                        ) {
                            entries.forEachIndexed { index, entry ->
                                RoomLogRowCard(
                                    entry = entry,
                                    nowMillis = nowMillis,
                                    onClick = { onOpenLogDetail(entry.id) },
                                )
                                if (index < entries.lastIndex) {
                                    InsetHairlineDivider(startPadding = 60.dp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
