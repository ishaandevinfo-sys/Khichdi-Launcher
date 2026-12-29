package com.example.ui.theme

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.Typography
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.graphics.shapes.RoundedPolygon
import com.example.model.LauncherSettings
import com.example.model.M3ExpressiveStyle

/**
 * Global configuration controlling Google's official Material 3 Expressive theme,
 * MotionScheme.expressive(), and MaterialShapes across Khichadi Launcher.
 */
@Immutable
data class M3ExpressiveConfig(
    val enabled: Boolean = true,
    val style: M3ExpressiveStyle = M3ExpressiveStyle.EXPRESSIVE,
    val motionEnabled: Boolean = true,
    val shapesEnabled: Boolean = true,
    val oneUiActive: Boolean = false
) {
    val active: Boolean
        get() = enabled && !oneUiActive && style != M3ExpressiveStyle.CLASSIC

    val spatialMotion: Boolean
        get() = active && motionEnabled

    val organicShapes: Boolean
        get() = active && shapesEnabled

    val vibrant: Boolean
        get() = active && style == M3ExpressiveStyle.VIBRANT

    companion object {
        fun fromSettings(settings: LauncherSettings): M3ExpressiveConfig = M3ExpressiveConfig(
            enabled = settings.m3ExpressiveEnabled,
            style = settings.m3ExpressiveStyle,
            motionEnabled = settings.m3ExpressiveMotion,
            shapesEnabled = settings.m3ExpressiveShapes,
            oneUiActive = settings.oneUiEnabled
        )
    }
}

val LocalM3ExpressiveConfig = compositionLocalOf { M3ExpressiveConfig() }

/**
 * Delegates directly to Google's official Material 3 Expressive MotionScheme.expressive().
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
object M3ExpressiveMotion {
    val scheme: MotionScheme = MotionScheme.expressive()

    fun <T> fastSpatial(): FiniteAnimationSpec<T> = scheme.fastSpatialSpec()

    fun <T> defaultSpatial(): FiniteAnimationSpec<T> = scheme.defaultSpatialSpec()

    fun <T> slowSpatial(): FiniteAnimationSpec<T> = scheme.slowSpatialSpec()

    fun <T> fastEffects(): FiniteAnimationSpec<T> = scheme.fastEffectsSpec()

    fun <T> defaultEffects(): FiniteAnimationSpec<T> = scheme.defaultEffectsSpec()

    fun <T> slowEffects(): FiniteAnimationSpec<T> = scheme.slowEffectsSpec()

    val pressSpring: FiniteAnimationSpec<Float> = scheme.fastSpatialSpec()
    val sheetSpring: FiniteAnimationSpec<Float> = scheme.defaultSpatialSpec()
    val morphSpring: FiniteAnimationSpec<Dp> = scheme.fastSpatialSpec()
}

/**
 * Wraps Google's official Material 3 Expressive MaterialShapes library (androidx.graphics.shapes).
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
object M3ExpressiveShapes {
    val Cookie9Polygon: RoundedPolygon = MaterialShapes.Cookie9Sided
    val Cookie7Polygon: RoundedPolygon = MaterialShapes.Cookie7Sided
    val Clover4Polygon: RoundedPolygon = MaterialShapes.Clover4Leaf
    val SunnyPolygon: RoundedPolygon = MaterialShapes.Sunny
    val SoftBurstPolygon: RoundedPolygon = MaterialShapes.SoftBurst
    val ArchPolygon: RoundedPolygon = MaterialShapes.Arch
    val BunPolygon: RoundedPolygon = MaterialShapes.Bun
    val SquarePolygon: RoundedPolygon = MaterialShapes.Square
    val PuffyDiamondPolygon: RoundedPolygon = MaterialShapes.PuffyDiamond
    val GemPolygon: RoundedPolygon = MaterialShapes.Gem

    val badgePolygons: List<RoundedPolygon> = listOf(
        MaterialShapes.Cookie9Sided,
        MaterialShapes.Square,
        MaterialShapes.Clover4Leaf,
        MaterialShapes.Arch,
        MaterialShapes.Sunny,
        MaterialShapes.Bun,
        MaterialShapes.SoftBurst,
        MaterialShapes.Cookie7Sided
    )

    @Composable
    fun badgeForIndex(index: Int): Shape = badgePolygons[index.mod(badgePolygons.size)].toShape()

    @Composable
    fun cookie9(): Shape = MaterialShapes.Cookie9Sided.toShape()

    @Composable
    fun softBurst(): Shape = MaterialShapes.SoftBurst.toShape()

    @Composable
    fun sunny(): Shape = MaterialShapes.Sunny.toShape()

    @Composable
    fun square(): Shape = MaterialShapes.Square.toShape()
}

/**
 * Press feedback driven by Google's official MotionScheme.expressive() fastSpatialSpec().
 */
