package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.domain.attendance.TimeFormatters
import com.example.navigation.LogDetailComponent
import com.example.ui.components.AmbientTintBackground
import com.example.ui.components.InsetGroupedSection
import com.example.ui.components.InsetHairlineDivider
import com.example.ui.components.SystemIconTile
import com.example.ui.components.candyGradient
import com.example.ui.components.iosLinkClickable
import com.example.ui.components.systemIcon
import com.example.ui.components.tactileClickable
import com.example.ui.icons.TeilloIcons
import com.example.ui.theme.TeilloMotion
import com.example.ui.theme.TeilloTheme
import kotlinx.coroutines.delay

/**
 * Calm Aeolia Visit Detail: soft sky-or-sea-glass tinted header card with
 * duration readout, quiet check-in → check-out breeze line, and a soft
 * sea-glass Check Out capsule when the visit is active.
 */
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
                .widthIn(max = 580.dp)
                .fillMaxSize()
                .align(Alignment.TopCenter)
                .navigationBarsPadding()
                .testTag("log_detail_list"),
            contentPadding = PaddingValues(
                start = 22.dp,
                end = 22.dp,
                top = 12.dp,
                bottom = 36.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            item(key = "detail_top_bar") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .heightIn(min = 48.dp)
                        .iosLinkClickable(onClick = component::onBackClicked)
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

                item(key = "detail_header_card") {
                    val gradient = if (entry.isActive) colors.candyMint else entry.room.accent.candyGradient()
                    val headerShape = RoundedCornerShape(26.dp)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(
                                elevation = 10.dp,
                                shape = headerShape,
                                ambientColor = colors.cardShadow,
                                spotColor = colors.cardShadow,
                            )
                            .clip(headerShape)
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        if (entry.isActive) colors.seaGlassTint else colors.skyWashTint,
                                        colors.cardSurface,
                                    ),
                                ),
                            )
                            .border(
                                width = 1.dp,
                                color = colors.cardSpecularBorder,
                                shape = headerShape,
                            )
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            SystemIconTile(
                                icon = entry.room.accent.systemIcon(),
                                gradient = gradient,
                                contentDescription = entry.room.name,
                                size = 48.dp,
                                iconSize = 24.dp,
                                cornerRadius = 15.dp,
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = if (entry.isActive) "Active now" else TimeFormatters.formatFullDate(entry.checkInEpochMillis),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (entry.isActive) colors.statusPresent else colors.textSecondary,
                                )
                                Text(
                                    text = entry.room.name,
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontSize = 25.sp,
                                    ),
                                    color = colors.textPrimary,
                                )
                                Text(
                                    text = "${entry.room.building} · ${entry.room.floor}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary,
                                )
                            }
                        }

                        InsetHairlineDivider(startPadding = 0.dp)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Duration",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textSecondary,
                            )
                            Text(
                                text = durationText,
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontFeatureSettings = "tnum",
                                ),
                                color = if (entry.isActive) colors.statusPresent else colors.textPrimary,
                            )
                        }
                    }
                }

                item(key = "detail_timeline") {
                    val accentDot = if (entry.isActive) colors.statusPresent else colors.accentBlue
                    InsetGroupedSection(
                        header = "Visit Note",
                        cornerRadius = 22.dp,
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            TimelineStepRow(
                                title = "Checked In",
                                time = TimeFormatters.formatClockTime(entry.checkInEpochMillis),
                                dotColor = colors.statusPresent,
                                showConnector = true,
                            )
                            TimelineStepRow(
                                title = if (entry.isActive) "Still here" else "Checked Out",
                                time = entry.checkOutEpochMillis?.let(TimeFormatters::formatClockTime) ?: "—",
                                dotColor = accentDot,
                                showConnector = false,
                            )
                        }

                        InsetHairlineDivider(startPadding = 18.dp)

                        DetailKeyValueRow(
                            label = "Method",
                            value = entry.methodLabel,
                        )

                        InsetHairlineDivider(startPadding = 18.dp)

                        EditableNoteRow(
                            note = entry.note,
                            hapticsEnabled = uiState.preferences.hapticsEnabled,
                            onSaveNote = component::onUpdateNote,
                        )
                    }
                }

                if (entry.isActive) {
                    item(key = "detail_checkout_action") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .tactileClickable(pressedScale = 0.945f) {
                                    if (uiState.preferences.hapticsEnabled) {
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    }
                                    component.onToggleCheckIn()
                                }
                                .shadow(
                                    elevation = 10.dp,
                                    shape = CircleShape,
                                    ambientColor = colors.heroGlowActive.copy(alpha = 0.42f),
                                    spotColor = colors.heroGlowActive.copy(alpha = 0.42f),
                                )
                                .clip(CircleShape)
                                .background(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(colors.heroActiveStart, colors.heroActiveEnd),
                                    ),
                                )
                                .testTag("log_detail_checkout_button"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = TeilloIcons.CheckOut,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(19.dp),
                                )
                                Text(
                                    text = "Check Out",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.SemiBold,
                                    ),
                                    color = Color.White,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EditableNoteRow(
    note: String?,
    hapticsEnabled: Boolean,
    onSaveNote: (String) -> Unit,
) {
    val colors = TeilloTheme.colors
    val haptics = LocalHapticFeedback.current
    var isEditing by remember { mutableStateOf(false) }
    var draftText by remember(note, isEditing) { mutableStateOf(note.orEmpty()) }

    AnimatedContent(
        targetState = isEditing,
        transitionSpec = {
            fadeIn(TeilloMotion.snappySpring()) togetherWith fadeOut(TeilloMotion.pressSpring())
        },
        label = "detail_note_edit_mode",
    ) { editing ->
        if (editing) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Note",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = colors.textSecondary,
                )
                OutlinedTextField(
                    value = draftText,
                    onValueChange = { if (it.length <= 160) draftText = it },
                    placeholder = {
                        Text(
                            text = "What did you work on?",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textTertiary,
                        )
                    },
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = colors.textPrimary),
                    maxLines = 3,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.accentBlue,
                        unfocusedBorderColor = colors.separator,
                        focusedContainerColor = colors.cardElevated,
                        unfocusedContainerColor = colors.cardElevated,
                        cursorColor = colors.accentBlue,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("detail_note_input"),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .iosLinkClickable {
                                draftText = note.orEmpty()
                                isEditing = false
                            }
                            .padding(horizontal = 14.dp)
                            .testTag("detail_note_cancel_button"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Cancel",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Medium,
                            ),
                            color = colors.textSecondary,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .tactileClickable(pressedScale = 0.93f) {
                                if (hapticsEnabled) {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                }
                                onSaveNote(draftText)
                                isEditing = false
                            }
                            .padding(vertical = 6.dp)
                            .clip(CircleShape)
                            .background(colors.accentBlue)
                            .padding(horizontal = 18.dp)
                            .testTag("detail_note_save_button"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Save",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = Color.White,
                        )
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 54.dp)
                    .tactileClickable(pressedScale = 0.985f, pressedAlpha = 0.86f) {
                        isEditing = true
                    }
                    .padding(horizontal = 18.dp, vertical = 12.dp)
                    .testTag("detail_note_edit_trigger"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = "Note",
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.textPrimary,
                    )
                    Text(
                        text = note?.takeIf { it.isNotBlank() } ?: "Add a note…",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (note.isNullOrBlank()) colors.textTertiary else colors.textSecondary,
                    )
                }
                Icon(
                    imageVector = TeilloIcons.Edit,
                    contentDescription = "Edit note",
                    tint = colors.accentBlue,
                    modifier = Modifier.size(18.dp),
                )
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
            .heightIn(min = 50.dp)
            .padding(horizontal = 18.dp, vertical = 12.dp),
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
                        .width(1.5.dp)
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
