package com.example.ui.screens

import android.graphics.drawable.Drawable
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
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
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CenterFocusWeak
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppEntry
import com.example.model.DrawerSortOrder
import com.example.model.LabFeature
import com.example.model.LauncherSettings
import com.example.model.hasFeature
import com.example.ui.components.AppIconBadge
import com.example.ui.components.GoogleGLogo
import com.example.ui.components.LocalLauncherBlurConfig
import com.example.ui.components.launcherFrostedGlass
import com.example.ui.components.launcherItemGesture
import com.example.ui.theme.LocalM3ExpressiveConfig
import com.example.ui.theme.LocalOneUiConfig
import com.example.ui.theme.M3ExpressiveButtonGroup
import com.example.ui.theme.OneUi95DrawerFinderPill
import com.example.ui.theme.m3ExpressivePress
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun QuickstepAppDrawer(
    isOpen: Boolean,
    isVisible: Boolean,
    drawerProgressProvider: () -> Float,
    apps: List<AppEntry>,
    suggestedApps: List<AppEntry>,
    externalPackIcons: Map<String, Drawable>,
    settings: LauncherSettings,
    searchQuery: String,
    focusSearchOnOpen: Boolean,
    onSearchQueryChange: (String) -> Unit,
    onLaunchApp: (AppEntry) -> Unit,
    onLongPressApp: (AppEntry) -> Unit,
    onDragStartApp: (AppEntry, Offset) -> Unit,
    onDragMoveApp: (Offset) -> Unit,
    onDragEndApp: (Offset) -> Unit,
    onDragCancelApp: () -> Unit = {},
    onDragDrawerDelta: (Float) -> Unit,
    onDragDrawerEnd: (Velocity) -> Unit,
    onVoiceSearch: () -> Unit,
    onGoogleLens: () -> Unit,
    onOpenSettings: () -> Unit,
    onWebSearch: (String) -> Unit,
    onSortOrderChange: (DrawerSortOrder) -> Unit,
    onCloseDrawer: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (isOpen) {
        BackHandler { onCloseDrawer() }
    }

    val haptic = LocalHapticFeedback.current
    val gridState = rememberLazyGridState()
    val scope = rememberCoroutineScope()
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    var activeScrollLetter by remember { mutableStateOf<String?>(null) }
    var isScrubbingSidebar by remember { mutableStateOf(false) }
    var sidebarTouchY by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(isScrubbingSidebar, activeScrollLetter) {
        if (!isScrubbingSidebar && activeScrollLetter != null) {
            delay(700L)
            activeScrollLetter = null
        }
    }

    val currentProgressProvider by rememberUpdatedState(drawerProgressProvider)
    val currentDragDelta by rememberUpdatedState(onDragDrawerDelta)
    val currentDragEnd by rememberUpdatedState(onDragDrawerEnd)
    val currentIsVisible by rememberUpdatedState(isVisible)

    LaunchedEffect(isVisible) {
        if (!isVisible) {
            isScrubbingSidebar = false
            activeScrollLetter = null
            if (gridState.firstVisibleItemIndex != 0 || gridState.firstVisibleItemScrollOffset != 0) {
                gridState.scrollToItem(0)
            }
        }
    }

    val lockGridSwipeClose by rememberUpdatedState(
        settings.hasFeature(LabFeature.GESTURE_LOCK_DRAWER_SWIPE_CLOSE)
    )
    val doubleTapClosesDrawer = settings.hasFeature(LabFeature.GESTURE_DOUBLE_TAP_DRAWER)
    val hideHandlePill = settings.hasFeature(LabFeature.DRAWER_HIDE_HANDLE_PILL)
    val floatingSearchShadow = settings.hasFeature(LabFeature.DRAWER_FLOATING_SEARCH_SHADOW)
    val imeOpensWebSearch = settings.hasFeature(LabFeature.GESTURE_TAP_SEARCH_OPENS_WEB)
    val wideSpacing = settings.hasFeature(LabFeature.DRAWER_WIDE_SPACING)
    val showAppBreakdownBadge = settings.hasFeature(LabFeature.POWER_SHOW_INSTALL_YEAR)
    val showDrawerFooterCount = settings.hasFeature(LabFeature.GESTURE_DRAWER_CLOSE_ON_SCROLL_UP)
    val showHiddenCountBadge = settings.hasFeature(LabFeature.POWER_SHOW_HIDDEN_COUNT_BADGE)

    val drawerNestedScroll = remember(gridState) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (!currentIsVisible) return Offset.Zero
                if (source == NestedScrollSource.UserInput && currentProgressProvider() < 0.999f && available.y != 0f) {
                    currentDragDelta(available.y)
                    return Offset(0f, available.y)
                }
                return Offset.Zero
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                if (!currentIsVisible || lockGridSwipeClose) return Offset.Zero
                if (source == NestedScrollSource.UserInput && available.y > 0f) {
                    currentDragDelta(available.y)
                    return Offset(0f, available.y)
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (!currentIsVisible) return Velocity.Zero
                if (currentProgressProvider() < 0.999f) {
                    currentDragEnd(available)
                    return available
                }
                if (lockGridSwipeClose) return Velocity.Zero
                val isAtTop = gridState.firstVisibleItemIndex == 0 && gridState.firstVisibleItemScrollOffset == 0
                if (isAtTop && available.y > 600f) {
                    currentDragEnd(available)
                    return available
                }
                return Velocity.Zero
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                if (!currentIsVisible) return Velocity.Zero
                if (currentProgressProvider() < 0.999f) {
                    currentDragEnd(available)
                    return available
                }
                return Velocity.Zero
            }
        }
    }

    LaunchedEffect(isOpen, focusSearchOnOpen, settings.autoOpenKeyboard) {
        if (isOpen && (focusSearchOnOpen || settings.autoOpenKeyboard)) {
            delay(180L)
            runCatching {
                focusRequester.requestFocus()
                keyboardController?.show()
            }
        } else if (!isOpen) {
            keyboardController?.hide()
        }
    }

    val oneUi = LocalOneUiConfig.current
    val m3e = LocalM3ExpressiveConfig.current
    val isTransparent = settings.android17TransparencyEnabled
    val baseSurfaceAlpha = if (isTransparent) {
        settings.drawerTransparency.coerceIn(0.15f, 0.96f)
    } else {
        1f
    }
    val drawerSurfaceColor = if (oneUi.drawerStyle) {
        if (isTransparent) {
            Color(0xFF0A0C12).copy(alpha = (baseSurfaceAlpha * 0.62f).coerceIn(0.24f, 0.72f))
        } else {
            MaterialTheme.colorScheme.background
        }
    } else {
        MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = baseSurfaceAlpha)
    }
    val sheetShape = when {
        oneUi.drawerStyle -> RoundedCornerShape(0.dp)
        m3e.active -> RoundedCornerShape(topStart = 34.dp, topEnd = 34.dp)
        else -> RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    }

    // Starts cleanly below status/cutout safe area, centered up to 920.dp on tablets
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
            .padding(top = if (oneUi.drawerStyle) 0.dp else 6.dp)
            .testTag("quickstep_app_drawer"),
        contentAlignment = Alignment.BottomCenter
    ) {
        val isLandscape = maxWidth > maxHeight
        val isTablet = maxWidth >= 600.dp
        val isCompactHeight = maxHeight < 520.dp

        val effectiveColumns = when {
            maxWidth >= 960.dp -> settings.drawerColumns.coerceAtLeast(7)
            maxWidth >= 720.dp -> settings.drawerColumns.coerceAtLeast(6)
            isTablet -> settings.drawerColumns.coerceAtLeast(5)
            isLandscape -> settings.drawerColumns.coerceAtLeast(6)
            else -> settings.drawerColumns
        }
        val iconSizeDp = ((if (isCompactHeight) 48f else 56f) * settings.iconScale).dp
        val sheetWidthModifier = if (isTablet) {
            Modifier.widthIn(max = 920.dp).fillMaxWidth().fillMaxHeight()
        } else {
            Modifier.fillMaxSize()
        }

        val useOneUiFinderBar = oneUi.drawerStyle && !oneUi.usePixelSearchBar
        val showSuggestionsRow = ((!oneUi.drawerStyle && settings.showSuggestedApps) ||
            (oneUi.drawerStyle && oneUi.finderSuggestions)) &&
            searchQuery.isBlank() &&
            suggestedApps.isNotEmpty()

        val blurConfig = LocalLauncherBlurConfig.current
        val useDrawerGlass = blurConfig.active && isTransparent && !oneUi.drawerStyle
        Surface(
            modifier = sheetWidthModifier
                .then(
                    if (useDrawerGlass) {
                        Modifier.launcherFrostedGlass(
                            shape = sheetShape,
                            baseColor = drawerSurfaceColor,
                            borderAlpha = 0.36f,
                            borderWidth = 1.dp,
                            topSheenAlpha = 0.16f,
                            bottomRimAlpha = 0.04f
                        )
                    } else if (isTransparent && !oneUi.drawerStyle) {
                        Modifier.border(
                            width = 0.8.dp,
                            color = Color.White.copy(alpha = 0.24f),
                            shape = sheetShape
                        )
                    } else Modifier
                ),
            color = if (useDrawerGlass) Color.Transparent else drawerSurfaceColor,
            shape = sheetShape
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (blurConfig.active) {
                            Modifier.background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = if (oneUi.drawerStyle) 0.08f else 0.06f),
                                        Color.Transparent,
                                        Color.Black.copy(alpha = if (oneUi.drawerStyle) 0.14f else 0.04f)
                                    )
                                )
                            )
                        } else Modifier
                    )
                    .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
            ) {
                @Composable
                fun DrawerSearchPillContent(bottomMarginDp: Dp, topMarginDp: Dp = 0.dp) {
                    if (useOneUiFinderBar) {
                        OneUi95DrawerFinderPill(
                            searchQuery = searchQuery,
                            onSearchQueryChange = onSearchQueryChange,
                            focusRequester = focusRequester,
                            onSubmitSearch = {
                                if (imeOpensWebSearch && searchQuery.isNotBlank()) {
                                    onWebSearch(searchQuery)
                                } else {
                                    apps.firstOrNull()?.let { onLaunchApp(it) }
                                        ?: onWebSearch(searchQuery)
                                }
                            },
                            onVoiceSearch = onVoiceSearch,
                            onOpenSettings = onOpenSettings,
                            showVoice = settings.searchBarShowVoice,
                            transparent = isTransparent,
                            modifier = Modifier.padding(top = topMarginDp, bottom = bottomMarginDp)
                        )
                        return
                    }
                    val pillShape = RoundedCornerShape(settings.searchBarCornerRadiusDp.coerceIn(10f, 32f).dp)
                    val searchPillColor = if (isTransparent) {
                        MaterialTheme.colorScheme.surfaceContainerLowest.copy(
                            alpha = settings.searchBarOpacity.coerceIn(0.45f, 0.96f)
                        )
                    } else {
                        if (oneUi.drawerStyle) {
                            MaterialTheme.colorScheme.surfaceContainerLowest
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = topMarginDp, bottom = bottomMarginDp),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = pillShape,
                            color = if (blurConfig.active && isTransparent) Color.Transparent else searchPillColor,
                            tonalElevation = if (floatingSearchShadow) 4.dp else if (oneUi.drawerStyle) 0.dp else 1.dp,
                            shadowElevation = if (floatingSearchShadow) 8.dp else 2.dp,
                            modifier = Modifier
                                .widthIn(max = 560.dp)
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .height(if (isCompactHeight) 48.dp else 52.dp)
                                .m3ExpressivePress(enabled = m3e.spatialMotion, pressedScale = 0.968f)
                                .then(
                                    if (blurConfig.active && isTransparent) {
                                        Modifier.launcherFrostedGlass(
                                            shape = pillShape,
                                            baseColor = searchPillColor,
                                            borderAlpha = 0.42f,
                                            borderWidth = 1.dp,
                                            topSheenAlpha = 0.20f,
                                            bottomRimAlpha = 0.08f
                                        )
                                    } else {
                                        Modifier.border(
                                            width = 0.8.dp,
                                            color = if (isTransparent) Color.White.copy(alpha = 0.28f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                                            shape = pillShape
                                        )
                                    }
                                )
                                .testTag("drawer_search_bar")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(start = 16.dp, end = 6.dp)
                            ) {
                                if (settings.showGoogleGLogo) {
                                    GoogleGLogo(
                                        size = 20.dp,
                                        monochromeTint = if (settings.searchBarMonochromeLogo) {
                                            MaterialTheme.colorScheme.primary
                                        } else null
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.Search,
                                        contentDescription = "Search",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Box(modifier = Modifier.weight(1f)) {
                                    if (searchQuery.isEmpty()) {
                                        Text(
                                            text = settings.searchBarHintText.ifBlank { "Search apps" },
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    BasicTextField(
                                        value = searchQuery,
                                        onValueChange = onSearchQueryChange,
                                        singleLine = true,
                                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                                            color = MaterialTheme.colorScheme.onSurface
                                        ),
                                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                        keyboardActions = KeyboardActions(
                                            onSearch = {
                                                if (imeOpensWebSearch && searchQuery.isNotBlank()) {
                                                    onWebSearch(searchQuery)
                                                } else {
                                                    apps.firstOrNull()?.let { onLaunchApp(it) }
                                                        ?: onWebSearch(searchQuery)
                                                }
                                            }
                                        ),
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
                                            contentDescription = "Clear search"
                                        )
                                    }
                                } else {
                                    if (settings.searchBarShowVoice) {
                                        IconButton(
                                            onClick = onVoiceSearch,
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Mic,
                                                contentDescription = "Voice search",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                    if (settings.searchBarShowLens) {
                                        IconButton(
                                            onClick = onGoogleLens,
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.CenterFocusWeak,
                                                contentDescription = "Google Lens",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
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
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Header region (handle + search bar): swiping down anywhere here closes drawer with fling velocity
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (doubleTapClosesDrawer) {
                                Modifier.pointerInput(Unit) {
                                    detectTapGestures(onDoubleTap = { onCloseDrawer() })
                                }
                            } else Modifier
                        )
                        .pointerInput(Unit) {
                            val tracker = VelocityTracker()
                            var accumulatedY = 0f
                            detectVerticalDragGestures(
                                onDragStart = {
                                    tracker.resetTracking()
                                    accumulatedY = 0f
                                },
                                onVerticalDrag = { change, dragAmount ->
                                    if (!currentIsVisible) return@detectVerticalDragGestures
                                    accumulatedY += dragAmount
                                    tracker.addPosition(change.uptimeMillis, Offset(0f, accumulatedY))
                                    currentDragDelta(dragAmount)
                                },
                                onDragEnd = {
                                    if (!currentIsVisible) return@detectVerticalDragGestures
                                    currentDragEnd(tracker.calculateVelocity())
                                },
                                onDragCancel = {
                                    if (!currentIsVisible) return@detectVerticalDragGestures
                                    currentDragEnd(Velocity.Zero)
                                }
                            )
                        },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Quickstep top drag handle pill (subtle grab zone in One UI full-bleed mode)
                    if (!hideHandlePill && !oneUi.drawerStyle) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = if (isCompactHeight) 8.dp else 12.dp, bottom = if (isCompactHeight) 6.dp else 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(if (m3e.active) 44.dp else 38.dp)
                                    .height(if (m3e.active) 4.5.dp else 4.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (m3e.active) {
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.56f)
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.42f)
                                        }
                                    )
                            )
                        }
                    } else if (oneUi.bottomFinder) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(if (isCompactHeight) 14.dp else 26.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(32.dp)
                                    .height(3.5.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isTransparent) Color.White.copy(alpha = 0.28f)
                                        else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.24f)
                                    )
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.height(if (isCompactHeight) 6.dp else 12.dp))
                    }

                    // Sticky Top Search Pill (hidden here if One UI bottom Finder bar is active)
                    if (settings.showSearchBarInDrawer && !oneUi.bottomFinder) {
                        DrawerSearchPillContent(bottomMarginDp = if (isCompactHeight) 6.dp else 10.dp)
                    }

                    if (settings.showDrawerSortChips && !oneUi.drawerStyle) {
                        val chipOptions = remember {
                            listOf(
                                DrawerSortOrder.A_TO_Z to "A–Z",
                                DrawerSortOrder.MOST_USED to "Most Used",
                                DrawerSortOrder.RECENTLY_INSTALLED to "Recent"
                            )
                        }
                        if (m3e.active) {
                            Row(
                                modifier = Modifier
                                    .widthIn(max = 560.dp)
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                                    .padding(bottom = if (isCompactHeight) 6.dp else 10.dp)
                                    .testTag("drawer_quick_sort_strip"),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (isTransparent) {
                                        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.88f)
                                    } else {
                                        MaterialTheme.colorScheme.secondaryContainer
                                    }
                                ) {
                                    Text(
                                        text = "${apps.size}",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                    )
                                }
                                M3ExpressiveButtonGroup(
                                    options = chipOptions,
                                    selected = settings.drawerSortOrder,
                                    onSelect = { order ->
                                        if (settings.hapticFeedback) {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        }
                                        onSortOrderChange(order)
                                    },
                                    modifier = Modifier.weight(1f),
                                    height = 40.dp
                                )
                            }
                        } else {
                            LazyRow(
                                modifier = Modifier
                                    .widthIn(max = 560.dp)
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                                    .padding(bottom = if (isCompactHeight) 4.dp else 8.dp)
                                    .testTag("drawer_quick_sort_strip"),
                                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                item(key = "app_count_badge") {
                                    Surface(
                                        shape = CircleShape,
                                        color = if (isTransparent) {
                                            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.85f)
                                        } else {
                                            MaterialTheme.colorScheme.secondaryContainer
                                        }
                                    ) {
                                        Text(
                                            text = "${apps.size} apps",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                        )
                                    }
                                }
                                items(chipOptions, key = { it.first.name }) { (order, shortLabel) ->
                                    val selected = settings.drawerSortOrder == order
                                    Surface(
                                        shape = CircleShape,
                                        color = when {
                                            selected -> MaterialTheme.colorScheme.primary
                                            isTransparent -> MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.86f)
                                            else -> MaterialTheme.colorScheme.surfaceContainerHigh
                                        },
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .clickable {
                                                if (settings.hapticFeedback) {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                }
                                                onSortOrderChange(order)
                                            }
                                            .testTag("drawer_sort_chip_${order.name}")
                                    ) {
                                        Text(
                                            text = shortLabel,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                            color = if (selected) {
                                                MaterialTheme.colorScheme.onPrimary
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (showAppBreakdownBadge && searchQuery.isEmpty()) {
                        val systemCount = remember(apps) { apps.count { it.isSystemApp } }
                        val userCount = apps.size - systemCount
                        Surface(
                            shape = CircleShape,
                            color = if (isTransparent) {
                                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.78f)
                            } else {
                                MaterialTheme.colorScheme.secondaryContainer
                            },
                            modifier = Modifier.padding(bottom = 6.dp)
                        ) {
                            Text(
                                text = "$userCount user · $systemCount system apps",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                // Main App Grid with nestedScroll swipe-down-to-close support
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .nestedScroll(drawerNestedScroll)
                ) {
                    val vSpace = when {
                        wideSpacing -> 28.dp
                        isCompactHeight -> 12.dp
                        else -> 20.dp
                    }
                    val hSpace = when {
                        wideSpacing -> 14.dp
                        isTablet -> 12.dp
                        else -> 6.dp
                    }
                    LazyVerticalGrid(
                        state = gridState,
                        columns = GridCells.Fixed(effectiveColumns),
                        contentPadding = PaddingValues(
                            start = if (isTablet) 24.dp else 14.dp,
                            end = if (settings.showFastScroller && searchQuery.isEmpty()) 28.dp else if (isTablet) 24.dp else 14.dp,
                            top = if (isCompactHeight) 4.dp else 10.dp,
                            bottom = if (oneUi.bottomFinder) 16.dp else 28.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(vSpace),
                        horizontalArrangement = Arrangement.spacedBy(hSpace),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        // Refined One UI Finder results summary header while searching
                        if (oneUi.drawerStyle && searchQuery.isNotBlank()) {
                            item(
                                key = "finder_results_header",
                                contentType = "finder_header",
                                span = { GridItemSpan(effectiveColumns) }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Apps · ${apps.size}",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isTransparent) Color.White.copy(alpha = 0.88f) else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    TextButton(onClick = { onSearchQueryChange("") }) {
                                        Text(
                                            text = "Clear",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (isTransparent) Color.White else MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }

                        // Suggested Apps Row (Pixel suggested row or One UI Finder suggestions)
                        if (showSuggestionsRow) {
                            item(
                                key = "suggested_row",
                                contentType = "suggested",
                                span = { GridItemSpan(effectiveColumns) }
                            ) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    if (oneUi.drawerStyle) {
                                        Text(
                                            text = "Suggested apps",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (isTransparent) Color.White.copy(alpha = 0.78f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(start = 6.dp, bottom = 8.dp)
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceEvenly
                                    ) {
                                        suggestedApps.take(effectiveColumns.coerceAtMost(7)).forEach { app ->
                                            DrawerAppCell(
                                                app = app,
                                                externalDrawable = externalPackIcons[app.componentKey],
                                                settings = settings,
                                                iconSizeDp = iconSizeDp,
                                                onClick = { onLaunchApp(app) },
                                                onLongClick = { onLongPressApp(app) },
                                                onDragStart = { pos -> onDragStartApp(app, pos) },
                                                onDragMove = onDragMoveApp,
                                                onDragEnd = onDragEndApp,
                                                onDragCancel = onDragCancelApp,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                    HorizontalDivider(
                                        modifier = Modifier.padding(top = 10.dp, bottom = 2.dp),
                                        color = if (oneUi.drawerStyle && isTransparent) {
                                            Color.White.copy(alpha = 0.16f)
                                        } else {
                                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                                        }
                                    )
                                }
                            }
                        }

                        if (apps.isEmpty()) {
                            item(
                                key = "empty_search",
                                contentType = "empty",
                                span = { GridItemSpan(effectiveColumns) }
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 48.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = "No matching apps found",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (searchQuery.isNotBlank()) {
                                        AssistChip(
                                            onClick = { onWebSearch(searchQuery) },
                                            label = { Text("Search Google for \"$searchQuery\"") },
                                            leadingIcon = {
                                                Icon(Icons.Outlined.Public, contentDescription = null)
                                            }
                                        )
                                    }
                                }
                            }
                        } else {
                            items(
                                items = apps,
                                key = { it.componentKey },
                                contentType = { "drawer_app" }
                            ) { app ->
                                DrawerAppCell(
                                    app = app,
                                    externalDrawable = externalPackIcons[app.componentKey],
                                    settings = settings,
                                    iconSizeDp = iconSizeDp,
                                    onClick = { onLaunchApp(app) },
                                    onLongClick = { onLongPressApp(app) },
                                    onDragStart = { pos -> onDragStartApp(app, pos) },
                                    onDragMove = onDragMoveApp,
                                    onDragEnd = onDragEndApp,
                                    onDragCancel = onDragCancelApp
                                )
                            }
                            if (searchQuery.isNotBlank()) {
                                item(
                                    key = "web_search_footer",
                                    contentType = "footer",
                                    span = { GridItemSpan(effectiveColumns) }
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        AssistChip(
                                            onClick = { onWebSearch(searchQuery) },
                                            label = {
                                                Text(
                                                    if (useOneUiFinderBar) "Search web for \"$searchQuery\""
                                                    else "Search Google for \"$searchQuery\""
                                                )
                                            },
                                            leadingIcon = {
                                                if (useOneUiFinderBar) {
                                                    Icon(Icons.Outlined.Public, contentDescription = null)
                                                } else {
                                                    GoogleGLogo(size = 16.dp)
                                                }
                                            }
                                        )
                                    }
                                }
                            } else if (showDrawerFooterCount || (showHiddenCountBadge && settings.hiddenPackages.isNotEmpty())) {
                                item(
                                    key = "drawer_summary_footer",
                                    contentType = "footer",
                                    span = { GridItemSpan(effectiveColumns) }
                                ) {
                                    val parts = buildList {
                                        if (showDrawerFooterCount) add("${apps.size} apps in drawer")
                                        if (showHiddenCountBadge && settings.hiddenPackages.isNotEmpty()) {
                                            add("${settings.hiddenPackages.size} hidden")
                                        }
                                    }
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 4.dp, bottom = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = if (isTransparent) {
                                                MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f)
                                            } else {
                                                MaterialTheme.colorScheme.surfaceContainerHigh
                                            }
                                        ) {
                                            Text(
                                                text = parts.joinToString(" · "),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Authentic Pixel Material You Right-Edge Fast Scroller Sidebar
                    if (settings.showFastScroller && searchQuery.isEmpty() && apps.size > 8) {
                        val letters = remember(apps) {
                            apps.mapNotNull { app ->
                                app.displayLabel.firstOrNull()?.uppercaseChar()?.let { ch ->
                                    if (ch in 'A'..'Z') ch.toString() else "#"
                                }
                            }.distinct()
                        }
                        val density = LocalDensity.current
                        var railHeightPx by remember { mutableIntStateOf(1) }
                        val showSidebarTrack = isScrubbingSidebar || activeScrollLetter != null
                        val trackAlpha by animateFloatAsState(
                            targetValue = if (showSidebarTrack) 1f else 0f,
                            animationSpec = tween(durationMillis = 180),
                            label = "sidebar_track_alpha"
                        )

                        fun jumpToSidebarY(yPx: Float) {
                            if (letters.isEmpty()) return
                            val clampedY = yPx.coerceIn(0f, railHeightPx.toFloat())
                            sidebarTouchY = clampedY
                            val idx = ((clampedY / railHeightPx.coerceAtLeast(1)) * letters.size)
                                .toInt().coerceIn(0, letters.lastIndex)
                            val letter = letters[idx]
                            if (activeScrollLetter != letter) {
                                activeScrollLetter = letter
                                if (settings.hapticFeedback) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                val appIndex = apps.indexOfFirst {
                                    val first = it.displayLabel.firstOrNull()?.uppercaseChar()?.toString() ?: "#"
                                    first == letter || (letter == "#" && first !in "A".."Z")
                                }
                                if (appIndex >= 0) {
                                    val headerOffset = if (showSuggestionsRow) 1 else 0
                                    scope.launch {
                                        gridState.scrollToItem(appIndex + headerOffset)
                                    }
                                }
                            }
                        }

                        if (letters.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .padding(end = 4.dp, top = 12.dp, bottom = 12.dp)
                                    .width(30.dp)
                                    .fillMaxHeight()
                                    .onSizeChanged { railHeightPx = it.height.coerceAtLeast(1) }
                                    .pointerInput(letters, apps) {
                                        awaitEachGesture {
                                            val down = awaitFirstDown(requireUnconsumed = false)
                                            isScrubbingSidebar = true
                                            jumpToSidebarY(down.position.y)
                                            while (true) {
                                                val event = awaitPointerEvent()
                                                val activeChange = event.changes.firstOrNull { it.pressed }
                                                if (activeChange == null) {
                                                    isScrubbingSidebar = false
                                                    break
                                                }
                                                activeChange.consume()
                                                jumpToSidebarY(activeChange.position.y)
                                            }
                                        }
                                    }
                                    .testTag("drawer_az_sidebar")
                            ) {
                                // Subtle resting white/light Material You thumb pill when idle (defer scroll read to offset lambda)
                                val thumbHeightPx = with(density) { 44.dp.toPx() }
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset {
                                            val total = apps.size.coerceAtLeast(1).toFloat()
                                            val frac = (gridState.firstVisibleItemIndex.toFloat() / total).coerceIn(0f, 1f)
                                            val y = ((railHeightPx - thumbHeightPx).coerceAtLeast(0f) * frac).roundToInt()
                                            IntOffset(0, y)
                                        }
                                        .padding(end = 3.dp)
                                        .width(4.dp)
                                        .height(44.dp)
                                        .graphicsLayer { alpha = 1f - trackAlpha }
                                        .clip(CircleShape)
                                        .background(
                                            if (isTransparent) {
                                                MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.72f)
                                            } else {
                                                MaterialTheme.colorScheme.surfaceContainerLowest
                                            }
                                        )
                                )

                                // Light/white translucent Material You sidebar capsule appearing when tapped or scrubbed
                                if (trackAlpha > 0.01f) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.CenterEnd)
                                            .width(24.dp)
                                            .fillMaxHeight()
                                            .graphicsLayer { alpha = trackAlpha }
                                            .clip(CircleShape)
                                            .background(
                                                if (isTransparent) {
                                                    MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.88f)
                                                } else {
                                                    MaterialTheme.colorScheme.surfaceContainerLowest
                                                }
                                            )
                                            .border(
                                                width = 1.dp,
                                                color = if (isTransparent) {
                                                    Color.White.copy(alpha = 0.65f)
                                                } else {
                                                    MaterialTheme.colorScheme.outlineVariant
                                                },
                                                shape = CircleShape
                                            )
                                    ) {
                                        // Active finger indicator pill inside the light sidebar
                                        val indicatorH = with(density) { 28.dp.toPx() }
                                        val indicatorY = (sidebarTouchY - indicatorH / 2f)
                                            .coerceIn(0f, (railHeightPx - indicatorH).coerceAtLeast(0f))
                                            .roundToInt()
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopCenter)
                                                .offset { IntOffset(0, indicatorY) }
                                                .padding(horizontal = 4.dp)
                                                .width(14.dp)
                                                .height(28.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.primary)
                                        )
                                    }
                                }
                            }

                            // Floating Material You Letter Bubble positioned right beside the tapped/scrolled sidebar spot
                            val bubbleSizePx = with(density) { 64.dp.toPx() }
                            val bubbleOffsetY = (sidebarTouchY - bubbleSizePx / 2f)
                                .coerceIn(0f, (railHeightPx - bubbleSizePx).coerceAtLeast(0f))
                                .roundToInt()

                            androidx.compose.animation.AnimatedVisibility(
                                visible = activeScrollLetter != null,
                                enter = fadeIn(tween(120)) + scaleIn(
                                    initialScale = 0.75f,
                                    animationSpec = spring(stiffness = Spring.StiffnessMedium)
                                ),
                                exit = fadeOut(tween(180)) + scaleOut(targetScale = 0.8f),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 12.dp, end = 42.dp)
                                    .offset { IntOffset(0, bubbleOffsetY) }
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(
                                        topStart = 32.dp,
                                        topEnd = 32.dp,
                                        bottomStart = 32.dp,
                                        bottomEnd = 8.dp
                                    ),
                                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                    tonalElevation = 6.dp,
                                    shadowElevation = 8.dp,
                                    modifier = Modifier.size(64.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = activeScrollLetter.orEmpty(),
                                            style = MaterialTheme.typography.headlineMedium.copy(
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // One UI Bottom Finder Search Bar (thumb-zone reachability)
                if (settings.showSearchBarInDrawer && oneUi.bottomFinder) {
                    DrawerSearchPillContent(
                        topMarginDp = 6.dp,
                        bottomMarginDp = if (isCompactHeight) 8.dp else 14.dp
                    )
                }
            }
        }
    }
}

@Composable
private fun DrawerAppCell(
    app: AppEntry,
    externalDrawable: Drawable?,
    settings: LauncherSettings,
    iconSizeDp: Dp,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onDragStart: (Offset) -> Unit,
    onDragMove: (Offset) -> Unit,
    onDragEnd: (Offset) -> Unit,
    onDragCancel: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val oneUi = LocalOneUiConfig.current
    val useOneUiGlassText = oneUi.drawerStyle && settings.android17TransparencyEnabled
    val boldLabels = settings.hasFeature(LabFeature.DRAWER_BOLD_LABELS)
    val twoLineLabels = settings.hasFeature(LabFeature.DRAWER_TWO_LINE_LABELS)
    val showPackageSubtitle = settings.hasFeature(LabFeature.DRAWER_SHOW_PACKAGE_SUBTITLE)
    val roundedTile = settings.hasFeature(LabFeature.DRAWER_ROUNDED_APP_TILES)
    val oneUiLabelShadow = remember(useOneUiGlassText) {
        if (useOneUiGlassText) {
            androidx.compose.ui.graphics.Shadow(
                color = Color.Black.copy(alpha = 0.55f),
                offset = Offset(0f, 1.5f),
                blurRadius = 4f
            )
        } else null
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .then(
                if (roundedTile) {
                    Modifier.background(
                        color = if (settings.android17TransparencyEnabled) {
                            MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.56f)
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        },
                        shape = RoundedCornerShape(16.dp)
                    )
                } else Modifier
            )
            .launcherItemGesture(
                key = app.componentKey,
                dragEnabled = !settings.lockLayout,
                hapticEnabled = settings.hapticFeedback,
                onTap = onClick,
                onLongPressMenu = onLongClick,
                onDragStart = onDragStart,
                onDragMove = onDragMove,
                onDragEnd = onDragEnd,
                onDragCancel = onDragCancel
            )
            .padding(vertical = 6.dp, horizontal = 4.dp)
            .testTag("drawer_app_${app.packageName}")
    ) {
        AppIconBadge(
            app = app,
            iconShape = settings.iconShape,
            iconPackId = settings.selectedIconPackId,
            themedIcon = settings.themedIconsInDrawer,
            externalDrawable = externalDrawable,
            size = iconSizeDp,
            adaptivePaddingDp = settings.adaptiveIconPadding,
            showNotificationDot = settings.showNotificationDots,
            hasUnreadDot = app.launchCount > 0 && app.launchCount % 3 == 0,
            settings = settings,
            isDrawer = true
        )
        if (settings.showDrawerLabels) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = app.displayLabel,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 13.5.sp,
                    fontWeight = if (boldLabels) FontWeight.SemiBold else FontWeight.Medium,
                    shadow = oneUiLabelShadow
                ),
                color = if (useOneUiGlassText) Color.White else MaterialTheme.colorScheme.onSurface,
                maxLines = if (twoLineLabels) 2 else 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 2.dp)
            )
            if (showPackageSubtitle) {
                Text(
                    text = app.packageName.substringAfterLast('.'),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                    color = if (useOneUiGlassText) Color.White.copy(alpha = 0.72f) else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 2.dp)
                )
            }
        }
    }
}
