package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.attendance.AttendeeProfile
import com.example.domain.attendance.AttendeeUiState
import com.example.domain.attendance.DailyActivityBar
import com.example.domain.attendance.RoomInfo
import com.example.domain.attendance.RoomLogEntry
import com.example.domain.attendance.TimeFormatters
import com.example.ui.components.AmbientTintBackground
import com.example.ui.components.GlossyAvatarBadge
import com.example.ui.components.RoomPickerSheet
import com.example.ui.components.iosLinkClickable
import com.example.ui.components.tactileClickable
import com.example.ui.icons.TeilloIcons
import com.example.ui.theme.TeilloMotion
import com.example.ui.theme.TeilloTheme
import kotlinx.coroutines.delay

/**
 * Aeolia Home — open-sky mascot sanctuary.
 * Intentionally unhurried and uncluttered: greeting, subtle room chip,
 * floating cloud-puff mascot (idle <-> riding a sea-glass breeze), live
 * Fraunces readout, one squishy Check In / Out capsule, and one quiet
 * Today + Streak summary card anchored cleanly above the glass tab bar.
 */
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

    LaunchedEffect(uiState.lastFeedbackMessage) {
        if (uiState.lastFeedbackMessage != null) {
            delay(2400L)
            onClearFeedback()
        }
    }

    val handleRoomPick: (RoomInfo) -> Unit = { chosen ->
        if (chosen.id != displayRoom.id) {
            if (uiState.isCheckedIn) {
                onSwitchActiveRoom(chosen.id)
            } else {
                onSelectRoom(chosen.id)
            }
        }
    }

    AmbientTintBackground(
        isCheckedIn = uiState.isCheckedIn,
        isDark = isDarkActive,
        modifier = modifier.testTag("home_screen"),
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWide = maxWidth >= 680.dp
            val mascotSize = when {
                isWide -> 280.dp
                maxWidth < 360.dp -> 210.dp
                else -> 252.dp
            }

            if (isWide) {
                Row(
                    modifier = Modifier
                        .widthIn(max = 980.dp)
                        .fillMaxSize()
                        .align(Alignment.Center)
                        .statusBarsPadding()
                        .padding(horizontal = 32.dp)
                        .padding(top = 14.dp, bottom = 104.dp),
                    horizontalArrangement = Arrangement.spacedBy(36.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        BreezeMascotStage(
                            isCheckedIn = uiState.isCheckedIn,
                            isDark = isDarkActive,
                            goalProgress = goalProgress,
                            size = mascotSize,
                            onTap = onToggleCheckIn,
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(22.dp),
                    ) {
                        AeoliaTopBar(
                            profile = uiState.profile,
                            room = displayRoom,
                            isCheckedIn = uiState.isCheckedIn,
                            onOpenRoomPicker = { showRoomSheet = true },
                            onAvatarClick = onNavigateToProfile,
                        )
                        OpenSkyReadout(
                            displayRoom = displayRoom,
                            isCheckedIn = uiState.isCheckedIn,
                            activeLog = activeLog,
                            elapsedSeconds = elapsedSeconds,
                            feedbackMessage = uiState.lastFeedbackMessage,
                            centered = false,
                        )
                        BreezeActionPill(
                            isCheckedIn = uiState.isCheckedIn,
                            hapticsEnabled = uiState.preferences.hapticsEnabled,
                            onToggle = onToggleCheckIn,
                        )
                        QuietSummaryCloudCard(
                            todayMinutes = todayMinutes,
                            goalProgress = goalProgress,
                            dailyGoalMinutes = uiState.preferences.dailyGoalMinutes,
                            streakDays = uiState.streakDays,
                            weeklyBars = weeklyBars,
                            onClick = onNavigateToLogs,
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .widthIn(max = 500.dp)
                        .fillMaxSize()
                        .align(Alignment.TopCenter)
                        .verticalScroll(rememberScrollState())
                        .statusBarsPadding()
                        .padding(horizontal = 24.dp)
                        .padding(top = 12.dp, bottom = 112.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    AeoliaTopBar(
                        profile = uiState.profile,
                        room = displayRoom,
                        isCheckedIn = uiState.isCheckedIn,
                        onOpenRoomPicker = { showRoomSheet = true },
                        onAvatarClick = onNavigateToProfile,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Spacer(modifier = Modifier.weight(1f, fill = true).heightIn(min = 12.dp))

                    // Open-sky floating cloud-puff mascot (zero enclosing card box!)
                    BreezeMascotStage(
                        isCheckedIn = uiState.isCheckedIn,
                        isDark = isDarkActive,
                        goalProgress = goalProgress,
                        size = mascotSize,
                        onTap = onToggleCheckIn,
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    OpenSkyReadout(
                        displayRoom = displayRoom,
                        isCheckedIn = uiState.isCheckedIn,
                        activeLog = activeLog,
                        elapsedSeconds = elapsedSeconds,
                        feedbackMessage = uiState.lastFeedbackMessage,
                        centered = true,
                    )

                    Spacer(modifier = Modifier.height(26.dp))

                    BreezeActionPill(
                        isCheckedIn = uiState.isCheckedIn,
                        hapticsEnabled = uiState.preferences.hapticsEnabled,
                        onToggle = onToggleCheckIn,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Spacer(modifier = Modifier.weight(1f, fill = true).heightIn(min = 24.dp))

                    QuietSummaryCloudCard(
                        todayMinutes = todayMinutes,
                        goalProgress = goalProgress,
                        dailyGoalMinutes = uiState.preferences.dailyGoalMinutes,
                        streakDays = uiState.streakDays,
                        weeklyBars = weeklyBars,
                        onClick = onNavigateToLogs,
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
            onSelectRoom = handleRoomPick,
            onDismiss = { showRoomSheet = false },
        )
    }
}

@Composable
private fun AeoliaTopBar(
    profile: AttendeeProfile,
    room: RoomInfo,
    isCheckedIn: Boolean,
    onOpenRoomPicker: () -> Unit,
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
                text = "Hi, $firstName",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 21.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            // Whisper-soft room selector link with Apple-style alpha press feedback
            Row(
                modifier = Modifier
                    .heightIn(min = 32.dp)
                    .iosLinkClickable(onClick = onOpenRoomPicker)
                    .testTag("home_room_selector_pill"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(if (isCheckedIn) colors.statusPresent else colors.accentBlue),
                )
                Text(
                    text = "${room.name} · ${room.building}",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = FontWeight.Medium,
                    ),
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Icon(
                    imageVector = TeilloIcons.ChevronDown,
                    contentDescription = "Change room",
                    tint = colors.textTertiary,
                    modifier = Modifier.size(14.dp),
                )
            }
        }

        Box(
            modifier = Modifier
                .size(48.dp)
                .tactileClickable(pressedScale = 0.89f, onClick = onAvatarClick)
                .clip(CircleShape)
                .testTag("home_profile_avatar"),
            contentAlignment = Alignment.Center,
        ) {
            GlossyAvatarBadge(
                initials = profile.initials,
                fullName = profile.fullName,
                avatarUrl = profile.avatarUrl,
                size = 38.dp,
            )
        }
    }
}

/**
 * Floating cloud-puff mascot rendered directly in open sky with a gentle
 * bobbing breeze drift and feathered radial alpha mask so edges dissolve
 * effortlessly into both Morning Breeze and Twilight Cove skies.
 */
@Composable
private fun BreezeMascotStage(
    isCheckedIn: Boolean,
    isDark: Boolean,
    goalProgress: Float,
    size: Dp,
    onTap: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = TeilloTheme.colors
    val infiniteTransition = rememberInfiniteTransition(label = "breeze_bob")
    val bobOffsetY by infiniteTransition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "mascot_bob_y",
    )

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.93f else 1f,
        animationSpec = TeilloMotion.interactiveSpring(),
        label = "mascot_tap_scale",
    )

    val haloColor by animateColorAsState(
        targetValue = if (isCheckedIn) colors.ambientMint else colors.ambientSky,
        animationSpec = TeilloMotion.gentleSpring(),
        label = "mascot_halo_color",
    )

    // One-shot breeze ripple expanding outward whenever user checks in
    val rippleProgress = remember { androidx.compose.animation.core.Animatable(0f) }
    LaunchedEffect(isCheckedIn) {
        if (isCheckedIn) {
            rippleProgress.snapTo(0f)
            rippleProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 720, easing = androidx.compose.animation.core.FastOutSlowInEasing),
            )
        } else {
            rippleProgress.snapTo(0f)
        }
    }

    // Gentle pastel breeze sparkle burst when hitting 100% daily goal (or tapping mascot at goal)
    val goalReached = goalProgress >= 1f
    var wasGoalReached by remember { mutableStateOf(false) }
    var sparkleTrigger by remember { mutableStateOf(0) }
    val sparkleProgress = remember { androidx.compose.animation.core.Animatable(0f) }

    LaunchedEffect(goalReached) {
        if (goalReached && !wasGoalReached) {
            sparkleTrigger++
        }
        wasGoalReached = goalReached
    }

    LaunchedEffect(sparkleTrigger) {
        if (sparkleTrigger > 0) {
            sparkleProgress.snapTo(0f)
            sparkleProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1200, easing = androidx.compose.animation.core.FastOutSlowInEasing),
            )
        }
    }

    val sparkleColors = remember(colors.candyMint, colors.candySky, colors.candyHoney) {
        listOf(colors.candyMint.top, colors.candySky.top, colors.candyHoney.top)
    }

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = scaleX
                translationY = bobOffsetY.dp.toPx()
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    if (goalReached) sparkleTrigger++
                    onTap()
                },
            )
            .testTag("home_mascot_stage"),
        contentAlignment = Alignment.Center,
    ) {
        // Expanding soft sea-glass breeze ripple on check-in
        if (rippleProgress.value > 0f && rippleProgress.value < 1f) {
            val rp = rippleProgress.value
            Box(
                modifier = Modifier
                    .fillMaxSize(0.62f + rp * 0.56f)
                    .graphicsLayer { alpha = (1f - rp) * 0.65f }
                    .clip(CircleShape)
                    .border(
                        width = (2.5f * (1f - rp)).dp,
                        color = colors.candyMint.top,
                        shape = CircleShape,
                    ),
            )
        }

        // Delicate ambient pastel droplets drifting up when daily goal reaches 100%
        if (sparkleProgress.value > 0f && sparkleProgress.value < 1f) {
            val sp = sparkleProgress.value
            androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(this.size.width / 2f, this.size.height / 2f)
                val baseRadius = this.size.minDimension * 0.34f
                val fadeAlpha = (1f - sp).coerceIn(0f, 1f) * 0.88f
                val anglesDeg = listOf(-142.0, -112.0, -84.0, -56.0, -28.0, 12.0, 165.0, 198.0, -168.0)
                anglesDeg.forEachIndexed { idx, deg ->
                    val rad = Math.toRadians(deg)
                    val travel = baseRadius + (sp * this.size.minDimension * (0.16f + (idx % 3) * 0.055f))
                    val liftY = sp * (18f + (idx % 4) * 9f).dp.toPx()
                    val pos = Offset(
                        x = center.x + (kotlin.math.cos(rad) * travel).toFloat(),
                        y = center.y + (kotlin.math.sin(rad) * travel).toFloat() - liftY,
                    )
                    val dotRadius = ((if (idx % 2 == 0) 5.0f else 3.4f) * (1f - sp * 0.45f)).dp.toPx()
                    drawCircle(
                        color = sparkleColors[idx % sparkleColors.size].copy(alpha = fadeAlpha),
                        radius = dotRadius,
                        center = pos,
                    )
                }
            }
        }

        // Soft ethereal breeze aura behind the cloud buddy (also acts as moonlit halo in dark mode)
        Box(
            modifier = Modifier
                .fillMaxSize(0.92f)
                .clip(CircleShape)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            haloColor.copy(alpha = if (isDark) 0.30f else 0.42f),
                            Color.Transparent,
                        ),
                    ),
                ),
        )

        AnimatedContent(
            targetState = isCheckedIn,
            transitionSpec = {
                (fadeIn(TeilloMotion.gentleSpring()) + scaleIn(TeilloMotion.interactiveSpring(), initialScale = 0.88f))
                    .togetherWith(
                        fadeOut(TeilloMotion.snappySpring()) + scaleOut(TeilloMotion.snappySpring(), targetScale = 0.92f),
                    )
            },
            label = "mascot_mood_swap",
        ) { checkedIn ->
            val resId = if (checkedIn) {
                R.drawable.img_mascot_active_1797746320618
            } else {
                R.drawable.img_mascot_idle_1797746321724
            }

            // Feather edges smoothly into the open sky canvas (zero hard JPEG box!)
            Image(
                painter = painterResource(id = resId),
                contentDescription = if (checkedIn) "Teilo cloud buddy riding a sea-glass breeze" else "Teilo cloud buddy resting calmly",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(size)
                    .graphicsLayer {
                        compositingStrategy = CompositingStrategy.Offscreen
                    }
                    .drawWithContent {
                        drawContent()
                        val radius = this.size.minDimension * 0.49f
                        drawRect(
                            brush = Brush.radialGradient(
                                0.0f to Color.Black,
                                0.62f to Color.Black,
                                0.86f to Color.Black.copy(alpha = 0.45f),
                                1.0f to Color.Transparent,
                                center = Offset(this.size.width / 2f, this.size.height / 2f),
                                radius = radius,
                            ),
                            blendMode = BlendMode.DstIn,
                        )
                    },
            )
        }
    }
}

