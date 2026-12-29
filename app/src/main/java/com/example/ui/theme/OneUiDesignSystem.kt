package com.example.ui.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.LauncherSettings
import com.example.model.OneUiColorPalette
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sign
import kotlin.math.sin

/**
 * Authentic Samsung Open-Source SESL (`sesl-androidx` / Samsung Calendar & Home) design tokens.
 */
object SeslTokens {
    const val AppBarHeightProportion = 0.396f
    val ActionBarHeight = 56.dp
    val RoundedCornerRadius = 26.dp
    val SearchViewPreferredHeight = 48.dp
    val ListDividerInset = 18.dp
    val LightBackground = Color(0xFFF6F6F8)
    val LightCard = Color(0xFFFCFCFC)
    val LightDivider = Color(0xFFE1E1E8)
    val DarkBackground = Color(0xFF010102)
    val DarkCard = Color(0xFF17171A)
    val DarkDivider = Color(0xFF2C2C32)
}

/**
 * Official Samsung One UI / SESL cubic-bezier motion curves (`sesl_interpolator`).
 * Mirrors Samsung's documented fast-acceleration, long smooth-deceleration SineInOut curves.
 */
object OneUiMotion {
    val SineInOut90 = CubicBezierEasing(0.33f, 0.0f, 0.10f, 1.0f)
    val SineInOut80 = CubicBezierEasing(0.33f, 0.0f, 0.20f, 1.0f)
    val SineInOut70 = CubicBezierEasing(0.33f, 0.0f, 0.30f, 1.0f)
    val SineInOut60 = CubicBezierEasing(0.33f, 0.0f, 0.40f, 1.0f)
    val SineInOut33 = CubicBezierEasing(0.33f, 0.0f, 0.67f, 1.0f)

    fun scaledDuration(baseMs: Int, motionScale: Float): Int =
        (baseMs * motionScale.coerceIn(0.5f, 1.8f)).roundToInt().coerceIn(80, 900)
}

/**
 * Authentic Samsung Galaxy One UI continuous-curvature Superellipse Squircle (|x|^n + |y|^n = 1, n = 4.35).
 */
