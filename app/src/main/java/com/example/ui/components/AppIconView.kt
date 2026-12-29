package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.OnlineDarkIconEntry
import com.example.data.OnlineDarkShowcaseItem
import com.example.model.AppEntry
import com.example.model.IconShape
import com.example.model.LabFeature
import com.example.model.LauncherSettings
import com.example.model.ShortcutSlotItem
import com.example.model.hasFeature
import com.example.ui.theme.LocalOneUiConfig
import com.example.ui.theme.OneUiSquircleShape
import com.example.ui.theme.toComposeShape
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class AdaptiveDarkIconsState(
    val active: Boolean = false,
    val iconsByPackage: Map<String, OnlineDarkIconEntry> = emptyMap()
)

val LocalAdaptiveDarkIcons = staticCompositionLocalOf { AdaptiveDarkIconsState() }

private val SharedMonochromeFilter: ColorFilter by lazy {
    ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
}

internal object IconBitmapCache {
    private val cache = LruCache<String, ImageBitmap>(512)

    fun clear() {
        cache.evictAll()
    }

    fun getOrCreate(key: String, drawable: Drawable, hiRes: Boolean = false): ImageBitmap {
        val sizePx = if (hiRes) 256 else 128
        val fullKey = "$key|$sizePx"
        cache.get(fullKey)?.let { return it }
        val imageBitmap = synchronized(drawable) {
            drawable.renderToImageBitmap(sizePx)
        }
        imageBitmap.prepareToDraw()
        cache.put(fullKey, imageBitmap)
        return imageBitmap
    }

    suspend fun prewarm(
        apps: List<AppEntry>,
        iconPackId: String,
        externalPackIcons: Map<String, Drawable>,
        hiRes: Boolean = false
    ) = withContext(Dispatchers.Default) {
        val sizePx = if (hiRes) 256 else 128
        for (app in apps) {
            val external = externalPackIcons[app.componentKey]
            val drawable = external ?: app.icon ?: continue
            val key = "${app.componentKey}|$iconPackId|${external != null}"
            val fullKey = "$key|$sizePx"
            if (cache.get(fullKey) == null) {
                runCatching {
                    getOrCreate(key, drawable, hiRes = hiRes)
                }
            }
        }
    }
}

private fun Drawable.renderToImageBitmap(sizePx: Int = 128): ImageBitmap {
    if (this is BitmapDrawable && bitmap != null && bitmap.width > 0 && bitmap.height > 0) {
        val b = bitmap
        return if (b.width > sizePx + 32 || b.height > sizePx + 32) {
            Bitmap.createScaledBitmap(b, sizePx, sizePx, true).asImageBitmap()
        } else {
            b.asImageBitmap()
        }
    }
    val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && this is AdaptiveIconDrawable) {
        val bleed = (sizePx * 0.14f).toInt()
        setBounds(-bleed, -bleed, sizePx + bleed, sizePx + bleed)
        draw(canvas)
    } else {
        setBounds(0, 0, sizePx, sizePx)
        draw(canvas)
    }
    return bmp.asImageBitmap()
}

private fun Drawable.renderAdaptiveForegroundBitmap(sizePx: Int = 128): ImageBitmap? {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O || this !is AdaptiveIconDrawable) return null
    val fg = foreground ?: return null
    return runCatching {
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val bleed = (sizePx * 0.14f).toInt()
        fg.setBounds(-bleed, -bleed, sizePx + bleed, sizePx + bleed)
        fg.draw(canvas)
        bmp.asImageBitmap().also { it.prepareToDraw() }
    }.getOrNull()
}

