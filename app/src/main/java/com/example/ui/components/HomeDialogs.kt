package com.example.ui.components

import android.graphics.drawable.Drawable
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddToHomeScreen
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.RemoveCircleOutline
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.model.AppEntry
import com.example.model.HomeItem
import com.example.model.IconShape
import com.example.model.LabFeature
import com.example.model.LauncherSettings
import com.example.model.WallpaperSource
import com.example.model.WidgetType
import com.example.model.hasFeature
import com.example.ui.theme.LocalM3ExpressiveConfig
import com.example.ui.theme.LocalOneUiConfig
import com.example.ui.theme.M3ExpressiveShapes
import com.example.ui.theme.OneUiMotion
import com.example.ui.theme.OneUiSquircleShape
import com.example.ui.theme.m3ExpressivePress
import com.example.ui.theme.oneUi95GlassSurface
import com.example.ui.theme.oneUiPressScale
import kotlin.math.roundToInt

private val FolderCloseEasing = CubicBezierEasing(0.32f, 0f, 0.2f, 1f)

private fun lerpFloat(start: Float, stop: Float, fraction: Float): Float =
    start + (stop - start) * fraction

@Composable
fun FolderOpenDialog(
    folder: HomeItem.Folder,
    anchorRect: Rect?,
    isClosing: Boolean,
    containerWidthPx: Float,
    containerHeightPx: Float,
    allAppsByKey: Map<String, AppEntry>,
    externalPackIcons: Map<String, Drawable>,
    settings: LauncherSettings,
    onRequestClose: () -> Unit,
    onDismissFinished: () -> Unit,
    onOpenProgressChange: (Float) -> Unit,
    onLaunchApp: (String, String) -> Unit,
    onRenameFolder: (String) -> Unit,
    onRemoveFromFolder: (String) -> Unit,
    onRequestAddApp: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(enabled = !isClosing) { onRequestClose() }

    val density = LocalDensity.current
    var editingTitle by remember { mutableStateOf(false) }
    var isEditingItems by remember { mutableStateOf(false) }
    var titleInput by remember(folder.title) { mutableStateOf(folder.title) }
    var popupSize by remember(folder.id) { mutableStateOf(IntSize.Zero) }
    val nameSuggestions = remember {
        listOf("Google", "Social", "Media", "Tools", "Games", "Work")
    }

    val fastFolderSpring = settings.hasFeature(LabFeature.ANIM_SCALE_FOLDERS_FAST)
    val snappySpring = settings.hasFeature(LabFeature.ANIM_SNAPPY_SPRINGS)
    val slowSpring = settings.hasFeature(LabFeature.ANIM_SLOW_CINEMATIC)
    val folderBorderGlow = settings.hasFeature(LabFeature.FOLDER_BORDER_GLOW)
    val folderShowCount = settings.hasFeature(LabFeature.FOLDER_SHOW_APP_COUNT)
    val folderHideTitle = settings.hasFeature(LabFeature.FOLDER_HIDE_CLOSE_TITLE)
    val largerPopupIcons = settings.hasFeature(LabFeature.FOLDER_LARGER_POPUP_ICONS)
    val darkPopupCard = settings.hasFeature(LabFeature.FOLDER_DARK_POPUP_CARD)
    val boldPopupLabels = settings.hasFeature(LabFeature.FOLDER_BOLD_POPUP_LABELS)
    val wideFourCols = settings.hasFeature(LabFeature.FOLDER_AUTO_ENTER_EDIT_EMPTY)
    val autoCloseOnRemove = settings.hasFeature(LabFeature.POWER_AUTO_CLOSE_FOLDER_AFTER_EDIT)

    val oneUi = LocalOneUiConfig.current
    val m3e = LocalM3ExpressiveConfig.current
    val openProgress = remember(folder.id) { Animatable(0f) }

    LaunchedEffect(folder.id) {
        snapshotFlow { openProgress.value }.collect { value ->
            onOpenProgressChange(value.coerceIn(0f, 1f))
        }
    }

    LaunchedEffect(folder.id, isClosing, fastFolderSpring, snappySpring, slowSpring, oneUi.animations, oneUi.motionScale) {
        if (isClosing) {
            if (oneUi.animations) {
                openProgress.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(
                        durationMillis = OneUiMotion.scaledDuration(240, oneUi.motionScale),
                        easing = OneUiMotion.SineInOut90
                    )
                )
            } else {
                val closeDuration = when {
                    fastFolderSpring -> 140
                    snappySpring -> 175
                    slowSpring -> 340
                    else -> 220
                }
                openProgress.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(durationMillis = closeDuration, easing = FolderCloseEasing)
                )
            }
            onDismissFinished()
        } else {
            if (oneUi.animations) {
                openProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(
                        durationMillis = OneUiMotion.scaledDuration(330, oneUi.motionScale),
                        easing = OneUiMotion.SineInOut90
                    )
                )
            } else {
                val stiffness = when {
                    fastFolderSpring -> 760f
                    snappySpring -> 600f
                    slowSpring -> 220f
                    m3e.spatialMotion -> 360f
                    else -> 430f
                }
                val damping = when {
                    fastFolderSpring -> 0.92f
                    m3e.spatialMotion -> 0.61f
                    else -> 0.83f
                }
                openProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(dampingRatio = damping, stiffness = stiffness)
                )
            }
        }
    }

    val cols = when {
        oneUi.folderStyle && folder.items.size >= 4 -> 4
        folder.items.size <= 2 -> 2
        wideFourCols && folder.items.size >= 5 -> 4
        else -> 3
    }
    val maxModalWidthDp = with(density) { (containerWidthPx * (if (oneUi.folderStyle) 0.90f else 0.84f)).toDp() }.coerceAtLeast(220.dp)
    val targetWidthDp = when {
        oneUi.folderStyle -> minOf(348.dp, maxModalWidthDp)
        editingTitle -> minOf(280.dp, maxModalWidthDp)
        cols == 2 -> minOf(202.dp, maxModalWidthDp)
        cols == 4 -> minOf(322.dp, maxModalWidthDp)
        else -> minOf(268.dp, maxModalWidthDp)
    }
    val rowList = remember(folder.items, cols) { folder.items.chunked(cols) }

    val edgeMarginPx = with(density) { 14.dp.toPx() }
    val topSafePx = with(density) { 48.dp.toPx() }
    val bottomSafePx = with(density) { 36.dp.toPx() }
    val maxPopupHeightDp = with(density) {
        ((containerHeightPx - topSafePx - bottomSafePx) * 0.72f).toDp()
    }.coerceIn(280.dp, 468.dp)

    val fallbackWidthPx = with(density) { targetWidthDp.toPx() }
    val measuredW = (if (popupSize.width > 0) popupSize.width.toFloat() else fallbackWidthPx)
    val measuredH = (if (popupSize.height > 0) popupSize.height.toFloat() else fallbackWidthPx * 1.15f)

    val anchorCenterX = anchorRect?.center?.x ?: (containerWidthPx / 2f)
    val anchorCenterY = anchorRect?.center?.y ?: (containerHeightPx / 2f)
    val defaultAnchorPx = with(density) { 56.dp.toPx() }
    val anchorWidthPx = anchorRect?.width?.takeIf { it > 0f } ?: defaultAnchorPx
    val anchorHeightPx = anchorRect?.height?.takeIf { it > 0f } ?: defaultAnchorPx

    val maxLeft = (containerWidthPx - edgeMarginPx - measuredW).coerceAtLeast(edgeMarginPx)
    val maxTop = (containerHeightPx - bottomSafePx - measuredH).coerceAtLeast(topSafePx)
    val clampedLeft = if (oneUi.folderStyle) {
        ((containerWidthPx - measuredW) / 2f).coerceIn(edgeMarginPx, maxLeft)
    } else {
        (anchorCenterX - measuredW / 2f).coerceIn(edgeMarginPx, maxLeft)
    }
    val clampedTop = if (oneUi.folderStyle) {
        ((containerHeightPx - measuredH) / 2f).coerceIn(topSafePx, maxTop)
    } else {
        (anchorCenterY - measuredH / 2f).coerceIn(topSafePx, maxTop)
    }

    val endCenterX = clampedLeft + measuredW / 2f
    val endCenterY = clampedTop + measuredH / 2f
    val startScaleX = (anchorWidthPx / measuredW.coerceAtLeast(1f)).coerceIn(0.18f, 0.50f)
    val startScaleY = (anchorHeightPx / measuredH.coerceAtLeast(1f)).coerceIn(0.16f, 0.50f)

    val morphShape = when {
        oneUi.folderStyle -> oneUi.cardShape
        m3e.active -> RoundedCornerShape(34.dp)
        else -> RoundedCornerShape(28.dp)
    }

    val cardColor = when {
        darkPopupCard -> MaterialTheme.colorScheme.inverseSurface
        oneUi.folderStyle && settings.android17TransparencyEnabled -> MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.88f)
        oneUi.folderStyle -> MaterialTheme.colorScheme.surfaceContainerLowest
        settings.android17TransparencyEnabled -> MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.92f)
        else -> MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val cardTextColor = if (darkPopupCard) MaterialTheme.colorScheme.inverseOnSurface else MaterialTheme.colorScheme.onSurface
    val subtleIconTint = cardTextColor.copy(alpha = 0.62f)
    val popupIconSize = if (largerPopupIcons) 58.dp else 52.dp

    // Subtle tap-catcher scrim keeping the home grid, Play Store neighbors, and dock crisp
    Box(
        modifier = modifier
            .fillMaxSize()
            .drawBehind {
                val cp = openProgress.value.coerceIn(0f, 1f)
                if (cp > 0f) {
                    drawRect(Color.Black.copy(alpha = 0.14f * cp))
                }
            }
            .pointerInput(folder.id, isClosing) {
                detectTapGestures {
                    if (!isClosing) onRequestClose()
                }
            }
    ) {
        Surface(
            shape = morphShape,
            color = cardColor,
            tonalElevation = 6.dp,
            shadowElevation = 12.dp,
            modifier = Modifier
                .offset { IntOffset(clampedLeft.roundToInt(), clampedTop.roundToInt()) }
                .width(targetWidthDp)
                .heightIn(max = maxPopupHeightDp)
                .onSizeChanged { popupSize = it }
                .graphicsLayer {
                    if (popupSize.width == 0) {
                        alpha = 0f
                        return@graphicsLayer
                    }
                    val p = openProgress.value.coerceAtLeast(0f)
                    val cp = p.coerceIn(0f, 1f)
                    scaleX = lerpFloat(startScaleX, 1f, p).coerceAtLeast(0.12f)
                    scaleY = lerpFloat(startScaleY, 1f, p).coerceAtLeast(0.12f)
                    translationX = (anchorCenterX - endCenterX) * (1f - cp)
                    translationY = (anchorCenterY - endCenterY) * (1f - cp)
                    alpha = (0.55f + 0.45f * (cp / 0.28f).coerceIn(0f, 1f)) * if (cp < 0.08f) (cp / 0.08f) else 1f
                    transformOrigin = TransformOrigin.Center
                }
                .then(
                    when {
                        folderBorderGlow -> Modifier.border(
                            width = 1.5.dp,
                            color = MaterialTheme.colorScheme.primary,
                            shape = morphShape
                        )
                        (oneUi.folderStyle || settings.blurEverywhereEnabled) && settings.android17TransparencyEnabled -> Modifier
                            .background(
                                brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                                    listOf(
                                        Color.White.copy(alpha = if (oneUi.folderStyle) 0.14f else 0.08f),
                                        Color.Transparent
                                    )
                                ),
                                shape = morphShape
                            )
                            .border(
                                width = 1.dp,
                                brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                                    listOf(
                                        Color.White.copy(alpha = if (oneUi.folderStyle) 0.46f else 0.32f),
                                        Color.White.copy(alpha = 0.14f)
                                    )
                                ),
                                shape = morphShape
                            )
                        settings.android17TransparencyEnabled -> Modifier.border(
                            width = 0.6.dp,
                            color = Color.White.copy(alpha = 0.16f),
                            shape = morphShape
                        )
                        else -> Modifier
                    }
                )
                .pointerInput(Unit) {
                    detectTapGestures { /* Keep inside taps from dismissing */ }
                }
                .testTag("folder_open_dialog")
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = if (oneUi.folderStyle) 20.dp else 12.dp)
                    .graphicsLayer {
                        val cp = openProgress.value.coerceIn(0f, 1f)
                        val contentP = ((cp - 0.14f) / 0.68f).coerceIn(0f, 1f)
                        val contentScale = lerpFloat(0.86f, 1f, contentP)
                        alpha = contentP
                        scaleX = contentScale
                        scaleY = contentScale
                        transformOrigin = TransformOrigin.Center
                    },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // One UI style: large centered folder title + actions at the TOP of the frosted card
                if (oneUi.folderStyle && !editingTitle && !folderHideTitle) {
                    val heading = if (folderShowCount) {
                        "${folder.title} (${folder.items.size})"
                    } else {
                        folder.title
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!settings.lockLayout) {
                            IconButton(
                                onClick = onRequestAddApp,
                                enabled = !isClosing
                            ) {
                                Icon(
                                    Icons.Rounded.Add,
                                    contentDescription = "Add app to folder",
                                    tint = subtleIconTint,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(enabled = !isClosing) { editingTitle = true }
                                .padding(horizontal = 6.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = heading,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontSize = 21.sp,
                                    fontWeight = FontWeight.Medium
                                ),
                                color = cardTextColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                        if (!settings.lockLayout) {
                            IconButton(
                                onClick = { isEditingItems = !isEditingItems },
                                enabled = !isClosing
                            ) {
                                Icon(
                                    if (isEditingItems) Icons.Rounded.Check else Icons.Outlined.Edit,
                                    contentDescription = "Edit folder apps",
                                    tint = if (isEditingItems) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        subtleIconTint
                                    },
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }
                }

                // Clean multi-column app icon grid matching home screen proportions
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    rowList.forEachIndexed { rowIdx, rowSlots ->
                        val rowDelay = rowIdx * 0.06f
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .graphicsLayer {
                                    val cp = openProgress.value.coerceIn(0f, 1f)
                                    val contentP = ((cp - 0.14f) / 0.68f).coerceIn(0f, 1f)
                                    val rowReveal = ((contentP - rowDelay) / (1f - rowDelay).coerceAtLeast(0.2f)).coerceIn(0f, 1f)
                                    alpha = rowReveal
                                    translationY = (1f - rowReveal) * 14f
                                },
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            for (c in 0 until cols) {
                                val slot = rowSlots.getOrNull(c)
                                if (slot != null) {
                                    val app = allAppsByKey[slot.componentKey]
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable(enabled = !isClosing) {
                                                if (isEditingItems) {
                                                    onRemoveFromFolder(slot.id)
                                                    if (autoCloseOnRemove) onRequestClose()
                                                } else {
                                                    onRequestClose()
                                                    onLaunchApp(slot.packageName, slot.activityName)
                                                }
                                            }
                                            .padding(horizontal = 2.dp, vertical = 2.dp),
                                        contentAlignment = Alignment.TopCenter
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Box {
                                                AppIconBadge(
                                                    app = app,
                                                    iconShape = settings.iconShape,
                                                    iconPackId = settings.selectedIconPackId,
                                                    themedIcon = settings.themedIconsOnHome,
                                                    externalDrawable = externalPackIcons[slot.componentKey],
                                                    size = popupIconSize,
                                                    adaptivePaddingDp = settings.adaptiveIconPadding,
                                                    settings = settings
                                                )
                                                if (isEditingItems && !settings.lockLayout) {
                                                    Box(
                                                        modifier = Modifier
                                                            .align(Alignment.TopEnd)
                                                            .size(18.dp)
                                                            .clip(CircleShape)
                                                            .background(MaterialTheme.colorScheme.error),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.Close,
                                                            contentDescription = "Remove from folder",
                                                            tint = MaterialTheme.colorScheme.onError,
                                                            modifier = Modifier.size(11.dp)
                                                        )
                                                    }
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = slot.customLabel ?: app?.displayLabel ?: slot.packageName,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontSize = 13.sp,
                                                    fontWeight = if (boldPopupLabels) FontWeight.SemiBold else FontWeight.Normal
                                                ),
                                                color = cardTextColor.copy(alpha = 0.94f),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                } else {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                // Bottom-centered folder title & subtle actions (matching Lawnchair / Pixel aesthetic)
                if (editingTitle) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = titleInput,
                            onValueChange = { titleInput = it },
                            singleLine = true,
                            label = { Text("Folder name", fontSize = 12.sp) },
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        IconButton(
                            onClick = {
                                onRenameFolder(titleInput)
                                editingTitle = false
                            }
                        ) {
                            Icon(Icons.Rounded.Check, contentDescription = "Save name", modifier = Modifier.size(20.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        nameSuggestions.take(4).forEach { suggestion ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        titleInput = suggestion
                                        onRenameFolder(suggestion)
                                        editingTitle = false
                                    }
                            ) {
                                Text(
                                    text = suggestion,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                } else if (!folderHideTitle && !oneUi.folderStyle) {
                    Spacer(modifier = Modifier.height(10.dp))
                    val heading = if (folderShowCount) {
                        "${folder.title} (${folder.items.size})"
                    } else {
                        folder.title
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!settings.lockLayout) {
                            IconButton(
                                onClick = onRequestAddApp,
                                enabled = !isClosing
                            ) {
                                Icon(
                                    Icons.Rounded.Add,
                                    contentDescription = "Add app to folder",
                                    tint = subtleIconTint,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(enabled = !isClosing) { editingTitle = true }
                                .padding(horizontal = 6.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = heading,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Medium
                                ),
                                color = cardTextColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                        if (!settings.lockLayout) {
                            IconButton(
                                onClick = { isEditingItems = !isEditingItems },
                                enabled = !isClosing
                            ) {
                                Icon(
                                    if (isEditingItems) Icons.Rounded.Check else Icons.Outlined.Edit,
                                    contentDescription = "Edit folder apps",
                                    tint = if (isEditingItems) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        subtleIconTint
                                    },
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppActionSheet(
    app: AppEntry,
    externalDrawable: Drawable?,
    settings: LauncherSettings,
    isFromHome: Boolean,
    onDismiss: () -> Unit,
    onOpenApp: () -> Unit,
    onPlaceOnHomePage: (Int) -> Unit,
    onRemoveFromHome: (() -> Unit)?,
    onMoveOnHome: (() -> Unit)?,
    onRenameApp: (String?) -> Unit,
    onToggleHide: () -> Unit,
    onAppInfo: () -> Unit,
    onUninstall: () -> Unit
) {
    val oneUi = LocalOneUiConfig.current
    var showRenameDialog by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        shape = if (oneUi.dialogs) {
            RoundedCornerShape(topStart = oneUi.cardCornerDp, topEnd = oneUi.cardCornerDp)
        } else {
            RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        },
        containerColor = if (oneUi.dialogs) {
            MaterialTheme.colorScheme.surfaceContainerLowest
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppIconBadge(
                    app = app,
                    iconShape = settings.iconShape,
                    iconPackId = settings.selectedIconPackId,
                    themedIcon = settings.themedIconsInDrawer,
                    externalDrawable = externalDrawable,
                    size = 48.dp
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = app.displayLabel,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = app.packageName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            SheetActionItem(Icons.Outlined.OpenInNew, "Open app") {
                onDismiss()
                onOpenApp()
            }

            if (isFromHome && onMoveOnHome != null && !settings.lockLayout) {
                SheetActionItem(Icons.Outlined.GridView, "Move to another slot") {
                    onDismiss()
                    onMoveOnHome()
                }
            }

            if (isFromHome && onRemoveFromHome != null && !settings.lockLayout) {
                SheetActionItem(Icons.Outlined.RemoveCircleOutline, "Remove from Home screen") {
                    onDismiss()
                    onRemoveFromHome()
                }
            }

            if (!isFromHome && !settings.lockLayout) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilledTonalButton(
                        onClick = {
                            onPlaceOnHomePage(0)
                            onDismiss()
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Outlined.AddToHomeScreen, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Add to Home")
                    }
                    FilledTonalButton(
                        onClick = {
                            onPlaceOnHomePage(-1)
                            onDismiss()
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Pin to Dock")
                    }
                }
            }

            SheetActionItem(Icons.Outlined.Edit, "Rename label") {
                showRenameDialog = true
            }

            val isHidden = app.packageName in settings.hiddenPackages
            SheetActionItem(
                Icons.Outlined.VisibilityOff,
                if (isHidden) "Unhide from app drawer" else "Hide from app drawer"
            ) {
                onToggleHide()
                onDismiss()
            }

            SheetActionItem(Icons.Outlined.Info, "App info") {
                onDismiss()
                onAppInfo()
            }

            if (!app.isSystemApp) {
                SheetActionItem(
                    Icons.Outlined.DeleteOutline,
                    "Uninstall",
                    tint = MaterialTheme.colorScheme.error
                ) {
                    onDismiss()
                    onUninstall()
                }
            }
        }
    }

    if (showRenameDialog) {
        var text by remember { mutableStateOf(app.displayLabel) }
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            title = { Text("Rename app") },
            text = {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    singleLine = true,
                    label = { Text("Display label") }
                )
            },
            confirmButton = {
                FilledTonalButton(onClick = {
                    onRenameApp(text.takeIf { it.isNotBlank() && it != app.label })
                    showRenameDialog = false
                    onDismiss()
                }) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    onRenameApp(null)
                    showRenameDialog = false
                    onDismiss()
                }) {
                    Text("Reset default")
                }
            }
        )
    }
}

@Composable
private fun SheetActionItem(
    icon: ImageVector,
    label: String,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit
) {
    ListItem(
        headlineContent = {
            Text(label, color = tint, fontWeight = FontWeight.Medium)
        },
        leadingContent = {
            Icon(icon, contentDescription = null, tint = tint)
        },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    )
}

@Composable
fun QuickstepHomePopupDialog(
    settings: LauncherSettings,
    isEditMode: Boolean,
    onDismiss: () -> Unit,
    onSelectWallpaper: (WallpaperSource) -> Unit,
    onOpenWallpaperAndStyle: () -> Unit,
    onOpenWidgets: () -> Unit,
    onOpenAppsList: () -> Unit,
    onOpenSettings: () -> Unit,
    onToggleEditMode: () -> Unit
) {
    val oneUi = LocalOneUiConfig.current

    // One UI theme Home Screen bottom action tray
    if (oneUi.dialogs) {
        val trayShape = oneUi.cardShape
        val thumbShape = OneUiSquircleShape
        Dialog(
            onDismissRequest = onDismiss,
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) { detectTapGestures { onDismiss() } }
                    .padding(horizontal = 14.dp, vertical = 20.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 440.dp)
                        .fillMaxWidth()
                        .oneUi95GlassSurface(
                            shape = trayShape,
                            fillColor = if (settings.android17TransparencyEnabled) {
                                MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.88f)
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLowest
                            },
                            topHighlightAlpha = 0.48f,
                            bottomBorderAlpha = 0.16f
                        )
                        .pointerInput(Unit) { detectTapGestures { } }
                        .padding(horizontal = 16.dp, vertical = 18.dp)
                        .testTag("quickstep_home_popup"),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Home options",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                    // 4 authentic Samsung One UI bottom tray action tiles
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        OneUiTrayActionTile(
                            icon = Icons.Outlined.Palette,
                            label = "Wallpaper\nand style",
                            onClick = {
                                onDismiss()
                                onOpenWallpaperAndStyle()
                            },
                            modifier = Modifier.weight(1f)
                        )
                        OneUiTrayActionTile(
                            icon = Icons.Outlined.Widgets,
                            label = "Widgets",
                            onClick = {
                                onDismiss()
                                onOpenWidgets()
                            },
                            modifier = Modifier.weight(1f)
                        )
                        OneUiTrayActionTile(
                            icon = Icons.Outlined.GridView,
                            label = if (isEditMode) "Done\nediting" else "Edit\nlayout",
                            onClick = {
                                onDismiss()
                                onToggleEditMode()
                            },
                            modifier = Modifier.weight(1f)
                        )
                        OneUiTrayActionTile(
                            icon = Icons.Outlined.Settings,
                            label = "Settings",
                            onClick = {
                                onDismiss()
                                onOpenSettings()
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    // Quick wallpaper switcher strip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(64.dp)
                                .clip(thumbShape)
                                .background(MaterialTheme.colorScheme.secondaryContainer)
                                .then(
                                    if (settings.wallpaperSource == WallpaperSource.SYSTEM_TRANSPARENT) {
                                        Modifier.border(2.dp, MaterialTheme.colorScheme.primary, thumbShape)
                                    } else Modifier
                                )
                                .clickable { onSelectWallpaper(WallpaperSource.SYSTEM_TRANSPARENT) },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Outlined.Wallpaper,
                                    contentDescription = "System wallpaper",
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "System",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                        QuickWallpaperThumb(
                            drawableRes = R.drawable.img_wallpaper_pixel_canyon,
                            label = "Canyon",
                            selected = settings.wallpaperSource == WallpaperSource.PIXEL_CANYON,
                            onClick = { onSelectWallpaper(WallpaperSource.PIXEL_CANYON) },
                            modifier = Modifier.weight(1f),
                            heightDp = 64
                        )
                        QuickWallpaperThumb(
                            drawableRes = R.drawable.img_wallpaper_pixel_bloom,
                            label = "Bloom",
                            selected = settings.wallpaperSource == WallpaperSource.PIXEL_BLOOM,
                            onClick = { onSelectWallpaper(WallpaperSource.PIXEL_BLOOM) },
                            modifier = Modifier.weight(1f),
                            heightDp = 64
                        )
                        QuickWallpaperThumb(
                            drawableRes = R.drawable.img_wallpaper_pixel_obsidian,
                            label = "Obsidian",
                            selected = settings.wallpaperSource == WallpaperSource.PIXEL_OBSIDIAN,
                            onClick = { onSelectWallpaper(WallpaperSource.PIXEL_OBSIDIAN) },
                            modifier = Modifier.weight(1f),
                            heightDp = 64
                        )
                    }
                }
            }
        }
        return
    }

    val m3ePopup = LocalM3ExpressiveConfig.current
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = if (m3ePopup.active) RoundedCornerShape(34.dp) else RoundedCornerShape(28.dp),
            color = if (settings.android17TransparencyEnabled) {
                MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.94f)
            } else {
                MaterialTheme.colorScheme.surfaceContainerLow
            },
            tonalElevation = 8.dp,
            shadowElevation = 14.dp,
            modifier = Modifier
                .widthIn(max = 316.dp)
                .heightIn(max = 520.dp)
                .fillMaxWidth()
                .testTag("quickstep_home_popup")
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(12.dp)
            ) {
                // Quick Wallpaper Thumbnails
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(88.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.secondaryContainer)
                            .then(
                                if (settings.wallpaperSource == WallpaperSource.SYSTEM_TRANSPARENT) {
                                    Modifier.border(2.5.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(14.dp))
                                } else Modifier
                            )
                            .clickable { onSelectWallpaper(WallpaperSource.SYSTEM_TRANSPARENT) },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Outlined.Wallpaper,
                                contentDescription = "System wallpaper",
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "System",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                    QuickWallpaperThumb(
                        drawableRes = R.drawable.img_wallpaper_pixel_canyon,
                        label = "Canyon",
                        selected = settings.wallpaperSource == WallpaperSource.PIXEL_CANYON,
                        onClick = { onSelectWallpaper(WallpaperSource.PIXEL_CANYON) },
                        modifier = Modifier.weight(1f)
                    )
                    QuickWallpaperThumb(
                        drawableRes = R.drawable.img_wallpaper_pixel_bloom,
                        label = "Bloom",
                        selected = settings.wallpaperSource == WallpaperSource.PIXEL_BLOOM,
                        onClick = { onSelectWallpaper(WallpaperSource.PIXEL_BLOOM) },
                        modifier = Modifier.weight(1f)
                    )
                    QuickWallpaperThumb(
                        drawableRes = R.drawable.img_wallpaper_pixel_obsidian,
                        label = "Obsidian",
                        selected = settings.wallpaperSource == WallpaperSource.PIXEL_OBSIDIAN,
                        onClick = { onSelectWallpaper(WallpaperSource.PIXEL_OBSIDIAN) },
                        modifier = Modifier.weight(1f)
                    )
                }

                val transparentPopup = settings.android17TransparencyEnabled
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    PopupMenuRow(Icons.Outlined.Palette, "Wallpaper & style", transparentPopup) {
                        onDismiss()
                        onOpenWallpaperAndStyle()
                    }
                    PopupMenuRow(Icons.Outlined.Widgets, "Widgets", transparentPopup) {
                        onDismiss()
                        onOpenWidgets()
                    }
                    PopupMenuRow(Icons.Outlined.Apps, "Apps list", transparentPopup) {
                        onDismiss()
                        onOpenAppsList()
                    }
                    PopupMenuRow(
                        Icons.Outlined.GridView,
                        if (isEditMode) "Done editing layout" else "Edit home layout",
                        transparentPopup
                    ) {
                        onDismiss()
                        onToggleEditMode()
                    }
                    PopupMenuRow(Icons.Outlined.Settings, "Home settings", transparentPopup) {
                        onDismiss()
                        onOpenSettings()
                    }
                }
            }
        }
    }
}

@Composable
private fun OneUiTrayActionTile(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val oneUi = LocalOneUiConfig.current
    Column(
        modifier = modifier
            .oneUiPressScale(enabled = oneUi.animations, motionScale = oneUi.motionScale)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(OneUiSquircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(22.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Medium,
                lineHeight = 14.sp
            ),
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            maxLines = 2
        )
    }
}

@Composable
private fun QuickWallpaperThumb(
    drawableRes: Int,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    heightDp: Int = 88
) {
    val oneUi = LocalOneUiConfig.current
    val shape = if (oneUi.dialogs || oneUi.squircleIcons) OneUiSquircleShape else RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .height(heightDp.dp)
            .clip(shape)
            .then(
                if (selected) Modifier.border(2.5.dp, MaterialTheme.colorScheme.primary, shape)
                else Modifier
            )
            .clickable(onClick = onClick)
    ) {
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = label,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        if (selected) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(5.dp)
                    .size(20.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "Selected",
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(13.dp)
                )
            }
        }
    }
}