val OneUiSquircleShape: Shape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h / 2f
    val rx = w / 2f
    val ry = h / 2f
    val n = 4.35
    val exp = 2.0 / n
    val steps = 64
    for (i in 0..steps) {
        val theta = (2.0 * PI * i) / steps
        val cosT = cos(theta)
        val sinT = sin(theta)
        val x = cx + (rx * sign(cosT) * abs(cosT).pow(exp)).toFloat()
        val y = cy + (ry * sign(sinT) * abs(sinT).pow(exp)).toFloat()
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

@Immutable
data class OneUiConfig(
    val enabled: Boolean = false,
    val palette: OneUiColorPalette = OneUiColorPalette.GALAXY_BLUE,
    val usePalette: Boolean = false,
    val expandableHeader: Boolean = false,
    val sectionCards: Boolean = false,
    val controls: Boolean = false,
    val squircleIcons: Boolean = false,
    val iconDepthEffect: Boolean = false,
    val animations: Boolean = false,
    val homeStyle: Boolean = false,
    val usePixelSearchBar: Boolean = false,
    val showAtAGlance: Boolean = false,
    val homeSearchBelowDock: Boolean = false,
    val frostedDock: Boolean = false,
    val folderStyle: Boolean = false,
    val drawerStyle: Boolean = false,
    val bottomFinder: Boolean = false,
    val finderSuggestions: Boolean = false,
    val dialogs: Boolean = false,
    val cornerRadiusDp: Float = 26f,
    val motionScale: Float = 1.0f
) {
    val cardCornerDp: Dp get() = cornerRadiusDp.coerceIn(14f, 34f).dp
    val cardShape: RoundedCornerShape get() = RoundedCornerShape(cardCornerDp)

    companion object {
        fun fromSettings(s: LauncherSettings): OneUiConfig = if (!s.oneUiEnabled) {
            OneUiConfig(enabled = false)
        } else {
            OneUiConfig(
                enabled = true,
                palette = s.oneUiPalette,
                usePalette = s.oneUiUsePalette,
                expandableHeader = s.oneUiExpandableHeader,
                sectionCards = s.oneUiSectionCards,
                controls = s.oneUiControls,
                squircleIcons = s.oneUiSquircleIcons,
                iconDepthEffect = s.oneUiSquircleIcons && s.oneUiIconDepthEffect,
                animations = s.oneUiAnimations,
                homeStyle = s.oneUiHomeStyle,
                usePixelSearchBar = s.oneUiUsePixelSearchBar,
                showAtAGlance = s.oneUiShowAtAGlance,
                homeSearchBelowDock = s.oneUiHomeSearchBelowDock,
                frostedDock = s.oneUiFrostedDock,
                folderStyle = s.oneUiFolderStyle,
                drawerStyle = s.oneUiDrawerStyle,
                bottomFinder = s.oneUiDrawerStyle && s.oneUiBottomFinder,
                finderSuggestions = s.oneUiDrawerStyle && s.oneUiFinderSuggestions,
                dialogs = s.oneUiDialogs,
                cornerRadiusDp = s.oneUiCornerRadiusDp.coerceIn(14f, 34f),
                motionScale = s.oneUiMotionScale.coerceIn(0.5f, 1.8f)
            )
        }
    }
}

val LocalOneUiConfig = compositionLocalOf { OneUiConfig() }

/**
 * Official Samsung One UI light/dark semantic color tokens.
 * Light: #F6F6F8 canvas, #FCFCFC cards, #E6E6EC hairlines, vibrant accent.
 * Dark: #010102 pure AMOLED canvas, #17171A cards, #252528 dialogs, crisp dark accent.
 */
@Composable
fun resolveOneUiColorScheme(
    isDark: Boolean,
    palette: OneUiColorPalette
): ColorScheme {
    val context = LocalContext.current

    if (palette == OneUiColorPalette.WALLPAPER_PALETTE && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val dyn = if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        return if (isDark) {
            dyn.copy(
                background = Color(0xFF010102),
                surface = Color(0xFF010102),
                surfaceContainer = Color(0xFF010102),
                surfaceContainerLowest = Color(0xFF17171A),
                surfaceContainerLow = Color(0xFF1C1C20),
                surfaceContainerHigh = Color(0xFF252528),
                surfaceContainerHighest = Color(0xFF303035),
                outlineVariant = Color(0xFF2E2E33)
            )
        } else {
            dyn.copy(
                background = Color(0xFFF6F6F8),
                surface = Color(0xFFF6F6F8),
                surfaceContainer = Color(0xFFF6F6F8),
                surfaceContainerLowest = Color(0xFFFCFCFC),
                surfaceContainerLow = Color(0xFFF2F2F6),
                surfaceContainerHigh = Color(0xFFE9E9EF),
                surfaceContainerHighest = Color(0xFFDFDFE7),
                outlineVariant = Color(0xFFE1E1E8)
            )
        }
    }

    val (lightPrimary, lightContainer, lightOnContainer, darkPrimary, darkContainer, darkOnContainer) = when (palette) {
        OneUiColorPalette.GALAXY_BLUE, OneUiColorPalette.WALLPAPER_PALETTE -> SixColors(
            Color(0xFF0381FE), Color(0xFFDCEBFF), Color(0xFF003B78),
            Color(0xFF387AFF), Color(0xFF103166), Color(0xFFCDE1FF)
        )
        OneUiColorPalette.TITANIUM_ICE -> SixColors(
            Color(0xFF1E6FFF), Color(0xFFDBE7FF), Color(0xFF082E6F),
            Color(0xFF5A9BFF), Color(0xFF143568), Color(0xFFD8E9FF)
        )
        OneUiColorPalette.GALAXY_MINT -> SixColors(
            Color(0xFF00A878), Color(0xFFCFF5E7), Color(0xFF00422D),
            Color(0xFF2CE0AA), Color(0xFF0B4432), Color(0xFFC2FBE8)
        )
        OneUiColorPalette.BORA_VIOLET -> SixColors(
            Color(0xFF6D4AFF), Color(0xFFE6DEFF), Color(0xFF2B1478),
            Color(0xFF9E82FF), Color(0xFF33206E), Color(0xFFE9E0FF)
        )
        OneUiColorPalette.SUNSET_AMBER -> SixColors(
            Color(0xFFE66E00), Color(0xFFFFE5CC), Color(0xFF5C2900),
            Color(0xFFFF9F43), Color(0xFF5A310B), Color(0xFFFFE2C4)
        )
    }

    return if (isDark) {
        darkColorScheme(
            primary = darkPrimary,
            onPrimary = Color(0xFF061124),
            primaryContainer = darkContainer,
            onPrimaryContainer = darkOnContainer,
            secondary = darkPrimary.copy(alpha = 0.85f),
            onSecondary = Color(0xFF081426),
            secondaryContainer = Color(0xFF23252C),
            onSecondaryContainer = Color(0xFFE8E9EE),
            tertiary = Color(0xFF4CD6B6),
            onTertiary = Color(0xFF002920),
            background = Color(0xFF010102),
            onBackground = Color(0xFFFAFAFC),
            surface = Color(0xFF010102),
            onSurface = Color(0xFFFAFAFC),
            surfaceVariant = Color(0xFF1F1F24),
            onSurfaceVariant = Color(0xFFA0A0AA),
            surfaceContainerLowest = Color(0xFF17171A),
            surfaceContainerLow = Color(0xFF1C1C20),
            surfaceContainer = Color(0xFF010102),
            surfaceContainerHigh = Color(0xFF252528),
            surfaceContainerHighest = Color(0xFF313136),
            outline = Color(0xFF505058),
            outlineVariant = Color(0xFF2C2C32),
            error = Color(0xFFFF5C5C),
            onError = Color(0xFF2A0404),
            errorContainer = Color(0xFF4C1414),
            onErrorContainer = Color(0xFFFFDAD6)
        )
    } else {
        lightColorScheme(
            primary = lightPrimary,
            onPrimary = Color.White,
            primaryContainer = lightContainer,
            onPrimaryContainer = lightOnContainer,
            secondary = lightPrimary.copy(alpha = 0.84f),
            onSecondary = Color.White,
            secondaryContainer = Color(0xFFECEEF4),
            onSecondaryContainer = Color(0xFF1A1B20),
            tertiary = Color(0xFF009B82),
            onTertiary = Color.White,
            background = Color(0xFFF6F6F8),
            onBackground = Color(0xFF010102),
            surface = Color(0xFFF6F6F8),
            onSurface = Color(0xFF010102),
            surfaceVariant = Color(0xFFEBEBF0),
            onSurfaceVariant = Color(0xFF63636A),
            surfaceContainerLowest = Color(0xFFFCFCFC),
            surfaceContainerLow = Color(0xFFF2F2F6),
            surfaceContainer = Color(0xFFF6F6F8),
            surfaceContainerHigh = Color(0xFFE9E9EF),
            surfaceContainerHighest = Color(0xFFDFDFE7),
            outline = Color(0xFF9E9EA8),
            outlineVariant = Color(0xFFE1E1E8),
            error = Color(0xFFD93025),
            onError = Color.White,
            errorContainer = Color(0xFFFFE5E3),
            onErrorContainer = Color(0xFF5C0C08)
        )
    }
}

private data class SixColors(
    val a: Color,
    val b: Color,
    val c: Color,
    val d: Color,
    val e: Color,
    val f: Color
)

/**
 * Tactile One UI press scale-down animation using SineInOut70.
 * Observes raw pointer down/up on PointerEventPass.Initial without consuming events so it
 * composes cleanly with any clickable/draggable surface.
 */
fun Modifier.oneUiPressScale(
    enabled: Boolean,
    motionScale: Float = 1f,
    pressedScale: Float = 0.965f
): Modifier = composed {
    if (!enabled) return@composed this
    var isPressed by remember { androidx.compose.runtime.mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = tween(
            durationMillis = OneUiMotion.scaledDuration(180, motionScale),
            easing = OneUiMotion.SineInOut70
        ),
        label = "one_ui_press_scale"
    )
    this
        .pointerInput(enabled) {
            awaitPointerEventScope {
                while (true) {
                    val event = awaitPointerEvent(androidx.compose.ui.input.pointer.PointerEventPass.Initial)
                    isPressed = event.changes.any { it.pressed }
                }
            }
        }
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
}

/**
 * Authentic Samsung One UI SESL Switch:
 * Compact rounded capsule track with overhanging elevated circular white thumb & SineInOut80 glide.
 */
@Composable
fun OneUiSeslSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    motionScale: Float = 1f,
    enabled: Boolean = true
) {
    val dur = OneUiMotion.scaledDuration(260, motionScale)
    val trackColor by animateColorAsState(
        targetValue = if (checked) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
        },
        animationSpec = tween(durationMillis = dur, easing = OneUiMotion.SineInOut80),
        label = "one_ui_switch_track"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 21.dp else 1.dp,
        animationSpec = tween(durationMillis = dur, easing = OneUiMotion.SineInOut80),
        label = "one_ui_switch_thumb"
    )
    val thumbBorderColor by animateColorAsState(
        targetValue = if (checked) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
        },
        animationSpec = tween(durationMillis = dur, easing = OneUiMotion.SineInOut80),
        label = "one_ui_switch_thumb_border"
    )

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .width(46.dp)
            .height(28.dp)
            .clickable(
                enabled = enabled,
                role = Role.Switch,
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onCheckedChange(!checked) },
        contentAlignment = Alignment.CenterStart
    ) {
        // Capsule track (slimmer than thumb, signature Samsung SESL look)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(22.dp)
                .clip(CircleShape)
                .background(trackColor)
        )
        // Overhanging crisp circular white thumb
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(24.dp)
                .shadow(elevation = 3.dp, shape = CircleShape)
                .clip(CircleShape)
                .background(Color.White)
                .border(1.5.dp, thumbBorderColor, CircleShape)
        )
    }
}

