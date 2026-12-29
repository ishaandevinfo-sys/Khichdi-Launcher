package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

private data class SnowflakeSpec(
    val xFraction: Float,
    val initialYFraction: Float,
    val radiusDp: Float,
    val speedFractionPerSec: Float,
    val swayAmplitudeDp: Float,
    val swayFrequencyHz: Float,
    val phaseOffset: Float,
    val baseAlpha: Float,
    val hasSoftHalo: Boolean
)

/**
 * Lightweight, zero-allocation launcher-scoped Christmas falling snow overlay.
 * Renders multi-depth snowflakes gently drifting from the top across every launcher UI element
 * without intercepting any touch or gesture events.
 */
@Composable
fun ChristmasSnowOverlay(
    enabled: Boolean,
    modifier: Modifier = Modifier,
    flakeCount: Int = 52
) {
    if (!enabled) return

    val flakes = remember(flakeCount) {
        val rng = Random(20261225)
        List(flakeCount) { index ->
            val depthLayer = index % 3 // 0 = far/tiny, 1 = mid, 2 = near/bokeh
            SnowflakeSpec(
                xFraction = rng.nextFloat(),
                initialYFraction = rng.nextFloat(),
                radiusDp = when (depthLayer) {
                    0 -> 1.1f + rng.nextFloat() * 0.9f
                    1 -> 2.0f + rng.nextFloat() * 1.1f
                    else -> 3.0f + rng.nextFloat() * 1.6f
                },
                speedFractionPerSec = when (depthLayer) {
                    0 -> 0.042f + rng.nextFloat() * 0.025f
                    1 -> 0.068f + rng.nextFloat() * 0.035f
                    else -> 0.095f + rng.nextFloat() * 0.045f
                },
                swayAmplitudeDp = when (depthLayer) {
                    0 -> 6f + rng.nextFloat() * 6f
                    1 -> 12f + rng.nextFloat() * 10f
                    else -> 18f + rng.nextFloat() * 14f
                },
                swayFrequencyHz = 0.16f + rng.nextFloat() * 0.24f,
                phaseOffset = rng.nextFloat() * (2f * PI.toFloat()),
                baseAlpha = when (depthLayer) {
                    0 -> 0.36f + rng.nextFloat() * 0.22f
                    1 -> 0.56f + rng.nextFloat() * 0.24f
                    else -> 0.68f + rng.nextFloat() * 0.24f
                },
                hasSoftHalo = depthLayer == 2
            )
        }
    }

    var elapsedSeconds by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(enabled) {
        var lastFrameNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastFrameNanos != 0L) {
                    val deltaSec = ((frameNanos - lastFrameNanos) / 1_000_000_000f)
                        .coerceIn(0f, 0.05f)
                    elapsedSeconds += deltaSec
                }
                lastFrameNanos = frameNanos
            }
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        val t = elapsedSeconds
        for (i in flakes.indices) {
            val f = flakes[i]
            val yFrac = (f.initialYFraction + t * f.speedFractionPerSec) % 1.08f - 0.04f
            val swayPx = sin(t * f.swayFrequencyHz * 2f * PI.toFloat() + f.phaseOffset) * f.swayAmplitudeDp.dp.toPx()
            val x = ((f.xFraction * w + swayPx) % w + w) % w
            val y = yFrac * h

            val edgeFade = when {
                yFrac < 0.06f -> ((yFrac + 0.04f) / 0.10f).coerceIn(0f, 1f)
                yFrac > 0.88f -> ((1.04f - yFrac) / 0.16f).coerceIn(0f, 1f)
                else -> 1f
            }
            val alpha = (f.baseAlpha * edgeFade).coerceIn(0f, 1f)
            if (alpha <= 0.01f) continue

            val radiusPx = f.radiusDp.dp.toPx()
            val center = Offset(x, y)

            if (f.hasSoftHalo) {
                drawCircle(
                    color = Color(0xFFEAF4FF).copy(alpha = alpha * 0.28f),
                    radius = radiusPx * 2.15f,
                    center = center
                )
            }
            drawCircle(
                color = Color.White.copy(alpha = alpha),
                radius = radiusPx,
                center = center
            )
        }
    }
}
