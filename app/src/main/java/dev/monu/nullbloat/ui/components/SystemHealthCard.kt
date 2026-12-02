package dev.monu.nullbloat.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.monu.nullbloat.model.SystemHealth
import dev.monu.nullbloat.ui.theme.LocalAppColors
import java.util.Locale

@Composable
fun SystemHealthCard(
    health: SystemHealth,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    val usedGb = (health.usedRamMb / 1024f).coerceAtLeast(0f)
    val totalGb = (health.totalRamMb / 1024f).coerceAtLeast(0f)
    val freeGb = (health.freeRamMb / 1024f).coerceAtLeast(0f)
    val targetProgress = if (health.totalRamMb > 0f) {
        (health.usedRamMb / health.totalRamMb).coerceIn(0f, 1f)
    } else {
        0f
    }
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 350),
        label = "ramProgress"
    )
    val pct = (targetProgress * 100).toInt()
    val isHighLoad = pct >= 85

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(colors.surface)
            .border(1.dp, colors.border, RoundedCornerShape(24.dp))
            .dotMatrixBackground(dotColor = colors.dotGrid.copy(alpha = 0.55f))
            .padding(18.dp)
            .semantics(mergeDescendants = true) {}
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            // Header Row: Nothing OS Hardware Label + Load Capsule
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatusDot(
                        color = if (isHighLoad) colors.signalRed else colors.safeText,
                        size = 7.dp
                    )
                    Text(
                        text = "MEMORY // RAM",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.6.sp,
                        color = colors.textSecondary
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (isHighLoad) colors.signalRedSubtle else colors.surfaceElevated)
                        .border(
                            width = 1.dp,
                            color = if (isHighLoad) colors.signalRed.copy(alpha = 0.45f) else colors.border,
                            shape = CircleShape
                        )
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "$pct% LOAD",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        color = if (isHighLoad) colors.signalRedText else colors.textPrimary
                    )
                }
            }

            // Hero Numeric Readout
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = String.format(Locale.US, "%.1f", usedGb),
                        fontSize = 36.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                        letterSpacing = (-1).sp,
                        lineHeight = 38.sp
                    )
                    Text(
                        text = String.format(Locale.US, "GB / %.1f GB", totalGb),
                        fontSize = 13.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Medium,
                        color = colors.textSecondary,
                        modifier = Modifier.padding(bottom = 5.dp)
                    )
                }

                if (health.foregroundAppName.isNotBlank() && health.foregroundAppName != "None") {
                    Text(
                        text = "FG: ${health.foregroundAppName}",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        color = colors.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .widthIn(max = 140.dp)
                            .padding(bottom = 5.dp)
                    )
                }
            }

            // Dot-Matrix Segmented Gauge
            DotMatrixGauge(
                progress = animatedProgress,
                rows = 2,
                columns = 26,
                warningThreshold = 0.78f,
                activeColor = colors.accentPrimary,
                alertColor = colors.signalRed,
                inactiveColor = colors.surfaceElevated
            )

            DottedDivider(color = colors.border)

            // Bottom Telemetry Metrics
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TelemetryCell(
                    dotColor = colors.accentPrimary,
                    label = "USED",
                    value = String.format(Locale.US, "%.1f GB", usedGb),
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(26.dp)
                        .background(colors.border)
                )
                TelemetryCell(
                    dotColor = colors.safeText,
                    label = "FREE",
                    value = String.format(Locale.US, "%.1f GB", freeGb),
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(26.dp)
                        .background(colors.border)
                )
                TelemetryCell(
                    dotColor = colors.signalRed,
                    label = "PROCS",
                    value = if (health.runningProcessesCount > 0) "${health.runningProcessesCount}" else "--",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun TelemetryCell(
    dotColor: Color,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    Column(
        modifier = modifier.padding(horizontal = 8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            StatusDot(color = dotColor, size = 5.dp)
            Text(
                text = label,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Medium,
                letterSpacing = 1.sp,
                color = colors.textMuted,
                maxLines = 1
            )
        }
        Text(
            text = value,
            fontSize = 13.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary,
            maxLines = 1
        )
    }
}
