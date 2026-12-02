package dev.monu.nullbloat.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.monu.nullbloat.ui.theme.NothingRed
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val RingOrder = listOf(
    0 to 1, 0 to 2, 0 to 3, 0 to 4, 0 to 5,
    1 to 6, 2 to 6, 3 to 6, 4 to 6, 5 to 6,
    6 to 5, 6 to 4, 6 to 3, 6 to 2, 6 to 1,
    5 to 0, 4 to 0, 3 to 0, 2 to 0, 1 to 0
)

private val SlashOrder = listOf(
    0 to 6, 1 to 5, 2 to 4, 3 to 3, 4 to 2, 5 to 1, 6 to 0
)

private val RingIndexMap: Map<Pair<Int, Int>, Int> =
    RingOrder.withIndex().associate { (idx, pos) -> pos to idx }

private val SlashIndexMap: Map<Pair<Int, Int>, Int> =
    SlashOrder.withIndex().associate { (idx, pos) -> pos to idx }

@Composable
fun NullBloatSplash(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ringProgress = remember { Animatable(0f) }
    val slashProgress = remember { Animatable(0f) }
    val textProgress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        delay(120)
        val ringJob = launch {
            ringProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 720, easing = LinearEasing)
            )
        }
        delay(480)
        val slashJob = launch {
            slashProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 460, easing = FastOutSlowInEasing)
            )
        }
        delay(320)
        val textJob = launch {
            textProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing)
            )
        }
        ringJob.join()
        slashJob.join()
        textJob.join()
        delay(550)
        onFinished()
    }

    val splashBg = Color(0xFF000000)
    val dimPad = Color(0xFF1E1E22)
    val gridDot = Color(0xFF161619)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(splashBg)
            .dotMatrixBackground(dotColor = gridDot, spacing = 18.dp, dotRadius = 0.85.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onFinished
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(28.dp)
        ) {
            Canvas(modifier = Modifier.size(140.dp)) {
                val pitch = size.minDimension / 7f
                val maxR = pitch * 0.36f
                val dimR = maxR * 0.66f
                val cx0 = size.width / 2f
                val cy0 = size.height / 2f

                val rProg = ringProgress.value
                val sProg = slashProgress.value

                for (row in 0 until 7) {
                    for (col in 0 until 7) {
                        val cx = cx0 + (col - 3) * pitch
                        val cy = cy0 + (row - 3) * pitch
                        val center = Offset(cx, cy)

                        val key = row to col
                        val ringIdx = RingIndexMap[key]
                        val slashIdx = SlashIndexMap[key]

                        when {
                            slashIdx != null -> {
                                drawCircle(color = dimPad, radius = dimR, center = center)
                                val start = slashIdx.toFloat() / SlashOrder.size * 0.82f
                                val local = ((sProg - start) / 0.18f).coerceIn(0f, 1f)
                                if (local > 0f) {
                                    val r = dimR + (maxR - dimR) * local
                                    drawCircle(
                                        color = NothingRed.copy(alpha = local),
                                        radius = r,
                                        center = center
                                    )
                                }
                            }
                            ringIdx != null -> {
                                drawCircle(color = dimPad, radius = dimR, center = center)
                                val start = ringIdx.toFloat() / RingOrder.size * 0.85f
                                val local = ((rProg - start) / 0.15f).coerceIn(0f, 1f)
                                if (local > 0f) {
                                    val r = dimR + (maxR - dimR) * local
                                    drawCircle(
                                        color = Color.White.copy(alpha = local),
                                        radius = r,
                                        center = center
                                    )
                                }
                            }
                            else -> {
                                drawCircle(color = dimPad, radius = dimR, center = center)
                            }
                        }
                    }
                }
            }

            val tProg = textProgress.value
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.graphicsLayer {
                    alpha = tProg
                    translationY = (1f - tProg) * 18f
                }
            ) {
                Text(
                    text = "NULLBLOAT",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 5.sp
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StatusDot(color = NothingRed, size = 5.dp)
                    Text(
                        text = "OS // TELEMETRY",
                        color = Color(0xFF94949C),
                        fontSize = 10.5.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 2.2.sp
                    )
                }
            }
        }
    }
}
