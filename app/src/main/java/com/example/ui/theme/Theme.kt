package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.unit.dp
import io.github.robinpcrd.cupertino.adaptive.AdaptiveTheme
import io.github.robinpcrd.cupertino.adaptive.ExperimentalAdaptiveApi
import io.github.robinpcrd.cupertino.adaptive.Theme
import io.github.robinpcrd.cupertino.theme.CupertinoTheme
import io.github.robinpcrd.cupertino.theme.darkColorScheme as cupertinoDarkColorScheme
import io.github.robinpcrd.cupertino.theme.lightColorScheme as cupertinoLightColorScheme

private val TeilloShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

object TeilloTheme {
    val colors: TeilloColors
        @Composable
        @ReadOnlyComposable
        get() = LocalTeilloColors.current
}

@OptIn(ExperimentalAdaptiveApi::class)
@Composable
fun TeilloTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val palette = if (darkTheme) TeilloDarkColors else TeilloLightColors

    val materialScheme = if (darkTheme) {
        darkColorScheme(
            primary = palette.accentBlue,
            onPrimary = androidx.compose.ui.graphics.Color.White,
            background = palette.canvasBackground,
            onBackground = palette.textPrimary,
            surface = palette.cardSurface,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.cardElevated,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.separator,
            error = palette.statusAbsent,
        )
    } else {
        lightColorScheme(
            primary = palette.accentBlue,
            onPrimary = palette.cardSurface,
            background = palette.canvasBackground,
            onBackground = palette.textPrimary,
            surface = palette.cardSurface,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.cardElevated,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.separator,
            error = palette.statusAbsent,
        )
    }

    val cupertinoScheme = if (darkTheme) {
        cupertinoDarkColorScheme(
            accent = palette.accentBlue,
            systemBackground = palette.canvasBackground,
            secondarySystemBackground = palette.cardSurface,
            tertiarySystemBackground = palette.cardElevated,
            systemGroupedBackground = palette.canvasBackground,
            secondarySystemGroupedBackground = palette.cardSurface,
            label = palette.textPrimary,
            secondaryLabel = palette.textSecondary,
            tertiaryLabel = palette.textTertiary,
            separator = palette.separator,
        )
    } else {
        cupertinoLightColorScheme(
            accent = palette.accentBlue,
            systemBackground = palette.canvasBackground,
            secondarySystemBackground = palette.cardSurface,
            tertiarySystemBackground = palette.cardElevated,
            systemGroupedBackground = palette.canvasBackground,
            secondarySystemGroupedBackground = palette.cardSurface,
            label = palette.textPrimary,
            secondaryLabel = palette.textSecondary,
            tertiaryLabel = palette.textTertiary,
            separator = palette.separator,
        )
    }

    CompositionLocalProvider(LocalTeilloColors provides palette) {
        AdaptiveTheme(
            target = Theme.Cupertino,
            material = { inner ->
                MaterialTheme(
                    colorScheme = materialScheme,
                    typography = TeilloTypography,
                    shapes = TeilloShapes,
                    content = inner,
                )
            },
            cupertino = { inner ->
                CupertinoTheme(
                    colorScheme = cupertinoScheme,
                    content = inner,
                )
            },
        ) {
            MaterialTheme(
                colorScheme = materialScheme,
                typography = TeilloTypography,
                shapes = TeilloShapes,
                content = content,
            )
        }
    }
}
