package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.domain.attendance.AppTab
import com.example.ui.glass.TeilloGlassState
import com.example.ui.glass.TeilloGlassSurface
import com.example.ui.icons.TeilloIcons
import com.example.ui.theme.TeilloMotion
import com.example.ui.theme.TeilloTheme

/**
 * Floating frosted-glass bottom tab bar with Apple-grade liquid pill motion:
 * leading edge launches faster than the trailing edge so the capsule stretches
 * mid-flight, slightly overshoots, and settles snugly around the active tab
 * while the newly selected icon performs a playful elastic pop.
 */
@Composable
fun GlassBottomTabBar(
    glassState: TeilloGlassState,
    activeTab: AppTab,
    onSelectTab: (AppTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = TeilloTheme.colors
    val tabs = AppTab.entries
    val selectedIndex = tabs.indexOf(activeTab).coerceAtLeast(0)
    var previousIndex by remember { mutableIntStateOf(selectedIndex) }
    val movingRight = selectedIndex >= previousIndex

    LaunchedEffect(selectedIndex) {
        previousIndex = selectedIndex
    }

    val barShape = RoundedCornerShape(32.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        TeilloGlassSurface(
            state = glassState,
            shape = barShape,
            blurRadius = 22.dp,
            modifier = Modifier
                .widthIn(max = 440.dp)
                .fillMaxWidth()
                .height(66.dp)
                .shadow(
                    elevation = 10.dp,
                    shape = barShape,
                    ambientColor = colors.cardShadow,
                    spotColor = colors.cardShadow,
                )
                .testTag("glass_bottom_tab_bar"),
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(5.dp),
            ) {
                val tabWidth = maxWidth / tabs.size
                val targetLeft = tabWidth * selectedIndex
                val targetRight = targetLeft + tabWidth

                // Split leading & trailing springs: capsule stretches like liquid mid-flight!
                val leftEdge by animateDpAsState(
                    targetValue = targetLeft,
                    animationSpec = if (movingRight) {
                        TeilloMotion.liquidTrailSpring()
                    } else {
                        TeilloMotion.liquidLeadSpring()
                    },
                    label = "tab_pill_left",
                )
                val rightEdge by animateDpAsState(
                    targetValue = targetRight,
                    animationSpec = if (movingRight) {
                        TeilloMotion.liquidLeadSpring()
                    } else {
                        TeilloMotion.liquidTrailSpring()
                    },
                    label = "tab_pill_right",
                )
                val pillWidth = (rightEdge - leftEdge).coerceAtLeast(tabWidth * 0.85f)

                Box(
                    modifier = Modifier
                        .offset(x = leftEdge)
                        .width(pillWidth)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(colors.accentBlueSoft)
                        .border(
                            width = 0.75.dp,
                            color = Color.White.copy(alpha = 0.45f),
                            shape = CircleShape,
                        ),
                )

                Row(modifier = Modifier.fillMaxSize()) {
                    tabs.forEach { tab ->
                        val isSelected = tab == activeTab
                        val interactionSource = remember { MutableInteractionSource() }
                        val isPressed by interactionSource.collectIsPressedAsState()

                        val contentColor by animateColorAsState(
                            targetValue = if (isSelected) colors.accentBlue else colors.textSecondary,
                            animationSpec = TeilloMotion.snappySpring(),
                            label = "tab_content_color_${tab.name}",
                        )
                        val iconScale by animateFloatAsState(
                            targetValue = when {
                                isPressed -> 0.84f
                                isSelected -> 1.09f
                                else -> 1.0f
                            },
                            animationSpec = if (isPressed) {
                                TeilloMotion.pressSpring()
                            } else {
                                TeilloMotion.popSpring()
                            },
                            label = "tab_icon_scale_${tab.name}",
                        )
                        val labelOffsetY by animateDpAsState(
                            targetValue = if (isSelected) (-1).dp else 0.dp,
                            animationSpec = TeilloMotion.dpOvershootSpring(),
                            label = "tab_label_lift_${tab.name}",
                        )
                        val icon = when (tab) {
                            AppTab.HOME -> TeilloIcons.Home
                            AppTab.LOGS -> TeilloIcons.Logs
                            AppTab.PROFILE -> TeilloIcons.Profile
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .clickable(
                                    interactionSource = interactionSource,
                                    indication = null,
                                ) { onSelectTab(tab) }
                                .testTag("tab_${tab.name.lowercase()}"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                                modifier = Modifier.offset(y = labelOffsetY),
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = tab.label,
                                    tint = contentColor,
                                    modifier = Modifier
                                        .size(22.dp)
                                        .graphicsLayer {
                                            scaleX = iconScale
                                            scaleY = iconScale
                                        },
                                )
                                Text(
                                    text = tab.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = contentColor,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