@Composable
private fun OpenSkyReadout(
    displayRoom: RoomInfo,
    isCheckedIn: Boolean,
    activeLog: RoomLogEntry?,
    elapsedSeconds: Long,
    feedbackMessage: String?,
    centered: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = TeilloTheme.colors
    val alignment = if (centered) Alignment.CenterHorizontally else Alignment.Start
    val textAlign = if (centered) TextAlign.Center else TextAlign.Start

    Column(
        modifier = modifier,
        horizontalAlignment = alignment,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        AnimatedContent(
            targetState = isCheckedIn,
            transitionSpec = {
                (fadeIn(TeilloMotion.snappySpring()) + slideInVertically(TeilloMotion.snappySpring()) { it / 4 })
                    .togetherWith(
                        fadeOut(TeilloMotion.snappySpring()) + slideOutVertically(TeilloMotion.snappySpring()) { -it / 4 },
                    )
            },
            label = "open_sky_headline",
        ) { checkedIn ->
            if (checkedIn) {
                Text(
                    text = TimeFormatters.formatElapsedTimer(elapsedSeconds),
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontSize = 42.sp,
                        letterSpacing = (-1.0).sp,
                        fontFeatureSettings = "tnum",
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = colors.textPrimary,
                    textAlign = textAlign,
                    maxLines = 1,
                )
            } else {
                Text(
                    text = "Ready to breeze in",
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontSize = 28.sp,
                        letterSpacing = (-0.4).sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = colors.textPrimary,
                    textAlign = textAlign,
                    maxLines = 1,
                )
            }
        }

        // Cross-fades seamlessly between live calm caption and brief confirmation feedback
        AnimatedContent(
            targetState = Triple(feedbackMessage, isCheckedIn, activeLog?.checkInEpochMillis),
            transitionSpec = {
                fadeIn(TeilloMotion.snappySpring()) togetherWith fadeOut(TeilloMotion.snappySpring())
            },
            label = "open_sky_subtitle",
        ) { (feedback, checkedIn, startMillis) ->
            if (feedback != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.testTag("home_feedback_banner"),
                ) {
                    Icon(
                        imageVector = TeilloIcons.Check,
                        contentDescription = null,
                        tint = if (checkedIn) colors.statusPresent else colors.accentBlue,
                        modifier = Modifier.size(15.dp),
                    )
                    Text(
                        text = feedback,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = if (checkedIn) colors.statusPresent else colors.accentBlue,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            } else {
                Text(
                    text = if (checkedIn && startMillis != null) {
                        "Drifting in ${displayRoom.name} since ${TimeFormatters.formatClockTime(startMillis)}"
                    } else {
                        "${displayRoom.name} · ${displayRoom.floor}"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                    textAlign = textAlign,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * Single soft, squishy cloud pill button — Cerulean Breeze (Check In) morphs
 * seamlessly into calm Sea Glass turquoise (Check Out).
 */
@Composable
private fun BreezeActionPill(
    isCheckedIn: Boolean,
    hapticsEnabled: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = TeilloTheme.colors
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = if (isPressed) TeilloMotion.pressSpring() else TeilloMotion.overshootSpring(),
        label = "breeze_pill_scale",
    )
    val startColor by animateColorAsState(
        targetValue = if (isCheckedIn) colors.heroActiveStart else colors.heroReadyStart,
        animationSpec = TeilloMotion.gentleSpring(),
        label = "breeze_pill_start",
    )
    val endColor by animateColorAsState(
        targetValue = if (isCheckedIn) colors.heroActiveEnd else colors.heroReadyEnd,
        animationSpec = TeilloMotion.gentleSpring(),
        label = "breeze_pill_end",
    )
    val glowColor by animateColorAsState(
        targetValue = if (isCheckedIn) colors.heroGlowActive else colors.heroGlowReady,
        animationSpec = TeilloMotion.gentleSpring(),
        label = "breeze_pill_glow",
    )

    Box(
        modifier = modifier
            .height(60.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = 14.dp,
                shape = CircleShape,
                ambientColor = glowColor.copy(alpha = 0.48f),
                spotColor = glowColor.copy(alpha = 0.48f),
            )
            .clip(CircleShape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(startColor, endColor),
                ),
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.58f),
                        Color.White.copy(alpha = 0.12f),
                    ),
                ),
                shape = CircleShape,
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
            ) {
                if (hapticsEnabled) {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                }
                onToggle()
            }
            .testTag("home_checkin_button"),
        contentAlignment = Alignment.Center,
    ) {
        // Subtle glossy top sheen matching Teillo's soft tactile buttons
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.48f)
                .align(Alignment.TopCenter)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.28f),
                            Color.Transparent,
                        ),
                    ),
                ),
        )

        AnimatedContent(
            targetState = isCheckedIn,
            transitionSpec = {
                (fadeIn(TeilloMotion.snappySpring()) + scaleIn(TeilloMotion.popSpring(), initialScale = 0.80f))
                    .togetherWith(
                        fadeOut(TeilloMotion.pressSpring()) + scaleOut(TeilloMotion.pressSpring(), targetScale = 0.88f),
                    )
            },
            label = "breeze_pill_content",
        ) { checkedIn ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp),
            ) {
                Icon(
                    imageVector = if (checkedIn) TeilloIcons.CheckOut else TeilloIcons.CheckIn,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = if (checkedIn) "Check Out" else "Check In",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.2.sp,
                    ),
                    color = Color.White,
                )
            }
        }
    }
}

