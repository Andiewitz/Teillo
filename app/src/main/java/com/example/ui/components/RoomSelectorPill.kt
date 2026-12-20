package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.attendance.RoomInfo
import com.example.ui.icons.TeilloIcons
import com.example.ui.theme.TeilloMotion
import com.example.ui.theme.TeilloTheme

/**
 * Clean plain-text room switcher with subtle trailing chevron.
 * Opens an Inset Grouped modal sheet with color-coded iOS room icon tiles.
 */
@Composable
fun RoomSelectorPill(
    room: RoomInfo,
    isCheckedIn: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = TeilloTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val alpha by animateFloatAsState(
        targetValue = if (isPressed) 0.55f else 1f,
        animationSpec = TeilloMotion.snappySpring(),
        label = "room_title_alpha",
    )

    Column(
        modifier = modifier
            .heightIn(min = 48.dp)
            .graphicsLayer { this.alpha = alpha }
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(vertical = 4.dp)
            .testTag("home_room_selector_pill"),
        verticalArrangement = Arrangement.spacedBy(1.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = room.name,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                ),
                color = colors.textPrimary,
            )
            Icon(
                imageVector = TeilloIcons.ChevronDown,
                contentDescription = "Change room",
                tint = colors.textSecondary,
                modifier = Modifier.size(16.dp),
            )
        }
        Text(
            text = "${room.building} · ${room.floor}",
            style = MaterialTheme.typography.bodySmall,
            color = if (isCheckedIn) colors.statusPresent else colors.textSecondary,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoomPickerSheet(
    rooms: List<RoomInfo>,
    selectedRoomId: String,
    isCheckedIn: Boolean,
    onSelectRoom: (RoomInfo) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = TeilloTheme.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.canvasBackground,
        contentColor = colors.textPrimary,
        shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = if (isCheckedIn) "Switch Room" else stringResource(R.string.home_room_picker_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary,
                )
                Text(
                    text = if (isCheckedIn) {
                        "Switching closes your current log and starts a new one."
                    } else {
                        "Choose the room you are checking into."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                )
            }

            InsetGroupedSection(frosted = false) {
                rooms.forEachIndexed { index, room ->
                    val isSelected = room.id == selectedRoomId
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 58.dp)
                            .clickable {
                                onSelectRoom(room)
                                onDismiss()
                            }
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .testTag("room_picker_item_${room.id}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        SystemIconTile(
                            icon = room.accent.systemIcon(),
                            backgroundColor = room.accent.tileBackgroundColor(),
                            iconTint = room.accent.systemColor(),
                            contentDescription = room.name,
                            size = 30.dp,
                            iconSize = 16.dp,
                            cornerRadius = 7.dp,
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(1.dp),
                        ) {
                            Text(
                                text = room.name,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                ),
                                color = colors.textPrimary,
                            )
                            Text(
                                text = "${room.building} · ${room.floor}",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                            )
                        }
                        if (isSelected) {
                            Icon(
                                imageVector = TeilloIcons.Check,
                                contentDescription = "Selected",
                                tint = colors.accentBlue,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                    if (index < rooms.lastIndex) {
                        InsetHairlineDivider(startPadding = 58.dp)
                    }
                }
            }
        }
    }
}