/**
 * Authentic Samsung One UI SESL SeekBar / Slider:
 * Rounded track with active primary fill and elevated white circular thumb.
 */
@Composable
fun OneUiSeslSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val trackInactive = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.72f)
    val span = (valueRange.endInclusive - valueRange.start).coerceAtLeast(0.0001f)
    val fraction = ((value - valueRange.start) / span).coerceIn(0f, 1f)
    var trackWidthPx by remember { mutableFloatStateOf(1f) }
    var isDragging by remember { androidx.compose.runtime.mutableStateOf(false) }
    val haloScale by animateFloatAsState(
        targetValue = if (isDragging) 1f else 0f,
        animationSpec = tween(durationMillis = 160, easing = OneUiMotion.SineInOut70),
        label = "sesl_slider_halo"
    )
    val thumbRadiusPx = with(LocalDensity.current) { 11.dp.toPx() }

    fun updateFromX(x: Float) {
        val usable = (trackWidthPx - thumbRadiusPx * 2f).coerceAtLeast(1f)
        val norm = ((x - thumbRadiusPx) / usable).coerceIn(0f, 1f)
        onValueChange(valueRange.start + norm * span)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .onSizeChanged { trackWidthPx = it.width.toFloat().coerceAtLeast(1f) }
            .pointerInput(valueRange) {
                detectTapGestures { offset -> updateFromX(offset.x) }
            }
            .pointerInput(valueRange) {
                detectHorizontalDragGestures(
                    onDragStart = { isDragging = true },
                    onDragEnd = { isDragging = false },
                    onDragCancel = { isDragging = false }
                ) { change, _ ->
                    change.consume()
                    updateFromX(change.position.x)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cy = size.height / 2f
            val trackH = 6.dp.toPx()
            val startX = thumbRadiusPx
            val endX = (size.width - thumbRadiusPx).coerceAtLeast(startX + 1f)
            val thumbX = startX + (endX - startX) * fraction

            drawRoundRect(
                color = trackInactive,
                topLeft = Offset(startX, cy - trackH / 2f),
                size = Size(endX - startX, trackH),
                cornerRadius = CornerRadius(trackH / 2f, trackH / 2f)
            )
            drawRoundRect(
                color = primary,
                topLeft = Offset(startX, cy - trackH / 2f),
                size = Size((thumbX - startX).coerceAtLeast(trackH), trackH),
                cornerRadius = CornerRadius(trackH / 2f, trackH / 2f)
            )
            if (haloScale > 0.01f) {
                drawCircle(
                    color = primary.copy(alpha = 0.18f * haloScale),
                    radius = thumbRadiusPx * (1.55f + 0.25f * haloScale),
                    center = Offset(thumbX, cy)
                )
            }
            // Soft outer halo + crisp white SESL thumb
            drawCircle(
                color = Color.Black.copy(alpha = 0.14f),
                radius = thumbRadiusPx + 1.5.dp.toPx(),
                center = Offset(thumbX, cy + 1.dp.toPx())
            )
            drawCircle(
                color = Color.White,
                radius = thumbRadiusPx,
                center = Offset(thumbX, cy)
            )
            drawCircle(
                color = primary,
                radius = thumbRadiusPx,
                center = Offset(thumbX, cy),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx())
            )
        }
    }
}

