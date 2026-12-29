package com.example.ui.components

import android.app.ActivityManager
import android.content.Context
import android.os.Environment
import android.os.StatFs
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.LabFeature
import com.example.model.LauncherSettings
import com.example.model.hasFeature
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

private data class LiveTelemetrySnapshot(
    val usedRamMb: Long = 0L,
    val totalRamMb: Long = 0L,
    val freeStorageGb: Int = 0
)

@Composable
fun WallpaperAtmosphereOverlays(
    settings: LauncherSettings,
    drawerProgressProvider: () -> Float,
    modifier: Modifier = Modifier
) {
    val nightVeil = settings.hasFeature(LabFeature.WALL_NIGHT_OLED_OVERLAY)
    val warmTint = settings.hasFeature(LabFeature.WALL_WARM_AMBER_TINT)
    val coolTint = settings.hasFeature(LabFeature.WALL_COOL_NIGHT_TINT)
    val vignette = settings.hasFeature(LabFeature.WALL_MATTE_VIGNETTE)
    val bottomScrim = settings.hasFeature(LabFeature.WALL_DIM_HOTSEAT_BAND)
    val topScrim = settings.hasFeature(LabFeature.WALL_SUBTLE_TOP_STATUS_SCRIM)
    val drawerDeepDim = settings.hasFeature(LabFeature.ANIM_DRAWER_DIM_BEHIND)

    val warmColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.16f)
    val coolColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)

    Box(modifier = modifier.fillMaxSize()) {
        if (nightVeil) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.25f))
            )
        }
        if (warmTint) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(warmColor)
            )
        }
        if (coolTint) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(coolColor)
            )
        }
        if (vignette) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val radius = size.maxDimension * 0.72f
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.45f)),
                        center = center,
                        radius = radius
                    )
                )
            }
        }
        if (topScrim) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .align(Alignment.TopCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Black.copy(alpha = 0.42f), Color.Transparent)
                        )
                    )
            )
        }
        if (bottomScrim) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.48f))
                        )
                    )
            )
        }
        if (drawerDeepDim) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        alpha = drawerProgressProvider().coerceIn(0f, 1f) * 0.45f
                    }
                    .background(Color.Black)
            )
        }
    }
}

@Composable
fun HomeLiveHudBar(
    settings: LauncherSettings,
    currentPage: Int,
    totalPages: Int,
    modifier: Modifier = Modifier
) {
    val showRam = settings.hasFeature(LabFeature.HUD_SHOW_RAM_MONITOR_CHIP)
    val showStorage = settings.hasFeature(LabFeature.HUD_SHOW_STORAGE_PILL)
    val showPage = settings.hasFeature(LabFeature.HUD_SHOW_UPTIME_CHIP)
    val showHz = settings.hasFeature(LabFeature.HUD_SHOW_FPS_HZ_BADGE)

    if (!showRam && !showStorage && !showPage && !showHz) return

    val context = LocalContext.current
    val view = LocalView.current
    var snapshot by remember { mutableStateOf(LiveTelemetrySnapshot()) }

    LaunchedEffect(showRam, showStorage) {
        if (!showRam && !showStorage) return@LaunchedEffect
        while (true) {
            snapshot = withContext(Dispatchers.IO) {
                readTelemetrySnapshot(context, showRam, showStorage)
            }
            delay(5_000L)
        }
    }

    val refreshHz = remember(view, showHz) {
        if (showHz) runCatching { view.display?.refreshRate?.roundToInt() }.getOrNull() ?: 60 else 0
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 4.dp)
            .testTag("home_live_hud_bar"),
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.Start),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val isTransparent = settings.android17TransparencyEnabled
        if (showRam && snapshot.totalRamMb > 0L) {
            HudTelemetryChip(text = "RAM ${snapshot.usedRamMb}/${snapshot.totalRamMb} MB", transparent = isTransparent)
        }
        if (showStorage && snapshot.freeStorageGb > 0) {
            HudTelemetryChip(text = "${snapshot.freeStorageGb} GB free", transparent = isTransparent)
        }
        if (showPage) {
            HudTelemetryChip(text = "Page ${currentPage + 1}/$totalPages", transparent = isTransparent)
        }
        if (showHz && refreshHz > 0) {
            HudTelemetryChip(text = "${refreshHz} Hz", transparent = isTransparent)
        }
    }
}

@Composable
private fun HudTelemetryChip(text: String, transparent: Boolean) {
    Surface(
        shape = CircleShape,
        color = if (transparent) {
            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.84f)
        } else {
            MaterialTheme.colorScheme.secondaryContainer
        },
        tonalElevation = 3.dp
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold
            ),
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

private fun readTelemetrySnapshot(
    context: Context,
    readRam: Boolean,
    readStorage: Boolean
): LiveTelemetrySnapshot {
    var usedMb = 0L
    var totalMb = 0L
    var freeGb = 0
    if (readRam) {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        if (am != null) {
            val info = ActivityManager.MemoryInfo()
            am.getMemoryInfo(info)
            totalMb = info.totalMem / (1024L * 1024L)
            val availMb = info.availMem / (1024L * 1024L)
            usedMb = (totalMb - availMb).coerceAtLeast(0L)
        }
    }
    if (readStorage) {
        val stat = StatFs(Environment.getDataDirectory().path)
        freeGb = ((stat.availableBlocksLong * stat.blockSizeLong) / (1024L * 1024L * 1024L)).toInt()
    }
    return LiveTelemetrySnapshot(usedRamMb = usedMb, totalRamMb = totalMb, freeStorageGb = freeGb)
}