@Composable
fun AppIconBadge(
    app: AppEntry?,
    iconShape: IconShape,
    iconPackId: String,
    themedIcon: Boolean,
    externalDrawable: Drawable?,
    size: Dp = 56.dp,
    adaptivePaddingDp: Float = 0f,
    showNotificationDot: Boolean = false,
    hasUnreadDot: Boolean = false,
    settings: LauncherSettings? = null,
    isDrawer: Boolean = false,
    modifier: Modifier = Modifier
) {
    val oneUi = LocalOneUiConfig.current
    val adaptiveDark = LocalAdaptiveDarkIcons.current
    val shape = remember(iconShape, oneUi.squircleIcons) {
        if (oneUi.squircleIcons) OneUiSquircleShape else iconShape.toComposeShape()
    }
    val effectiveMonochrome = themedIcon || iconPackId == "themed_monochrome"
    val isPastelGlass = iconPackId == "pastel_glass" && !effectiveMonochrome && externalDrawable == null
    val isAmoledNeon = iconPackId == "amoled_neon" && !effectiveMonochrome && externalDrawable == null
    val useAdaptiveDark = (adaptiveDark.active || iconPackId == "online_adaptive_dark") &&
        !effectiveMonochrome &&
        externalDrawable == null &&
        !isPastelGlass &&
        !isAmoledNeon

    val grayscaleLab = settings != null && if (isDrawer) {
        settings.hasFeature(LabFeature.ICON_GRAYSCALE_DRAWER)
    } else {
        settings.hasFeature(LabFeature.ICON_GRAYSCALE_HOME)
    }
    val whiteRimLab = settings?.hasFeature(LabFeature.ICON_HIGH_CONTRAST_BORDER) == true
    val accentRimLab = settings?.hasFeature(LabFeature.ICON_ACCENT_BORDER) == true
    val extraLargeLab = settings?.hasFeature(LabFeature.ICON_EXTRA_LARGE) == true
    val compactMiniLab = settings?.hasFeature(LabFeature.ICON_COMPACT_MINI) == true
    val borderlessDotsLab = settings?.hasFeature(LabFeature.ICON_HIDE_DOT_BORDERS) == true
    val errorDotsLab = settings?.hasFeature(LabFeature.ICON_ERROR_BADGE_DOTS) == true
    val largeDotsLab = settings?.hasFeature(LabFeature.ICON_LARGE_DOTS) == true
    val subtleTiltLab = settings?.hasFeature(LabFeature.ICON_SUBTLE_TILT) == true
    val hiResCacheLab = settings?.hasFeature(LabFeature.POWER_EXPERT_CLEAR_ICON_CACHE) == true

    val scaleFactor = when {
        extraLargeLab && !compactMiniLab -> 1.12f
        compactMiniLab && !extraLargeLab -> 0.88f
        else -> 1f
    }
    val effectiveSize = size * scaleFactor

    val onlineEntry = if (useAdaptiveDark && app != null) {
        adaptiveDark.iconsByPackage[app.packageName]
    } else null
    val onlineImageBitmap = remember(onlineEntry?.bitmap) {
        onlineEntry?.bitmap?.asImageBitmap()?.also { it.prepareToDraw() }
    }

    val resolvedDrawable = externalDrawable ?: app?.icon
    val cacheKey = remember(app?.componentKey, iconPackId, externalDrawable != null) {
        "${app?.componentKey.orEmpty()}|$iconPackId|${externalDrawable != null}"
    }
    val adaptiveDarkFgBitmap = remember(cacheKey, resolvedDrawable, useAdaptiveDark, onlineImageBitmap == null, hiResCacheLab) {
        if (useAdaptiveDark && onlineImageBitmap == null && resolvedDrawable != null) {
            resolvedDrawable.renderAdaptiveForegroundBitmap(if (hiResCacheLab) 192 else 128)
        } else null
    }
    val bitmap = remember(cacheKey, resolvedDrawable, hiResCacheLab) {
        resolvedDrawable?.let { IconBitmapCache.getOrCreate(cacheKey, it, hiRes = hiResCacheLab) }
    }

    val tintColor = MaterialTheme.colorScheme.onPrimaryContainer
    val themedTintFilter = remember(tintColor) {
        ColorFilter.tint(tintColor, BlendMode.SrcAtop)
    }
    val primarySeed = MaterialTheme.colorScheme.primary
    val adaptiveDarkPlateTop = remember(primarySeed) {
        lerp(Color(0xFF1F2430), primarySeed, 0.08f)
    }
    val adaptiveDarkPlateBottom = remember(primarySeed) {
        lerp(Color(0xFF12151D), primarySeed, 0.04f)
    }
    val darkMutedFilter = remember {
        ColorFilter.colorMatrix(
            ColorMatrix().apply {
                setToScale(0.92f, 0.92f, 0.92f, 1f)
            }
        )
    }

    Box(
        modifier = modifier
            .size(effectiveSize)
            .then(
                if (subtleTiltLab) {
                    Modifier.graphicsLayer { rotationZ = -2f }
                } else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(shape)
                .then(
                    when {
                        effectiveMonochrome -> Modifier.background(
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.94f)
                        )
                        useAdaptiveDark -> Modifier
                            .background(
                                Brush.verticalGradient(
                                    listOf(adaptiveDarkPlateTop, adaptiveDarkPlateBottom)
                                )
                            )
                            .border(
                                width = 0.85.dp,
                                brush = Brush.verticalGradient(
                                    listOf(
                                        Color.White.copy(alpha = 0.22f),
                                        Color.White.copy(alpha = 0.06f)
                                    )
                                ),
                                shape = shape
                            )
                        isPastelGlass -> Modifier
                            .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.80f))
                            .border(1.dp, Color.White.copy(alpha = 0.35f), shape)
                        isAmoledNeon -> Modifier
                            .background(Color.Black.copy(alpha = 0.92f))
                            .border(1.75.dp, MaterialTheme.colorScheme.primary, shape)
                        else -> Modifier
                    }
                )
                .then(
                    when {
                        accentRimLab -> Modifier.border(1.25.dp, MaterialTheme.colorScheme.primary, shape)
                        whiteRimLab -> Modifier.border(1.dp, Color.White.copy(alpha = 0.72f), shape)
                        else -> Modifier
                    }
                )
                .padding(
                    when {
                        effectiveMonochrome -> (effectiveSize * 0.16f) + adaptivePaddingDp.dp
                        useAdaptiveDark && onlineImageBitmap != null -> (effectiveSize * 0.18f) + adaptivePaddingDp.dp
                        useAdaptiveDark && adaptiveDarkFgBitmap != null -> (effectiveSize * 0.04f) + adaptivePaddingDp.dp
                        useAdaptiveDark -> (effectiveSize * 0.12f) + adaptivePaddingDp.dp
                        isPastelGlass || isAmoledNeon -> (effectiveSize * 0.14f) + adaptivePaddingDp.dp
                        else -> adaptivePaddingDp.dp
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            if (onlineImageBitmap != null) {
                Image(
                    bitmap = onlineImageBitmap,
                    contentDescription = app?.displayLabel ?: "App icon",
                    contentScale = ContentScale.Fit,
                    colorFilter = if (grayscaleLab) SharedMonochromeFilter else null,
                    modifier = Modifier.fillMaxSize()
                )
            } else if (adaptiveDarkFgBitmap != null) {
                Image(
                    bitmap = adaptiveDarkFgBitmap,
                    contentDescription = app?.displayLabel ?: "App icon",
                    contentScale = ContentScale.Fit,
                    colorFilter = if (grayscaleLab) SharedMonochromeFilter else null,
                    modifier = Modifier.fillMaxSize()
                )
            } else if (bitmap != null) {
                Image(
                    bitmap = bitmap,
                    contentDescription = app?.displayLabel ?: "App icon",
                    contentScale = if (useAdaptiveDark) ContentScale.Fit else ContentScale.Crop,
                    colorFilter = when {
                        effectiveMonochrome -> themedTintFilter
                        isPastelGlass || grayscaleLab -> SharedMonochromeFilter
                        useAdaptiveDark -> darkMutedFilter
                        else -> null
                    },
                    modifier = if (useAdaptiveDark) {
                        Modifier
                            .fillMaxSize()
                            .clip(shape)
                    } else {
                        Modifier.fillMaxSize()
                    }
                )
            } else {
                Text(
                    text = app?.displayLabel?.take(1)?.uppercase() ?: "?",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = (effectiveSize.value * 0.38f).sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = if (useAdaptiveDark) Color.White.copy(alpha = 0.90f) else MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            // Optional One UI subtle 3D depth sheen (toggled via One UI theme settings)
            if (oneUi.iconDepthEffect) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0.0f to Color.White.copy(alpha = 0.22f),
                                    0.28f to Color.Transparent,
                                    0.74f to Color.Transparent,
                                    1.0f to Color.Black.copy(alpha = 0.16f)
                                )
                            )
                        )
                        .border(
                            width = 0.7.dp,
                            brush = Brush.verticalGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.40f),
                                    Color.Black.copy(alpha = 0.18f)
                                )
                            ),
                            shape = shape
                        )
                )
            }
        }

        if (showNotificationDot && hasUnreadDot) {
            val dotSize = if (largeDotsLab) 13.dp else 10.dp
            val dotColor = if (errorDotsLab) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-1).dp, y = 1.dp)
                    .size(dotSize)
                    .clip(CircleShape)
                    .background(dotColor)
                    .then(
                        if (!borderlessDotsLab) {
                            Modifier.border(1.5.dp, MaterialTheme.colorScheme.surface, CircleShape)
                        } else Modifier
                    )
            )
        }
    }
}

