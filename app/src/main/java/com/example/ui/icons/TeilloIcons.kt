package com.example.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Custom Phosphor Duotone–inspired rounded icon registry for Teillo.
 * Zero extra dependencies, zero Material Icons, zero SF Symbols.
 * Uses soft 22% translucent fills paired with plush rounded strokes so every
 * icon tints harmoniously inside tonal pastel tiles, the dial, and glass chrome.
 */
object TeilloIcons {
    private val Ink = SolidColor(Color.Black)
    private const val DUOTONE_ALPHA = 0.22f
    private const val STROKE = 1.9f

    private fun duotoneIcon(
        name: String,
        build: ImageVector.Builder.() -> Unit,
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply(build).build()

    private fun ImageVector.Builder.duotoneFill(
        alpha: Float = DUOTONE_ALPHA,
        block: PathBuilder.() -> Unit,
    ) {
        path(
            fill = Ink,
            fillAlpha = alpha,
            pathFillType = PathFillType.NonZero,
            pathBuilder = block,
        )
    }

    private fun ImageVector.Builder.roundedStroke(
        width: Float = STROKE,
        block: PathBuilder.() -> Unit,
    ) {
        path(
            stroke = Ink,
            strokeLineWidth = width,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathBuilder = block,
        )
    }

    private fun ImageVector.Builder.solidDot(
        cx: Float,
        cy: Float,
        r: Float,
    ) {
        path(fill = Ink) {
            moveTo(cx + r, cy)
            arcTo(r, r, 0f, isMoreThanHalf = true, isPositiveArc = true, cx - r, cy)
            arcTo(r, r, 0f, isMoreThanHalf = true, isPositiveArc = true, cx + r, cy)
            close()
        }
    }

    val Home: ImageVector by lazy {
        duotoneIcon("TeilloHome") {
            // Cozy cottage fill
            duotoneFill {
                moveTo(4f, 10.6f)
                curveTo(4f, 10.1f, 4.25f, 9.6f, 4.65f, 9.3f)
                lineTo(10.8f, 4.5f)
                curveTo(11.5f, 3.95f, 12.5f, 3.95f, 13.2f, 4.5f)
                lineTo(19.35f, 9.3f)
                curveTo(19.75f, 9.6f, 20f, 10.1f, 20f, 10.6f)
                lineTo(20f, 18.2f)
                curveTo(20f, 19.3f, 19.1f, 20.2f, 18f, 20.2f)
                lineTo(6f, 20.2f)
                curveTo(4.9f, 20.2f, 4f, 19.3f, 4f, 18.2f)
                close()
            }
            // Soft outer outline
            roundedStroke {
                moveTo(4f, 10.6f)
                curveTo(4f, 10.1f, 4.25f, 9.6f, 4.65f, 9.3f)
                lineTo(10.8f, 4.5f)
                curveTo(11.5f, 3.95f, 12.5f, 3.95f, 13.2f, 4.5f)
                lineTo(19.35f, 9.3f)
                curveTo(19.75f, 9.6f, 20f, 10.1f, 20f, 10.6f)
                lineTo(20f, 18.2f)
                curveTo(20f, 19.3f, 19.1f, 20.2f, 18f, 20.2f)
                lineTo(6f, 20.2f)
                curveTo(4.9f, 20.2f, 4f, 19.3f, 4f, 18.2f)
                close()
            }
            // Arched doorway
            roundedStroke(width = 1.75f) {
                moveTo(9.5f, 20.2f)
                lineTo(9.5f, 15.2f)
                curveTo(9.5f, 13.8f, 10.6f, 12.8f, 12f, 12.8f)
                curveTo(13.4f, 12.8f, 14.5f, 13.8f, 14.5f, 15.2f)
                lineTo(14.5f, 20.2f)
            }
        }
    }

    val Logs: ImageVector by lazy {
        duotoneIcon("TeilloLogs") {
            // Rounded clock disc fill
            duotoneFill {
                moveTo(20f, 12f)
                arcTo(8f, 8f, 0f, isMoreThanHalf = true, isPositiveArc = true, 4f, 12f)
                arcTo(8f, 8f, 0f, isMoreThanHalf = true, isPositiveArc = true, 20f, 12f)
                close()
            }
            // Outer circular arc with history gap top-left
            roundedStroke {
                moveTo(4.3f, 9.5f)
                arcTo(8.1f, 8.1f, 0f, isMoreThanHalf = true, isPositiveArc = true, 5.8f, 17.2f)
            }
            // Little counterclockwise arrow tip
            roundedStroke {
                moveTo(4f, 5.5f)
                lineTo(4.2f, 9.6f)
                lineTo(8.2f, 9.2f)
            }
            // Cozy clock hands
            roundedStroke {
                moveTo(12f, 8.2f)
                lineTo(12f, 12.2f)
                lineTo(14.8f, 13.9f)
            }
        }
    }

    val Profile: ImageVector by lazy {
        duotoneIcon("TeilloProfile") {
            // Head fill
            duotoneFill {
                moveTo(16f, 8.5f)
                arcTo(4f, 4f, 0f, isMoreThanHalf = true, isPositiveArc = true, 8f, 8.5f)
                arcTo(4f, 4f, 0f, isMoreThanHalf = true, isPositiveArc = true, 16f, 8.5f)
                close()
            }
            // Shoulder cushion fill
            duotoneFill {
                moveTo(4.5f, 19.2f)
                curveTo(4.5f, 16f, 7.8f, 14f, 12f, 14f)
                curveTo(16.2f, 14f, 19.5f, 16f, 19.5f, 19.2f)
                curveTo(19.5f, 19.9f, 18.9f, 20.5f, 18.2f, 20.5f)
                lineTo(5.8f, 20.5f)
                curveTo(5.1f, 20.5f, 4.5f, 19.9f, 4.5f, 19.2f)
                close()
            }
            // Head stroke
            roundedStroke {
                moveTo(16f, 8.5f)
                arcTo(4f, 4f, 0f, isMoreThanHalf = true, isPositiveArc = true, 8f, 8.5f)
                arcTo(4f, 4f, 0f, isMoreThanHalf = true, isPositiveArc = true, 16f, 8.5f)
                close()
            }
            // Shoulders stroke
            roundedStroke {
                moveTo(4.5f, 19.2f)
                curveTo(4.5f, 16f, 7.8f, 14f, 12f, 14f)
                curveTo(16.2f, 14f, 19.5f, 16f, 19.5f, 19.2f)
                curveTo(19.5f, 19.9f, 18.9f, 20.5f, 18.2f, 20.5f)
                lineTo(5.8f, 20.5f)
                curveTo(5.1f, 20.5f, 4.5f, 19.9f, 4.5f, 19.2f)
                close()
            }
        }
    }

    val CheckIn: ImageVector by lazy {
        duotoneIcon("TeilloCheckIn") {
            // Soft right doorway panel fill
            duotoneFill {
                moveTo(12.2f, 4.5f)
                lineTo(17.5f, 4.5f)
                curveTo(18.9f, 4.5f, 20f, 5.6f, 20f, 7f)
                lineTo(20f, 17f)
                curveTo(20f, 18.4f, 18.9f, 19.5f, 17.5f, 19.5f)
                lineTo(12.2f, 19.5f)
                close()
            }
            // Doorway bracket
            roundedStroke {
                moveTo(12.5f, 4.5f)
                lineTo(17.5f, 4.5f)
                curveTo(18.9f, 4.5f, 20f, 5.6f, 20f, 7f)
                lineTo(20f, 17f)
                curveTo(20f, 18.4f, 18.9f, 19.5f, 17.5f, 19.5f)
                lineTo(12.5f, 19.5f)
            }
            // Inward rounded arrow
            roundedStroke(width = 2.0f) {
                moveTo(4f, 12f)
                lineTo(14.5f, 12f)
            }
            roundedStroke(width = 2.0f) {
                moveTo(10.8f, 8.2f)
                lineTo(14.6f, 12f)
                lineTo(10.8f, 15.8f)
            }
        }
    }

    val CheckOut: ImageVector by lazy {
        duotoneIcon("TeilloCheckOut") {
            // Soft left doorway panel fill
            duotoneFill {
                moveTo(11.8f, 4.5f)
                lineTo(6.5f, 4.5f)
                curveTo(5.1f, 4.5f, 4f, 5.6f, 4f, 7f)
                lineTo(4f, 17f)
                curveTo(4f, 18.4f, 5.1f, 19.5f, 6.5f, 19.5f)
                lineTo(11.8f, 19.5f)
                close()
            }
            // Doorway bracket
            roundedStroke {
                moveTo(11.5f, 4.5f)
                lineTo(6.5f, 4.5f)
                curveTo(5.1f, 4.5f, 4f, 5.6f, 4f, 7f)
                lineTo(4f, 17f)
                curveTo(4f, 18.4f, 5.1f, 19.5f, 6.5f, 19.5f)
                lineTo(11.5f, 19.5f)
            }
            // Outward rounded arrow
            roundedStroke(width = 2.0f) {
                moveTo(9.5f, 12f)
                lineTo(20f, 12f)
            }
            roundedStroke(width = 2.0f) {
                moveTo(16.2f, 8.2f)
                lineTo(20f, 12f)
                lineTo(16.2f, 15.8f)
            }
        }
    }

    val Check: ImageVector by lazy {
        duotoneIcon("TeilloCheck") {
            roundedStroke(width = 2.35f) {
                moveTo(5.6f, 12.6f)
                lineTo(9.8f, 16.8f)
                lineTo(18.4f, 7.6f)
            }
        }
    }

    val Room: ImageVector by lazy {
        duotoneIcon("TeilloRoom") {
            // Softly filled door panel
            duotoneFill(alpha = 0.28f) {
                moveTo(7f, 5.8f)
                curveTo(7f, 4.7f, 7.9f, 3.8f, 9f, 3.8f)
                lineTo(15f, 3.8f)
                curveTo(16.1f, 3.8f, 17f, 4.7f, 17f, 5.8f)
                lineTo(17f, 20f)
                lineTo(7f, 20f)
                close()
            }
            // Floor threshold
            roundedStroke {
                moveTo(4f, 20f)
                lineTo(20f, 20f)
            }
            // Rounded door outline
            roundedStroke {
                moveTo(7f, 20f)
                lineTo(7f, 5.8f)
                curveTo(7f, 4.7f, 7.9f, 3.8f, 9f, 3.8f)
                lineTo(15f, 3.8f)
                curveTo(16.1f, 3.8f, 17f, 4.7f, 17f, 5.8f)
                lineTo(17f, 20f)
            }
            // Cozy round doorknob
            solidDot(cx = 13.8f, cy = 12.2f, r = 1.05f)
        }
    }

    val Building: ImageVector by lazy {
        duotoneIcon("TeilloBuilding") {
            duotoneFill(alpha = 0.26f) {
                moveTo(5.5f, 6.2f)
                curveTo(5.5f, 4.9f, 6.5f, 3.9f, 7.8f, 3.9f)
                lineTo(16.2f, 3.9f)
                curveTo(17.5f, 3.9f, 18.5f, 4.9f, 18.5f, 6.2f)
                lineTo(18.5f, 20f)
                lineTo(5.5f, 20f)
                close()
            }
            roundedStroke {
                moveTo(3.8f, 20f)
                lineTo(20.2f, 20f)
            }
            roundedStroke {
                moveTo(5.5f, 20f)
                lineTo(5.5f, 6.2f)
                curveTo(5.5f, 4.9f, 6.5f, 3.9f, 7.8f, 3.9f)
                lineTo(16.2f, 3.9f)
                curveTo(17.5f, 3.9f, 18.5f, 4.9f, 18.5f, 6.2f)
                lineTo(18.5f, 20f)
            }
            // Neat rounded arched door
            roundedStroke(width = 1.65f) {
                moveTo(10f, 20f)
                lineTo(10f, 15.8f)
                curveTo(10f, 14.7f, 10.9f, 13.8f, 12f, 13.8f)
                curveTo(13.1f, 13.8f, 14f, 14.7f, 14f, 15.8f)
                lineTo(14f, 20f)
            }
            // Cozy upper windows
            solidDot(cx = 9.5f, cy = 8.4f, r = 0.95f)
            solidDot(cx = 14.5f, cy = 8.4f, r = 0.95f)
            solidDot(cx = 9.5f, cy = 11.4f, r = 0.95f)
            solidDot(cx = 14.5f, cy = 11.4f, r = 0.95f)
        }
    }

    val Location: ImageVector by lazy {
        duotoneIcon("TeilloLocation") {
            duotoneFill(alpha = 0.28f) {
                moveTo(12f, 3.5f)
                curveTo(8.1f, 3.5f, 5f, 6.5f, 5f, 10.2f)
                curveTo(5f, 15f, 10.6f, 19.6f, 11.4f, 20.2f)
                curveTo(11.75f, 20.5f, 12.25f, 20.5f, 12.6f, 20.2f)
                curveTo(13.4f, 19.6f, 19f, 15f, 19f, 10.2f)
                curveTo(19f, 6.5f, 15.9f, 3.5f, 12f, 3.5f)
                close()
            }
            roundedStroke {
                moveTo(12f, 3.5f)
                curveTo(8.1f, 3.5f, 5f, 6.5f, 5f, 10.2f)
                curveTo(5f, 15f, 10.6f, 19.6f, 11.4f, 20.2f)
                curveTo(11.75f, 20.5f, 12.25f, 20.5f, 12.6f, 20.2f)
                curveTo(13.4f, 19.6f, 19f, 15f, 19f, 10.2f)
                curveTo(19f, 6.5f, 15.9f, 3.5f, 12f, 3.5f)
                close()
            }
            roundedStroke(width = 1.75f) {
                moveTo(14.5f, 10.2f)
                arcTo(2.5f, 2.5f, 0f, isMoreThanHalf = true, isPositiveArc = true, 9.5f, 10.2f)
                arcTo(2.5f, 2.5f, 0f, isMoreThanHalf = true, isPositiveArc = true, 14.5f, 10.2f)
                close()
            }
        }
    }

    val Sparkles: ImageVector by lazy {
        duotoneIcon("TeilloSparkles") {
            // Soft main 4-point rounded star fill
            duotoneFill(alpha = 0.28f) {
                moveTo(10.8f, 3.8f)
                curveTo(11.1f, 7.6f, 12.4f, 8.9f, 16.2f, 9.2f)
                curveTo(12.4f, 9.5f, 11.1f, 10.8f, 10.8f, 14.6f)
                curveTo(10.5f, 10.8f, 9.2f, 9.5f, 5.4f, 9.2f)
                curveTo(9.2f, 8.9f, 10.5f, 7.6f, 10.8f, 3.8f)
                close()
            }
            roundedStroke(width = 1.75f) {
                moveTo(10.8f, 3.8f)
                curveTo(11.1f, 7.6f, 12.4f, 8.9f, 16.2f, 9.2f)
                curveTo(12.4f, 9.5f, 11.1f, 10.8f, 10.8f, 14.6f)
                curveTo(10.5f, 10.8f, 9.2f, 9.5f, 5.4f, 9.2f)
                curveTo(9.2f, 8.9f, 10.5f, 7.6f, 10.8f, 3.8f)
                close()
            }
            // Tiny companion twinkle star
            duotoneFill(alpha = 0.32f) {
                moveTo(17.5f, 13.6f)
                curveTo(17.7f, 15.6f, 18.4f, 16.3f, 20.4f, 16.5f)
                curveTo(18.4f, 16.7f, 17.7f, 17.4f, 17.5f, 19.4f)
                curveTo(17.3f, 17.4f, 16.6f, 16.7f, 14.6f, 16.5f)
                curveTo(16.6f, 16.3f, 17.3f, 15.6f, 17.5f, 13.6f)
                close()
            }
            roundedStroke(width = 1.5f) {
                moveTo(17.5f, 13.6f)
                curveTo(17.7f, 15.6f, 18.4f, 16.3f, 20.4f, 16.5f)
                curveTo(18.4f, 16.7f, 17.7f, 17.4f, 17.5f, 19.4f)
                curveTo(17.3f, 17.4f, 16.6f, 16.7f, 14.6f, 16.5f)
                curveTo(16.6f, 16.3f, 17.3f, 15.6f, 17.5f, 13.6f)
                close()
            }
        }
    }

    val Haptics: ImageVector by lazy {
        duotoneIcon("TeilloHaptics") {
            // Soft rounded device body
            duotoneFill(alpha = 0.28f) {
                moveTo(8.8f, 6.2f)
                curveTo(8.8f, 5.1f, 9.7f, 4.2f, 10.8f, 4.2f)
                lineTo(13.2f, 4.2f)
                curveTo(14.3f, 4.2f, 15.2f, 5.1f, 15.2f, 6.2f)
                lineTo(15.2f, 17.8f)
                curveTo(15.2f, 18.9f, 14.3f, 19.8f, 13.2f, 19.8f)
                lineTo(10.8f, 19.8f)
                curveTo(9.7f, 19.8f, 8.8f, 18.9f, 8.8f, 17.8f)
                close()
            }
            roundedStroke {
                moveTo(8.8f, 6.2f)
                curveTo(8.8f, 5.1f, 9.7f, 4.2f, 10.8f, 4.2f)
                lineTo(13.2f, 4.2f)
                curveTo(14.3f, 4.2f, 15.2f, 5.1f, 15.2f, 6.2f)
                lineTo(15.2f, 17.8f)
                curveTo(15.2f, 18.9f, 14.3f, 19.8f, 13.2f, 19.8f)
                lineTo(10.8f, 19.8f)
                curveTo(9.7f, 19.8f, 8.8f, 18.9f, 8.8f, 17.8f)
                close()
            }
            // Gentle vibration waves
            roundedStroke(width = 1.65f) {
                moveTo(5.6f, 9f)
                curveTo(4.6f, 10.8f, 4.6f, 13.2f, 5.6f, 15f)
            }
            roundedStroke(width = 1.65f) {
                moveTo(18.4f, 9f)
                curveTo(19.4f, 10.8f, 19.4f, 13.2f, 18.4f, 15f)
            }
        }
    }

    val Bell: ImageVector by lazy {
        duotoneIcon("TeilloBell") {
            duotoneFill(alpha = 0.28f) {
                moveTo(12f, 4f)
                curveTo(8.7f, 4f, 6.5f, 6.5f, 6.5f, 9.7f)
                lineTo(6.5f, 13.2f)
                curveTo(6.5f, 14.4f, 5.6f, 15.4f, 4.8f, 16.3f)
                curveTo(4.5f, 16.6f, 4.7f, 17.2f, 5.2f, 17.2f)
                lineTo(18.8f, 17.2f)
                curveTo(19.3f, 17.2f, 19.5f, 16.6f, 19.2f, 16.3f)
                curveTo(18.4f, 15.4f, 17.5f, 14.4f, 17.5f, 13.2f)
                lineTo(17.5f, 9.7f)
                curveTo(17.5f, 6.5f, 15.3f, 4f, 12f, 4f)
                close()
            }
            roundedStroke {
                moveTo(12f, 4f)
                curveTo(8.7f, 4f, 6.5f, 6.5f, 6.5f, 9.7f)
                lineTo(6.5f, 13.2f)
                curveTo(6.5f, 14.4f, 5.6f, 15.4f, 4.8f, 16.3f)
                curveTo(4.5f, 16.6f, 4.7f, 17.2f, 5.2f, 17.2f)
                lineTo(18.8f, 17.2f)
                curveTo(19.3f, 17.2f, 19.5f, 16.6f, 19.2f, 16.3f)
                curveTo(18.4f, 15.4f, 17.5f, 14.4f, 17.5f, 13.2f)
                lineTo(17.5f, 9.7f)
                curveTo(17.5f, 6.5f, 15.3f, 4f, 12f, 4f)
                close()
            }
            // Top loop bump
            roundedStroke(width = 1.7f) {
                moveTo(12f, 2.8f)
                lineTo(12f, 4f)
            }
            // Rounded clapper
            roundedStroke(width = 1.75f) {
                moveTo(10f, 19.2f)
                curveTo(10.5f, 20.1f, 11.2f, 20.5f, 12f, 20.5f)
                curveTo(12.8f, 20.5f, 13.5f, 20.1f, 14f, 19.2f)
            }
        }
    }

    val Timer: ImageVector by lazy {
        duotoneIcon("TeilloTimer") {
            duotoneFill(alpha = 0.28f) {
                moveTo(19.5f, 13f)
                arcTo(7.5f, 7.5f, 0f, isMoreThanHalf = true, isPositiveArc = true, 4.5f, 13f)
                arcTo(7.5f, 7.5f, 0f, isMoreThanHalf = true, isPositiveArc = true, 19.5f, 13f)
                close()
            }
            roundedStroke {
                moveTo(19.5f, 13f)
                arcTo(7.5f, 7.5f, 0f, isMoreThanHalf = true, isPositiveArc = true, 4.5f, 13f)
                arcTo(7.5f, 7.5f, 0f, isMoreThanHalf = true, isPositiveArc = true, 19.5f, 13f)
                close()
            }
            // Crown cap
            roundedStroke(width = 1.85f) {
                moveTo(9.5f, 3.3f)
                lineTo(14.5f, 3.3f)
            }
            roundedStroke(width = 1.85f) {
                moveTo(12f, 3.3f)
                lineTo(12f, 5.5f)
            }
            // Side indicator hand
            roundedStroke(width = 1.85f) {
                moveTo(12f, 13f)
                lineTo(15.2f, 9.8f)
            }
            solidDot(cx = 12f, cy = 13f, r = 0.9f)
        }
    }

    val Moon: ImageVector by lazy {
        duotoneIcon("TeilloMoon") {
            duotoneFill(alpha = 0.28f) {
                moveTo(19.2f, 14.3f)
                curveTo(18.1f, 14.7f, 16.9f, 14.9f, 15.6f, 14.7f)
                curveTo(12.2f, 14.1f, 9.8f, 11.1f, 10f, 7.6f)
                curveTo(10.1f, 6.2f, 10.6f, 4.9f, 11.4f, 3.9f)
                curveTo(7.5f, 4.4f, 4.5f, 7.8f, 4.5f, 11.9f)
                curveTo(4.5f, 16.4f, 8.1f, 20f, 12.6f, 20f)
                curveTo(15.7f, 20f, 18.4f, 18.2f, 19.6f, 15.5f)
                curveTo(19.8f, 15f, 19.6f, 14.1f, 19.2f, 14.3f)
                close()
            }
            roundedStroke {
                moveTo(19.2f, 14.3f)
                curveTo(18.1f, 14.7f, 16.9f, 14.9f, 15.6f, 14.7f)
                curveTo(12.2f, 14.1f, 9.8f, 11.1f, 10f, 7.6f)
                curveTo(10.1f, 6.2f, 10.6f, 4.9f, 11.4f, 3.9f)
                curveTo(7.5f, 4.4f, 4.5f, 7.8f, 4.5f, 11.9f)
                curveTo(4.5f, 16.4f, 8.1f, 20f, 12.6f, 20f)
                curveTo(15.7f, 20f, 18.4f, 18.2f, 19.6f, 15.5f)
                curveTo(19.8f, 15f, 19.6f, 14.1f, 19.2f, 14.3f)
                close()
            }
        }
    }

    val ChevronDown: ImageVector by lazy {
        duotoneIcon("TeilloChevronDown") {
            roundedStroke(width = 2.15f) {
                moveTo(6.8f, 9.6f)
                lineTo(12f, 14.8f)
                lineTo(17.2f, 9.6f)
            }
        }
    }

    val ChevronRight: ImageVector by lazy {
        duotoneIcon("TeilloChevronRight") {
            roundedStroke(width = 2.15f) {
                moveTo(9.6f, 6.8f)
                lineTo(14.8f, 12f)
                lineTo(9.6f, 17.2f)
            }
        }
    }

    val ChevronLeft: ImageVector by lazy {
        duotoneIcon("TeilloChevronLeft") {
            roundedStroke(width = 2.15f) {
                moveTo(14.4f, 6.8f)
                lineTo(9.2f, 12f)
                lineTo(14.4f, 17.2f)
            }
        }
    }

    val Share: ImageVector by lazy {
        duotoneIcon("TeilloShare") {
            // Soft tray base fill
            duotoneFill(alpha = 0.22f) {
                moveTo(5.5f, 11.5f)
                lineTo(18.5f, 11.5f)
                lineTo(18.5f, 18.2f)
                curveTo(18.5f, 19.2f, 17.7f, 20f, 16.7f, 20f)
                lineTo(7.3f, 20f)
                curveTo(6.3f, 20f, 5.5f, 19.2f, 5.5f, 18.2f)
                close()
            }
            // Tray outline
            roundedStroke {
                moveTo(5.5f, 12.2f)
                lineTo(5.5f, 18.2f)
                curveTo(5.5f, 19.2f, 6.3f, 20f, 7.3f, 20f)
                lineTo(16.7f, 20f)
                curveTo(17.7f, 20f, 18.5f, 19.2f, 18.5f, 18.2f)
                lineTo(18.5f, 12.2f)
            }
            // Upward share arrow
            roundedStroke(width = 2.0f) {
                moveTo(12f, 14.5f)
                lineTo(12f, 4.4f)
            }
            roundedStroke(width = 2.0f) {
                moveTo(8.3f, 8.1f)
                lineTo(12f, 4.4f)
                lineTo(15.7f, 8.1f)
            }
        }
    }

    val Trash: ImageVector by lazy {
        duotoneIcon("TeilloTrash") {
            duotoneFill(alpha = 0.26f) {
                moveTo(6.5f, 7.5f)
                lineTo(17.5f, 7.5f)
                lineTo(16.6f, 18.6f)
                curveTo(16.5f, 19.6f, 15.7f, 20.3f, 14.7f, 20.3f)
                lineTo(9.3f, 20.3f)
                curveTo(8.3f, 20.3f, 7.5f, 19.6f, 7.4f, 18.6f)
                close()
            }
            // Lid
            roundedStroke {
                moveTo(4.5f, 7.2f)
                lineTo(19.5f, 7.2f)
            }
            roundedStroke(width = 1.75f) {
                moveTo(9.2f, 7.2f)
                lineTo(9.2f, 5.1f)
                curveTo(9.2f, 4.4f, 9.8f, 3.8f, 10.5f, 3.8f)
                lineTo(13.5f, 3.8f)
                curveTo(14.2f, 3.8f, 14.8f, 4.4f, 14.8f, 5.1f)
                lineTo(14.8f, 7.2f)
            }
            // Basket outline
            roundedStroke {
                moveTo(6.5f, 7.5f)
                lineTo(7.4f, 18.6f)
                curveTo(7.5f, 19.6f, 8.3f, 20.3f, 9.3f, 20.3f)
                lineTo(14.7f, 20.3f)
                curveTo(15.7f, 20.3f, 16.5f, 19.6f, 16.6f, 18.6f)
                lineTo(17.5f, 7.5f)
            }
            roundedStroke(width = 1.65f) {
                moveTo(10.3f, 11.2f)
                lineTo(10.5f, 16.6f)
            }
            roundedStroke(width = 1.65f) {
                moveTo(13.7f, 11.2f)
                lineTo(13.5f, 16.6f)
            }
        }
    }

    val Undo: ImageVector by lazy {
        duotoneIcon("TeilloUndo") {
            roundedStroke(width = 2.0f) {
                moveTo(8.2f, 6.2f)
                lineTo(4.5f, 9.9f)
                lineTo(8.2f, 13.6f)
            }
            roundedStroke(width = 2.0f) {
                moveTo(4.8f, 9.9f)
                lineTo(14.2f, 9.9f)
                curveTo(17.1f, 9.9f, 19.5f, 12.1f, 19.5f, 14.9f)
                curveTo(19.5f, 17.7f, 17.1f, 19.8f, 14.2f, 19.8f)
                lineTo(11f, 19.8f)
            }
        }
    }

    val Edit: ImageVector by lazy {
        duotoneIcon("TeilloEdit") {
            duotoneFill(alpha = 0.25f) {
                moveTo(4.8f, 19.2f)
                lineTo(5.8f, 14.4f)
                lineTo(15.2f, 5f)
                lineTo(19f, 8.8f)
                lineTo(9.6f, 18.2f)
                close()
            }
            roundedStroke(width = 1.85f) {
                moveTo(4.8f, 19.2f)
                lineTo(5.8f, 14.4f)
                lineTo(15.2f, 5f)
                curveTo(15.9f, 4.3f, 17.1f, 4.3f, 17.8f, 5f)
                lineTo(19f, 6.2f)
                curveTo(19.7f, 6.9f, 19.7f, 8.1f, 19f, 8.8f)
                lineTo(9.6f, 18.2f)
                close()
            }
            roundedStroke(width = 1.65f) {
                moveTo(13.2f, 7f)
                lineTo(17f, 10.8f)
            }
        }
    }
}