@Composable
private fun PopupMenuRow(
    icon: ImageVector,
    label: String,
    transparentPopup: Boolean = true,
    onClick: () -> Unit
) {
    val oneUi = LocalOneUiConfig.current
    val m3e = LocalM3ExpressiveConfig.current
    val rowShape = when {
        oneUi.dialogs -> RoundedCornerShape(16.dp)
        m3e.active -> RoundedCornerShape(18.dp)
        else -> RoundedCornerShape(14.dp)
    }
    Surface(
        shape = rowShape,
        color = if (transparentPopup) {
            (if (oneUi.dialogs) MaterialTheme.colorScheme.surfaceContainerLow else MaterialTheme.colorScheme.surfaceContainerLowest).copy(alpha = 0.72f)
        } else {
            if (oneUi.dialogs) MaterialTheme.colorScheme.surfaceContainerLow else MaterialTheme.colorScheme.surfaceContainerLowest
        },
        modifier = Modifier
            .fillMaxWidth()
            .then(
                when {
                    oneUi.animations -> Modifier.oneUiPressScale(enabled = true, motionScale = oneUi.motionScale, pressedScale = 0.98f)
                    m3e.spatialMotion -> Modifier.m3ExpressivePress(enabled = true, pressedScale = 0.965f)
                    else -> Modifier
                }
            )
            .clip(rowShape)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WidgetPickerSheet(
    onDismiss: () -> Unit,
    onSelectWidget: (WidgetType) -> Unit
) {
    val oneUi = LocalOneUiConfig.current
    val isOneUi = oneUi.homeStyle || oneUi.dialogs
    val m3e = LocalM3ExpressiveConfig.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        shape = if (isOneUi) {
            RoundedCornerShape(topStart = oneUi.cardCornerDp, topEnd = oneUi.cardCornerDp)
        } else {
            RoundedCornerShape(topStart = if (m3e.active) 34.dp else 28.dp, topEnd = if (m3e.active) 34.dp else 28.dp)
        },
        containerColor = if (isOneUi) {
            MaterialTheme.colorScheme.surfaceContainerLowest
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (isOneUi) "One UI Widgets" else "Material 3 Expressive Widgets",
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                text = if (isOneUi) {
                    "One UI theme widgets ready for Home"
                } else {
                    "Expressive interactive cards ready for any workspace page"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            for (wt in WidgetType.entries) {
                val cardShape = if (m3e.active && !isOneUi) RoundedCornerShape(24.dp) else RoundedCornerShape(20.dp)
                Surface(
                    shape = cardShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier
                        .fillMaxWidth()
                        .m3ExpressivePress(enabled = m3e.spatialMotion && !isOneUi, pressedScale = 0.97f)
                        .clip(cardShape)
                        .clickable {
                            onSelectWidget(wt)
                            onDismiss()
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(wt.title, style = MaterialTheme.typography.titleMedium)
                            Text(
                                wt.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Surface(
                            shape = if (m3e.organicShapes && !isOneUi) M3ExpressiveShapes.cookie9() else RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                "${wt.spanCols}×${wt.spanRows}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppPickerSheet(
    title: String,
    apps: List<AppEntry>,
    externalPackIcons: Map<String, Drawable>,
    iconShape: IconShape,
    iconPackId: String,
    themedIcons: Boolean,
    onDismiss: () -> Unit,
    onPickApp: (AppEntry) -> Unit
) {
    var filter by remember { mutableStateOf("") }
    val filtered = remember(apps, filter) {
        if (filter.isBlank()) apps else apps.filter {
            it.displayLabel.contains(filter, ignoreCase = true)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 520.dp)
                .padding(horizontal = 16.dp)
                .padding(bottom = 16.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
            )
            OutlinedTextField(
                value = filter,
                onValueChange = { filter = it },
                placeholder = { Text("Filter apps...") },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            )
            LazyColumn {
                items(filtered, key = { it.componentKey }) { app ->
                    ListItem(
                        headlineContent = { Text(app.displayLabel, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        leadingContent = {
                            AppIconBadge(
                                app = app,
                                iconShape = iconShape,
                                iconPackId = iconPackId,
                                themedIcon = themedIcons,
                                externalDrawable = externalPackIcons[app.componentKey],
                                size = 40.dp
                            )
                        },
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                onPickApp(app)
                                onDismiss()
                            }
                    )
                }
            }
        }
    }
}
