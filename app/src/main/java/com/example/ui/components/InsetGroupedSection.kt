package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.TeilloTheme

/**
 * Warm cotton-white iOS Inset Grouped section card with a subtle sand edge
 * and gentle espresso ambient lift so cards separate cleanly from buttercream.
 */
@Composable
fun InsetGroupedSection(
    modifier: Modifier = Modifier,
    header: String? = null,
    headerTrailing: @Composable (() -> Unit)? = null,
    cornerRadius: Dp = 18.dp,
    frosted: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = TeilloTheme.colors
    val groupShape = RoundedCornerShape(cornerRadius)

    Column(modifier = modifier.fillMaxWidth()) {
        if (header != null || headerTrailing != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 7.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (header != null) {
                    Text(
                        text = header.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 12.sp,
                            letterSpacing = 0.45.sp,
                        ),
                        color = colors.textSecondary,
                    )
                }
                headerTrailing?.invoke()
            }
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = if (frosted) 6.dp else 2.dp,
                    shape = groupShape,
                    ambientColor = colors.cardShadow,
                    spotColor = colors.cardShadow,
                )
                .clip(groupShape)
                .background(if (frosted) colors.cardFrosted else colors.cardSurface)
                .border(
                    width = 0.75.dp,
                    color = colors.cardSpecularBorder,
                    shape = groupShape,
                ),
            content = content,
        )
    }
}

@Composable
fun InsetHairlineDivider(
    startPadding: Dp = 16.dp,
    modifier: Modifier = Modifier,
) {
    HorizontalDivider(
        thickness = 0.5.dp,
        color = TeilloTheme.colors.separator.copy(alpha = 0.9f),
        modifier = modifier.padding(start = startPadding),
    )
}
