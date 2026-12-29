package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.graphics.drawable.Drawable
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.net.Uri
import android.os.Build
import android.provider.AlarmClock
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import coil.compose.AsyncImage
import com.example.R
import com.example.model.AppEntry
import com.example.model.DoubleTapAction
import com.example.model.GoogleSearchBehavior
import com.example.model.HomeItem
import com.example.model.LabFeature
import com.example.model.LauncherSettings
import com.example.model.SwipeDownAction
import com.example.model.WallpaperSource
import com.example.model.hasFeature
import com.example.ui.LauncherUiState
import com.example.ui.LauncherViewModel
import com.example.ui.components.AppActionSheet
import com.example.ui.components.AppIconBadge
import com.example.ui.components.AppPickerSheet
import com.example.ui.components.AtAGlanceHeader
import com.example.ui.components.BuiltInWidgetCard
import com.example.ui.components.FolderIconBadge
import com.example.ui.components.FolderOpenDialog
import com.example.ui.components.HomeLiveHudBar
import com.example.ui.components.LauncherItemTouchCoordinator
import com.example.ui.components.LocalLauncherBlurConfig
import com.example.ui.components.LocalLauncherTouchCoordinator
import com.example.ui.components.PixelDockSearchPill
import com.example.ui.components.QuickstepHomePopupDialog
import com.example.ui.components.WallpaperAtmosphereOverlays
import com.example.ui.components.WidgetPickerSheet
import com.example.ui.components.WindowBackdropBlurEffect
import com.example.ui.components.launcherItemGesture
import com.example.ui.components.rememberCpuBlurredWallpaper
import com.example.ui.theme.LocalM3ExpressiveConfig
import com.example.ui.theme.LocalOneUiConfig
import com.example.ui.theme.OneUi95HomeFinderPill
import com.example.ui.theme.OneUiMotion
import com.example.ui.theme.oneUi95GlassSurface
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sqrt

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

private sealed class ActiveDragPayload {
    data class FromDrawer(val app: AppEntry) : ActiveDragPayload()
    data class FromHome(val item: HomeItem) : ActiveDragPayload()
}

private sealed class HoveredDropTarget {
    data object None : HoveredDropTarget()
    data object RemoveZone : HoveredDropTarget()
    data class GridSlot(val page: Int, val row: Int, val col: Int) : HoveredDropTarget()
    data class DockSlot(val col: Int) : HoveredDropTarget()
}

