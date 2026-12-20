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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.R
import com.example.domain.attendance.AttendeePreferences
import com.example.domain.attendance.AttendeeUiState
import com.example.domain.attendance.TimeFormatters
import com.example.ui.components.AmbientTintBackground
import com.example.ui.components.InsetGroupedSection
import com.example.ui.components.InsetHairlineDivider
import com.example.ui.components.SystemIconTile
import com.example.ui.components.systemColor
import com.example.ui.components.systemIcon
import com.example.ui.components.tileBackgroundColor
import com.example.ui.icons.TeilloIcons
import com.example.ui.theme.TeilloTheme
import io.github.robinpcrd.cupertino.adaptive.AdaptiveSwitch
import io.github.robinpcrd.cupertino.adaptive.ExperimentalAdaptiveApi

@OptIn(ExperimentalAdaptiveApi::class)
@Composable
fun ProfileScreen(
    uiState: AttendeeUiState,
    nowMillis: Long,
    isDarkActive: Boolean,
    onUpdatePreferences: ((AttendeePreferences) -> AttendeePreferences) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = TeilloTheme.colors
    val totalMinutes = uiState.totalMinutesLogged(nowMillis)
    val hoursDisplay = TimeFormatters.formatMinutesSummary(totalMinutes)
    val dailyGoalLabel = TimeFormatters.formatMinutesSummary(uiState.preferences.dailyGoalMinutes.toLong())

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
                .testTag("profile_list"),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 14.dp,
                bottom = 116.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            item(key = "profile_header") {
                Text(
                    text = stringResource(R.string.profile_title),
                    style = MaterialTheme.typography.displaySmall,
                    color = colors.textPrimary,
                    modifier = Modifier.statusBarsPadding(),
                )
            }

            item(key = "profile_identity") {
                InsetGroupedSection(cornerRadius = 18.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 16.dp)
                            .testTag("profile_identity_card"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .clip(CircleShape)
                                .background(colors.accentBlueSoft),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (!uiState.profile.avatarUrl.isNullOrBlank()) {
                                AsyncImage(
                                    model = uiState.profile.avatarUrl,
                                    contentDescription = uiState.profile.fullName,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.matchParentSize(),
                                )
                            } else {
                                Text(
                                    text = uiState.profile.initials,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = colors.accentBlue,
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = uiState.profile.fullName,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                ),
                                color = colors.textPrimary,
                            )
                            Text(
                                text = "${uiState.profile.role} · ${uiState.profile.department}",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                            )
                            Text(
                                text = "${uiState.profile.email} · ${uiState.profile.memberCode}",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textTertiary,
                            )
                        }
                    }

                    InsetHairlineDivider(startPadding = 0.dp)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        StatColumn(
                            label = "Visits",
                            value = uiState.totalVisits.toString(),
                            modifier = Modifier.weight(1f),
                        )
                        Box(
                            modifier = Modifier
                                .width(0.5.dp)
                                .height(32.dp)
                                .background(colors.separator),
                        )
                        StatColumn(
                            label = "Logged",
                            value = hoursDisplay,
                            modifier = Modifier.weight(1f),
                        )
                        Box(
                            modifier = Modifier
                                .width(0.5.dp)
                                .height(32.dp)
                                .background(colors.separator),
                        )
                        StatColumn(
                            label = "Streak",
                            value = "${uiState.streakDays}d",
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            item(key = "default_room_section") {
                InsetGroupedSection(
                    header = stringResource(R.string.profile_default_room_heading),
                    cornerRadius = 18.dp,
                ) {
                    uiState.rooms.forEachIndexed { index, room ->
                        val isDefault = uiState.preferences.defaultRoomId == room.id
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp)
                                .clickable {
                                    onUpdatePreferences { it.copy(defaultRoomId = room.id) }
                                }
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                                .testTag("default_room_${room.id}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            SystemIconTile(
                                icon = room.accent.systemIcon(),
                                backgroundColor = room.accent.tileBackgroundColor(),
                                iconTint = room.accent.systemColor(),
                                contentDescription = room.name,
                                size = 29.dp,
                                iconSize = 15.dp,
                                cornerRadius = 7.dp,
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(1.dp),
                            ) {
                                Text(
                                    text = room.name,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = colors.textPrimary,
                                )
                                Text(
                                    text = "${room.building} · ${room.floor}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary,
                                )
                            }
                            if (isDefault) {
                                Icon(
                                    imageVector = TeilloIcons.Check,
                                    contentDescription = "Default room selected",
                                    tint = colors.accentBlue,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                        if (index < uiState.rooms.lastIndex) {
                            InsetHairlineDivider(startPadding = 57.dp)
                        }
                    }
                }
            }

            item(key = "prefs_section") {
                InsetGroupedSection(
                    header = stringResource(R.string.profile_preferences_heading),
                    cornerRadius = 18.dp,
                ) {
                    PreferenceToggleRow(
                        title = "Haptic Feedback",
                        icon = TeilloIcons.Haptics,
                        tileBgColor = colors.tileHoneyBg,
                        iconTint = colors.tileHoneyInk,
                        checked = uiState.preferences.hapticsEnabled,
                        onCheckedChange = { enabled ->
                            onUpdatePreferences { it.copy(hapticsEnabled = enabled) }
                        },
                        testTag = "switch_haptics",
                    )
                    InsetHairlineDivider(startPadding = 57.dp)
                    PreferenceToggleRow(
                        title = "Check-Out Reminders",
                        icon = TeilloIcons.Bell,
                        tileBgColor = colors.tileRedBg,
                        iconTint = colors.systemRed,
                        checked = uiState.preferences.checkOutReminders,
                        onCheckedChange = { enabled ->
                            onUpdatePreferences { it.copy(checkOutReminders = enabled) }
                        },
                        testTag = "switch_reminders",
                    )
                    InsetHairlineDivider(startPadding = 57.dp)
                    PreferenceCycleRow(
                        title = "Daily Goal",
                        valueLabel = dailyGoalLabel,
                        icon = TeilloIcons.Timer,
                        tileBgColor = colors.tileGreenBg,
                        iconTint = colors.systemGreen,
                        onClick = {
                            onUpdatePreferences { prefs ->
                                val nextGoal = when (prefs.dailyGoalMinutes) {
                                    240 -> 360
                                    360 -> 480
                                    else -> 240
                                }
                                prefs.copy(dailyGoalMinutes = nextGoal)
                            }
                        },
                        testTag = "row_daily_goal",
                    )
                    InsetHairlineDivider(startPadding = 57.dp)
                    PreferenceToggleRow(
                        title = "Dark Appearance",
                        icon = TeilloIcons.Moon,
                        tileBgColor = colors.tileIndigoBg,
                        iconTint = colors.systemIndigo,
                        checked = isDarkActive,
                        onCheckedChange = { enabled ->
                            onUpdatePreferences { it.copy(darkAppearanceOverride = enabled) }
                        },
                        testTag = "switch_dark_appearance",
                    )
                }
            }
        }
    }
}