/**
 * Authentic Samsung One UI Expandable App Bar Settings Scaffold:
 * - Upper Viewing Area (~30-35% height) with centered large One UI title.
 * - Smooth SineInOut60 collapse as the user scrolls down into a compact left-aligned toolbar.
 * - Clean One UI canvas (#F6F6F8 light / #010102 dark) with generous 26dp rounded content groups.
 */
@Composable
fun OneUiExpandableSettingsScaffold(
    title: String,
    subtitle: String? = null,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    backButtonTestTag: String = "settings_back_button",
    topBarAction: (@Composable () -> Unit)? = null,
    content: LazyListScope.() -> Unit
) {
    val oneUi = LocalOneUiConfig.current
    val listState = rememberLazyListState()
    val density = LocalDensity.current

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Vertical)),
            contentAlignment = Alignment.TopCenter
        ) {
            // Authentic SESL proportional expanded app bar height (mirrors Samsung Calendar & Settings)
            val expandedHeaderHeightDp = (maxHeight * (SeslTokens.AppBarHeightProportion - 0.14f))
                .coerceIn(144.dp, 224.dp)
            val collapseRangePx = with(density) { (expandedHeaderHeightDp * 0.82f).toPx() }.coerceAtLeast(1f)

            val collapseFraction by remember(collapseRangePx) {
                derivedStateOf {
                    if (listState.firstVisibleItemIndex > 0) {
                        1f
                    } else {
                        val raw = (listState.firstVisibleItemScrollOffset / collapseRangePx).coerceIn(0f, 1f)
                        OneUiMotion.SineInOut60.transform(raw)
                    }
                }
            }

            Column(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxWidth()
                    .fillMaxHeight()
            ) {
                // Sticky SESL toolbar (`sesl_action_bar_default_height = 56dp`)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(SeslTokens.ActionBarHeight)
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(42.dp)
                            .oneUiPressScale(enabled = oneUi.animations, motionScale = oneUi.motionScale)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.88f))
                            .border(
                                width = 0.85.dp,
                                brush = Brush.verticalGradient(
                                    listOf(
                                        Color.White.copy(alpha = 0.36f),
                                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                                    )
                                ),
                                shape = CircleShape
                            )
                            .clickable(onClick = onBack)
                            .testTag(backButtonTestTag),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 20.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .graphicsLayer {
                                alpha = ((collapseFraction - 0.35f) / 0.65f).coerceIn(0f, 1f)
                                translationY = (1f - collapseFraction) * 8f
                            }
                    )
                    if (topBarAction != null) {
                        topBarAction()
                    }
                }
                // Crisp SESL hairline separator appearing smoothly once toolbar collapses
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(0.75.dp)
                        .graphicsLayer {
                            alpha = ((collapseFraction - 0.72f) / 0.28f).coerceIn(0f, 1f)
                        }
                        .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))
                )

                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(
                        start = 14.dp,
                        end = 14.dp,
                        top = 0.dp,
                        bottom = 32.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(if (oneUi.sectionCards) 0.dp else 2.dp)
                ) {
                    // Authentic Samsung One UI Viewing Area (centered large display title)
                    item(key = "one_ui_viewing_header") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(expandedHeaderHeightDp)
                                .graphicsLayer {
                                    alpha = (1f - collapseFraction * 1.45f).coerceIn(0f, 1f)
                                    val s = 1f - collapseFraction * 0.12f
                                    scaleX = s
                                    scaleY = s
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(horizontal = 24.dp)
                            ) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.displaySmall.copy(
                                        fontFamily = OutfitFontFamily,
                                        fontWeight = FontWeight.Normal,
                                        fontSize = 36.sp,
                                        lineHeight = 42.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (!subtitle.isNullOrBlank()) {
                                    Text(
                                        text = subtitle,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center,
                                        maxLines = 2
                                    )
                                }
                            }
                        }
                    }

                    content()
                }
            }
        }
    }
}