/**
 * Single airy cloud-white card pairing Today progress and Streak count.
 * Tapping jumps smoothly to Logs for the weekly coastal wave chart & history.
 */
@Composable
private fun QuietSummaryCloudCard(
    todayMinutes: Long,
    goalProgress: Float,
    dailyGoalMinutes: Int,
    streakDays: Int,
    weeklyBars: List<DailyActivityBar>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = TeilloTheme.colors
    val cardShape = RoundedCornerShape(24.dp)
    val animatedFill by animateFloatAsState(
        targetValue = goalProgress.coerceIn(0f, 1f),
        animationSpec = TeilloMotion.progressTween(durationMillis = 600),
        label = "quiet_today_fill",
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 10.dp,
                shape = cardShape,
                ambientColor = colors.cardShadow,
                spotColor = colors.cardShadow,
            )
            .clip(cardShape)
            .background(colors.cardFrosted)
            .border(
                width = 1.dp,
                color = colors.cardSpecularBorder,
                shape = cardShape,
            )
            .tactileClickable(pressedScale = 0.97f, pressedAlpha = 0.93f, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 16.dp)
            .testTag("home_quiet_summary_card"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Left: Today
        Column(
            modifier = Modifier.weight(1.2f),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Text(
                text = "TODAY",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    letterSpacing = 0.7.sp,
                ),
                color = colors.candySky.textInk,
            )
            Text(
                text = TimeFormatters.formatMinutesSummary(todayMinutes),
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontSize = 21.sp,
                    fontFeatureSettings = "tnum",
                ),
                color = colors.textPrimary,
                maxLines = 1,
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(colors.breezePillTrack),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedFill.coerceAtLeast(0.05f))
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(colors.candySky.top, colors.candyMint.top),
                            ),
                        ),
                )
            }
            Text(
                text = "of ${TimeFormatters.formatMinutesSummary(dailyGoalMinutes.toLong())} goal",
                style = MaterialTheme.typography.labelSmall,
                color = colors.textTertiary,
                maxLines = 1,
            )
        }

        Box(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .width(1.dp)
                .height(54.dp)
                .background(colors.separator),
        )

        // Right: Streak with warm sunlit sand dots
        Column(
            modifier = Modifier.weight(0.95f),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "STREAK",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        letterSpacing = 0.7.sp,
                    ),
                    color = colors.candyCoral.textInk,
                )
                Icon(
                    imageVector = TeilloIcons.ChevronRight,
                    contentDescription = "Open logs",
                    tint = colors.textTertiary,
                    modifier = Modifier.size(14.dp),
                )
            }
            Text(
                text = "${streakDays}d",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontSize = 21.sp,
                    fontFeatureSettings = "tnum",
                ),
                color = colors.textPrimary,
                maxLines = 1,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                weeklyBars.forEach { day ->
                    val attended = day.totalMinutes > 0L
                    Box(
                        modifier = Modifier
                            .size(width = 10.dp, height = 8.dp)
                            .clip(CircleShape)
                            .background(
                                if (attended) colors.candyHoney.top else colors.breezePillTrack,
                            ),
                    )
                }
            }
            Text(
                text = "Tap for tide log",
                style = MaterialTheme.typography.labelSmall,
                color = colors.textTertiary,
                maxLines = 1,
            )
        }
    }
}