@Composable
fun HomeLauncherScreen(
    uiState: LauncherUiState,
    externalPackIcons: Map<String, Drawable>,
    viewModel: LauncherViewModel,
    onNavigateToSettings: (String) -> Unit,
    onRequestDefaultHome: () -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val settings = uiState.settings
    val oneUi = LocalOneUiConfig.current
    val m3e = LocalM3ExpressiveConfig.current
    val allAppsByKey = remember(uiState.installedApps) {
        uiState.installedApps.associateBy { it.componentKey }
    }
    val itemsByPage = remember(uiState.homeItems) {
        uiState.homeItems.groupBy { it.page }
    }

    val keepScreenOn = settings.hasFeature(LabFeature.POWER_PREVENT_SCREEN_TIMEOUT)
    DisposableEffect(view, keepScreenOn) {
        view.keepScreenOn = keepScreenOn
        onDispose {
            if (keepScreenOn) view.keepScreenOn = false
        }
    }

    val pagerState = rememberPagerState(pageCount = { settings.homePageCount.coerceAtLeast(1) })
    val drawerAnim = remember { Animatable(0f) } // 0 = home, 1 = drawer open
    var drawerAnimJob by remember { mutableStateOf<Job?>(null) }
    var focusSearchOnOpen by remember { mutableStateOf(false) }

    val latestWallpaperSource by rememberUpdatedState(settings.wallpaperSource)
    val latestHapticEnabled by rememberUpdatedState(settings.hapticFeedback)
    DisposableEffect(settings.shakeToShuffleWallpaper) {
        if (!settings.shakeToShuffleWallpaper) {
            onDispose { }
        } else {
            val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
            val accelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
            var lastShakeTimestamp = 0L
            val builtInWallpapers = listOf(
                WallpaperSource.PIXEL_CANYON,
                WallpaperSource.PIXEL_BLOOM,
                WallpaperSource.PIXEL_OBSIDIAN
            )
            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    val x = event.values[0]
                    val y = event.values[1]
                    val z = event.values[2]
                    val magnitude = sqrt(x * x + y * y + z * z)
                    val deltaFromGravity = abs(magnitude - SensorManager.GRAVITY_EARTH)
                    val now = System.currentTimeMillis()
                    if (deltaFromGravity > 14.5f && now - lastShakeTimestamp > 1400L) {
                        lastShakeTimestamp = now
                        val currentIdx = builtInWallpapers.indexOf(latestWallpaperSource)
                        val nextWallpaper = builtInWallpapers[(currentIdx + 1) % builtInWallpapers.size]
                        viewModel.updateSettings { it.copy(wallpaperSource = nextWallpaper) }
                        if (latestHapticEnabled) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                        scope.launch {
                            snackbarHostState.showSnackbar("Wallpaper shuffled to ${nextWallpaper.label}")
                        }
                    }
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
            }
            if (accelerometer != null) {
                sensorManager.registerListener(listener, accelerometer, SensorManager.SENSOR_DELAY_UI)
            }
            onDispose {
                sensorManager?.unregisterListener(listener)
            }
        }
    }

    // Interactive states
    var isEditMode by remember { mutableStateOf(false) }
    var movingItemId by remember { mutableStateOf<String?>(null) }
    var openFolderId by remember { mutableStateOf<String?>(null) }
    var isFolderClosing by remember { mutableStateOf(false) }
    var folderAnimProgress by remember { mutableFloatStateOf(0f) }
    var selectedAppForSheet by remember { mutableStateOf<Pair<AppEntry, HomeItem.AppShortcut?>?>(null) }
    var showHomeMenu by remember { mutableStateOf(false) }
    var showWidgetPicker by remember { mutableStateOf(false) }
    var pickAppTargetSlot by remember { mutableStateOf<Triple<Int, Int, Int>?>(null) }
    var pickAppForFolderId by remember { mutableStateOf<String?>(null) }
    var editingNoteWidget by remember { mutableStateOf<HomeItem.WidgetCard?>(null) }

    // Live Drag-and-Drop state (Arrange on Home & Add from Drawer)
    var activeDragPayload by remember { mutableStateOf<ActiveDragPayload?>(null) }
    var dragFingerInRoot by remember { mutableStateOf(Offset.Zero) }
    var gridBoundsInRoot by remember { mutableStateOf(Rect.Zero) }
    var dockBoundsInRoot by remember { mutableStateOf(Rect.Zero) }
    var removeZoneBoundsInRoot by remember { mutableStateOf(Rect.Zero) }
    val folderBoundsMap = remember { mutableStateMapOf<String, Rect>() }
    val touchCoordinator = remember { LauncherItemTouchCoordinator() }

    val isDraggingFromDrawer = activeDragPayload is ActiveDragPayload.FromDrawer

    val snappyDrawer = settings.hasFeature(LabFeature.ANIM_SNAPPY_SPRINGS)
    val slowDrawer = settings.hasFeature(LabFeature.ANIM_SLOW_CINEMATIC)
    val bouncyDrawer = settings.hasFeature(LabFeature.ANIM_BOUNCY_DRAWER)
    val fadeOnlyDrawer = settings.hasFeature(LabFeature.ANIM_FADE_ONLY_DRAWER)
    val homeTiltOnDrawer = settings.hasFeature(LabFeature.ANIM_HOME_ROTATE_TILT)
    val guardMenuToEdit = settings.hasFeature(LabFeature.GESTURE_DISABLE_LONG_PRESS_HOME)
    val extraFolderHaptic = settings.hasFeature(LabFeature.GESTURE_EXTRA_STRONG_HAPTIC)
    val launchSnackbarToast = settings.hasFeature(LabFeature.POWER_SNACKBAR_LAUNCH_TOAST)
    val showQuickSettingsFab = settings.hasFeature(LabFeature.POWER_QUICK_SETTINGS_FAB)
    val hideLabelShadows = settings.hasFeature(LabFeature.HOME_HIDE_STATUS_BAR_SHADOW)
    val compactTopMargin = settings.hasFeature(LabFeature.HOME_COMPACT_TOP_MARGIN)
    val hidePageIndicator = settings.hasFeature(LabFeature.HOME_HIDE_PAGE_INDICATOR)
    val pillPageIndicator = settings.hasFeature(LabFeature.HOME_PILL_PAGE_INDICATOR)
    val tapDotsSwitchPage = settings.hasFeature(LabFeature.GESTURE_TAP_DOTS_SWITCH_PAGE)
    val glanceOpensSettings = settings.hasFeature(LabFeature.GESTURE_AT_A_GLANCE_OPENS_SETTINGS)
    val gLogoShufflesWall = settings.hasFeature(LabFeature.GESTURE_AT_A_GLANCE_SHUFFLES_WALLPAPER)
    val smoothPageFade = settings.hasFeature(LabFeature.ANIM_SMOOTH_PAGE_FADE)
    val tightDockGap = settings.hasFeature(LabFeature.DOCK_HIDE_DIVIDER_GAP)
    val hideDockSearchInEdit = settings.hasFeature(LabFeature.DOCK_HIDE_IN_EDIT_MODE)
    val swapSearchAboveDock = settings.hasFeature(LabFeature.DOCK_SWAP_SEARCH_ABOVE_ICONS)
    val dimDockIcons = settings.hasFeature(LabFeature.DOCK_DIM_UNFOCUSED_ICONS)
    val dockCapsuleGlow = settings.hasFeature(LabFeature.DOCK_CAPSULE_BADGE_GLOW)
    val requireEditToDrag = settings.hasFeature(LabFeature.GESTURE_PINCH_PROTECT_DRAG)

    fun launchWithOptionalToast(packageName: String, activityName: String, displayLabel: String?) {
        if (launchSnackbarToast && !displayLabel.isNullOrBlank()) {
            scope.launch {
                snackbarHostState.showSnackbar("Launching $displayLabel")
            }
        }
        viewModel.launchComponent(packageName, activityName)
    }

    fun snapDrawerTo(progress: Float) {
        val clamped = progress.coerceIn(0f, 1f)
        drawerAnimJob?.cancel()
        drawerAnimJob = scope.launch(start = CoroutineStart.UNDISPATCHED) {
            drawerAnim.snapTo(clamped)
        }
    }

    fun openDrawer(focusSearch: Boolean = false, initialVelocity: Float = 0f) {
        if (openFolderId != null) {
            openFolderId = null
            isFolderClosing = false
            folderAnimProgress = 0f
        }
        focusSearchOnOpen = focusSearch
        drawerAnimJob?.cancel()
        if (oneUi.animations) {
            val dur = OneUiMotion.scaledDuration(320, oneUi.motionScale)
            drawerAnimJob = scope.launch {
                drawerAnim.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = dur, easing = OneUiMotion.SineInOut90),
                    initialVelocity = initialVelocity
                )
            }
            return
        }
        val stiffness = when {
            snappyDrawer -> 720f
            slowDrawer -> 240f
            m3e.spatialMotion -> 380f
            else -> 460f
        }
        val damping = when {
            bouncyDrawer -> 0.58f
            m3e.spatialMotion -> 0.64f
            else -> 0.88f
        }
        drawerAnimJob = scope.launch {
            drawerAnim.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = damping,
                    stiffness = stiffness
                ),
                initialVelocity = initialVelocity
            )
        }
    }

    fun closeDrawer(initialVelocity: Float = 0f) {
        focusSearchOnOpen = false
        viewModel.updateSearchQuery("")
        drawerAnimJob?.cancel()
        if (oneUi.animations) {
            val dur = OneUiMotion.scaledDuration(260, oneUi.motionScale)
            drawerAnimJob = scope.launch {
                drawerAnim.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(durationMillis = dur, easing = OneUiMotion.SineInOut90),
                    initialVelocity = initialVelocity
                )
            }
            return
        }
        val stiffness = when {
            snappyDrawer -> 760f
            slowDrawer -> 260f
            m3e.spatialMotion -> 460f
            else -> 520f
        }
        val damping = when {
            bouncyDrawer -> 0.66f
            m3e.spatialMotion -> 0.74f
            else -> 0.92f
        }
        drawerAnimJob = scope.launch {
            drawerAnim.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = damping,
                    stiffness = stiffness
                ),
                initialVelocity = initialVelocity
            )
        }
    }

    val isDrawerVisible by remember { derivedStateOf { drawerAnim.value > 0.002f && !isDraggingFromDrawer } }
    val isDrawerOpen by remember { derivedStateOf { drawerAnim.value > 0.55f && !isDraggingFromDrawer } }

    BackHandler(enabled = isEditMode && openFolderId == null && !isDrawerOpen && !showHomeMenu) {
        movingItemId = null
        isEditMode = false
    }

    val labelShadow = remember(hideLabelShadows) {
        if (hideLabelShadows) null else Shadow(
            color = Color.Black.copy(alpha = 0.60f),
            offset = Offset(0f, 2f),
            blurRadius = 6f
        )
    }

    CompositionLocalProvider(LocalLauncherTouchCoordinator provides touchCoordinator) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .testTag("launcher_root")
    ) {
        val density = LocalDensity.current
        val screenWidthPx = with(density) { maxWidth.toPx() }.coerceAtLeast(1f)
        val screenHeightPx = with(density) { maxHeight.toPx() }.coerceAtLeast(1f)
        val isLandscape = maxWidth > maxHeight
        val isTablet = maxWidth >= 600.dp
        val isCompactHeight = maxHeight < 520.dp

        val effectiveGridRows = when {
            isCompactHeight && settings.gridRows > settings.gridColumns -> settings.gridColumns
            else -> settings.gridRows
        }
        val effectiveGridColumns = when {
            isCompactHeight && settings.gridRows > settings.gridColumns -> settings.gridRows
            isTablet && isLandscape -> settings.gridColumns.coerceAtLeast(6)
            else -> settings.gridColumns
        }

        // Android 12+ (API 31+) native live window behind-blur for the open App Drawer
        // Works seamlessly with System Live Wallpaper as well as built-in/custom wallpapers.
        val drawerBlurAllowed = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            settings.android17TransparencyEnabled &&
            settings.drawerBlurEnabled &&
            !settings.hasFeature(LabFeature.WALL_HIDE_DRAWER_BLUR)
        val maxWindowBlurPx = with(density) { 26.dp.toPx() }.roundToInt().coerceIn(24, 72)

        LaunchedEffect(drawerBlurAllowed, maxWindowBlurPx) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return@LaunchedEffect
            val window = context.findActivity()?.window ?: return@LaunchedEffect
            if (!drawerBlurAllowed) {
                val lp = window.attributes
                if (lp.blurBehindRadius != 0 || (lp.flags and WindowManager.LayoutParams.FLAG_BLUR_BEHIND) != 0) {
                    lp.blurBehindRadius = 0
                    lp.flags = lp.flags and WindowManager.LayoutParams.FLAG_BLUR_BEHIND.inv()
                    window.attributes = lp
                }
                runCatching { window.setBackgroundBlurRadius(0) }
                return@LaunchedEffect
            }
            snapshotFlow {
                val progress = if (activeDragPayload is ActiveDragPayload.FromDrawer) {
                    0f
                } else {
                    drawerAnim.value.coerceIn(0f, 1f)
                }
                (progress * maxWindowBlurPx).roundToInt()
            }
                .distinctUntilChanged()
                .collect { radiusPx ->
                    if (radiusPx > 0) {
                        window.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
                        val lp = window.attributes
                        if (lp.blurBehindRadius != radiusPx) {
                            lp.blurBehindRadius = radiusPx
                            window.attributes = lp
                        }
                        runCatching { window.setBackgroundBlurRadius(radiusPx) }
                    } else {
                        val lp = window.attributes
                        if (lp.blurBehindRadius != 0 || (lp.flags and WindowManager.LayoutParams.FLAG_BLUR_BEHIND) != 0) {
                            lp.blurBehindRadius = 0
                            lp.flags = lp.flags and WindowManager.LayoutParams.FLAG_BLUR_BEHIND.inv()
                            window.attributes = lp
                        }
                        runCatching { window.setBackgroundBlurRadius(0) }
                    }
                }
        }

        DisposableEffect(Unit) {
            onDispose {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    val window = context.findActivity()?.window ?: return@onDispose
                    val lp = window.attributes
                    if (lp.blurBehindRadius != 0 || (lp.flags and WindowManager.LayoutParams.FLAG_BLUR_BEHIND) != 0) {
                        lp.blurBehindRadius = 0
                        lp.flags = lp.flags and WindowManager.LayoutParams.FLAG_BLUR_BEHIND.inv()
                        window.attributes = lp
                    }
                    runCatching { window.setBackgroundBlurRadius(0) }
                }
            }
        }

        val hoveredTarget by remember(
            effectiveGridColumns,
            effectiveGridRows,
            settings.hotseatCount,
            settings.showHotseat
        ) {
            derivedStateOf {
                val payload = activeDragPayload ?: return@derivedStateOf HoveredDropTarget.None
                val pos = dragFingerInRoot
                if (payload is ActiveDragPayload.FromHome && removeZoneBoundsInRoot.contains(pos)) {
                    return@derivedStateOf HoveredDropTarget.RemoveZone
                }
                if (settings.showHotseat && dockBoundsInRoot.contains(pos)) {
                    val colW = (dockBoundsInRoot.width / settings.hotseatCount.coerceAtLeast(1)).coerceAtLeast(1f)
                    val col = ((pos.x - dockBoundsInRoot.left) / colW).toInt()
                        .coerceIn(0, settings.hotseatCount - 1)
                    return@derivedStateOf HoveredDropTarget.DockSlot(col)
                }
                if (gridBoundsInRoot.contains(pos)) {
                    val colW = (gridBoundsInRoot.width / effectiveGridColumns.coerceAtLeast(1)).coerceAtLeast(1f)
                    val rowH = (gridBoundsInRoot.height / effectiveGridRows.coerceAtLeast(1)).coerceAtLeast(1f)
                    val col = ((pos.x - gridBoundsInRoot.left) / colW).toInt()
                        .coerceIn(0, effectiveGridColumns - 1)
                    val row = ((pos.y - gridBoundsInRoot.top) / rowH).toInt()
                        .coerceIn(0, effectiveGridRows - 1)
                    return@derivedStateOf HoveredDropTarget.GridSlot(pagerState.currentPage, row, col)
                }
                HoveredDropTarget.None
            }
        }

        // Edge-dwell page turning while dragging an app/folder across workspace pages
        val edgeWidthPx = with(density) { 42.dp.toPx() }
        val dragEdgeZone by remember(edgeWidthPx) {
            derivedStateOf {
                if (activeDragPayload == null || gridBoundsInRoot == Rect.Zero) 0
                else {
                    val x = dragFingerInRoot.x
                    val y = dragFingerInRoot.y
                    when {
                        y < gridBoundsInRoot.top || y > gridBoundsInRoot.bottom -> 0
                        x < gridBoundsInRoot.left + edgeWidthPx -> -1
                        x > gridBoundsInRoot.right - edgeWidthPx -> 1
                        else -> 0
                    }
                }
            }
        }
        LaunchedEffect(dragEdgeZone, pagerState.currentPage, settings.homePageCount) {
            if (dragEdgeZone == -1 && pagerState.currentPage > 0) {
                delay(450L)
                pagerState.animateScrollToPage(pagerState.currentPage - 1)
            } else if (dragEdgeZone == 1 && pagerState.currentPage < pagerState.pageCount - 1) {
                delay(450L)
                pagerState.animateScrollToPage(pagerState.currentPage + 1)
            }
        }

        fun handleDrop(payload: ActiveDragPayload, target: HoveredDropTarget) {
            when (payload) {
                is ActiveDragPayload.FromHome -> {
                    when (target) {
                        HoveredDropTarget.RemoveZone -> {
                            viewModel.removeHomeItem(payload.item.id)
                        }
                        is HoveredDropTarget.GridSlot -> {
                            viewModel.moveHomeItem(payload.item.id, target.page, target.row, target.col)
                        }
                        is HoveredDropTarget.DockSlot -> {
                            viewModel.moveHomeItem(payload.item.id, -1, 0, target.col)
                        }
                        HoveredDropTarget.None -> Unit
                    }
                }
                is ActiveDragPayload.FromDrawer -> {
                    val placed = when (target) {
                        is HoveredDropTarget.GridSlot -> {
                            viewModel.placeAppOnHome(payload.app, target.page, target.row, target.col)
                        }
                        is HoveredDropTarget.DockSlot -> {
                            viewModel.placeAppOnHome(payload.app, -1, 0, target.col)
                        }
                        else -> false
                    }
                    if (placed) {
                        scope.launch {
                            snackbarHostState.showSnackbar("Added ${payload.app.displayLabel} to Home")
                        }
                    }
                    focusSearchOnOpen = false
                    viewModel.updateSearchQuery("")
                    snapDrawerTo(0f)
                }
            }
            activeDragPayload = null
        }

        // 1. Wallpaper Layer (Zero-lag CPU + GPU hybrid blur crossfade via graphicsLayer)
        val hasOverlaySheet = showHomeMenu || showWidgetPicker || selectedAppForSheet != null ||
            pickAppTargetSlot != null || pickAppForFolderId != null || editingNoteWidget != null
        WallpaperBackdrop(
            settings = settings,
            pageOffsetProvider = {
                (pagerState.currentPage + pagerState.currentPageOffsetFraction) /
                    settings.homePageCount.coerceAtLeast(1).toFloat()
            },
            drawerProgressProvider = {
                if (isDraggingFromDrawer) 0f else drawerAnim.value.coerceIn(0f, 1f)
            },
            folderProgressProvider = { folderAnimProgress.coerceIn(0f, 1f) },
            hasModalOverlay = hasOverlaySheet,
            focusDimActive = uiState.focusDimActive
        )

        // 2. Home Workspace + Dock Layer (deferred graphicsLayer transform for 120fps drawer slide)
        val currentOpenFolderId by rememberUpdatedState(openFolderId)
        val dragRangePx = (screenHeightPx * 0.44f).coerceAtLeast(1f)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .zIndex(1f)
                .graphicsLayer {
                    val p = if (isDraggingFromDrawer) 0f else drawerAnim.value.coerceIn(0f, 1f)
                    val s = 1f - (p * 0.055f)
                    scaleX = s
                    scaleY = s
                    translationY = -p * (screenHeightPx * 0.03f)
                    if (homeTiltOnDrawer) {
                        rotationZ = -p * 2.5f
                    }
                    alpha = (1f - p * 1.45f).coerceIn(0f, 1f)
                }
                .pointerInput(settings.swipeUpToOpenDrawer, settings.swipeDownAction, settings.doubleTapAction, dragRangePx) {
                    var totalDragY = 0f
                    var allowVerticalDrag = false
                    val velocityTracker = VelocityTracker()
                    detectVerticalDragGestures(
                        onDragStart = {
                            allowVerticalDrag = (
                                currentOpenFolderId == null &&
                                    activeDragPayload == null &&
                                    !touchCoordinator.isItemLongPressOrDragActive
                                )
                            totalDragY = 0f
                            velocityTracker.resetTracking()
                        },
                        onVerticalDrag = { change, dragAmount ->
                            if (!allowVerticalDrag || activeDragPayload != null || touchCoordinator.isItemLongPressOrDragActive) {
                                return@detectVerticalDragGestures
                            }
                            totalDragY += dragAmount
                            velocityTracker.addPosition(change.uptimeMillis, Offset(0f, totalDragY))
                            if (settings.swipeUpToOpenDrawer && totalDragY < 0f) {
                                val next = (-totalDragY / dragRangePx).coerceIn(0f, 1f)
                                snapDrawerTo(next)
                            }
                        },
                        onDragEnd = {
                            if (!allowVerticalDrag) return@detectVerticalDragGestures
                            val vy = velocityTracker.calculateVelocity().y
                            val normVel = (-vy / dragRangePx).coerceIn(-8f, 8f)
                            if (settings.swipeUpToOpenDrawer && (vy < -650f || drawerAnim.value > 0.22f) && (totalDragY < 0f || drawerAnim.value > 0.02f)) {
                                openDrawer(focusSearch = false, initialVelocity = normVel.coerceAtLeast(0f))
                            } else {
                                if (drawerAnim.value > 0f) {
                                    closeDrawer(initialVelocity = normVel.coerceAtMost(0f))
                                }
                                if (totalDragY > 140f) {
                                    when (settings.swipeDownAction) {
                                        SwipeDownAction.NONE -> Unit
                                        SwipeDownAction.HOME_SETTINGS -> onNavigateToSettings("settings")
                                        SwipeDownAction.WALLPAPER_PICKER -> onNavigateToSettings("settings/wallpaper")
                                    }
                                }
                            }
                        },
                        onDragCancel = {
                            if (allowVerticalDrag && drawerAnim.value > 0f) closeDrawer()
                        }
                    )
                }
                .pointerInput(settings.doubleTapAction, guardMenuToEdit, isEditMode) {
                    detectTapGestures(
                        onLongPress = {
                            if (currentOpenFolderId == null &&
                                activeDragPayload == null &&
                                selectedAppForSheet == null &&
                                !touchCoordinator.shouldBlockBackgroundGesture() &&
                                (!guardMenuToEdit || isEditMode)
                            ) {
                                if (settings.hapticFeedback) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                showHomeMenu = true
                            }
                        },
                        onDoubleTap = {
                            if (currentOpenFolderId != null ||
                                activeDragPayload != null ||
                                touchCoordinator.shouldBlockBackgroundGesture()
                            ) return@detectTapGestures
                            when (settings.doubleTapAction) {
                                DoubleTapAction.NONE -> Unit
                                DoubleTapAction.OPEN_SETTINGS -> onNavigateToSettings("settings")
                                DoubleTapAction.OPEN_RECENT_APP -> viewModel.launchLastUsedApp()
                                DoubleTapAction.TOGGLE_FOCUS_DIM -> viewModel.toggleFocusDim()
                            }
                        }
                    )
                },
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .then(if (isTablet) Modifier.widthIn(max = 960.dp) else Modifier)
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Vertical)),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Edit Mode Banner (keeps steady height during active drag so grid never shifts)
                AnimatedVisibility(visible = isEditMode) {
                    Surface(
                        shape = CircleShape,
                        color = if (settings.android17TransparencyEnabled) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.94f)
                        } else {
                            MaterialTheme.colorScheme.primaryContainer
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                            .alpha(if (activeDragPayload == null) 1f else 0f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (movingItemId != null) {
                                    "Drag icon or tap any slot to place"
                                } else {
                                    "Drag any app to rearrange · Tap + to add"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.weight(1f)
                            )
                            FilledTonalButton(
                                onClick = {
                                    movingItemId = null
                                    isEditMode = false
                                }
                            ) {
                                Icon(Icons.Outlined.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Done")
                            }
                        }
                    }
                }

                // Multi-page Pixel Home Workspace (beyondViewportPageCount keeps source page pointer alive during edge-drag page turns)
                HorizontalPager(
                    state = pagerState,
                    beyondViewportPageCount = 2,
                    userScrollEnabled = activeDragPayload == null && openFolderId == null,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) { pageIndex ->
                    val pageItems = itemsByPage[pageIndex].orEmpty()

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .then(
                                if (settings.depthPageTransition || smoothPageFade) {
                                    Modifier.graphicsLayer {
                                        val pageOffset = (pagerState.currentPage - pageIndex) +
                                            pagerState.currentPageOffsetFraction
                                        val absOffset = abs(pageOffset).coerceIn(0f, 1f)
                                        if (settings.depthPageTransition) {
                                            val scale = 1f - (absOffset * 0.10f)
                                            scaleX = scale
                                            scaleY = scale
                                            translationX = pageOffset * size.width * 0.08f
                                        }
                                        alpha = if (smoothPageFade) {
                                            1f - (absOffset * 0.48f)
                                        } else {
                                            1f - (absOffset * 0.28f)
                                        }
                                    }
                                } else {
                                    Modifier
                                }
                            )
                            .padding(
                                start = if (isTablet) 28.dp else 16.dp,
                                end = if (isTablet) 28.dp else 16.dp,
                                top = if (compactTopMargin || isCompactHeight) 0.dp else 8.dp,
                                bottom = if (isCompactHeight) 2.dp else 8.dp
                            )
                    ) {
                        // Live HUD (Khichadi mode) and At a Glance (optional mix-in on One UI Home)
                        if (pageIndex == 0 && !oneUi.homeStyle) {
                            HomeLiveHudBar(
                                settings = settings,
                                currentPage = pagerState.currentPage,
                                totalPages = pagerState.pageCount
                            )
                        }

                        if (pageIndex == 0 && settings.showAtAGlance && (!oneUi.homeStyle || oneUi.showAtAGlance)) {
                            AtAGlanceHeader(
                                showBattery = settings.atAGlanceShowBattery,
                                customGreeting = settings.atAGlanceCustomGreeting,
                                compactInline = isCompactHeight,
                                settings = settings,
                                onClick = {
                                    if (glanceOpensSettings) {
                                        onNavigateToSettings("settings")
                                    } else {
                                        val clockIntent = Intent(AlarmClock.ACTION_SHOW_ALARMS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        val opened = runCatching { context.startActivity(clockIntent); true }.getOrDefault(false)
                                        if (!opened) openDrawer(focusSearch = false)
                                    }
                                },
                                modifier = Modifier.padding(bottom = if (isCompactHeight) 2.dp else 8.dp)
                            )
                        }

                        // Workspace Grid
                        HomeGridArea(
                            pageIndex = pageIndex,
                            rows = effectiveGridRows,
                            columns = effectiveGridColumns,
                            pageItems = pageItems,
                            allAppsByKey = allAppsByKey,
                            externalPackIcons = externalPackIcons,
                            settings = settings,
                            isEditMode = isEditMode,
                            movingItemId = movingItemId,
                            openFolderId = openFolderId,
                            folderProgressProvider = { folderAnimProgress },
                            activeDragItemId = (activeDragPayload as? ActiveDragPayload.FromHome)?.item?.id,
                            hoveredGridSlot = (hoveredTarget as? HoveredDropTarget.GridSlot)?.takeIf { it.page == pageIndex },
                            labelShadow = labelShadow,
                            onGridBoundsChanged = { rect ->
                                if (pageIndex == pagerState.currentPage && !pagerState.isScrollInProgress) {
                                    val prev = gridBoundsInRoot
                                    if (abs(prev.left - rect.left) > 1.5f ||
                                        abs(prev.top - rect.top) > 1.5f ||
                                        abs(prev.width - rect.width) > 1.5f ||
                                        abs(prev.height - rect.height) > 1.5f
                                    ) {
                                        gridBoundsInRoot = rect
                                    }
                                }
                            },
                            onFolderBoundsChanged = { folderId, rect ->
                                if (!pagerState.isScrollInProgress && drawerAnim.value < 0.01f && openFolderId == null) {
                                    val prev = folderBoundsMap[folderId]
                                    if (prev == null ||
                                        abs(prev.left - rect.left) > 1.5f ||
                                        abs(prev.top - rect.top) > 1.5f ||
                                        abs(prev.width - rect.width) > 1.5f
                                    ) {
                                        folderBoundsMap[folderId] = rect
                                    }
                                }
                            },
                            onTapEmptySlot = { r, c ->
                                val moving = movingItemId
                                if (moving != null) {
                                    viewModel.moveHomeItem(moving, pageIndex, r, c)
                                    movingItemId = null
                                } else if (isEditMode) {
                                    pickAppTargetSlot = Triple(pageIndex, r, c)
                                }
                            },
                            onTapApp = { shortcut ->
                                val moving = movingItemId
                                if (moving != null) {
                                    viewModel.moveHomeItem(moving, pageIndex, shortcut.row, shortcut.col)
                                    movingItemId = null
                                } else {
                                    val entry = allAppsByKey[shortcut.componentKey]
                                    launchWithOptionalToast(
                                        shortcut.packageName,
                                        shortcut.activityName,
                                        shortcut.customLabel ?: entry?.displayLabel
                                    )
                                }
                            },
                            onLongPressMenuApp = { shortcut ->
                                if (activeDragPayload == null) {
                                    showHomeMenu = false
                                    val entry = allAppsByKey[shortcut.componentKey]
                                    if (entry != null) {
                                        selectedAppForSheet = entry to shortcut
                                    }
                                }
                            },
                            onTapFolder = { folder ->
                                val moving = movingItemId
                                if (moving != null) {
                                    viewModel.moveHomeItem(moving, pageIndex, folder.row, folder.col)
                                    movingItemId = null
                                } else if (openFolderId == null) {
                                    if (extraFolderHaptic) {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    }
                                    isFolderClosing = false
                                    folderAnimProgress = 0f
                                    openFolderId = folder.id
                                }
                            },
                            onLongPressMenuFolder = { folder ->
                                if (activeDragPayload == null && !settings.lockLayout) {
                                    showHomeMenu = false
                                    movingItemId = folder.id
                                    isEditMode = true
                                }
                            },
                            onTapWidget = { widget ->
                                if (widget.widgetType.name == "QUICK_NOTES") {
                                    editingNoteWidget = widget
                                } else {
                                    onNavigateToSettings("settings")
                                }
                            },
                            onLongPressMenuWidget = { widget ->
                                if (activeDragPayload == null && !settings.lockLayout) {
                                    showHomeMenu = false
                                    movingItemId = widget.id
                                    isEditMode = true
                                }
                            },
                            onDragStartItem = { item, pos ->
                                showHomeMenu = false
                                selectedAppForSheet = null
                                movingItemId = null
                                activeDragPayload = ActiveDragPayload.FromHome(item)
                                dragFingerInRoot = pos
                            },
                            onDragMoveItem = { pos ->
                                dragFingerInRoot = pos
                            },
                            onDragEndItem = { pos ->
                                dragFingerInRoot = pos
                                activeDragPayload?.let { handleDrop(it, hoveredTarget) }
                            },
                            onDragCancelItem = {
                                activeDragPayload = null
                            },
                            onRemoveItem = { viewModel.removeHomeItem(it) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Page Indicator Dots + Subtle Quickstep Drawer Handle Chevron
                val showPageRow = !hidePageIndicator || pagerState.isScrollInProgress
                if (showPageRow && (!isCompactHeight || pagerState.pageCount > 1 || !settings.showDockSearchBar)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = if (isCompactHeight) 2.dp else 4.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(pagerState.pageCount) { idx ->
                            val active = idx == pagerState.currentPage
                            if (oneUi.homeStyle && idx == 0) {
                                Icon(
                                    imageVector = Icons.Rounded.Home,
                                    contentDescription = "Home page",
                                    tint = if (active) Color.White else Color.White.copy(alpha = 0.48f),
                                    modifier = Modifier
                                        .padding(horizontal = 4.dp)
                                        .size(if (active) 13.dp else 11.dp)
                                        .then(
                                            if (tapDotsSwitchPage) {
                                                Modifier.clickable {
                                                    scope.launch { pagerState.animateScrollToPage(0) }
                                                }
                                            } else Modifier
                                        )
                                )
                            } else {
                                val dotW = if (active && pillPageIndicator) 18.dp else if (active) 7.dp else 5.dp
                                val dotH = if (active) 7.dp else 5.dp
                                Box(
                                    modifier = Modifier
                                        .padding(horizontal = 4.dp)
                                        .width(dotW)
                                        .height(dotH)
                                        .clip(CircleShape)
                                        .background(
                                            if (active) Color.White else Color.White.copy(alpha = 0.42f)
                                        )
                                        .then(
                                            if (tapDotsSwitchPage) {
                                                Modifier.clickable {
                                                    scope.launch { pagerState.animateScrollToPage(idx) }
                                                }
                                            } else Modifier
                                        )
                                )
                            }
                        }
                        if (!settings.showDockSearchBar) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.Outlined.KeyboardArrowUp,
                                contentDescription = "Open app drawer",
                                tint = Color.White.copy(alpha = 0.78f),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(22.dp)
                                    .clickable { openDrawer(false) }
                            )
                        }
                    }
                }

                val dockItems = itemsByPage[-1].orEmpty()
                val draggingItemId = (activeDragPayload as? ActiveDragPayload.FromHome)?.item?.id
                val hoveredDockCol = (hoveredTarget as? HoveredDropTarget.DockSlot)?.col

                @Composable
                fun HotseatDockRow(
                    rowModifier: Modifier,
                    slotHeightDp: androidx.compose.ui.unit.Dp,
                    iconSizeDp: androidx.compose.ui.unit.Dp
                ) {
                    @Composable
                    fun DockItemsRow(innerModifier: Modifier) {
                        Row(
                            modifier = innerModifier.onGloballyPositioned { dockBoundsInRoot = it.boundsInRoot() },
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                        for (col in 0 until settings.hotseatCount) {
                            val item = dockItems.firstOrNull { it.col == col }
                            val isHoveredDock = hoveredDockCol == col
                            val isDraggedDockItem = item != null && item.id == draggingItemId

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(slotHeightDp)
                                    .then(
                                        if (isHoveredDock) {
                                            Modifier
                                                .clip(RoundedCornerShape(20.dp))
                                                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f))
                                                .border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(20.dp))
                                        } else Modifier
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                when (item) {
                                    is HomeItem.AppShortcut -> {
                                        val app = allAppsByKey[item.componentKey]
                                        AppIconBadge(
                                            app = app,
                                            iconShape = settings.iconShape,
                                            iconPackId = settings.selectedIconPackId,
                                            themedIcon = settings.themedIconsOnHome,
                                            externalDrawable = externalPackIcons[item.componentKey],
                                            size = iconSizeDp,
                                            adaptivePaddingDp = settings.adaptiveIconPadding,
                                            showNotificationDot = settings.showNotificationDots,
                                            hasUnreadDot = (app?.launchCount ?: 0) % 4 == 1,
                                            settings = settings,
                                            modifier = Modifier
                                                .alpha(
                                                    when {
                                                        isDraggedDockItem -> 0.25f
                                                        dimDockIcons -> 0.78f
                                                        else -> 1f
                                                    }
                                                )
                                                .clip(CircleShape)
                                                .launcherItemGesture(
                                                    key = item.id,
                                                    dragEnabled = !settings.lockLayout && (!requireEditToDrag || isEditMode),
                                                    hapticEnabled = settings.hapticFeedback,
                                                    immediateDrag = isEditMode,
                                                    onTap = {
                                                        val moving = movingItemId
                                                        if (moving != null) {
                                                            viewModel.moveHomeItem(moving, -1, 0, col)
                                                            movingItemId = null
                                                        } else {
                                                            launchWithOptionalToast(
                                                                item.packageName,
                                                                item.activityName,
                                                                item.customLabel ?: app?.displayLabel
                                                            )
                                                        }
                                                    },
                                                    onLongPressMenu = {
                                                        if (activeDragPayload == null && app != null) {
                                                            showHomeMenu = false
                                                            selectedAppForSheet = app to item
                                                        }
                                                    },
                                                    onDragStart = { pos ->
                                                        showHomeMenu = false
                                                        selectedAppForSheet = null
                                                        movingItemId = null
                                                        activeDragPayload = ActiveDragPayload.FromHome(item)
                                                        dragFingerInRoot = pos
                                                    },
                                                    onDragMove = { pos -> dragFingerInRoot = pos },
                                                    onDragEnd = { pos ->
                                                        dragFingerInRoot = pos
                                                        activeDragPayload?.let { handleDrop(it, hoveredTarget) }
                                                    },
                                                    onDragCancel = { activeDragPayload = null }
                                                )
                                        )
                                    }
                                    is HomeItem.Folder -> {
                                        FolderIconBadge(
                                            items = item.items,
                                            allAppsByKey = allAppsByKey,
                                            externalPackIcons = externalPackIcons,
                                            iconShape = settings.iconShape,
                                            iconPackId = settings.selectedIconPackId,
                                            themedIcon = settings.themedIconsOnHome,
                                            size = iconSizeDp,
                                            settings = settings,
                                            modifier = Modifier
                                                .onGloballyPositioned { coords ->
                                                    if (!pagerState.isScrollInProgress && drawerAnim.value < 0.01f && openFolderId == null) {
                                                        val rect = coords.boundsInRoot()
                                                        val prev = folderBoundsMap[item.id]
                                                        if (prev == null ||
                                                            abs(prev.left - rect.left) > 1.5f ||
                                                            abs(prev.top - rect.top) > 1.5f ||
                                                            abs(prev.width - rect.width) > 1.5f
                                                        ) {
                                                            folderBoundsMap[item.id] = rect
                                                        }
                                                    }
                                                }
                                                .graphicsLayer {
                                                    alpha = when {
                                                        isDraggedDockItem -> 0.25f
                                                        openFolderId == item.id -> (1f - folderAnimProgress * 3.5f).coerceIn(0f, 1f)
                                                        dimDockIcons -> 0.78f
                                                        else -> 1f
                                                    }
                                                }
                                                .launcherItemGesture(
                                                    key = item.id,
                                                    dragEnabled = !settings.lockLayout && (!requireEditToDrag || isEditMode),
                                                    hapticEnabled = settings.hapticFeedback,
                                                    immediateDrag = isEditMode,
                                                    onTap = {
                                                        val moving = movingItemId
                                                        if (moving != null) {
                                                            viewModel.moveHomeItem(moving, -1, 0, col)
                                                            movingItemId = null
                                                        } else if (openFolderId == null) {
                                                            if (extraFolderHaptic) {
                                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                            }
                                                            isFolderClosing = false
                                                            folderAnimProgress = 0f
                                                            openFolderId = item.id
                                                        }
                                                    },
                                                    onLongPressMenu = {
                                                        if (activeDragPayload == null && !settings.lockLayout) {
                                                            showHomeMenu = false
                                                            movingItemId = item.id
                                                            isEditMode = true
                                                        }
                                                    },
                                                    onDragStart = { pos ->
                                                        showHomeMenu = false
                                                        selectedAppForSheet = null
                                                        movingItemId = null
                                                        activeDragPayload = ActiveDragPayload.FromHome(item)
                                                        dragFingerInRoot = pos
                                                    },
                                                    onDragMove = { pos -> dragFingerInRoot = pos },
                                                    onDragEnd = { pos ->
                                                        dragFingerInRoot = pos
                                                        activeDragPayload?.let { handleDrop(it, hoveredTarget) }
                                                    },
                                                    onDragCancel = { activeDragPayload = null }
                                                )
                                        )
                                    }
                                    else -> {
                                        if (isEditMode) {
                                            Box(
                                                modifier = Modifier
                                                    .size(iconSizeDp * 0.88f)
                                                    .clip(CircleShape)
                                                    .background(Color.White.copy(alpha = 0.16f))
                                                    .border(1.dp, Color.White.copy(alpha = 0.45f), CircleShape)
                                                    .clickable {
                                                        val moving = movingItemId
                                                        if (moving != null) {
                                                            viewModel.moveHomeItem(moving, -1, 0, col)
                                                            movingItemId = null
                                                        } else {
                                                            pickAppTargetSlot = Triple(-1, 0, col)
                                                        }
                                                    },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    Icons.Outlined.Add,
                                                    contentDescription = "Add to dock",
                                                    tint = Color.White
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        }
                    }

                    if (settings.frostedDockPill) {
                        val isTransparent = settings.android17TransparencyEnabled
                        val capsuleColor = if (isTransparent) {
                            MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.62f)
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        }
                        Surface(
                            modifier = rowModifier.testTag("frosted_dock_capsule"),
                            shape = RoundedCornerShape(28.dp),
                            color = capsuleColor,
                            tonalElevation = if (isTransparent) 2.dp else 4.dp,
                            border = when {
                                dockCapsuleGlow -> BorderStroke(1.25.dp, MaterialTheme.colorScheme.primary)
                                isTransparent -> BorderStroke(0.8.dp, Color.White.copy(alpha = 0.28f))
                                else -> BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant)
                            }
                        ) {
                            DockItemsRow(
                                innerModifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    } else {
                        DockItemsRow(
                            innerModifier = if (dockCapsuleGlow) {
                                rowModifier.border(
                                    1.25.dp,
                                    MaterialTheme.colorScheme.primary,
                                    RoundedCornerShape(26.dp)
                                )
                            } else {
                                rowModifier
                            }
                        )
                    }
                }

                @Composable
                fun ConfiguredSearchPill(pillModifier: Modifier, compact: Boolean) {
                    PixelDockSearchPill(
                        style = settings.searchBarStyle,
                        android17Transparency = settings.android17TransparencyEnabled,
                        showGoogleG = settings.showGoogleGLogo,
                        showVoice = settings.searchBarShowVoice,
                        showLens = settings.searchBarShowLens,
                        hintText = settings.searchBarHintText,
                        cornerRadiusDp = settings.searchBarCornerRadiusDp,
                        barOpacity = settings.searchBarOpacity,
                        monochromeLogo = settings.searchBarMonochromeLogo,
                        compactHeight = compact,
                        settings = settings,
                        installedAppsCount = uiState.visibleDrawerApps.size,
                        onSearchClick = {
                            if (settings.googleSearchBehavior == GoogleSearchBehavior.GOOGLE_APP_DIRECT) {
                                viewModel.openSystemSearch(null)
                            } else {
                                openDrawer(focusSearch = true)
                            }
                        },
                        onGoogleLogoClick = {
                            if (gLogoShufflesWall) {
                                val builtIns = listOf(
                                    WallpaperSource.PIXEL_CANYON,
                                    WallpaperSource.PIXEL_BLOOM,
                                    WallpaperSource.PIXEL_OBSIDIAN
                                )
                                val nextWall = builtIns[(builtIns.indexOf(settings.wallpaperSource) + 1) % builtIns.size]
                                viewModel.updateSettings { it.copy(wallpaperSource = nextWall) }
                                scope.launch {
                                    snackbarHostState.showSnackbar("Wallpaper: ${nextWall.label}")
                                }
                            } else {
                                viewModel.openSystemSearch(null)
                            }
                        },
                        onVoiceClick = {
                            if (!viewModel.openVoiceSearch()) {
                                openDrawer(focusSearch = true)
                            }
                        },
                        onLensClick = {
                            if (!viewModel.openGoogleLens()) {
                                onNavigateToSettings("settings")
                            }
                        },
                        modifier = pillModifier
                    )
                }

                val showSearchPill = settings.showDockSearchBar && !(hideDockSearchInEdit && isEditMode)
                if (oneUi.homeStyle) {
                    // Samsung One UI Home Bottom Area:
                    // Normal full dock-width Finder bar (or Pixel search bar if mixed in), optional frosted dock tray,
                    // and configurable position (above dock by default, or below dock).
                    val dockMaxWidth = if (isTablet) 640.dp else 540.dp

                    @Composable
                    fun OneUiSearchBar(searchModifier: Modifier, compact: Boolean) {
                        if (oneUi.usePixelSearchBar) {
                            ConfiguredSearchPill(
                                pillModifier = searchModifier,
                                compact = compact
                            )
                        } else {
                            OneUi95HomeFinderPill(
                                onSearchClick = { openDrawer(focusSearch = true) },
                                onVoiceClick = {
                                    if (!viewModel.openVoiceSearch()) {
                                        openDrawer(focusSearch = true)
                                    }
                                },
                                showVoice = settings.searchBarShowVoice,
                                transparent = settings.android17TransparencyEnabled,
                                modifier = searchModifier
                            )
                        }
                    }

                    @Composable
                    fun OneUiDockSection(
                        containerModifier: Modifier,
                        slotHeightDp: androidx.compose.ui.unit.Dp,
                        iconSizeDp: androidx.compose.ui.unit.Dp
                    ) {
                        if (oneUi.frostedDock) {
                            Box(
                                modifier = containerModifier
                                    .oneUi95GlassSurface(
                                        shape = RoundedCornerShape(28.dp),
                                        fillColor = if (settings.android17TransparencyEnabled) {
                                            Color(0xFF141822).copy(alpha = 0.42f)
                                        } else {
                                            MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.90f)
                                        },
                                        topHighlightAlpha = 0.36f,
                                        bottomBorderAlpha = 0.14f
                                    )
                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                            ) {
                                HotseatDockRow(
                                    rowModifier = Modifier.fillMaxWidth(),
                                    slotHeightDp = slotHeightDp,
                                    iconSizeDp = iconSizeDp
                                )
                            }
                        } else {
                            HotseatDockRow(
                                rowModifier = containerModifier,
                                slotHeightDp = slotHeightDp,
                                iconSizeDp = iconSizeDp
                            )
                        }
                    }

                    if (isCompactHeight) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
                        ) {
                            if (showSearchPill) {
                                OneUiSearchBar(
                                    searchModifier = if (settings.showHotseat) {
                                        Modifier.weight(1f).widthIn(max = 360.dp)
                                    } else {
                                        Modifier.widthIn(max = 480.dp).fillMaxWidth()
                                    },
                                    compact = true
                                )
                            }
                            if (settings.showHotseat) {
                                OneUiDockSection(
                                    containerModifier = if (showSearchPill) {
                                        Modifier.weight(1.35f)
                                    } else {
                                        Modifier.widthIn(max = 520.dp).fillMaxWidth()
                                    },
                                    slotHeightDp = 50.dp,
                                    iconSizeDp = (44f * settings.iconScale).dp
                                )
                            }
                        }
                    } else {
                        @Composable
                        fun RenderOneUiSearch() {
                            if (showSearchPill) {
                                OneUiSearchBar(
                                    searchModifier = Modifier
                                        .widthIn(max = dockMaxWidth)
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 6.dp),
                                    compact = false
                                )
                            }
                        }

                        @Composable
                        fun RenderOneUiDock() {
                            if (settings.showHotseat) {
                                OneUiDockSection(
                                    containerModifier = Modifier
                                        .widthIn(max = dockMaxWidth)
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 8.dp),
                                    slotHeightDp = if (isTablet) 70.dp else 66.dp,
                                    iconSizeDp = ((if (isTablet) 60f else 56f) * settings.iconScale).dp
                                )
                            }
                        }

                        if (oneUi.homeSearchBelowDock) {
                            RenderOneUiDock()
                            RenderOneUiSearch()
                        } else {
                            RenderOneUiSearch()
                            RenderOneUiDock()
                        }
                    }
                } else if (isCompactHeight) {
                    // Phone landscape (Khichdi Launcher v2.2.1 Classic)
                    if (settings.showHotseat || showSearchPill) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = if (tightDockGap) 2.dp else 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
                        ) {
                            if (showSearchPill) {
                                ConfiguredSearchPill(
                                    pillModifier = if (settings.showHotseat) {
                                        Modifier.weight(1f).widthIn(max = 360.dp)
                                    } else {
                                        Modifier.widthIn(max = 460.dp).fillMaxWidth()
                                    },
                                    compact = true
                                )
                            }
                            if (settings.showHotseat) {
                                HotseatDockRow(
                                    rowModifier = if (showSearchPill) {
                                        Modifier.weight(1.35f)
                                    } else {
                                        Modifier.widthIn(max = 520.dp).fillMaxWidth()
                                    },
                                    slotHeightDp = 50.dp,
                                    iconSizeDp = (44f * settings.iconScale).dp
                                )
                            }
                        }
                    } else {
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                } else {
                    val dockVPad = if (tightDockGap) 2.dp else 6.dp
                    val searchVPad = if (tightDockGap) 3.dp else 10.dp

                    @Composable
                    fun RenderPortraitDock() {
                        if (settings.showHotseat) {
                            HotseatDockRow(
                                rowModifier = Modifier
                                    .widthIn(max = if (isTablet) 640.dp else 540.dp)
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = dockVPad),
                                slotHeightDp = if (isTablet) 70.dp else 64.dp,
                                iconSizeDp = ((if (isTablet) 60f else 56f) * settings.iconScale).dp
                            )
                        }
                    }

                    @Composable
                    fun RenderPortraitSearch() {
                        if (showSearchPill) {
                            ConfiguredSearchPill(
                                pillModifier = Modifier
                                    .widthIn(max = if (isTablet) 520.dp else 480.dp)
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = searchVPad),
                                compact = false
                            )
                        } else {
                            Spacer(modifier = Modifier.height(searchVPad))
                        }
                    }

                    if (swapSearchAboveDock) {
                        RenderPortraitSearch()
                        RenderPortraitDock()
                    } else {
                        RenderPortraitDock()
                        RenderPortraitSearch()
                    }
                }
            }

            // Optional floating settings pill (disabled by default for pure Pixel aesthetic)
            if (settings.showLauncherQuickTips && !isEditMode && activeDragPayload == null) {
                Surface(
                    shape = CircleShape,
                    color = if (settings.android17TransparencyEnabled) {
                        MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.84f)
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHigh
                    },
                    tonalElevation = 4.dp,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(top = 12.dp, end = 16.dp)
                        .clip(CircleShape)
                        .clickable { onNavigateToSettings("settings") }
                        .testTag("home_settings_pill")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = "Customize launcher",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Customize",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Optional floating quick Settings orb in bottom-right
            if (showQuickSettingsFab && !isEditMode && activeDragPayload == null) {
                Surface(
                    shape = CircleShape,
                    color = if (settings.android17TransparencyEnabled) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.92f)
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    },
                    tonalElevation = 6.dp,
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(end = 16.dp, bottom = 18.dp)
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable { onNavigateToSettings("settings") }
                        .testTag("quick_settings_fab")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = "Open Launcher Settings",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }

        // 3. Pre-warmed Translucent Quickstep App Drawer Overlay (always composed once apps load = zero first-frame drop)
        if (uiState.installedApps.isNotEmpty() || isDrawerVisible) {
            QuickstepAppDrawer(
                isOpen = isDrawerOpen,
                isVisible = isDrawerVisible,
                drawerProgressProvider = {
                    if (isDraggingFromDrawer) 0f else drawerAnim.value.coerceIn(0f, 1f)
                },
                apps = uiState.visibleDrawerApps,
                suggestedApps = uiState.suggestedApps,
                externalPackIcons = externalPackIcons,
                settings = settings,
                searchQuery = uiState.searchQuery,
                focusSearchOnOpen = focusSearchOnOpen,
                onSearchQueryChange = viewModel::updateSearchQuery,
                onLaunchApp = { app ->
                    launchWithOptionalToast(app.packageName, app.activityName, app.displayLabel)
                    closeDrawer()
                },
                onLongPressApp = { app ->
                    if (activeDragPayload == null) {
                        showHomeMenu = false
                        selectedAppForSheet = app to null
                    }
                },
                onDragStartApp = { app, pos ->
                    showHomeMenu = false
                    selectedAppForSheet = null
                    activeDragPayload = ActiveDragPayload.FromDrawer(app)
                    dragFingerInRoot = pos
                },
                onDragMoveApp = { pos ->
                    dragFingerInRoot = pos
                },
                onDragEndApp = { pos ->
                    dragFingerInRoot = pos
                    activeDragPayload?.let { handleDrop(it, hoveredTarget) }
                },
                onDragCancelApp = {
                    activeDragPayload = null
                },
                onDragDrawerDelta = { deltaY ->
                    val next = (drawerAnim.value - (deltaY / dragRangePx)).coerceIn(0f, 1f)
                    snapDrawerTo(next)
                },
                onDragDrawerEnd = { velocity ->
                    val normVel = (-velocity.y / dragRangePx).coerceIn(-8f, 8f)
                    if (velocity.y > 550f || drawerAnim.value < 0.72f) {
                        closeDrawer(initialVelocity = normVel.coerceAtMost(0f))
                    } else {
                        openDrawer(focusSearch = false, initialVelocity = normVel.coerceAtLeast(0f))
                    }
                },
                onVoiceSearch = {
                    if (!viewModel.openVoiceSearch()) {
                        openDrawer(focusSearch = true)
                    }
                },
                onGoogleLens = {
                    if (!viewModel.openGoogleLens()) {
                        closeDrawer()
                        onNavigateToSettings("settings")
                    }
                },
                onOpenSettings = {
                    closeDrawer()
                    onNavigateToSettings("settings")
                },
                onWebSearch = { q ->
                    viewModel.openSystemSearch(q)
                },
                onSortOrderChange = { order ->
                    viewModel.updateSettings { it.copy(drawerSortOrder = order) }
                },
                onCloseDrawer = { closeDrawer() },
                modifier = Modifier
                    .zIndex(if (isDrawerVisible) 2f else -1f)
                    .graphicsLayer {
                        if (isDraggingFromDrawer || !isDrawerVisible) {
                            alpha = 0f
                            translationY = screenHeightPx * 1.05f
                        } else {
                            val p = drawerAnim.value.coerceIn(0f, 1f)
                            if (oneUi.drawerStyle) {
                                val scale = 0.90f + (0.10f * p)
                                scaleX = scale
                                scaleY = scale
                                transformOrigin = TransformOrigin.Center
                                translationY = if (fadeOnlyDrawer) 0f else (1f - p) * (screenHeightPx * 0.08f)
                                alpha = (p * 1.6f).coerceIn(0f, 1f)
                            } else {
                                val scale = 0.94f + (0.06f * p)
                                scaleX = scale
                                scaleY = scale
                                transformOrigin = TransformOrigin(0.5f, 0.85f)
                                translationY = if (fadeOnlyDrawer) 0f else (1f - p) * (screenHeightPx * 0.88f)
                                alpha = (p * 3.0f).coerceIn(0f, 1f)
                            }
                        }
                    }
            )
        }

        // 4A. Floating Drag-to-Remove Target Bar Overlay (zero layout shift on the Home grid)
        AnimatedVisibility(
            visible = activeDragPayload is ActiveDragPayload.FromHome,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .zIndex(3.5f)
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(top = 8.dp)
        ) {
            val isRemoveHovered = hoveredTarget == HoveredDropTarget.RemoveZone
            Surface(
                shape = CircleShape,
                color = when {
                    isRemoveHovered -> MaterialTheme.colorScheme.errorContainer
                    settings.android17TransparencyEnabled -> MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.92f)
                    else -> MaterialTheme.colorScheme.surfaceContainerHigh
                },
                tonalElevation = 6.dp,
                shadowElevation = 8.dp,
                modifier = Modifier
                    .onGloballyPositioned { removeZoneBoundsInRoot = it.boundsInRoot() }
                    .testTag("home_remove_drop_zone")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = "Remove from Home",
                        tint = if (isRemoveHovered) {
                            MaterialTheme.colorScheme.onErrorContainer
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Remove",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isRemoveHovered) {
                            MaterialTheme.colorScheme.onErrorContainer
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    )
                }
            }
        }

        // 4B. Floating Dragged Icon Ghost Layer (pure GPU graphicsLayer translation = zero-lag 120fps tracking)
        activeDragPayload?.let { payload ->
            val iconSizePx = with(LocalDensity.current) { 62.dp.toPx() }
            val liftOffsetPx = with(LocalDensity.current) { 26.dp.toPx() }
            Box(
                modifier = Modifier
                    .zIndex(4f)
                    .graphicsLayer {
                        val pos = dragFingerInRoot
                        translationX = pos.x - iconSizePx / 2f
                        translationY = pos.y - iconSizePx / 2f - liftOffsetPx
                        scaleX = 1.15f
                        scaleY = 1.15f
                    }
            ) {
                when (payload) {
                    is ActiveDragPayload.FromDrawer -> {
                        AppIconBadge(
                            app = payload.app,
                            iconShape = settings.iconShape,
                            iconPackId = settings.selectedIconPackId,
                            themedIcon = settings.themedIconsOnHome,
                            externalDrawable = externalPackIcons[payload.app.componentKey],
                            size = 62.dp,
                            adaptivePaddingDp = settings.adaptiveIconPadding,
                            settings = settings
                        )
                    }
                    is ActiveDragPayload.FromHome -> {
                        when (val homeItem = payload.item) {
                            is HomeItem.AppShortcut -> {
                                AppIconBadge(
                                    app = allAppsByKey[homeItem.componentKey],
                                    iconShape = settings.iconShape,
                                    iconPackId = settings.selectedIconPackId,
                                    themedIcon = settings.themedIconsOnHome,
                                    externalDrawable = externalPackIcons[homeItem.componentKey],
                                    size = 62.dp,
                                    adaptivePaddingDp = settings.adaptiveIconPadding,
                                    settings = settings
                                )
                            }
                            is HomeItem.Folder -> {
                                FolderIconBadge(
                                    items = homeItem.items,
                                    allAppsByKey = allAppsByKey,
                                    externalPackIcons = externalPackIcons,
                                    iconShape = settings.iconShape,
                                    iconPackId = settings.selectedIconPackId,
                                    themedIcon = settings.themedIconsOnHome,
                                    size = 62.dp,
                                    settings = settings
                                )
                            }
                            is HomeItem.WidgetCard -> {
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = if (settings.android17TransparencyEnabled) {
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.88f)
                                    } else {
                                        MaterialTheme.colorScheme.primaryContainer
                                    },
                                    tonalElevation = 8.dp
                                ) {
                                    Text(
                                        text = homeItem.widgetType.title,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. In-place Expanding & Collapsing Mini Folder Overlay
        val openFolder = uiState.homeItems.filterIsInstance<HomeItem.Folder>().firstOrNull { it.id == openFolderId }
        LaunchedEffect(openFolderId, openFolder) {
            if (openFolderId != null && openFolder == null) {
                openFolderId = null
                isFolderClosing = false
                folderAnimProgress = 0f
            }
        }
        if (openFolder != null) {
            FolderOpenDialog(
                folder = openFolder,
                anchorRect = folderBoundsMap[openFolder.id],
                isClosing = isFolderClosing,
                containerWidthPx = screenWidthPx,
                containerHeightPx = screenHeightPx,
                allAppsByKey = allAppsByKey,
                externalPackIcons = externalPackIcons,
                settings = settings,
                onRequestClose = { isFolderClosing = true },
                onDismissFinished = {
                    openFolderId = null
                    isFolderClosing = false
                    folderAnimProgress = 0f
                },
                onOpenProgressChange = { folderAnimProgress = it },
                onLaunchApp = { pkg, cls ->
                    launchWithOptionalToast(pkg, cls, allAppsByKey["$pkg/$cls"]?.displayLabel)
                },
                onRenameFolder = { title -> viewModel.renameFolder(openFolder.id, title) },
                onRemoveFromFolder = { slotId -> viewModel.removeAppFromFolder(openFolder.id, slotId) },
                onRequestAddApp = { pickAppForFolderId = openFolder.id },
                modifier = Modifier.zIndex(3.5f)
            )
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .zIndex(4f)
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
        )
    }
    }

    // App Long-press Action Sheet
    selectedAppForSheet?.let { (app, shortcut) ->
        AppActionSheet(
            app = app,
            externalDrawable = externalPackIcons[app.componentKey],
            settings = settings,
            isFromHome = shortcut != null,
            onDismiss = { selectedAppForSheet = null },
            onOpenApp = { viewModel.launchApp(app) },
            onPlaceOnHomePage = { page ->
                val ok = viewModel.placeAppOnHome(app, targetPage = page)
                scope.launch {
                    snackbarHostState.showSnackbar(
                        if (ok) "Placed ${app.displayLabel} on Home" else "No free space or layout is locked"
                    )
                }
            },
            onRemoveFromHome = shortcut?.let { sc -> { viewModel.removeHomeItem(sc.id) } },
            onMoveOnHome = shortcut?.let { sc ->
                {
                    movingItemId = sc.id
                    isEditMode = true
                }
            },
            onRenameApp = { label -> viewModel.renameApp(app, label) },
            onToggleHide = { viewModel.toggleHideApp(app.packageName) },
            onAppInfo = { viewModel.openAppInfo(app.packageName) },
            onUninstall = { viewModel.uninstallApp(app.packageName) }
        )
    }

    // Home Long-Press Menu
    if (showHomeMenu) {
        QuickstepHomePopupDialog(
            settings = settings,
            isEditMode = isEditMode,
            onDismiss = { showHomeMenu = false },
            onSelectWallpaper = { src ->
                viewModel.updateSettings { it.copy(wallpaperSource = src) }
            },
            onOpenWallpaperAndStyle = { onNavigateToSettings("settings/wallpaper") },
            onOpenWidgets = { showWidgetPicker = true },
            onOpenAppsList = { openDrawer(focusSearch = false) },
            onOpenSettings = { onNavigateToSettings("settings") },
            onToggleEditMode = {
                isEditMode = !isEditMode
                if (!isEditMode) movingItemId = null
            }
        )
    }

    // Widget Picker
    if (showWidgetPicker) {
        WidgetPickerSheet(
            onDismiss = { showWidgetPicker = false },
            onSelectWidget = { widgetType ->
                val placed = viewModel.addWidgetToHome(widgetType, pagerState.currentPage)
                scope.launch {
                    snackbarHostState.showSnackbar(
                        if (placed) "Added ${widgetType.title}" else "Not enough free grid space on this page"
                    )
                }
            }
        )
    }

    // App Picker for empty slot or folder
    pickAppTargetSlot?.let { (page, row, col) ->
        AppPickerSheet(
            title = "Place app on Home",
            apps = uiState.installedApps,
            externalPackIcons = externalPackIcons,
            iconShape = settings.iconShape,
            iconPackId = settings.selectedIconPackId,
            themedIcons = settings.themedIconsOnHome,
            onDismiss = { pickAppTargetSlot = null },
            onPickApp = { app ->
                viewModel.placeAppOnHome(app, page, row, col)
            }
        )
    }

    pickAppForFolderId?.let { folderId ->
        AppPickerSheet(
            title = "Add app to folder",
            apps = uiState.installedApps,
            externalPackIcons = externalPackIcons,
            iconShape = settings.iconShape,
            iconPackId = settings.selectedIconPackId,
            themedIcons = settings.themedIconsOnHome,
            onDismiss = { pickAppForFolderId = null },
            onPickApp = { app ->
                viewModel.addAppToFolder(folderId, app)
            }
        )
    }

    // Quick Note Editor Dialog
    editingNoteWidget?.let { widget ->
        var noteText by remember(widget.id) { mutableStateOf(widget.customText) }
        AlertDialog(
            onDismissRequest = { editingNoteWidget = null },
            title = { Text("Quick Note") },
            text = {
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("Note content") },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                FilledTonalButton(onClick = {
                    viewModel.updateWidgetNote(widget.id, noteText)
                    editingNoteWidget = null
                }) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingNoteWidget = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun WallpaperBackdrop(
    settings: LauncherSettings,
    pageOffsetProvider: () -> Float,
    drawerProgressProvider: () -> Float,
    folderProgressProvider: () -> Float = { 0f },
    hasModalOverlay: Boolean = false,
    focusDimActive: Boolean
) {
    val blurConfig = LocalLauncherBlurConfig.current
    val extraBlur = settings.hasFeature(LabFeature.WALL_EXTRA_BLUR_28DP)
    val noCrossfade = settings.hasFeature(LabFeature.ANIM_DISABLE_WALLPAPER_CROSSFADE)
    val noStaticZoom = settings.hasFeature(LabFeature.WALL_STATIC_NO_ZOOM)
    val monoWallpaper = settings.hasFeature(LabFeature.WALL_MONOCHROME_WALLPAPER)
    val hideDrawerBlur = settings.hasFeature(LabFeature.WALL_HIDE_DRAWER_BLUR)

    val effectiveBlurDp = settings.wallpaperBlur + if (extraBlur) 12f else 0f
    val staticGpuBlurModifier = if (blurConfig.useGpuBlur && effectiveBlurDp > 0.5f) {
        Modifier.blur(effectiveBlurDp.dp)
    } else {
        Modifier
    }
    val staticCpuBlurBitmap = rememberCpuBlurredWallpaper(
        source = settings.wallpaperSource,
        customUri = settings.customWallpaperUri,
        radiusDp = effectiveBlurDp,
        enabled = blurConfig.useCpuBlur && effectiveBlurDp > 0.5f
    )
    val overlayBlurEnabled = !hideDrawerBlur &&
        blurConfig.active &&
        (settings.drawerBlurEnabled || settings.blurEverywhereEnabled)
    val overlayCpuBlurBitmap = rememberCpuBlurredWallpaper(
        source = settings.wallpaperSource,
        customUri = settings.customWallpaperUri,
        radiusDp = 22f,
        enabled = overlayBlurEnabled && blurConfig.useCpuBlur
    )

    // Real-time Android 12+ OS Window Backdrop Blur for System Live Wallpaper when drawer/folder/modal opens
    val modalOverlayBlurTarget by remember(hasModalOverlay, effectiveBlurDp, overlayBlurEnabled, settings.wallpaperSource) {
        derivedStateOf {
            if (!overlayBlurEnabled || settings.wallpaperSource != WallpaperSource.SYSTEM_TRANSPARENT) {
                0
            } else {
                val dynamicFactor = maxOf(
                    drawerProgressProvider().coerceIn(0f, 1f),
                    folderProgressProvider().coerceIn(0f, 1f),
                    if (hasModalOverlay) 0.72f else 0f
                )
                val basePx = (effectiveBlurDp * 2.2f).roundToInt()
                val overlayPx = (dynamicFactor * 44f).roundToInt()
                (basePx + overlayPx).coerceIn(0, 72)
            }
        }
    }
    WindowBackdropBlurEffect(
        blurRadiusPx = modalOverlayBlurTarget,
        enabled = overlayBlurEnabled && settings.wallpaperSource == WallpaperSource.SYSTEM_TRANSPARENT
    )

    val monoFilter = remember(monoWallpaper) {
        if (monoWallpaper) ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) }) else null
    }

    @Composable
    fun WallpaperImageLayer(
        extraModifier: Modifier,
        cpuBlurredOverride: androidx.compose.ui.graphics.ImageBitmap? = null
    ) {
        Crossfade(
            targetState = settings.wallpaperSource,
            animationSpec = tween(durationMillis = if (noCrossfade) 0 else 320),
            label = "wallpaper_crossfade"
        ) { source ->
            val baseScale = if (noStaticZoom && !settings.wallpaperParallax && !settings.wallpaperZoomOnDrawer) {
                1.0f
            } else {
                1.08f
            }
            val parallaxModifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val zoomBonus = if (settings.wallpaperZoomOnDrawer) {
                        maxOf(drawerProgressProvider(), folderProgressProvider()).coerceIn(0f, 1f) * 0.08f
                    } else {
                        0f
                    }
                    scaleX = baseScale + zoomBonus
                    scaleY = baseScale + zoomBonus
                    if (settings.wallpaperParallax) {
                        translationX = -28.dp.toPx() * pageOffsetProvider()
                    }
                }
                .then(extraModifier)

            if (cpuBlurredOverride != null && source != WallpaperSource.SYSTEM_TRANSPARENT) {
                Image(
                    bitmap = cpuBlurredOverride,
                    contentDescription = "CPU blurred wallpaper",
                    contentScale = ContentScale.Crop,
                    colorFilter = monoFilter,
                    modifier = parallaxModifier
                )
            } else {
                when (source) {
                    WallpaperSource.SYSTEM_TRANSPARENT -> {
                        Box(modifier = Modifier.fillMaxSize().background(Color.Transparent))
                    }
                    WallpaperSource.PIXEL_CANYON -> {
                        Image(
                            painter = painterResource(id = R.drawable.img_wallpaper_pixel_canyon),
                            contentDescription = "Pixel Canyon wallpaper",
                            contentScale = ContentScale.Crop,
                            colorFilter = monoFilter,
                            modifier = parallaxModifier
                        )
                    }
                    WallpaperSource.PIXEL_BLOOM -> {
                        Image(
                            painter = painterResource(id = R.drawable.img_wallpaper_pixel_bloom),
                            contentDescription = "Pixel Bloom wallpaper",
                            contentScale = ContentScale.Crop,
                            colorFilter = monoFilter,
                            modifier = parallaxModifier
                        )
                    }
                    WallpaperSource.PIXEL_OBSIDIAN -> {
                        Image(
                            painter = painterResource(id = R.drawable.img_wallpaper_pixel_obsidian),
                            contentDescription = "Pixel Obsidian wallpaper",
                            contentScale = ContentScale.Crop,
                            colorFilter = monoFilter,
                            modifier = parallaxModifier
                        )
                    }
                    WallpaperSource.CUSTOM_PHOTO -> {
                        val uri = settings.customWallpaperUri?.let { Uri.parse(it) }
                        if (uri != null) {
                            AsyncImage(
                                model = uri,
                                contentDescription = "Custom wallpaper",
                                contentScale = ContentScale.Crop,
                                colorFilter = monoFilter,
                                modifier = parallaxModifier
                            )
                        } else {
                            Box(modifier = Modifier.fillMaxSize().background(Color.Transparent))
                        }
                    }
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Base Wallpaper Layer (GPU RenderEffect or CPU StackBlur)
        WallpaperImageLayer(
            extraModifier = staticGpuBlurModifier,
            cpuBlurredOverride = staticCpuBlurBitmap
        )

        // Statically Pre-Blurred Overlay faded smoothly via graphicsLayer alpha for Drawer, Folders & Dialogs
        if (overlayBlurEnabled && settings.wallpaperSource != WallpaperSource.SYSTEM_TRANSPARENT) {
            val useGpuOverlay = blurConfig.useGpuBlur
            val useCpuOverlay = blurConfig.useCpuBlur && overlayCpuBlurBitmap != null
            if (useGpuOverlay || useCpuOverlay) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            val overlayP = maxOf(
                                drawerProgressProvider().coerceIn(0f, 1f),
                                folderProgressProvider().coerceIn(0f, 1f),
                                if (hasModalOverlay) 0.78f else 0f
                            )
                            alpha = overlayP
                        }
                ) {
                    WallpaperImageLayer(
                        extraModifier = if (useGpuOverlay) Modifier.blur(22.dp) else Modifier,
                        cpuBlurredOverride = if (useCpuOverlay) overlayCpuBlurBitmap else null
                    )
                }
            }
        }

        WallpaperAtmosphereOverlays(
            settings = settings,
            drawerProgressProvider = drawerProgressProvider
        )

        val dimAlpha = (settings.wallpaperDim + (if (focusDimActive) 0.42f else 0f)).coerceIn(0f, 0.85f)
        if (dimAlpha > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = dimAlpha))
            )
        }
    }
}