private tailrec fun Context.findOneUiActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findOneUiActivity()
    else -> null
}

/**
 * Cleanly reloads the launcher app from scratch so switching between One UI theme
 * and Khichadi Launcher (v2.2.1 Classic) restarts the full launcher shell with zero stale state.
 */
fun reloadLauncherApp(context: Context) {
    val activity = context.findOneUiActivity()
    val launchIntent = context.packageManager.getLaunchIntentForPackage(context.packageName)
    if (launchIntent != null) {
        launchIntent.addFlags(
            Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TASK or
                Intent.FLAG_ACTIVITY_NO_ANIMATION
        )
        context.startActivity(launchIntent)
        activity?.finish()
    } else {
        activity?.recreate()
    }
}

/**
 * Translucent One UI frosted surface with subtle specular highlight rim.
 */
fun Modifier.oneUi95GlassSurface(
    shape: Shape,
    fillColor: Color,
    topHighlightAlpha: Float = 0.40f,
    bottomBorderAlpha: Float = 0.14f,
    borderWidth: Dp = 0.9.dp
): Modifier = this
    .clip(shape)
    .background(fillColor, shape)
    .background(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = (topHighlightAlpha * 0.32f).coerceIn(0f, 0.18f)),
                Color.Transparent
            )
        ),
        shape = shape
    )
    .border(
        width = borderWidth,
        brush = Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = topHighlightAlpha),
                Color.White.copy(alpha = bottomBorderAlpha)
            )
        ),
        shape = shape
    )

