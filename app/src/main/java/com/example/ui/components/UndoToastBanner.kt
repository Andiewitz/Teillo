package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.attendance.UndoBannerAction
import com.example.ui.icons.TeilloIcons
import com.example.ui.theme.TeilloMotion
import com.example.ui.theme.TeilloTheme

/**
 * Floating frosted cloud Undo capsule anchored cleanly above the bottom glass tab bar.
 */
@Composable
fun UndoToastBanner(
    action: UndoBannerAction?,
    hapticsEnabled: Boolean,
    onUndo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = TeilloTheme.colors
    val haptics = LocalHapticFeedback.current
    var lastAction by remember { mutableStateOf<UndoBannerAction?>(null) }

    LaunchedEffect(action) {
        if (action != null) {
            lastAction = action
        }
    }

    val displayed = action ?: lastAction

    AnimatedVisibility(
        visible = action != null,
        enter = fadeIn(TeilloMotion.snappySpring()) +
            slideInVertically(TeilloMotion.overshootSpring()) { it / 2 } +
            scaleIn(TeilloMotion.overshootSpring(), initialScale = 0.92f),
        exit = fadeOut(TeilloMotion.pressSpring()) +
            slideOutVertically(TeilloMotion.pressSpring()) { it / 2 } +
            scaleOut(TeilloMotion.pressSpring(), targetScale = 0.95f),
        modifier = modifier,
    ) {
        if (displayed != null) {
            Row(
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .widthIn(max = 420.dp)
                    .fillMaxWidth()
                    .shadow(
                        elevation = 16.dp,
                        shape = CircleShape,
                        ambientColor = colors.cardShadow,
                        spotColor = colors.cardShadow,
                    )
                    .clip(CircleShape)
                    .background(colors.cardFrosted)
                    .border(
                        width = 1.dp,
                        color = colors.glassBorder,
                        shape = CircleShape,
                    )
                    .padding(start = 18.dp, end = 6.dp, top = 4.dp, bottom = 4.dp)
                    .testTag("undo_toast_banner"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = displayed.message,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Medium,
                    ),
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 10.dp),
                )

                Box(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .tactileClickable(pressedScale = 0.92f) {
                            if (hapticsEnabled) {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            }
                            onUndo()
                        }
                        .padding(vertical = 5.dp)
                        .clip(CircleShape)
                        .background(colors.accentBlueSoft)
                        .padding(horizontal = 14.dp)
                        .testTag("undo_toast_action_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = TeilloIcons.Undo,
                            contentDescription = "Undo",
                            tint = colors.accentBlue,
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            text = "Undo",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = colors.accentBlue,
                        )
                    }
                }
            }
        }
    }
}