private fun computeDisplaySlots(
    pageItems: List<HomeItem>,
    rows: Int,
    columns: Int
): List<Pair<HomeItem, Pair<Int, Int>>> {
    val occupied = Array(rows) { BooleanArray(columns) }
    val result = ArrayList<Pair<HomeItem, Pair<Int, Int>>>(pageItems.size)
    val overflow = ArrayList<HomeItem>()

    for (item in pageItems) {
        when (item) {
            is HomeItem.WidgetCard -> {
                val r = item.row.coerceIn(0, (rows - 1).coerceAtLeast(0))
                val c = item.col.coerceIn(0, (columns - 1).coerceAtLeast(0))
                val spanR = item.widgetType.spanRows.coerceAtMost(rows - r).coerceAtLeast(1)
                val spanC = item.widgetType.spanCols.coerceAtMost(columns - c).coerceAtLeast(1)
                for (dr in 0 until spanR) {
                    for (dc in 0 until spanC) {
                        occupied[r + dr][c + dc] = true
                    }
                }
                result.add(item to (r to c))
            }
            else -> {
                if (item.row in 0 until rows && item.col in 0 until columns && !occupied[item.row][item.col]) {
                    occupied[item.row][item.col] = true
                    result.add(item to (item.row to item.col))
                } else {
                    overflow.add(item)
                }
            }
        }
    }

    for (item in overflow) {
        var placed: Pair<Int, Int>? = null
        outer@ for (r in 0 until rows) {
            for (c in 0 until columns) {
                if (!occupied[r][c]) {
                    occupied[r][c] = true
                    placed = r to c
                    break@outer
                }
            }
        }
        result.add(item to (placed ?: (0 to 0)))
    }
    return result
}

