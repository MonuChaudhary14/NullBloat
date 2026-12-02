package dev.monu.nullbloat.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.monu.nullbloat.ui.theme.LocalAppColors
import kotlin.math.roundToInt

/**
 * Subtle Nothing OS micro-dot matrix backdrop for hardware telemetry widgets.
 * Caches dot geometry per size/density via drawWithCache.
 */
fun Modifier.dotMatrixBackground(
    dotColor: Color,
    spacing: Dp = 14.dp,
    dotRadius: Dp = 0.85.dp
): Modifier = this.drawWithCache {
    val stepPx = spacing.toPx()
    val radiusPx = dotRadius.toPx()
    val w = size.width
    val h = size.height
    val points = if (stepPx > 0f) {
        buildList {
            var y = stepPx * 0.7f
            while (y < h) {
                var x = stepPx * 0.7f
                while (x < w) {
                    add(Offset(x, y))
                    x += stepPx
                }
                y += stepPx
            }
        }
    } else {
        emptyList()
    }

    onDrawBehind {
        for (i in points.indices) {
            drawCircle(
                color = dotColor,
                radius = radiusPx,
                center = points[i]
            )
        }
    }
}

/**
 * Crisp horizontal dotted hairline divider rendered in a single GPU draw call.
 */
@Composable
fun DottedDivider(
    modifier: Modifier = Modifier,
    color: Color = LocalAppColors.current.border,
    dotDiameter: Dp = 1.5.dp,
    gap: Dp = 4.dp
) {
    Spacer(
        modifier = modifier
            .fillMaxWidth()
            .height(dotDiameter)
            .clearAndSetSemantics { }
            .drawWithCache {
                val strokeWidth = dotDiameter.toPx()
                val step = strokeWidth + gap.toPx()
                val cy = size.height / 2f
                val effect = PathEffect.dashPathEffect(floatArrayOf(0f, step), 0f)
                val start = Offset(strokeWidth / 2f, cy)
                val end = Offset((size.width - strokeWidth / 2f).coerceAtLeast(strokeWidth / 2f), cy)
                onDrawBehind {
                    drawLine(
                        color = color,
                        start = start,
                        end = end,
                        strokeWidth = strokeWidth,
                        cap = StrokeCap.Round,
                        pathEffect = effect
                    )
                }
            }
    )
}

/**
 * Authentic Nothing OS dot-matrix segmented gauge.
 * Lights columns proportionally to [progress] (0f..1f), highlighting load above [warningThreshold]
 * in [alertColor].
 */
@Composable
fun DotMatrixGauge(
    progress: Float,
    modifier: Modifier = Modifier,
    rows: Int = 2,
    columns: Int = 26,
    warningThreshold: Float = 0.75f,
    activeColor: Color = LocalAppColors.current.accentPrimary,
    alertColor: Color = LocalAppColors.current.signalRed,
    inactiveColor: Color = LocalAppColors.current.surfaceElevated
) {
    val clamped = progress.coerceIn(0f, 1f)
    val litColumns = (clamped * columns).roundToInt().coerceIn(0, columns)
    val warningStartCol = (warningThreshold * columns).roundToInt()

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(if (rows == 2) 16.dp else (rows * 8).dp)
            .clearAndSetSemantics { }
    ) {
        if (columns <= 0 || rows <= 0) return@Canvas
        val colPitch = size.width / columns
        val rowPitch = size.height / rows
        val radius = (minOf(colPitch, rowPitch) * 0.34f).coerceAtLeast(1.8.dp.toPx())

        for (c in 0 until columns) {
            val isLit = c < litColumns
            val dotColor = when {
                !isLit -> inactiveColor
                c >= warningStartCol -> alertColor
                else -> activeColor
            }
            val cx = (c + 0.5f) * colPitch
            for (r in 0 until rows) {
                val cy = (r + 0.5f) * rowPitch
                drawCircle(
                    color = dotColor,
                    radius = radius,
                    center = Offset(cx, cy)
                )
            }
        }
    }
}

/**
 * Small circular status LED dot used across headers, pills, and live badges.
 */
@Composable
fun StatusDot(
    color: Color,
    size: Dp = 6.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(color)
    )
}
