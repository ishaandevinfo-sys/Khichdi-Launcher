package com.example.ui.screens

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.BuildConfig
import com.example.ui.theme.OutfitFontFamily
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

private enum class FlappyGamePhase {
    READY,
    PLAYING,
    GAME_OVER
}

private data class PipePair(
    var x: Float,
    val gapCenterY: Float,
    val gapHeight: Float,
    var scored: Boolean = false
)

@Composable
fun FlappyEasterEggDialog(
    hapticEnabled: Boolean,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val prefs = remember(context) {
        context.getSharedPreferences("khichadi_easter_egg", Context.MODE_PRIVATE)
    }

    var phase by remember { mutableStateOf(FlappyGamePhase.READY) }
    var score by remember { mutableIntStateOf(0) }
    var bestScore by remember { mutableIntStateOf(prefs.getInt("flappy_best_score", 0)) }
    var arenaSize by remember { mutableStateOf(IntSize.Zero) }

    // Physics state (in pixels)
    var birdY by remember { mutableFloatStateOf(0f) }
    var birdVelocity by remember { mutableFloatStateOf(0f) }
    var wingPhase by remember { mutableFloatStateOf(0f) }
    var groundScrollX by remember { mutableFloatStateOf(0f) }
    var cloudScrollX by remember { mutableFloatStateOf(0f) }
    var idleTime by remember { mutableFloatStateOf(0f) }
    var frameTick by remember { mutableLongStateOf(0L) }
    val pipes = remember { mutableStateListOf<PipePair>() }

    val birdRadiusPx = with(density) { 19.dp.toPx() }
    val pipeWidthPx = with(density) { 64.dp.toPx() }
    val groundHeightPx = with(density) { 78.dp.toPx() }
    val gravityPx = with(density) { 1680.dp.toPx() }
    val flapImpulsePx = with(density) { -545.dp.toPx() }
    val pipeSpeedPx = with(density) { 210.dp.toPx() }
    val pipeSpacingPx = with(density) { 245.dp.toPx() }
    val minGapPx = with(density) { 156.dp.toPx() }

    fun spawnPipe(startX: Float, playableHeight: Float, currentScore: Int): PipePair {
        val difficultyShrink = (currentScore * 1.4f).coerceAtMost(28f)
        val gapH = (with(density) { (192f - difficultyShrink).dp.toPx() })
            .coerceAtLeast(minGapPx)
            .coerceAtMost(playableHeight * 0.45f)
        val minCenter = gapH * 0.65f + with(density) { 36.dp.toPx() }
        val maxCenter = (playableHeight - gapH * 0.65f - with(density) { 36.dp.toPx() })
            .coerceAtLeast(minCenter + 1f)
        val centerY = minCenter + Random.nextFloat() * (maxCenter - minCenter)
        return PipePair(x = startX, gapCenterY = centerY, gapHeight = gapH, scored = false)
    }

    fun resetGame() {
        val h = arenaSize.height.toFloat().coerceAtLeast(400f)
        val playableH = (h - groundHeightPx).coerceAtLeast(240f)
        birdY = playableH * 0.44f
        birdVelocity = 0f
        pipes.clear()
        score = 0
        phase = FlappyGamePhase.READY
    }

    fun flap() {
        if (arenaSize.width <= 0 || arenaSize.height <= 0) return
        when (phase) {
            FlappyGamePhase.READY -> {
                val w = arenaSize.width.toFloat()
                val playableH = (arenaSize.height.toFloat() - groundHeightPx).coerceAtLeast(240f)
                pipes.clear()
                pipes.add(spawnPipe(w * 1.15f, playableH, 0))
                pipes.add(spawnPipe(w * 1.15f + pipeSpacingPx, playableH, 0))
                score = 0
                birdVelocity = flapImpulsePx
                phase = FlappyGamePhase.PLAYING
                if (hapticEnabled) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
            }
            FlappyGamePhase.PLAYING -> {
                birdVelocity = flapImpulsePx
                if (hapticEnabled) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
            }
            FlappyGamePhase.GAME_OVER -> Unit
        }
    }

    LaunchedEffect(arenaSize) {
        if (arenaSize.height > 0 && birdY == 0f) {
            resetGame()
        }
    }

    // Smooth frame-rate-independent 60/120Hz physics loop
    LaunchedEffect(phase, arenaSize) {
        if (arenaSize.width <= 0 || arenaSize.height <= 0) return@LaunchedEffect
        var lastNanos = 0L
        val w = arenaSize.width.toFloat()
        val playableH = (arenaSize.height.toFloat() - groundHeightPx).coerceAtLeast(240f)
        val birdX = (w * 0.28f).coerceIn(with(density) { 64.dp.toPx() }, w * 0.40f)

        while (phase != FlappyGamePhase.GAME_OVER) {
            withFrameNanos { frameNanos ->
                val dt = if (lastNanos == 0L) {
                    0.016f
                } else {
                    ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0.001f, 0.034f)
                }
                lastNanos = frameNanos
                frameTick = frameNanos

                if (phase == FlappyGamePhase.READY) {
                    idleTime += dt
                    wingPhase += dt * 10f
                    birdY = playableH * 0.44f + sin(idleTime * 4.2f) * with(density) { 10.dp.toPx() }
                    groundScrollX = (groundScrollX + pipeSpeedPx * 0.55f * dt) % with(density) { 48.dp.toPx() }
                    cloudScrollX = (cloudScrollX + pipeSpeedPx * 0.14f * dt) % w
                } else if (phase == FlappyGamePhase.PLAYING) {
                    wingPhase += dt * 16f
                    birdVelocity += gravityPx * dt
                    birdY += birdVelocity * dt

                    val speedBoost = pipeSpeedPx + (score * with(density) { 2.5f.dp.toPx() }).coerceAtMost(with(density) { 85.dp.toPx() })
                    groundScrollX = (groundScrollX + speedBoost * dt) % with(density) { 48.dp.toPx() }
                    cloudScrollX = (cloudScrollX + speedBoost * 0.16f * dt) % w

                    // Move pipes & check scoring
                    for (i in pipes.indices) {
                        val p = pipes[i]
                        p.x -= speedBoost * dt
                        if (!p.scored && p.x + pipeWidthPx / 2f < birdX) {
                            p.scored = true
                            score += 1
                            if (score > bestScore) {
                                bestScore = score
                                prefs.edit().putInt("flappy_best_score", bestScore).apply()
                            }
                        }
                    }

                    // Recycle offscreen pipes & spawn new ones seamlessly
                    if (pipes.isNotEmpty() && pipes.first().x + pipeWidthPx < -20f) {
                        pipes.removeAt(0)
                    }
                    val rightMostX = pipes.maxOfOrNull { it.x } ?: w
                    if (rightMostX < w + pipeSpacingPx * 0.5f) {
                        pipes.add(spawnPipe(rightMostX + pipeSpacingPx, playableH, score))
                    }

                    // Collision detection (with slight forgiving hitbox padding)
                    val hitRadius = birdRadiusPx * 0.80f
                    var collided = birdY + hitRadius >= playableH || birdY - hitRadius <= 0f
                    if (!collided) {
                        for (p in pipes) {
                            val withinX = (birdX + hitRadius > p.x) && (birdX - hitRadius < p.x + pipeWidthPx)
                            if (withinX) {
                                val topBottomY = p.gapCenterY - p.gapHeight / 2f
                                val bottomTopY = p.gapCenterY + p.gapHeight / 2f
                                if (birdY - hitRadius < topBottomY || birdY + hitRadius > bottomTopY) {
                                    collided = true
                                    break
                                }
                            }
                        }
                    }
                    if (collided) {
                        birdY = birdY.coerceIn(hitRadius, playableH - hitRadius)
                        phase = FlappyGamePhase.GAME_OVER
                        if (hapticEnabled) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                    }
                }
            }
        }
    }

    val skyTopColor = MaterialTheme.colorScheme.primaryContainer
    val skyBottomColor = MaterialTheme.colorScheme.surfaceContainerLow
    val pipeColor = MaterialTheme.colorScheme.primary
    val pipeRimColor = MaterialTheme.colorScheme.inversePrimary
    val groundColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val groundStripeColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
    val birdBodyColor = MaterialTheme.colorScheme.tertiary
    val birdWingColor = MaterialTheme.colorScheme.onTertiary
    val birdBeakColor = MaterialTheme.colorScheme.error

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        BackHandler { onDismiss() }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(skyBottomColor)
                .onSizeChanged { arenaSize = it }
                .pointerInput(Unit) {
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false)
                        flap()
                    }
                }
                .testTag("flappy_easter_egg_screen")
        ) {
            // Game Canvas
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Reference frameTick to keep draw phase reactive to physics frames
                val _tick = frameTick
                val w = size.width
                val h = size.height
                val playableH = (h - groundHeightPx).coerceAtLeast(200f)

                // Sky gradient
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(skyTopColor, skyBottomColor)
                    ),
                    size = Size(w, playableH)
                )

                // Soft parallax clouds
                val cloudColor = Color.White.copy(alpha = 0.36f)
                for (i in 0..3) {
                    val cx = ((i * (w * 0.38f) - cloudScrollX) % (w + 180f)).let {
                        if (it < -120f) it + w + 180f else it
                    }
                    val cy = playableH * (0.16f + (i % 2) * 0.12f)
                    drawCircle(color = cloudColor, radius = 26.dp.toPx(), center = Offset(cx, cy))
                    drawCircle(color = cloudColor, radius = 34.dp.toPx(), center = Offset(cx + 26.dp.toPx(), cy - 6.dp.toPx()))
                    drawCircle(color = cloudColor, radius = 24.dp.toPx(), center = Offset(cx + 52.dp.toPx(), cy + 2.dp.toPx()))
                }

                // Pipes with rounded M3 caps
                val capExtra = 5.dp.toPx()
                val capH = 22.dp.toPx()
                for (p in pipes) {
                    val topH = (p.gapCenterY - p.gapHeight / 2f).coerceAtLeast(0f)
                    val bottomY = (p.gapCenterY + p.gapHeight / 2f).coerceAtMost(playableH)
                    val bottomH = (playableH - bottomY).coerceAtLeast(0f)

                    if (topH > 0f) {
                        drawRoundRect(
                            color = pipeColor,
                            topLeft = Offset(p.x, -12f),
                            size = Size(pipeWidthPx, topH + 12f),
                            cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx())
                        )
                        drawRoundRect(
                            color = pipeRimColor,
                            topLeft = Offset(p.x - capExtra, (topH - capH).coerceAtLeast(0f)),
                            size = Size(pipeWidthPx + capExtra * 2f, capH),
                            cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
                        )
                    }

                    if (bottomH > 0f) {
                        drawRoundRect(
                            color = pipeColor,
                            topLeft = Offset(p.x, bottomY),
                            size = Size(pipeWidthPx, bottomH + 12f),
                            cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx())
                        )
                        drawRoundRect(
                            color = pipeRimColor,
                            topLeft = Offset(p.x - capExtra, bottomY),
                            size = Size(pipeWidthPx + capExtra * 2f, capH.coerceAtMost(bottomH)),
                            cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
                        )
                    }
                }

                // Scrolling ground band
                drawRect(
                    color = groundColor,
                    topLeft = Offset(0f, playableH),
                    size = Size(w, h - playableH)
                )
                drawRect(
                    color = pipeColor.copy(alpha = 0.72f),
                    topLeft = Offset(0f, playableH),
                    size = Size(w, 6.dp.toPx())
                )
                val stripeStep = 48.dp.toPx()
                var sx = -groundScrollX
                while (sx < w + stripeStep) {
                    drawRoundRect(
                        color = groundStripeColor,
                        topLeft = Offset(sx, playableH + 14.dp.toPx()),
                        size = Size(22.dp.toPx(), 10.dp.toPx()),
                        cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
                    )
                    sx += stripeStep
                }

                // Bird character rotated with velocity
                val birdX = (w * 0.28f).coerceIn(64.dp.toPx(), w * 0.40f)
                val tiltDeg = ((birdVelocity / flapImpulsePx.let { -it }) * 34f).coerceIn(-28f, 65f)
                val wingOffset = sin(wingPhase) * 4.dp.toPx()

                rotate(degrees = tiltDeg, pivot = Offset(birdX, birdY)) {
                    // Body
                    drawCircle(
                        color = birdBodyColor,
                        radius = birdRadiusPx,
                        center = Offset(birdX, birdY)
                    )
                    // Wing
                    drawRoundRect(
                        color = birdWingColor.copy(alpha = 0.90f),
                        topLeft = Offset(birdX - birdRadiusPx * 0.75f, birdY - 4.dp.toPx() + wingOffset),
                        size = Size(birdRadiusPx * 0.95f, birdRadiusPx * 0.58f),
                        cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                    )
                    // Eye
                    drawCircle(
                        color = Color.White,
                        radius = birdRadiusPx * 0.30f,
                        center = Offset(birdX + birdRadiusPx * 0.36f, birdY - birdRadiusPx * 0.24f)
                    )
                    drawCircle(
                        color = Color(0xFF1A1C1E),
                        radius = birdRadiusPx * 0.14f,
                        center = Offset(birdX + birdRadiusPx * 0.44f, birdY - birdRadiusPx * 0.24f)
                    )
                    // Beak
                    val beakPath = Path().apply {
                        moveTo(birdX + birdRadiusPx * 0.80f, birdY - 3.dp.toPx())
                        lineTo(birdX + birdRadiusPx * 1.42f, birdY + 3.dp.toPx())
                        lineTo(birdX + birdRadiusPx * 0.78f, birdY + 8.dp.toPx())
                        close()
                    }
                    drawPath(path = beakPath, color = birdBeakColor)
                }
            }

            // Top HUD bar (Safe Area respected)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.92f),
                    tonalElevation = 4.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = "Best score",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Best $bestScore · v${BuildConfig.VERSION_NAME}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .background(
                            color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.92f),
                            shape = CircleShape
                        )
                        .testTag("flappy_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close mini-game",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // Live Score Display
            Text(
                text = score.toString(),
                style = MaterialTheme.typography.displayLarge.copy(
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 56.sp
                ),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top))
                    .padding(top = 68.dp)
                    .testTag("flappy_score_text")
            )

            // Ready Prompt
            AnimatedVisibility(
                visible = phase == FlappyGamePhase.READY,
                enter = fadeIn() + scaleIn(initialScale = 0.9f),
                exit = fadeOut() + scaleOut(targetScale = 0.9f),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom))
                    .padding(bottom = 112.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.95f),
                    tonalElevation = 6.dp,
                    shadowElevation = 8.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Tap anywhere to fly!",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Game Over Card
            AnimatedVisibility(
                visible = phase == FlappyGamePhase.GAME_OVER,
                enter = fadeIn() + scaleIn(initialScale = 0.9f),
                exit = fadeOut() + scaleOut(targetScale = 0.9f),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 24.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    tonalElevation = 8.dp,
                    shadowElevation = 14.dp,
                    modifier = Modifier
                        .widthIn(max = 320.dp)
                        .fillMaxWidth()
                        .testTag("flappy_game_over_card")
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Flight Complete!",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "SCORE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "$score",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "BEST",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "$bestScore",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        FilledTonalButton(
                            onClick = { resetGame() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("flappy_play_again_button")
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Play Again")
                        }
                        TextButton(
                            onClick = onDismiss,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Back to About", textAlign = TextAlign.Center)
                        }
                    }
                }
            }
        }
    }
}
