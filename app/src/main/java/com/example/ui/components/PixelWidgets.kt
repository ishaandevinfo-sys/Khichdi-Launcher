package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Environment
import android.os.StatFs
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.CenterFocusWeak
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.LabFeature
import com.example.model.LauncherSettings
import com.example.model.SearchBarStyle
import com.example.model.WidgetType
import com.example.model.hasFeature
import com.example.ui.theme.OutfitFontFamily
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class DeviceVitals(
    val batteryPercent: Int,
    val isCharging: Boolean,
    val usedGb: Int,
    val totalGb: Int,
    val batteryTempC: Float = 0f
)

@Composable
fun rememberDeviceVitals(): DeviceVitals {
    val context = LocalContext.current
    var vitals by remember { mutableStateOf(DeviceVitals(85, false, 0, 64, 0f)) }
    LaunchedEffect(Unit) {
        while (true) {
            val next = withContext(Dispatchers.IO) { readDeviceVitals(context) }
            if (next != vitals) {
                vitals = next
            }
            delay(15_000L)
        }
    }
    return vitals
}

private fun readDeviceVitals(context: Context): DeviceVitals {
    val bm = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
    val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
    val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
    val pct = if (level >= 0 && scale > 0) (level * 100 / scale) else (bm?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY) ?: 85)
    val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
    val charging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
    val tempTenths = intent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0
    val tempC = if (tempTenths > 0) tempTenths / 10f else 0f

    val stat = StatFs(Environment.getDataDirectory().path)
    val totalGb = ((stat.blockCountLong * stat.blockSizeLong) / (1024L * 1024L * 1024L)).toInt().coerceAtLeast(1)
    val freeGb = ((stat.availableBlocksLong * stat.blockSizeLong) / (1024L * 1024L * 1024L)).toInt()
    val usedGb = (totalGb - freeGb).coerceAtLeast(0)

    return DeviceVitals(pct.coerceIn(0, 100), charging, usedGb, totalGb, tempC)
}

@Composable
fun GoogleGLogo(
    size: Dp = 22.dp,
    monochromeTint: Color? = null,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val strokeWidth = this.size.minDimension * 0.22f
        val pad = strokeWidth / 2f
        val arcSize = Size(this.size.width - strokeWidth, this.size.height - strokeWidth)
        val topLeft = Offset(pad, pad)

        val blue = monochromeTint ?: Color(0xFF4285F4)
        val red = monochromeTint ?: Color(0xFFEA4335)
        val yellow = monochromeTint ?: Color(0xFFFBBC05)
        val green = monochromeTint ?: Color(0xFF34A853)

        // Red top-left arc
        drawArc(
            color = red,
            startAngle = 212f,
            sweepAngle = 108f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
        )
        // Yellow left arc
        drawArc(
            color = yellow,
            startAngle = 148f,
            sweepAngle = 66f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
        )
        // Green bottom arc
        drawArc(
            color = green,
            startAngle = 42f,
            sweepAngle = 108f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
        )
        // Blue right-bottom arc
        drawArc(
            color = blue,
            startAngle = -6f,
            sweepAngle = 52f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
        )
        // Horizontal G crossbar
        val cy = this.size.height / 2f
        drawLine(
            color = blue,
            start = Offset(this.size.width * 0.50f, cy),
            end = Offset(this.size.width - pad * 0.65f, cy),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Butt
        )
    }
}