/**
 * Authentic Samsung One UI Home full dock-width Finder search bar (`sesl_search_view_preferred_height = 48dp`).
 * Matches the full width of the favorites dock on real Galaxy devices.
 */
@Composable
fun OneUi95HomeFinderPill(
    onSearchClick: () -> Unit,
    onVoiceClick: () -> Unit,
    showVoice: Boolean = true,
    transparent: Boolean = true,
    modifier: Modifier = Modifier
) {
    val oneUi = LocalOneUiConfig.current
    val fillColor = if (transparent) {
        Color(0xFF1A1D24).copy(alpha = 0.48f)
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.95f)
    }
    val fgColor = if (transparent) Color.White else MaterialTheme.colorScheme.onSurface

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(SeslTokens.SearchViewPreferredHeight + 2.dp)
            .oneUiPressScale(enabled = oneUi.animations, motionScale = oneUi.motionScale, pressedScale = 0.975f)
            .shadow(
                elevation = if (transparent) 4.dp else 2.dp,
                shape = CircleShape,
                ambientColor = Color.Black.copy(alpha = 0.22f),
                spotColor = Color.Black.copy(alpha = 0.22f)
            )
            .oneUi95GlassSurface(
                shape = CircleShape,
                fillColor = fillColor,
                topHighlightAlpha = if (transparent) 0.40f else 0.18f,
                bottomBorderAlpha = if (transparent) 0.14f else 0.08f
            )
            .clickable(onClick = onSearchClick)
            .padding(start = 18.dp, end = if (showVoice) 6.dp else 18.dp)
            .testTag("one_ui_home_finder_bar"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = "Search",
            tint = fgColor.copy(alpha = 0.92f),
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = "Search",
            style = MaterialTheme.typography.bodyLarge.copy(
                fontWeight = FontWeight.Normal,
                fontSize = 15.5.sp
            ),
            color = fgColor.copy(alpha = 0.84f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (showVoice) {
            IconButton(
                onClick = onVoiceClick,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("one_ui_home_finder_voice")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Mic,
                    contentDescription = "Voice search",
                    tint = fgColor.copy(alpha = 0.90f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

/**
 * Refined Samsung SESL `SeslSearchView` Finder bar for the One UI App Drawer:
 * Normal full dock width (`fillMaxWidth()` with `16.dp` margin matching dock), `50.dp` tall,
 * full-bar tap-to-focus, crisp Clear / Voice / Settings actions with 48.dp touch targets.
 */
@Composable
fun OneUi95DrawerFinderPill(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    focusRequester: FocusRequester,
    onSubmitSearch: () -> Unit,
    onVoiceSearch: () -> Unit,
    onOpenSettings: () -> Unit,
    showVoice: Boolean = true,
    transparent: Boolean = true,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val keyboardController = LocalSoftwareKeyboardController.current
    val fillColor = if (transparent) {
        if (isDark) Color(0xFF1F232C).copy(alpha = 0.68f) else Color(0xFF1C2029).copy(alpha = 0.56f)
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val fgColor = if (transparent) Color.White else MaterialTheme.colorScheme.onSurface

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .height(SeslTokens.SearchViewPreferredHeight + 2.dp)
                .shadow(
                    elevation = if (transparent) 6.dp else 2.dp,
                    shape = CircleShape,
                    ambientColor = Color.Black.copy(alpha = 0.26f),
                    spotColor = Color.Black.copy(alpha = 0.26f)
                )
                .oneUi95GlassSurface(
                    shape = CircleShape,
                    fillColor = fillColor,
                    topHighlightAlpha = if (transparent) 0.42f else 0.18f,
                    bottomBorderAlpha = if (transparent) 0.14f else 0.08f
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    runCatching {
                        focusRequester.requestFocus()
                        keyboardController?.show()
                    }
                }
                .padding(start = 18.dp, end = 6.dp)
                .testTag("drawer_search_bar"),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = "Search",
                tint = fgColor.copy(alpha = 0.94f),
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(12.dp))
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (searchQuery.isEmpty()) {
                    Text(
                        text = "Search",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = FontWeight.Normal,
                            fontSize = 15.5.sp
                        ),
                        color = fgColor.copy(alpha = 0.80f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        color = fgColor,
                        fontSize = 15.5.sp
                    ),
                    cursorBrush = SolidColor(fgColor),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onSubmitSearch() }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                        .testTag("drawer_search_input")
                )
            }
            if (searchQuery.isNotEmpty()) {
                IconButton(
                    onClick = { onSearchQueryChange("") },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Clear search",
                        tint = fgColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            } else {
                if (showVoice) {
                    IconButton(
                        onClick = onVoiceSearch,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Mic,
                            contentDescription = "Voice search",
                            tint = fgColor.copy(alpha = 0.90f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("drawer_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Settings,
                        contentDescription = "Home settings",
                        tint = fgColor.copy(alpha = 0.90f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
