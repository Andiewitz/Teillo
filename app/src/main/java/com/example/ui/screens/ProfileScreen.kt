package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.attendance.AttendeePreferences
import com.example.domain.attendance.AttendeeProfile
import com.example.domain.attendance.AttendeeUiState
import com.example.domain.attendance.TimeFormatters
import com.example.ui.components.AmbientTintBackground
import com.example.ui.components.GlossyAvatarBadge
import com.example.ui.components.InsetGroupedSection
import com.example.ui.components.InsetHairlineDivider
import com.example.ui.components.SystemIconTile
import com.example.ui.components.candyGradient
import com.example.ui.components.systemIcon
import com.example.ui.icons.TeilloIcons
import com.example.ui.theme.CandyGradient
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
                start = 22.dp,
                end = 22.dp,
                top = 12.dp,
                bottom = 112.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            item(key = "profile_header") {
                Text(
                    text = stringResource(R.string.profile_title),
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontSize = 31.sp,
                        letterSpacing = (-0.5).sp,
                    ),
                    color = colors.textPrimary,
                    modifier = Modifier.statusBarsPadding(),
                )
            }

            item(key = "profile_cloud_card") {
                CloudProfileCard(
                    profile = uiState.profile,
                    totalVisits = uiState.totalVisits,
                    hoursDisplay = hoursDisplay,
                    streakDays = uiState.streakDays,
                )
            }

            item(key = "default_room_section") {
                InsetGroupedSection(
                    header = stringResource(R.string.profile_default_room_heading),
                    cornerRadius = 22.dp,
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
                                gradient = room.accent.candyGradient(),
                                contentDescription = room.name,
                                size = 36.dp,
                                iconSize = 19.dp,
                                cornerRadius = 11.dp,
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
                            InsetHairlineDivider(startPadding = 64.dp)
                        }
                    }
                }
            }

            item(key = "prefs_section") {
                InsetGroupedSection(
                    header = stringResource(R.string.profile_preferences_heading),
                    cornerRadius = 22.dp,
                ) {
                    PreferenceToggleRow(
                        title = "Haptic Feedback",
                        icon = TeilloIcons.Haptics,
                        gradient = colors.candyHoney,
                        checked = uiState.preferences.hapticsEnabled,
                        onCheckedChange = { enabled ->
                            onUpdatePreferences { it.copy(hapticsEnabled = enabled) }
                        },
                        testTag = "switch_haptics",
                    )
                    InsetHairlineDivider(startPadding = 64.dp)
                    PreferenceToggleRow(
                        title = "Check-Out Reminders",
                        icon = TeilloIcons.Bell,
                        gradient = colors.candyLavender,
                        checked = uiState.preferences.checkOutReminders,
                        onCheckedChange = { enabled ->
                            onUpdatePreferences { it.copy(checkOutReminders = enabled) }
                        },
                        testTag = "switch_reminders",
                    )
                    InsetHairlineDivider(startPadding = 64.dp)
                    PreferenceCycleRow(
                        title = "Daily Goal",
                        valueLabel = dailyGoalLabel,
                        icon = TeilloIcons.Timer,
                        gradient = colors.candyMint,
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
                    InsetHairlineDivider(startPadding = 64.dp)
                    PreferenceToggleRow(
                        title = if (isDarkActive) "Twilight Cove" else "Morning Breeze",
                        icon = TeilloIcons.Moon,
                        gradient = colors.candySky,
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

/**
 * Soft Aeolia sky-to-seafoam cloud profile card.
 */
@Composable
private fun CloudProfileCard(
    profile: AttendeeProfile,
    totalVisits: Int,
    hoursDisplay: String,
    streakDays: Int,
) {
    val colors = TeilloTheme.colors
    val cardShape = RoundedCornerShape(26.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 10.dp,
                shape = cardShape,
                ambientColor = colors.cardShadow,
                spotColor = colors.cardShadow,
            )
            .clip(cardShape)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(colors.skyWashTint, colors.seaGlassTint),
                ),
            )
            .border(
                width = 1.dp,
                color = colors.cardSpecularBorder,
                shape = cardShape,
            )
            .padding(horizontal = 20.dp, vertical = 18.dp)
            .testTag("profile_identity_card"),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            GlossyAvatarBadge(
                initials = profile.initials,
                fullName = profile.fullName,
                avatarUrl = profile.avatarUrl,
                size = 56.dp,
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = profile.fullName,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = colors.textPrimary,
                )
                Text(
                    text = "${profile.role} · ${profile.department}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                )
                Text(
                    text = "${profile.email} · ${profile.memberCode}",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textTertiary,
                )
            }
        }

        InsetHairlineDivider(startPadding = 0.dp)

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CloudStatColumn(
                label = "Visits",
                value = totalVisits.toString(),
                valueColor = colors.candySky.textInk,
                modifier = Modifier.weight(1f),
            )
            Box(
                modifier = Modifier
                    .width(0.75.dp)
                    .height(28.dp)
                    .background(colors.separator),
            )
            CloudStatColumn(
                label = "Logged",
                value = hoursDisplay,
                valueColor = colors.candyMint.textInk,
                modifier = Modifier.weight(1f),
            )
            Box(
                modifier = Modifier
                    .width(0.75.dp)
                    .height(28.dp)
                    .background(colors.separator),
            )
            CloudStatColumn(
                label = "Streak",
                value = "${streakDays}d",
                valueColor = colors.candyCoral.textInk,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun CloudStatColumn(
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
                fontWeight = FontWeight.Bold,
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

@OptIn(ExperimentalAdaptiveApi::class)
@Composable
private fun PreferenceToggleRow(
    title: String,
    icon: ImageVector,
    gradient: CandyGradient,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    val colors = TeilloTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SystemIconTile(
            icon = icon,
            gradient = gradient,
            contentDescription = title,
            size = 36.dp,
            iconSize = 19.dp,
            cornerRadius = 11.dp,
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
    gradient: CandyGradient,
    onClick: () -> Unit,
    testTag: String,
) {
    val colors = TeilloTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SystemIconTile(
            icon = icon,
            gradient = gradient,
            contentDescription = title,
            size = 36.dp,
            iconSize = 19.dp,
            cornerRadius = 11.dp,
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