@Composable
fun AtAGlanceHeader(
    showBattery: Boolean,
    customGreeting: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    compactInline: Boolean = false,
    settings: LauncherSettings? = null
) {
    val vitals = rememberDeviceVitals()
    val showSeconds = settings?.hasFeature(LabFeature.HUD_SHOW_SECONDS_CLOCK) == true
    val show24h = settings?.hasFeature(LabFeature.HUD_SHOW_24H_FORMAT) == true
    val showDayProgress = settings?.hasFeature(LabFeature.HUD_SHOW_DAY_PROGRESS) == true
    val showBattTemp = settings?.hasFeature(LabFeature.HUD_SHOW_BATTERY_TEMP_VOLT) == true
    val centerGlance = settings?.hasFeature(LabFeature.HUD_CENTER_AT_A_GLANCE) == true
    val pillGlance = settings?.hasFeature(LabFeature.HUD_PILL_AT_A_GLANCE) == true
    val noShadow = settings?.hasFeature(LabFeature.HOME_HIDE_STATUS_BAR_SHADOW) == true

    var now by remember { mutableStateOf(Date()) }
    LaunchedEffect(showSeconds) {
        while (true) {
            now = Date()
            delay(if (showSeconds) 1_000L else 30_000L)
        }
    }

    val dateFormatted = remember(now, showSeconds, show24h) {
        val pattern = when {
            showSeconds -> "EEE, d MMM · HH:mm:ss"
            show24h -> "EEE, d MMM · HH:mm"
            else -> "EEE, d MMM"
        }
        SimpleDateFormat(pattern, Locale.getDefault()).format(now)
    }
    val dayProgressPct = remember(now, showDayProgress) {
        if (!showDayProgress) 0 else {
            val cal = Calendar.getInstance().apply { time = now }
            val mins = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
            ((mins * 100) / 1440).coerceIn(0, 100)
        }
    }
    val textShadow = remember(noShadow) {
        if (noShadow) null else Shadow(
            color = Color.Black.copy(alpha = 0.48f),
            offset = Offset(0f, 2f),
            blurRadius = 6f
        )
    }

    val containerMod = modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(18.dp))
        .then(
            if (pillGlance) {
                val pillColor = if (settings?.android17TransparencyEnabled == false) {
                    MaterialTheme.colorScheme.surfaceContainerLow
                } else {
                    MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.62f)
                }
                val borderColor = if (settings?.android17TransparencyEnabled == false) {
                    MaterialTheme.colorScheme.outlineVariant
                } else {
                    Color.White.copy(alpha = 0.24f)
                }
                Modifier
                    .background(pillColor, RoundedCornerShape(18.dp))
                    .border(0.8.dp, borderColor, RoundedCornerShape(18.dp))
            } else Modifier
        )
        .clickable(onClick = onClick)
        .padding(
            horizontal = if (pillGlance) 14.dp else 4.dp,
            vertical = if (compactInline) 4.dp else if (pillGlance) 10.dp else 6.dp
        )
        .testTag("at_a_glance_header")

    val hasTemp = showBattTemp && vitals.batteryTempC > 0f
    val batteryLabel = if (hasTemp) {
        "${vitals.batteryPercent}% · ${String.format(Locale.US, "%.1f°C", vitals.batteryTempC)}"
    } else {
        "${vitals.batteryPercent}%"
    }

    if (compactInline) {
        Row(
            modifier = containerMod,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = if (centerGlance) {
                Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
            } else {
                Arrangement.spacedBy(10.dp)
            }
        ) {
            Text(
                text = dateFormatted,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 17.sp,
                    shadow = textShadow
                ),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (customGreeting.isNotBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WbSunny,
                        contentDescription = "Weather",
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = customGreeting,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.Medium,
                            shadow = textShadow
                        ),
                        color = Color.White.copy(alpha = 0.94f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (showDayProgress) {
                Text(
                    text = "$dayProgressPct% day",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = FontWeight.Medium,
                        shadow = textShadow
                    ),
                    color = Color.White.copy(alpha = 0.92f)
                )
            }
            if (showBattery || hasTemp) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = if (vitals.isCharging) Icons.Outlined.BatteryChargingFull else Icons.Rounded.BatteryStd,
                        contentDescription = "Battery",
                        tint = if (vitals.isCharging) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.92f),
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = batteryLabel,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.Medium,
                            shadow = textShadow
                        ),
                        color = Color.White.copy(alpha = 0.94f)
                    )
                }
            }
        }
    } else {
        Column(
            modifier = containerMod,
            horizontalAlignment = if (centerGlance) Alignment.CenterHorizontally else Alignment.Start
        ) {
            Text(
                text = dateFormatted,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 22.sp,
                    shadow = textShadow
                ),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = if (centerGlance) TextAlign.Center else TextAlign.Start
            )
            if (customGreeting.isNotBlank() || showBattery || showDayProgress || hasTemp) {
                Spacer(modifier = Modifier.height(3.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = if (centerGlance) {
                        Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                    } else {
                        Arrangement.spacedBy(8.dp)
                    }
                ) {
                    if (customGreeting.isNotBlank()) {
                        Icon(
                            imageVector = Icons.Rounded.WbSunny,
                            contentDescription = "Weather",
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = customGreeting,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Medium,
                                shadow = textShadow
                            ),
                            color = Color.White.copy(alpha = 0.95f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (showDayProgress) {
                        Text(
                            text = "$dayProgressPct% day",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Medium,
                                shadow = textShadow
                            ),
                            color = Color.White.copy(alpha = 0.92f)
                        )
                    }

                    if (showBattery || hasTemp) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            if (customGreeting.isNotBlank() || showDayProgress) {
                                Text(
                                    text = "·",
                                    style = MaterialTheme.typography.bodyMedium.copy(shadow = textShadow),
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }
                            Icon(
                                imageVector = if (vitals.isCharging) Icons.Outlined.BatteryChargingFull else Icons.Rounded.BatteryStd,
                                contentDescription = "Battery",
                                tint = if (vitals.isCharging) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.92f),
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = batteryLabel,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = FontWeight.Medium,
                                    shadow = textShadow
                                ),
                                color = Color.White.copy(alpha = 0.95f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PixelDockSearchPill(
    style: SearchBarStyle,
    android17Transparency: Boolean,
    showGoogleG: Boolean,
    showVoice: Boolean,
    showLens: Boolean,
    onSearchClick: () -> Unit,
    onGoogleLogoClick: () -> Unit,
    onVoiceClick: () -> Unit,
    onLensClick: () -> Unit,
    modifier: Modifier = Modifier,
    hintText: String = "Search",
    cornerRadiusDp: Float = 28f,
    barOpacity: Float = 0.84f,
    monochromeLogo: Boolean = false,
    compactHeight: Boolean = false,
    settings: LauncherSettings? = null,
    installedAppsCount: Int = 0
) {
    val pillShape = RoundedCornerShape(cornerRadiusDp.coerceIn(10f, 32f).dp)
    val effectiveAlpha = if (android17Transparency) barOpacity.coerceIn(0.28f, 1f) else 1f
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.985f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "search_pill_scale"
    )

    val elevatedShadow = settings?.hasFeature(LabFeature.DOCK_ELEVATED_SHADOW) == true
    val accentBorder = settings?.hasFeature(LabFeature.DOCK_ACCENT_BORDER) == true
    val darkSearchPill = settings?.hasFeature(LabFeature.DOCK_DARK_SEARCH_PILL) == true
    val showAppCountHint = settings?.hasFeature(LabFeature.DOCK_PILL_SEARCH_COUNT) == true
    val centerSearchHint = settings?.hasFeature(LabFeature.DOCK_CENTER_SEARCH_TEXT) == true

    val baseContainerModifier = when {
        darkSearchPill -> Modifier
            .background(
                color = Color.Black.copy(alpha = 0.78f),
                shape = pillShape
            )
            .border(1.dp, Color.White.copy(alpha = 0.24f), pillShape)
        !android17Transparency -> Modifier
            .background(
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = pillShape
            )
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f), pillShape)
        style == SearchBarStyle.PILL_M3 -> Modifier
            .background(
                color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = effectiveAlpha),
                shape = pillShape
            )
            .border(0.8.dp, Color.White.copy(alpha = 0.24f), pillShape)
        style == SearchBarStyle.GLASS_TRANSLUCENT -> Modifier
            .background(
                color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = effectiveAlpha),
                shape = pillShape
            )
            .border(1.dp, Color.White.copy(alpha = 0.38f), pillShape)
        else -> Modifier
            .background(
                color = Color.Black.copy(alpha = (effectiveAlpha * 0.34f).coerceIn(0.14f, 0.52f)),
                shape = pillShape
            )
            .border(1.25.dp, Color.White.copy(alpha = 0.58f), pillShape)
    }
    val containerModifier = if (accentBorder) {
        baseContainerModifier.border(1.5.dp, MaterialTheme.colorScheme.primary, pillShape)
    } else {
        baseContainerModifier
    }

    val contentTint = if (darkSearchPill || (android17Transparency && style == SearchBarStyle.OUTLINED_MINIMAL)) {
        Color.White
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    val barHeight = if (compactHeight) 46.dp else 54.dp
    val effectiveHint = remember(hintText, showAppCountHint, installedAppsCount) {
        val base = hintText.ifBlank { "Search" }
        if (showAppCountHint && installedAppsCount > 0) "$base · $installedAppsCount apps" else base
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(barHeight)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .shadow(
                elevation = when {
                    elevatedShadow -> 10.dp
                    style == SearchBarStyle.OUTLINED_MINIMAL && android17Transparency -> 0.dp
                    else -> 4.dp
                },
                shape = pillShape,
                ambientColor = Color.Black.copy(alpha = 0.28f),
                spotColor = Color.Black.copy(alpha = 0.28f)
            )
            .clip(pillShape)
            .then(containerModifier)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(),
                onClick = onSearchClick
            )
            .padding(start = 6.dp, end = 4.dp)
            .testTag("pixel_dock_search_bar"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onGoogleLogoClick,
            modifier = Modifier
                .size(48.dp)
                .testTag("dock_google_g_button")
        ) {
            if (showGoogleG) {
                GoogleGLogo(
                    size = 21.dp,
                    monochromeTint = if (monochromeLogo) MaterialTheme.colorScheme.primary else null
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Google Search",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        Text(
            text = effectiveHint,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontWeight = FontWeight.Normal,
                fontSize = if (compactHeight) 14.sp else 15.5.sp
            ),
            color = contentTint.copy(alpha = 0.72f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = if (centerSearchHint) TextAlign.Center else TextAlign.Start,
            modifier = Modifier
                .weight(1f)
                .padding(end = 4.dp)
        )

        if (showVoice || showLens) {
            Box(
                modifier = Modifier
                    .padding(horizontal = 2.dp)
                    .width(1.dp)
                    .height(20.dp)
                    .background(contentTint.copy(alpha = 0.14f))
            )
        }

        if (showVoice) {
            IconButton(
                onClick = onVoiceClick,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("dock_voice_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Mic,
                    contentDescription = "Google Voice Search",
                    tint = contentTint.copy(alpha = 0.86f),
                    modifier = Modifier.size(21.dp)
                )
            }
        }

        if (showLens) {
            IconButton(
                onClick = onLensClick,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("dock_lens_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.CenterFocusWeak,
                    contentDescription = "Google Lens",
                    tint = contentTint.copy(alpha = 0.86f),
                    modifier = Modifier.size(21.dp)
                )
            }
        }
    }
}

@Composable
fun BuiltInWidgetCard(
    widgetType: WidgetType,
    customText: String,
    onWidgetClick: () -> Unit,
    modifier: Modifier = Modifier,
    android17Transparency: Boolean = true
) {
    val vitals = rememberDeviceVitals()
    var timeStr by remember { mutableStateOf("") }
    var amPmStr by remember { mutableStateOf("") }
    var dayStr by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        while (true) {
            val now = Date()
            timeStr = SimpleDateFormat("h:mm", Locale.getDefault()).format(now)
            amPmStr = SimpleDateFormat("a", Locale.getDefault()).format(now)
            dayStr = SimpleDateFormat("EEEE, MMM d", Locale.getDefault()).format(now)
            delay(10_000L)
        }
    }

    Surface(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(26.dp))
            .clickable(onClick = onWidgetClick),
        shape = RoundedCornerShape(26.dp),
        color = if (android17Transparency) {
            MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.84f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        },
        tonalElevation = 3.dp
    ) {
        when (widgetType) {
            WidgetType.EXPRESSIVE_CLOCK -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = dayStr,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = amPmStr,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = timeStr.ifBlank { "12:00" },
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontFamily = OutfitFontFamily,
                            fontSize = 42.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1
                    )
                }
            }

            WidgetType.WEATHER_PULSE -> {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.WbSunny,
                                contentDescription = "Weather",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Mostly Clear",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                            Text(
                                text = "Material You Ambient",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                    Text(
                        text = "22°",
                        style = MaterialTheme.typography.headlineMedium.copy(fontFamily = OutfitFontFamily),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            WidgetType.DEVICE_VITALS -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Device Vitals",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${vitals.batteryPercent}%",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    LinearProgressIndicator(
                        progress = { vitals.batteryPercent / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                    Text(
                        text = "Storage ${vitals.usedGb} / ${vitals.totalGb} GB",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }

            WidgetType.QUICK_NOTES -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.EditNote,
                            contentDescription = "Quick Note",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Quick Note",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Text(
                        text = customText.ifBlank { "Tap to jot down a note, task, or reminder..." },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (customText.isBlank()) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
