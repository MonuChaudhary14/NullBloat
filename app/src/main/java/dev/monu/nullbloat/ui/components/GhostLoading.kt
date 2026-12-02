package dev.monu.nullbloat.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.monu.nullbloat.ui.theme.LocalAppColors

private val GhostCardShape = RoundedCornerShape(20.dp)
private val GhostHeroShape = RoundedCornerShape(24.dp)
private val GhostIconShape = RoundedCornerShape(14.dp)
private val GhostRamShape = RoundedCornerShape(10.dp)
private val GhostReadoutShape = RoundedCornerShape(8.dp)
private val GhostBarShape = RoundedCornerShape(4.dp)

@Composable
fun rememberGhostPulseAlphaState(): State<Float> {
    val transition = rememberInfiniteTransition(label = "ghostPulse")
    return transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ghostAlpha"
    )
}

@Composable
fun GhostSystemHealthCard(
    pulseAlphaState: State<Float>,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    val blockColor = colors.surfaceElevated

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.surface, GhostHeroShape)
            .border(1.dp, colors.border, GhostHeroShape)
            .dotMatrixBackground(dotColor = colors.dotGrid.copy(alpha = 0.45f))
            .padding(18.dp)
    ) {
        Column(
            modifier = Modifier.graphicsLayer { alpha = pulseAlphaState.value },
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GhostBlock(width = 7.dp, height = 7.dp, shape = CircleShape, color = blockColor)
                    GhostBlock(width = 96.dp, height = 11.dp, shape = CircleShape, color = blockColor)
                }
                GhostBlock(width = 68.dp, height = 22.dp, shape = CircleShape, color = blockColor)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                GhostBlock(
                    width = 148.dp,
                    height = 34.dp,
                    shape = GhostReadoutShape,
                    color = blockColor
                )
                GhostBlock(
                    width = 72.dp,
                    height = 12.dp,
                    shape = CircleShape,
                    color = blockColor
                )
            }

            DotMatrixGauge(
                progress = 0f,
                rows = 2,
                columns = 26,
                inactiveColor = blockColor
            )

            DottedDivider(color = colors.border)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(3) { index ->
                    if (index > 0) {
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(26.dp)
                                .background(colors.border)
                        )
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        GhostBlock(width = 44.dp, height = 9.dp, shape = CircleShape, color = blockColor)
                        GhostBlock(width = 56.dp, height = 13.dp, shape = GhostBarShape, color = blockColor)
                    }
                }
            }
        }
    }
}

@Composable
fun GhostAppItemCard(
    titleWidthFraction: Float,
    showRamBadge: Boolean,
    pulseAlphaState: State<Float>,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    val blockColor = colors.surfaceElevated

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.surface, GhostCardShape)
            .border(1.dp, colors.border, GhostCardShape)
            .padding(horizontal = 14.dp, vertical = 13.dp)
    ) {
        Column(
            modifier = Modifier.graphicsLayer { alpha = pulseAlphaState.value },
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(blockColor, GhostIconShape)
                        .border(1.dp, colors.border, GhostIconShape)
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(titleWidthFraction)
                            .height(14.dp)
                            .clip(GhostBarShape)
                            .background(blockColor)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth((titleWidthFraction + 0.22f).coerceAtMost(0.92f))
                            .height(10.dp)
                            .clip(GhostBarShape)
                            .background(blockColor)
                    )
                }

                if (showRamBadge) {
                    GhostBlock(
                        width = 54.dp,
                        height = 24.dp,
                        shape = GhostRamShape,
                        color = blockColor
                    )
                }
            }

            DottedDivider(color = colors.border)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    GhostBlock(width = 5.dp, height = 5.dp, shape = CircleShape, color = blockColor)
                    GhostBlock(width = 76.dp, height = 10.dp, shape = CircleShape, color = blockColor)
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    GhostBlock(width = 66.dp, height = 32.dp, shape = CircleShape, color = blockColor)
                    GhostBlock(width = 70.dp, height = 32.dp, shape = CircleShape, color = blockColor)
                }
            }
        }
    }
}

@Composable
private fun GhostBlock(
    width: Dp,
    height: Dp,
    shape: Shape,
    color: Color
) {
    Box(
        modifier = Modifier
            .width(width)
            .height(height)
            .background(color, shape)
    )
}