fun Modifier.m3ExpressivePress(
    enabled: Boolean = true,
    pressedScale: Float = 0.96f,
    interactionSource: MutableInteractionSource? = null
): Modifier = composed {
    if (!enabled) return@composed this
    val source = interactionSource ?: remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = M3ExpressiveMotion.fastSpatial(),
        label = "m3_expressive_press_scale"
    )
    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Material 3 Expressive emphasized type scale using bundled Outfit + Plus Jakarta Sans fonts.
 */
fun buildM3ExpressiveTypography(): Typography = QuickstepTypography.copy(
    displayLarge = TextStyle(
        fontFamily = OutfitFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 52.sp,
        lineHeight = 58.sp,
        letterSpacing = (-1.0).sp
    ),
    displayMedium = TextStyle(
        fontFamily = OutfitFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 38.sp,
        lineHeight = 44.sp,
        letterSpacing = (-0.6).sp
    ),
    displaySmall = TextStyle(
        fontFamily = OutfitFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 34.sp,
        lineHeight = 40.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineLarge = TextStyle(
        fontFamily = OutfitFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 31.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.35).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = OutfitFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 25.sp,
        lineHeight = 31.sp,
        letterSpacing = (-0.25).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = OutfitFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 21.sp,
        lineHeight = 27.sp
    ),
    titleLarge = TextStyle(
        fontFamily = OutfitFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 21.sp,
        lineHeight = 27.sp,
        letterSpacing = (-0.15).sp
    ),
    titleMedium = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.5.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.05.sp
    ),
    titleSmall = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 14.5.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    ),
    labelLarge = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 14.5.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.08.sp
    )
)

/**
 * Enhances a ColorScheme for the Vibrant style tier with richer container separation.
 */
fun ColorScheme.toM3ExpressiveVibrant(isDark: Boolean): ColorScheme = if (isDark) {
    this.copy(
        surfaceContainerLowest = Color.Black.copy(alpha = 0.18f).compositeOverSafe(surfaceContainerLowest),
        surfaceContainerHigh = surfaceContainerHigh.boostChroma(0.06f),
        surfaceContainerHighest = surfaceContainerHighest.boostChroma(0.08f)
    )
} else {
    this.copy(
        primaryContainer = primaryContainer.boostChroma(0.06f),
        secondaryContainer = secondaryContainer.boostChroma(0.06f),
        tertiaryContainer = tertiaryContainer.boostChroma(0.06f)
    )
}

private fun Color.compositeOverSafe(bg: Color): Color {
    val a = alpha
    return Color(
        red = red * a + bg.red * (1f - a),
        green = green * a + bg.green * (1f - a),
        blue = blue * a + bg.blue * (1f - a),
        alpha = 1f
    )
}

private fun Color.boostChroma(factor: Float): Color {
    val max = maxOf(red, green, blue)
    val min = minOf(red, green, blue)
    val mid = (max + min) / 2f
    return Color(
        red = (red + (red - mid) * factor * 2.2f).coerceIn(0f, 1f),
        green = (green + (green - mid) * factor * 2.2f).coerceIn(0f, 1f),
        blue = (blue + (blue - mid) * factor * 2.2f).coerceIn(0f, 1f),
        alpha = alpha
    )
}

/**
 * Official Material 3 Expressive Switch (from androidx.compose.material3 1.5.0).
 */
@Composable
fun M3ExpressiveSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        enabled = enabled,
        modifier = modifier,
        thumbContent = {
            Icon(
                imageVector = if (checked) Icons.Rounded.Check else Icons.Rounded.Close,
                contentDescription = null,
                modifier = Modifier.size(SwitchDefaults.IconSize)
            )
        }
    )
}

/**
 * Official Material 3 Expressive Slider (from androidx.compose.material3 1.5.0).
 */
@Composable
fun M3ExpressiveSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Slider(
        value = value,
        onValueChange = onValueChange,
        valueRange = valueRange,
        enabled = enabled,
        modifier = modifier.fillMaxWidth()
    )
}

