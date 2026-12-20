package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.TeilloMotion
import com.example.ui.theme.TeilloTheme

/**
 * Native iOS-style sliding segmented control with liquid lead/trail stretch
 * and gentle elastic settle on flicks between segments.
 */
@Composable
fun <T> CupertinoSegmentedBar(
    items: List<T>,
    selectedItem: T,
    itemLabel: (T) -> String,
    onItemSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
    testTagPrefix: String = "segment",
) {
    val colors = TeilloTheme.colors
    val selectedIndex = items.indexOf(selectedItem).coerceAtLeast(0)
    var previousIndex by remember { mutableIntStateOf(selectedIndex) }
    val movingRight = selectedIndex >= previousIndex

    LaunchedEffect(selectedIndex) {
        previousIndex = selectedIndex
    }

    val trackShape = RoundedCornerShape(10.dp)
    val thumbShape = RoundedCornerShape(8.dp)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(38.dp)
            .clip(trackShape)
            .background(colors.segmentedTrack)
            .padding(3.dp),
    ) {
        val segmentWidth = if (items.isEmpty()) 0.dp else maxWidth / items.size
        val targetLeft = segmentWidth * selectedIndex
        val targetRight = targetLeft + segmentWidth

        val leftEdge by animateDpAsState(
            targetValue = targetLeft,
            animationSpec = if (movingRight) {
                TeilloMotion.liquidTrailSpring()
            } else {
                TeilloMotion.liquidLeadSpring()
            },
            label = "segment_left_edge",
        )
        val rightEdge by animateDpAsState(
            targetValue = targetRight,
            animationSpec = if (movingRight) {
                TeilloMotion.liquidLeadSpring()
            } else {
                TeilloMotion.liquidTrailSpring()
            },
            label = "segment_right_edge",
        )
        val thumbWidth = (rightEdge - leftEdge).coerceAtLeast(segmentWidth * 0.85f)

        Box(
            modifier = Modifier
                .offset(x = leftEdge)
                .width(thumbWidth)
                .fillMaxHeight()
                .shadow(
                    elevation = 2.dp,
                    shape = thumbShape,
                    ambientColor = colors.cardShadow,
                    spotColor = colors.cardShadow,
                )
                .clip(thumbShape)
                .background(colors.cardSurface),
        )

        Row(modifier = Modifier.fillMaxSize()) {
            items.forEachIndexed { index, item ->
                val isSelected = index == selectedIndex
                val interactionSource = remember { MutableInteractionSource() }
                val isPressed by interactionSource.collectIsPressedAsState()

                val textColor by animateColorAsState(
                    targetValue = if (isSelected) colors.textPrimary else colors.textSecondary,
                    animationSpec = TeilloMotion.snappySpring(),
                    label = "segment_text_color",
                )
                val textScale by animateFloatAsState(
                    targetValue = if (isPressed) 0.92f else 1f,
                    animationSpec = if (isPressed) TeilloMotion.pressSpring() else TeilloMotion.overshootSpring(),
                    label = "segment_text_scale",
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(thumbShape)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                        ) { onItemSelected(item) }
                        .testTag("${testTagPrefix}_$index"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = itemLabel(item),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        ),
                        color = textColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.graphicsLayer {
                            scaleX = textScale
                            scaleY = textScale
                        },
                    )
                }
            }
        }
    }
}