@Composable
private fun HomeGridArea(
    pageIndex: Int,
    rows: Int,
    columns: Int,
    pageItems: List<HomeItem>,
    allAppsByKey: Map<String, AppEntry>,
    externalPackIcons: Map<String, Drawable>,
    settings: LauncherSettings,
    isEditMode: Boolean,
    movingItemId: String?,
    openFolderId: String?,
    folderProgressProvider: () -> Float,
    activeDragItemId: String?,
    hoveredGridSlot: HoveredDropTarget.GridSlot?,
    labelShadow: Shadow?,
    onGridBoundsChanged: (Rect) -> Unit,
    onFolderBoundsChanged: (String, Rect) -> Unit,
    onTapEmptySlot: (Int, Int) -> Unit,
    onTapApp: (HomeItem.AppShortcut) -> Unit,
    onLongPressMenuApp: (HomeItem.AppShortcut) -> Unit,
    onTapFolder: (HomeItem.Folder) -> Unit,
    onLongPressMenuFolder: (HomeItem.Folder) -> Unit,
    onTapWidget: (HomeItem.WidgetCard) -> Unit,
    onLongPressMenuWidget: (HomeItem.WidgetCard) -> Unit,
    onDragStartItem: (HomeItem, Offset) -> Unit,
    onDragMoveItem: (Offset) -> Unit,
    onDragEndItem: (Offset) -> Unit,
    onDragCancelItem: () -> Unit,
    onRemoveItem: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val showGridDots = settings.hasFeature(LabFeature.HOME_GRID_GUIDE_DOTS)
    val glassCellTiles = settings.hasFeature(LabFeature.HOME_CELL_GLASS_TILES)
    val boldLabels = settings.hasFeature(LabFeature.HOME_BOLD_LABELS)
    val twoLineLabels = settings.hasFeature(LabFeature.HOME_TWO_LINE_LABELS)
    val hideFolderLabels = settings.hasFeature(LabFeature.HOME_HIDE_FOLDER_LABELS)
    val capsLabels = settings.hasFeature(LabFeature.HOME_CAPS_LABELS)
    val editOutlinePulse = settings.hasFeature(LabFeature.ANIM_PULSE_EDIT_ICONS)
    val requireEditDrag = settings.hasFeature(LabFeature.GESTURE_PINCH_PROTECT_DRAG)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .onGloballyPositioned { coords ->
                onGridBoundsChanged(coords.boundsInRoot())
            }
    ) {
        val cellWidth = maxWidth / columns
        val cellHeight = maxHeight / rows
        val fitIconSize = minOf(
            cellHeight * 0.55f,
            cellWidth * 0.62f,
            (56f * settings.iconScale).dp
        ).coerceAtLeast(30.dp)
        val labelSpacerDp = if (cellHeight < 76.dp) 2.dp else 5.dp
        val displaySlots = remember(pageItems, rows, columns) {
            computeDisplaySlots(pageItems, rows, columns)
        }

        if (showGridDots && rows > 0 && columns > 0) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cellW = size.width / columns
                val cellH = size.height / rows
                val dotRadius = 2.dp.toPx()
                val dotColor = Color.White.copy(alpha = 0.24f)
                for (r in 0..rows) {
                    val y = r * cellH
                    for (c in 0..columns) {
                        val x = c * cellW
                        drawCircle(color = dotColor, radius = dotRadius, center = Offset(x, y))
                    }
                }
            }
        }

        // Highlight target cell during active drag-and-drop
        if (hoveredGridSlot != null && hoveredGridSlot.page == pageIndex) {
            Box(
                modifier = Modifier
                    .offset(x = cellWidth * hoveredGridSlot.col, y = cellHeight * hoveredGridSlot.row)
                    .size(width = cellWidth, height = cellHeight)
                    .padding(4.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f))
                    .border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(22.dp))
            )
        }

        // Empty slot placeholders in edit mode
        if (isEditMode) {
            for (r in 0 until rows) {
                for (c in 0 until columns) {
                    val occupied = displaySlots.any { (item, pos) ->
                        when (item) {
                            is HomeItem.WidgetCard -> {
                                r in pos.first until (pos.first + item.widgetType.spanRows) &&
                                    c in pos.second until (pos.second + item.widgetType.spanCols)
                            }
                            else -> pos.first == r && pos.second == c
                        }
                    }
                    if (!occupied) {
                        Box(
                            modifier = Modifier
                                .offset(x = cellWidth * c, y = cellHeight * r)
                                .size(width = cellWidth, height = cellHeight)
                                .padding(6.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(Color.White.copy(alpha = 0.12f))
                                .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                                .clickable { onTapEmptySlot(r, c) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Add,
                                contentDescription = "Place app at row $r col $c",
                                tint = Color.White.copy(alpha = 0.78f),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }

        val effectiveDragEnabled = !settings.lockLayout && (!requireEditDrag || isEditMode)
        val cellShape = RoundedCornerShape(16.dp)

        // Render Home items (Apps, Folders, Widgets) mapped safely to current orientation slots
        displaySlots.forEach { (item, pos) ->
            key(item.id) {
            val dispRow = pos.first
            val dispCol = pos.second
            val isMoving = item.id == movingItemId
            val isBeingDragged = item.id == activeDragItemId
            when (item) {
                is HomeItem.AppShortcut -> {
                    val app = allAppsByKey[item.componentKey]
                    val rawLabel = item.customLabel ?: app?.displayLabel ?: item.packageName
                    val displayLabel = if (capsLabels) rawLabel.uppercase() else rawLabel
                    Box(
                        modifier = Modifier
                            .offset(x = cellWidth * dispCol, y = cellHeight * dispRow)
                            .size(width = cellWidth, height = cellHeight)
                            .padding(2.dp)
                            .alpha(if (isBeingDragged) 0.25f else 1f)
                            .clip(cellShape)
                            .then(
                                if (glassCellTiles) {
                                    Modifier.background(Color.White.copy(alpha = 0.10f), cellShape)
                                } else Modifier
                            )
                            .then(
                                when {
                                    isMoving -> Modifier.border(2.dp, MaterialTheme.colorScheme.primary, cellShape)
                                    editOutlinePulse && isEditMode -> Modifier.border(
                                        1.2.dp,
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.65f),
                                        cellShape
                                    )
                                    else -> Modifier
                                }
                            )
                            .launcherItemGesture(
                                key = item.id,
                                dragEnabled = effectiveDragEnabled,
                                hapticEnabled = settings.hapticFeedback,
                                immediateDrag = isEditMode,
                                onTap = { onTapApp(item) },
                                onLongPressMenu = { onLongPressMenuApp(item) },
                                onDragStart = { p -> onDragStartItem(item, p) },
                                onDragMove = onDragMoveItem,
                                onDragEnd = onDragEndItem,
                                onDragCancel = onDragCancelItem
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            AppIconBadge(
                                app = app,
                                iconShape = settings.iconShape,
                                iconPackId = settings.selectedIconPackId,
                                themedIcon = settings.themedIconsOnHome,
                                externalDrawable = externalPackIcons[item.componentKey],
                                size = fitIconSize,
                                adaptivePaddingDp = settings.adaptiveIconPadding,
                                showNotificationDot = settings.showNotificationDots,
                                hasUnreadDot = (app?.launchCount ?: 0) % 3 == 1,
                                settings = settings
                            )
                            if (settings.showHomeLabels) {
                                Spacer(modifier = Modifier.height(labelSpacerDp))
                                Text(
                                    text = displayLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = settings.homeLabelSizeSp.sp,
                                        fontWeight = if (boldLabels) FontWeight.SemiBold else FontWeight.Medium,
                                        shadow = labelShadow
                                    ),
                                    color = Color.White,
                                    maxLines = if (twoLineLabels) 2 else 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 3.dp)
                                )
                            }
                        }
                    }
                }

                is HomeItem.Folder -> {
                    val folderLabel = if (capsLabels) item.title.uppercase() else item.title
                    Box(
                        modifier = Modifier
                            .offset(x = cellWidth * dispCol, y = cellHeight * dispRow)
                            .size(width = cellWidth, height = cellHeight)
                            .padding(2.dp)
                            .graphicsLayer {
                                alpha = when {
                                    isBeingDragged -> 0.25f
                                    openFolderId == item.id -> (1f - folderProgressProvider() * 3.5f).coerceIn(0f, 1f)
                                    else -> 1f
                                }
                            }
                            .clip(cellShape)
                            .then(
                                if (glassCellTiles) {
                                    Modifier.background(Color.White.copy(alpha = 0.10f), cellShape)
                                } else Modifier
                            )
                            .then(
                                when {
                                    isMoving -> Modifier.border(2.dp, MaterialTheme.colorScheme.primary, cellShape)
                                    editOutlinePulse && isEditMode -> Modifier.border(
                                        1.2.dp,
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.65f),
                                        cellShape
                                    )
                                    else -> Modifier
                                }
                            )
                            .launcherItemGesture(
                                key = item.id,
                                dragEnabled = effectiveDragEnabled,
                                hapticEnabled = settings.hapticFeedback,
                                immediateDrag = isEditMode,
                                onTap = { onTapFolder(item) },
                                onLongPressMenu = { onLongPressMenuFolder(item) },
                                onDragStart = { p -> onDragStartItem(item, p) },
                                onDragMove = onDragMoveItem,
                                onDragEnd = onDragEndItem,
                                onDragCancel = onDragCancelItem
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            FolderIconBadge(
                                items = item.items,
                                allAppsByKey = allAppsByKey,
                                externalPackIcons = externalPackIcons,
                                iconShape = settings.iconShape,
                                iconPackId = settings.selectedIconPackId,
                                themedIcon = settings.themedIconsOnHome,
                                size = fitIconSize,
                                settings = settings,
                                modifier = Modifier.onGloballyPositioned { coords ->
                                    onFolderBoundsChanged(item.id, coords.boundsInRoot())
                                }
                            )
                            if (settings.showHomeLabels && !hideFolderLabels) {
                                Spacer(modifier = Modifier.height(labelSpacerDp))
                                Text(
                                    text = folderLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = settings.homeLabelSizeSp.sp,
                                        fontWeight = if (boldLabels) FontWeight.SemiBold else FontWeight.Medium,
                                        shadow = labelShadow
                                    ),
                                    color = Color.White,
                                    maxLines = if (twoLineLabels) 2 else 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 3.dp)
                                )
                            }
                        }
                    }
                }

                is HomeItem.WidgetCard -> {
                    val spanC = item.widgetType.spanCols.coerceAtMost(columns - dispCol).coerceAtLeast(1)
                    val spanR = item.widgetType.spanRows.coerceAtMost(rows - dispRow).coerceAtLeast(1)
                    Box(
                        modifier = Modifier
                            .offset(x = cellWidth * dispCol, y = cellHeight * dispRow)
                            .size(width = cellWidth * spanC, height = cellHeight * spanR)
                            .padding(5.dp)
                            .alpha(if (isBeingDragged) 0.25f else 1f)
                            .launcherItemGesture(
                                key = item.id,
                                dragEnabled = effectiveDragEnabled,
                                hapticEnabled = settings.hapticFeedback,
                                immediateDrag = isEditMode,
                                onTap = { onTapWidget(item) },
                                onLongPressMenu = { onLongPressMenuWidget(item) },
                                onDragStart = { pos -> onDragStartItem(item, pos) },
                                onDragMove = onDragMoveItem,
                                onDragEnd = onDragEndItem,
                                onDragCancel = onDragCancelItem
                            )
                    ) {
                        BuiltInWidgetCard(
                            widgetType = item.widgetType,
                            customText = item.customText,
                            android17Transparency = settings.android17TransparencyEnabled,
                            onWidgetClick = { onTapWidget(item) }
                        )
                        if (isEditMode && !settings.lockLayout) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.errorContainer,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(4.dp)
                                    .minimumInteractiveComponentSize()
                                    .size(28.dp)
                                    .clickable { onRemoveItem(item.id) }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Outlined.Close,
                                        contentDescription = "Remove widget",
                                        tint = MaterialTheme.colorScheme.onErrorContainer,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            }
        }
    }
}