@Composable
fun FolderIconBadge(
    items: List<ShortcutSlotItem>,
    allAppsByKey: Map<String, AppEntry>,
    externalPackIcons: Map<String, Drawable>,
    iconShape: IconShape,
    iconPackId: String,
    themedIcon: Boolean,
    size: Dp = 56.dp,
    settings: LauncherSettings? = null,
    modifier: Modifier = Modifier
) {
    val forceCircle = settings?.hasFeature(LabFeature.FOLDER_CIRCULAR_BADGE) == true
    val solidPrimaryBg = settings?.hasFeature(LabFeature.FOLDER_SOLID_PREVIEW_BG) == true
    val leadPreviewOnly = settings?.hasFeature(LabFeature.FOLDER_HIDE_MINI_BADGE_GRID) == true
    val extraLargeLab = settings?.hasFeature(LabFeature.ICON_EXTRA_LARGE) == true
    val compactMiniLab = settings?.hasFeature(LabFeature.ICON_COMPACT_MINI) == true

    val scaleFactor = when {
        extraLargeLab && !compactMiniLab -> 1.12f
        compactMiniLab && !extraLargeLab -> 0.88f
        else -> 1f
    }
    val effectiveSize = size * scaleFactor * 1.08f

    val oneUi = LocalOneUiConfig.current
    val shape = remember(iconShape, forceCircle, oneUi.squircleIcons) {
        when {
            forceCircle -> CircleShape
            oneUi.squircleIcons -> OneUiSquircleShape
            else -> iconShape.toComposeShape()
        }
    }
    val transparentUi = settings?.android17TransparencyEnabled != false
    val wellBg = when {
        solidPrimaryBg && transparentUi -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.90f)
        solidPrimaryBg -> MaterialTheme.colorScheme.primaryContainer
        transparentUi -> MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f)
        else -> MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val wellBorderColor = if (transparentUi) Color.White.copy(alpha = 0.24f) else MaterialTheme.colorScheme.outlineVariant
    val previewItems = items.take(4)

    Box(
        modifier = modifier
            .size(effectiveSize)
            .clip(shape)
            .background(wellBg)
            .border(1.dp, wellBorderColor, shape)
            .padding(effectiveSize * 0.095f),
        contentAlignment = Alignment.Center
    ) {
        if (leadPreviewOnly) {
            val leadSlot = previewItems.firstOrNull()
            if (leadSlot != null) {
                AppIconBadge(
                    app = allAppsByKey[leadSlot.componentKey],
                    iconShape = iconShape,
                    iconPackId = iconPackId,
                    themedIcon = themedIcon,
                    externalDrawable = externalPackIcons[leadSlot.componentKey],
                    size = effectiveSize * 0.70f,
                    settings = settings
                )
            }
        } else {
            Column(
                verticalArrangement = Arrangement.spacedBy(2.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                for (r in 0..1) {
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        for (c in 0..1) {
                            val idx = r * 2 + c
                            val slot = previewItems.getOrNull(idx)
                            if (slot != null) {
                                val app = allAppsByKey[slot.componentKey]
                                AppIconBadge(
                                    app = app,
                                    iconShape = iconShape,
                                    iconPackId = iconPackId,
                                    themedIcon = themedIcon,
                                    externalDrawable = externalPackIcons[slot.componentKey],
                                    size = (effectiveSize * 0.37f),
                                    settings = settings
                                )
                            } else {
                                Box(modifier = Modifier.size(effectiveSize * 0.37f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdaptiveDarkShowcaseTile(
    item: OnlineDarkShowcaseItem,
    iconShape: IconShape,
    size: Dp = 50.dp,
    modifier: Modifier = Modifier
) {
    val oneUi = LocalOneUiConfig.current
    val shape = remember(iconShape, oneUi.squircleIcons) {
        if (oneUi.squircleIcons) OneUiSquircleShape else iconShape.toComposeShape()
    }
    val primarySeed = MaterialTheme.colorScheme.primary
    val plateTop = remember(primarySeed) { lerp(Color(0xFF1F2430), primarySeed, 0.08f) }
    val plateBottom = remember(primarySeed) { lerp(Color(0xFF12151D), primarySeed, 0.04f) }
    val imgBitmap = remember(item.bitmap) {
        item.bitmap?.asImageBitmap()?.also { it.prepareToDraw() }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(shape)
                .background(Brush.verticalGradient(listOf(plateTop, plateBottom)))
                .border(
                    width = 0.85.dp,
                    brush = Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = 0.24f),
                            Color.White.copy(alpha = 0.06f)
                        )
                    ),
                    shape = shape
                )
                .padding(size * 0.18f),
            contentAlignment = Alignment.Center
        ) {
            when {
                imgBitmap != null -> {
                    Image(
                        bitmap = imgBitmap,
                        contentDescription = "${item.label} adaptive dark icon",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                item.isLoading -> {
                    CircularProgressIndicator(
                        strokeWidth = 2.dp,
                        color = Color.White.copy(alpha = 0.65f),
                        modifier = Modifier.size(18.dp)
                    )
                }
                else -> {
                    Text(
                        text = item.label.take(1).uppercase(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.80f)
                    )
                }
            }
        }
        Text(
            text = item.label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}