@Composable
private fun StatColumn(
    label: String,
    value: String,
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
                fontFeatureSettings = "tnum",
                fontWeight = FontWeight.SemiBold,
            ),
            color = colors.textPrimary,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = colors.textSecondary,
        )
    }
}

@OptIn(ExperimentalAdaptiveApi::class)
@Composable
private fun PreferenceToggleRow(
    title: String,
    icon: ImageVector,
    tileBgColor: Color,
    iconTint: Color,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    val colors = TeilloTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SystemIconTile(
            icon = icon,
            backgroundColor = tileBgColor,
            iconTint = iconTint,
            contentDescription = title,
            size = 29.dp,
            iconSize = 16.dp,
            cornerRadius = 7.dp,
        )
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            color = colors.textPrimary,
            modifier = Modifier.weight(1f),
        )
        AdaptiveSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
        )
    }
}

@Composable
private fun PreferenceCycleRow(
    title: String,
    valueLabel: String,
    icon: ImageVector,
    tileBgColor: Color,
    iconTint: Color,
    onClick: () -> Unit,
    testTag: String,
) {
    val colors = TeilloTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SystemIconTile(
            icon = icon,
            backgroundColor = tileBgColor,
            iconTint = iconTint,
            contentDescription = title,
            size = 29.dp,
            iconSize = 16.dp,
            cornerRadius = 7.dp,
        )
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            color = colors.textPrimary,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = valueLabel,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFeatureSettings = "tnum",
            ),
            color = colors.textSecondary,
        )
        Icon(
            imageVector = TeilloIcons.ChevronRight,
            contentDescription = "Cycle daily goal",
            tint = colors.textTertiary,
            modifier = Modifier.size(16.dp),
        )
    }
}
