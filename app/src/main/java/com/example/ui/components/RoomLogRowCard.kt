package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.attendance.RoomLogEntry
import com.example.domain.attendance.TimeFormatters
import com.example.ui.icons.TeilloIcons
import com.example.ui.theme.TeilloTheme

/**
 * Apple Health / Settings style inset row featuring a colored rounded-square
 * room icon tile, tiny active status dot, tabular duration, and chevron.
 */
@Composable
fun RoomLogRowCard(
    entry: RoomLogEntry,
    nowMillis: Long,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = TeilloTheme.colors
    val checkInLabel = TimeFormatters.formatClockTime(entry.checkInEpochMillis)
    val checkOutLabel = entry.checkOutEpochMillis?.let(TimeFormatters::formatClockTime) ?: "Now"
    val durationLabel = if (entry.isActive) {
        TimeFormatters.formatElapsedTimer(entry.durationSeconds(nowMillis))
    } else {
        TimeFormatters.formatDurationSummary(entry.durationSeconds(nowMillis))
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 62.dp)
            .tactileClickable(pressedScale = 0.98f, pressedAlpha = 0.86f, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("room_log_row_${entry.id}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SystemIconTile(
            icon = entry.room.accent.systemIcon(),
            gradient = if (entry.isActive) colors.candyMint else entry.room.accent.candyGradient(),
            contentDescription = entry.room.name,
            size = 36.dp,
            iconSize = 19.dp,
            cornerRadius = 11.dp,
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = entry.room.name,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.Medium,
                    ),
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (entry.isActive) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(colors.statusPresent),
                    )
                }
            }
            Text(
                text = if (entry.isActive) {
                    "${entry.room.building} · Since $checkInLabel"
                } else {
                    "${entry.room.building} · $checkInLabel – $checkOutLabel"
                },
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = durationLabel,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFeatureSettings = "tnum",
                    fontWeight = if (entry.isActive) FontWeight.SemiBold else FontWeight.Normal,
                ),
                color = if (entry.isActive) colors.statusPresent else colors.textSecondary,
            )
            Icon(
                imageVector = TeilloIcons.ChevronRight,
                contentDescription = "Open log detail",
                tint = colors.textTertiary,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}