/**
 * Official Material 3 Expressive Connected Button Group using ToggleButton & ButtonGroupDefaults.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun <T> M3ExpressiveButtonGroup(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 44.dp
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
        verticalAlignment = Alignment.CenterVertically
    ) {
        options.forEachIndexed { index, (value, label) ->
            val isSelected = value == selected
            val shapes = when {
                options.size == 1 -> ToggleButtonDefaults.shapesFor(height)
                index == 0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                index == options.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
            }
            ToggleButton(
                checked = isSelected,
                onCheckedChange = { onSelect(value) },
                shapes = shapes,
                colors = ToggleButtonDefaults.colors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    checkedContainerColor = MaterialTheme.colorScheme.primary,
                    checkedContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = maxOf(height, 48.dp))
                    .semantics { role = Role.RadioButton }
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                        fontSize = 13.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Official Material 3 Expressive LinearWavyProgressIndicator.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun M3ExpressiveWavyProgress(
    progress: Float,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest
) {
    val clamped = progress.coerceIn(0f, 1f)
    LinearWavyProgressIndicator(
        progress = { clamped },
        modifier = modifier.fillMaxWidth(),
        color = color,
        trackColor = trackColor
    )
}

/**
 * Official Material 3 Expressive ContainedLoadingIndicator (real morphing MaterialShapes polygons).
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun M3ExpressiveLoadingIndicator(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    shapeColor: Color = MaterialTheme.colorScheme.primary
) {
    ContainedLoadingIndicator(
        modifier = modifier.size(size),
        containerColor = containerColor,
        indicatorColor = shapeColor
    )
}

/**
 * Official Material 3 Expressive HorizontalFloatingToolbar.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun M3ExpressiveFloatingToolbar(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    content: @Composable RowScope.() -> Unit
) {
    HorizontalFloatingToolbar(
        expanded = true,
        colors = FloatingToolbarDefaults.vibrantFloatingToolbarColors(
            toolbarContainerColor = containerColor
        ),
        modifier = modifier,
        content = content
    )
}

/**
 * Showcase card using Google's official MaterialShapes, ContainedLoadingIndicator,
 * and LinearWavyProgressIndicator inside Settings.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun M3ExpressiveShowcaseCard(
    style: M3ExpressiveStyle,
    modifier: Modifier = Modifier
) {
    val polygons = remember {
        listOf(
            MaterialShapes.Cookie9Sided,
            MaterialShapes.Clover4Leaf,
            MaterialShapes.Sunny,
            MaterialShapes.Arch,
            MaterialShapes.SoftBurst
        )
    }
    var tappedIdx by remember { mutableIntStateOf(0) }
    val pulseProgress by rememberInfiniteTransition(label = "m3e_showcase").animateFloat(
        initialValue = 0.2f,
        targetValue = 0.88f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600),
            repeatMode = RepeatMode.Reverse
        ),
        label = "m3e_showcase_prog"
    )

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 10.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                            MaterialTheme.colorScheme.tertiary.copy(alpha = 0.10f)
                        )
                    )
                )
                .padding(16.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Official M3 Expressive · ${style.label}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    M3ExpressiveLoadingIndicator(size = 34.dp)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    polygons.forEachIndexed { idx, polygon ->
                        val active = idx == tappedIdx
                        val scale by animateFloatAsState(
                            targetValue = if (active) 1.16f else 0.94f,
                            animationSpec = M3ExpressiveMotion.fastSpatial(),
                            label = "m3e_shape_tap_$idx"
                        )
                        val shape = polygon.toShape()
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(44.dp)
                                .graphicsLayer {
                                    scaleX = scale
                                    scaleY = scale
                                    rotationZ = if (active) 18f else 0f
                                }
                                .clip(shape)
                                .background(
                                    when {
                                        active -> MaterialTheme.colorScheme.primary
                                        idx % 2 == 0 -> MaterialTheme.colorScheme.secondaryContainer
                                        else -> MaterialTheme.colorScheme.tertiaryContainer
                                    }
                                )
                                .clickable { tappedIdx = idx },
                            contentAlignment = Alignment.Center
                        ) {
                            if (active) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Selected Material shape",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
                M3ExpressiveWavyProgress(
                    progress = pulseProgress,
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.16f)
                )
            }
        }
    }
}
