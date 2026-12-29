package com.example.ui.screens

import android.content.Intent
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.os.SystemClock
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AcUnit
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BlurOn
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.BuildConfig
import com.example.R
import com.example.data.OnlineIconSource
import com.example.model.AccentSeed
import com.example.model.AdaptiveDarkIconMode
import com.example.model.BlurRenderMode
import com.example.model.DoubleTapAction
import com.example.model.DrawerSortOrder
import com.example.model.GoogleSearchBehavior
import com.example.model.IconShape
import com.example.model.M3ExpressiveStyle
import com.example.model.SearchBarStyle
import com.example.model.SwipeDownAction
import com.example.model.ThemeMode
import com.example.model.WallpaperSource
import com.example.ui.LauncherUiState
import com.example.ui.LauncherViewModel
import com.example.ui.components.AdaptiveDarkShowcaseTile
import com.example.ui.components.AppIconBadge
import com.example.ui.components.PixelDockSearchPill
import com.example.ui.theme.LocalM3ExpressiveConfig
import com.example.ui.theme.M3ExpressiveShowcaseCard
import com.example.ui.theme.M3ExpressiveSwitch
import com.example.ui.theme.toComposeShape
import kotlin.math.roundToInt

@Composable
private fun SettingsSubScaffold(
    title: String,
    onBack: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    ExpressiveSettingsScreen(
        title = title,
        onBack = onBack
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
        }
    }
}

@Composable
fun WallpaperThemeSettingsScreen(
    uiState: LauncherUiState,
    viewModel: LauncherViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val settings = uiState.settings

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            viewModel.updateSettings {
                it.copy(
                    wallpaperSource = WallpaperSource.CUSTOM_PHOTO,
                    customWallpaperUri = uri.toString()
                )
            }
        }
    }

    SettingsSubScaffold(title = "Wallpaper & Material You", onBack = onBack) {
        SettingsSectionHeader("Wallpaper Source")
        SettingsCardGroup {
            WallpaperSource.entries.forEach { src ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            if (src == WallpaperSource.CUSTOM_PHOTO) {
                                photoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            } else {
                                viewModel.updateSettings { it.copy(wallpaperSource = src) }
                            }
                        }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = settings.wallpaperSource == src,
                        onClick = null
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(src.label, style = MaterialTheme.typography.titleMedium)
                        Text(
                            src.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (src == WallpaperSource.CUSTOM_PHOTO) {
                        Icon(Icons.Outlined.PhotoLibrary, contentDescription = null)
                    }
                }
            }
        }

        SettingsSectionHeader("Wallpaper & Blur Engine")
        SettingsCardGroup {
            SettingsSliderRow(
                title = "Wallpaper Dim",
                valueLabel = settings.wallpaperDim.toPercentLabel(),
                value = settings.wallpaperDim,
                valueRange = 0f..0.60f,
                onValueChange = { v -> viewModel.updateSettings { it.copy(wallpaperDim = v) } }
            )
            SettingsSliderRow(
                title = "Wallpaper Blur (CPU + GPU)",
                valueLabel = "${settings.wallpaperBlur.roundToInt()} dp",
                value = settings.wallpaperBlur,
                valueRange = 0f..32f,
                onValueChange = { v -> viewModel.updateSettings { it.copy(wallpaperBlur = v) } }
            )
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 18.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
            )
            SettingsSwitchRow(
                title = "Blur in everything",
                subtitle = "Apply frosted blur & depth across drawer, folders, dock, search bar, widgets & dialogs",
                checked = settings.blurEverywhereEnabled,
                onCheckedChange = { enabled ->
                    viewModel.updateSettings {
                        it.copy(
                            blurEverywhereEnabled = enabled,
                            drawerBlurEnabled = enabled
                        )
                    }
                },
                icon = Icons.Outlined.BlurOn,
                testTag = "toggle_blur_everywhere"
            )
            if (settings.blurEverywhereEnabled) {
                SettingsChipSelectorRow(
                    title = "Blur Rendering Engine",
                    options = listOf(
                        BlurRenderMode.HYBRID_AUTO to "Auto",
                        BlurRenderMode.CPU_ENHANCED to "CPU",
                        BlurRenderMode.GPU_NATIVE to "GPU"
                    ),
                    selected = settings.blurRenderMode,
                    onSelect = { mode -> viewModel.updateSettings { it.copy(blurRenderMode = mode) } }
                )
                Text(
                    text = settings.blurRenderMode.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 18.dp, end = 18.dp, bottom = 12.dp)
                )
            }
        }

        SettingsSectionHeader("Appearance & Personalization")
        SettingsCardGroup {
            SettingsSwitchRow(
                title = "Falling snow (Christmas Special)",
                subtitle = "Gentle snow falling from the top across every screen inside the launcher",
                checked = settings.christmasSnowEnabled,
                onCheckedChange = { enabled ->
                    viewModel.updateSettings { it.copy(christmasSnowEnabled = enabled) }
                },
                icon = Icons.Outlined.AcUnit,
                testTag = "toggle_christmas_snow"
            )
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 18.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
            )
            SettingsSwitchRow(
                title = "Disable transparency",
                subtitle = "Use solid opaque surfaces for drawer, folders, dock & widgets",
                checked = !settings.android17TransparencyEnabled,
                onCheckedChange = { disable -> viewModel.updateSettings { it.copy(android17TransparencyEnabled = !disable) } },
                testTag = "toggle_wallpaper_disable_transparency"
            )
            SettingsChipSelectorRow(
                title = "Theme Mode",
                options = ThemeMode.entries.map { it to it.label.replace("Follow ", "") },
                selected = settings.themeMode,
                onSelect = { mode -> viewModel.updateSettings { it.copy(themeMode = mode) } }
            )
            SettingsSwitchRow(
                title = "Wallpaper Dynamic Colors",
                subtitle = "Use Android 12+ Monet system color extraction",
                checked = settings.useDynamicColors,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(useDynamicColors = v) } }
            )
            if (!settings.useDynamicColors) {
                Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)) {
                    Text("Custom Material You Palette", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(AccentSeed.entries) { seed ->
                            val selected = settings.accentSeed == seed
                            val swatch = when (seed) {
                                AccentSeed.PIXEL_BLUE -> Color(0xFF0B57D0)
                                AccentSeed.MINT_SAGE -> Color(0xFF146C2E)
                                AccentSeed.LAVENDER_IRIS -> Color(0xFF6750A4)
                                AccentSeed.CORAL_BLUSH -> Color(0xFFB3261E)
                                AccentSeed.AMOLED_MONO -> Color(0xFF2B2D30)
                            }
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { viewModel.updateSettings { it.copy(accentSeed = seed) } }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(swatch)
                                    )
                                    Text(seed.label, style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }
            }
        }

        SettingsSectionHeader("Home Screen Layout")
        SettingsCardGroup {
            SettingsSwitchRow(
                title = "Lock home screen layout",
                subtitle = "Prevent accidental moves, edits, or removals",
                checked = settings.lockLayout,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(lockLayout = v) } },
                testTag = "toggle_wallpaper_lock_layout"
            )
        }
    }
}

@Composable
fun IconsAndPacksSettingsScreen(
    uiState: LauncherUiState,
    externalPackIcons: Map<String, Drawable>,
    viewModel: LauncherViewModel,
    onBack: () -> Unit
) {
    val settings = uiState.settings
    val previewApps = uiState.installedApps.take(4)
    val darkIconStatus by viewModel.onlineDarkIconStatus.collectAsStateWithLifecycle()
    val showcaseIcons by viewModel.showcaseDarkIcons.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.loadOnlineDarkShowcase(forceRefresh = false)
    }

    SettingsSubScaffold(title = "Icon Shapes & Icon Packs", onBack = onBack) {
        // Live icon bar preview
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 20.dp, horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                previewApps.forEach { app ->
                    AppIconBadge(
                        app = app,
                        iconShape = settings.iconShape,
                        iconPackId = settings.selectedIconPackId,
                        themedIcon = settings.themedIconsOnHome,
                        externalDrawable = externalPackIcons[app.componentKey],
                        size = (56f * settings.iconScale).dp,
                        adaptivePaddingDp = settings.adaptiveIconPadding,
                        showNotificationDot = settings.showNotificationDots,
                        hasUnreadDot = true,
                        settings = settings
                    )
                }
            }
        }

        SettingsSectionHeader("Adaptive Dark Icons (Internet & F-Droid)")
        SettingsCardGroup {
            SettingsChipSelectorRow(
                title = "Adaptive Dark Mode Icons",
                options = AdaptiveDarkIconMode.entries.map { it to it.label },
                selected = settings.adaptiveDarkIconMode,
                onSelect = { mode ->
                    viewModel.updateSettings { it.copy(adaptiveDarkIconMode = mode) }
                }
            )
            Text(
                text = "Fetches crisp dark adaptive icons from the internet for popular apps and open-source F-Droid apps, cached locally on device.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilledTonalButton(
                    onClick = {
                        viewModel.syncOnlineDarkIcons(forceRefresh = true)
                        viewModel.loadOnlineDarkShowcase(forceRefresh = true)
                    },
                    enabled = !darkIconStatus.isSyncing,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("sync_online_dark_icons_button")
                ) {
                    if (darkIconStatus.isSyncing) {
                        CircularProgressIndicator(
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Fetching…")
                    } else {
                        Icon(
                            imageVector = Icons.Outlined.CloudDownload,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Fetch Online Icons")
                    }
                }
                TextButton(
                    onClick = { viewModel.clearOnlineDarkIconCache() },
                    enabled = !darkIconStatus.isSyncing,
                    modifier = Modifier.testTag("clear_online_dark_icons_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteSweep,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("Clear")
                }
            }
            val statusLine = when {
                darkIconStatus.isSyncing -> "Syncing popular CDN & live F-Droid repository…"
                darkIconStatus.errorNote != null -> "Offline or unreachable: ${darkIconStatus.errorNote}"
                darkIconStatus.fetchedCount > 0 ->
                    "Matched ${darkIconStatus.fetchedCount} installed apps (${darkIconStatus.popularCount} popular · ${darkIconStatus.fdroidCount} F-Droid)"
                else -> "Ready · Tap Fetch Online Icons to sync popular & F-Droid dark icons"
            }
            Text(
                text = statusLine,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )
            val popularShowcase = remember(showcaseIcons) {
                showcaseIcons.filter { it.source == OnlineIconSource.POPULAR_CDN }
            }
            val fdroidShowcase = remember(showcaseIcons) {
                showcaseIcons.filter { it.source == OnlineIconSource.FDROID_FOSS }
            }
            Text(
                text = "Popular Apps (Fetched Live from CDN)",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(popularShowcase, key = { it.id }) { item ->
                    AdaptiveDarkShowcaseTile(
                        item = item,
                        iconShape = settings.iconShape,
                        modifier = Modifier.width(62.dp)
                    )
                }
            }
            Text(
                text = "Open-Source Apps (Fetched Live from F-Droid)",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(fdroidShowcase, key = { it.id }) { item ->
                    AdaptiveDarkShowcaseTile(
                        item = item,
                        iconShape = settings.iconShape,
                        modifier = Modifier.width(62.dp)
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
        }

        SettingsSectionHeader("Custom Icon Shape")
        SettingsCardGroup {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(IconShape.entries) { shape ->
                    val selected = settings.iconShape == shape
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { viewModel.updateSettings { it.copy(iconShape = shape) } }
                            .padding(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(shape.toComposeShape())
                                .background(
                                    if (selected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceContainerHighest
                                )
                                .border(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                    shape = shape.toComposeShape()
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (selected) {
                                Icon(
                                    Icons.Outlined.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            shape.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SettingsSectionHeader("Icon Packs (Built-In & Any 3rd-Party Pack)")
            TextButton(onClick = { viewModel.refreshIconPacks() }) {
                Text("Scan packs")
            }
        }
        SettingsCardGroup {
            val externalCount = uiState.availableIconPacks.count { !it.isBuiltIn }
            uiState.availableIconPacks.forEach { pack ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            viewModel.updateSettings { it.copy(selectedIconPackId = pack.id) }
                        }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = settings.selectedIconPackId == pack.id,
                        onClick = null
                    )
                    Spacer(Modifier.width(10.dp))
                    if (pack.previewIcon != null) {
                        coil.compose.AsyncImage(
                            model = pack.previewIcon,
                            contentDescription = pack.label,
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                        Spacer(Modifier.width(12.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(pack.label, style = MaterialTheme.typography.titleMedium)
                        Text(
                            pack.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            if (externalCount == 0) {
                Text(
                    text = "Install any third-party icon pack (Nova, ADW, Apex, Lawnicons, Icon Pack Studio) and tap Scan packs to apply it.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)
                )
            }
        }

        SettingsSectionHeader("Themed Icons & Sizing")
        SettingsCardGroup {
            SettingsSwitchRow(
                title = "Material You Themed Icons (Home)",
                subtitle = "Force dynamic monochrome tint on Home screen",
                checked = settings.themedIconsOnHome,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(themedIconsOnHome = v) } }
            )
            SettingsSwitchRow(
                title = "Material You Themed Icons (Drawer)",
                subtitle = "Also apply monochrome theme inside App Drawer",
                checked = settings.themedIconsInDrawer,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(themedIconsInDrawer = v) } }
            )
            SettingsSwitchRow(
                title = "Notification Dots",
                subtitle = "Show Material You badge dots on icons",
                checked = settings.showNotificationDots,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(showNotificationDots = v) } }
            )
            SettingsSliderRow(
                title = "Icon Scale",
                valueLabel = settings.iconScale.toPercentLabel(),
                value = settings.iconScale,
                valueRange = 0.75f..1.25f,
                onValueChange = { v -> viewModel.updateSettings { it.copy(iconScale = v) } }
            )
            SettingsSliderRow(
                title = "Inner Icon Padding",
                valueLabel = "${settings.adaptiveIconPadding.roundToInt()} dp",
                value = settings.adaptiveIconPadding,
                valueRange = 0f..10f,
                onValueChange = { v -> viewModel.updateSettings { it.copy(adaptiveIconPadding = v) } }
            )
        }
    }
}

@Composable
fun HomeGridSettingsScreen(
    uiState: LauncherUiState,
    viewModel: LauncherViewModel,
    onBack: () -> Unit
) {
    val settings = uiState.settings
    var showResetConfirm by remember { mutableStateOf(false) }

    SettingsSubScaffold(title = "Home Screen & Grid", onBack = onBack) {
        SettingsSectionHeader("Workspace Grid")
        SettingsCardGroup {
            SettingsChipSelectorRow(
                title = "Columns",
                options = listOf(4 to "4", 5 to "5", 6 to "6"),
                selected = settings.gridColumns,
                onSelect = { c -> viewModel.updateSettings { it.copy(gridColumns = c) } }
            )
            SettingsChipSelectorRow(
                title = "Rows",
                options = listOf(4 to "4", 5 to "5", 6 to "6", 7 to "7"),
                selected = settings.gridRows,
                onSelect = { r -> viewModel.updateSettings { it.copy(gridRows = r) } }
            )
        }

        SettingsSectionHeader("Labels & Behavior")
        SettingsCardGroup {
            SettingsSwitchRow(
                title = "Show Home Icon Labels",
                checked = settings.showHomeLabels,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(showHomeLabels = v) } }
            )
            if (settings.showHomeLabels) {
                SettingsSliderRow(
                    title = "Label Font Size",
                    valueLabel = "${settings.homeLabelSizeSp.roundToInt()} sp",
                    value = settings.homeLabelSizeSp,
                    valueRange = 10f..16f,
                    onValueChange = { v -> viewModel.updateSettings { it.copy(homeLabelSizeSp = v) } }
                )
            }
            SettingsSwitchRow(
                title = "Wallpaper Parallax Scrolling",
                subtitle = "Subtle horizontal shift when swiping pages",
                checked = settings.wallpaperParallax,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(wallpaperParallax = v) } }
            )
            SettingsSwitchRow(
                title = "3D Depth Page Transition",
                subtitle = "Smooth scale & fade depth curve when swiping Home pages",
                checked = settings.depthPageTransition,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(depthPageTransition = v) } },
                testTag = "toggle_depth_page_transition"
            )
        }

        SettingsSectionHeader("Workspace Pages & Reset")
        SettingsCardGroup {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilledTonalButton(
                    onClick = { viewModel.addHomePage() },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Add Page (${settings.homePageCount})")
                }
                FilledTonalButton(
                    onClick = { viewModel.removeLastHomePage() },
                    enabled = settings.homePageCount > 1,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Remove Last")
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                FilledTonalButton(
                    onClick = { showResetConfirm = true },
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Outlined.RestartAlt, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Reset Home Layout to Default")
                }
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Reset Home layout?") },
            text = { Text("This restores the default Pixel workspace, dock apps, and widgets.") },
            confirmButton = {
                FilledTonalButton(onClick = {
                    viewModel.resetHomeLayout()
                    showResetConfirm = false
                }) { Text("Reset") }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun AppDrawerSettingsScreen(
    uiState: LauncherUiState,
    viewModel: LauncherViewModel,
    onBack: () -> Unit
) {
    val settings = uiState.settings
    val hiddenApps = remember(uiState.installedApps, settings.hiddenPackages) {
        uiState.installedApps.filter { it.packageName in settings.hiddenPackages }
    }

    SettingsSubScaffold(title = "Quickstep App Drawer", onBack = onBack) {
        // Live Quickstep Transparency Preview Card
        val previewWallpaperRes = when (settings.wallpaperSource) {
            WallpaperSource.PIXEL_BLOOM -> R.drawable.img_wallpaper_pixel_bloom
            WallpaperSource.PIXEL_OBSIDIAN -> R.drawable.img_wallpaper_pixel_obsidian
            else -> R.drawable.img_wallpaper_pixel_canyon
        }
        Surface(
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                val previewBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                    settings.android17TransparencyEnabled &&
                    settings.drawerBlurEnabled
                Image(
                    painter = painterResource(id = previewWallpaperRes),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .then(if (previewBlur) Modifier.blur(14.dp) else Modifier)
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            MaterialTheme.colorScheme.surfaceContainerLow.copy(
                                alpha = if (settings.android17TransparencyEnabled) settings.drawerTransparency else 1f
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (settings.android17TransparencyEnabled) {
                            "Android Frosted Glass (${settings.drawerTransparency.toPercentLabel()})"
                        } else {
                            "Solid Material 3 Surface (Transparency Off)"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        if (settings.android17TransparencyEnabled) {
            SettingsSectionHeader("Backdrop & Opacity")
            SettingsCardGroup {
                SettingsSliderRow(
                    title = "Drawer Opacity (Clean Transparency)",
                    valueLabel = settings.drawerTransparency.toPercentLabel(),
                    value = settings.drawerTransparency,
                    valueRange = 0.15f..0.95f,
                    onValueChange = { v -> viewModel.updateSettings { it.copy(drawerTransparency = v) } }
                )
                SettingsSwitchRow(
                    title = "Frosted Background Blur",
                    subtitle = "Blur wallpaper behind open app drawer (Android 12+)",
                    checked = settings.drawerBlurEnabled,
                    onCheckedChange = { v -> viewModel.updateSettings { it.copy(drawerBlurEnabled = v) } }
                )
            }
        }

        SettingsSectionHeader("Layout & Sorting")
        SettingsCardGroup {
            SettingsChipSelectorRow(
                title = "Drawer Columns",
                options = listOf(4 to "4", 5 to "5", 6 to "6"),
                selected = settings.drawerColumns,
                onSelect = { c -> viewModel.updateSettings { it.copy(drawerColumns = c) } }
            )
            DrawerSortOrder.entries.forEach { order ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.updateSettings { it.copy(drawerSortOrder = order) } }
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = settings.drawerSortOrder == order, onClick = null)
                    Spacer(Modifier.width(12.dp))
                    Text(order.label, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }

        SettingsSectionHeader("Pixel Drawer Features")
        SettingsCardGroup {
            SettingsSwitchRow(
                title = "App Suggestions Row",
                subtitle = "Show 5 predictive frequently used apps at top",
                checked = settings.showSuggestedApps,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(showSuggestedApps = v) } }
            )
            SettingsSwitchRow(
                title = "Drawer Search Bar",
                checked = settings.showSearchBarInDrawer,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(showSearchBarInDrawer = v) } }
            )
            SettingsSwitchRow(
                title = "Auto-Open Keyboard",
                subtitle = "Focus search immediately when swiping up",
                checked = settings.autoOpenKeyboard,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(autoOpenKeyboard = v) } }
            )
            SettingsSwitchRow(
                title = "A–Z Fast Scroller Rail",
                checked = settings.showFastScroller,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(showFastScroller = v) } }
            )
            SettingsSwitchRow(
                title = "Show App Labels",
                checked = settings.showDrawerLabels,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(showDrawerLabels = v) } }
            )
            SettingsSwitchRow(
                title = "Quick-Sort & App Count Strip",
                subtitle = "Show total count badge & 1-tap A–Z / Most Used / Recent chips",
                checked = settings.showDrawerSortChips,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(showDrawerSortChips = v) } },
                testTag = "toggle_drawer_sort_chips"
            )
            SettingsSwitchRow(
                title = "Wallpaper Depth Zoom",
                subtitle = "Subtly zoom the wallpaper as the Quickstep drawer slides open",
                checked = settings.wallpaperZoomOnDrawer,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(wallpaperZoomOnDrawer = v) } },
                testTag = "toggle_wallpaper_zoom_drawer"
            )
        }

        SettingsSectionHeader("Hidden Apps (${hiddenApps.size})")
        SettingsCardGroup {
            if (hiddenApps.isEmpty()) {
                Text(
                    text = "Long-press any app in the drawer to hide it here.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(18.dp)
                )
            } else {
                hiddenApps.forEach { app ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(app.displayLabel, style = MaterialTheme.typography.titleSmall)
                            Text(
                                app.packageName,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        FilledTonalButton(onClick = { viewModel.toggleHideApp(app.packageName) }) {
                            Icon(Icons.Outlined.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Unhide")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AtAGlanceAndSearchSettingsScreen(
    uiState: LauncherUiState,
    viewModel: LauncherViewModel,
    onBack: () -> Unit
) {
    val settings = uiState.settings
    var greetingDraft by remember(settings.atAGlanceCustomGreeting) {
        mutableStateOf(settings.atAGlanceCustomGreeting)
    }
    var searchHintDraft by remember(settings.searchBarHintText) {
        mutableStateOf(settings.searchBarHintText)
    }

    val previewWallpaperRes = when (settings.wallpaperSource) {
        WallpaperSource.PIXEL_BLOOM -> R.drawable.img_wallpaper_pixel_bloom
        WallpaperSource.PIXEL_OBSIDIAN -> R.drawable.img_wallpaper_pixel_obsidian
        else -> R.drawable.img_wallpaper_pixel_canyon
    }

    SettingsSubScaffold(title = "At a Glance & Google Search", onBack = onBack) {
        // Live Pixel Search Bar Preview Card
        Surface(
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(104.dp)
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = previewWallpaperRes),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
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
                    onSearchClick = {},
                    onGoogleLogoClick = {},
                    onVoiceClick = {},
                    onLensClick = {},
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        SettingsSectionHeader("Pixel At a Glance")
        SettingsCardGroup {
            SettingsSwitchRow(
                title = "Show At a Glance",
                subtitle = "Live date, weather, and battery on Page 1",
                checked = settings.showAtAGlance,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(showAtAGlance = v) } }
            )
            SettingsSwitchRow(
                title = "Show Live Battery Level",
                checked = settings.atAGlanceShowBattery,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(atAGlanceShowBattery = v) } }
            )
            Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)) {
                OutlinedTextField(
                    value = greetingDraft,
                    onValueChange = {
                        greetingDraft = it
                        viewModel.updateSettings { s -> s.copy(atAGlanceCustomGreeting = it) }
                    },
                    label = { Text("Custom At a Glance subtitle") },
                    placeholder = { Text("22°C · Sunny") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        SettingsSectionHeader("Customize Google Search Bar")
        SettingsCardGroup {
            SettingsSwitchRow(
                title = "Show Google Search Bar",
                subtitle = "Pixel search pill below the Hotseat dock",
                checked = settings.showDockSearchBar,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(showDockSearchBar = v) } }
            )
            Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)) {
                OutlinedTextField(
                    value = searchHintDraft,
                    onValueChange = {
                        searchHintDraft = it
                        viewModel.updateSettings { s -> s.copy(searchBarHintText = it) }
                    },
                    label = { Text("Custom Search Bar Text") },
                    placeholder = { Text("Search") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            SettingsSliderRow(
                title = "Pill Corner Radius",
                valueLabel = "${settings.searchBarCornerRadiusDp.roundToInt()} dp",
                value = settings.searchBarCornerRadiusDp,
                valueRange = 10f..28f,
                onValueChange = { v -> viewModel.updateSettings { it.copy(searchBarCornerRadiusDp = v) } }
            )
            SettingsSliderRow(
                title = "Search Bar Opacity",
                valueLabel = settings.searchBarOpacity.toPercentLabel(),
                value = settings.searchBarOpacity,
                valueRange = 0.30f..1.0f,
                onValueChange = { v -> viewModel.updateSettings { it.copy(searchBarOpacity = v) } }
            )
            SettingsSwitchRow(
                title = "Google \"G\" Logo",
                subtitle = "Show the signature Google G badge on the left",
                checked = settings.showGoogleGLogo,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(showGoogleGLogo = v) } }
            )
            if (settings.showGoogleGLogo) {
                SettingsSwitchRow(
                    title = "Material You Monochrome \"G\"",
                    subtitle = "Tint the Google logo with your wallpaper accent color",
                    checked = settings.searchBarMonochromeLogo,
                    onCheckedChange = { v -> viewModel.updateSettings { it.copy(searchBarMonochromeLogo = v) } }
                )
            }
            GoogleSearchBehavior.entries.forEach { behavior ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.updateSettings { it.copy(googleSearchBehavior = behavior) } }
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = settings.googleSearchBehavior == behavior, onClick = null)
                    Spacer(Modifier.width(12.dp))
                    Text(behavior.label, style = MaterialTheme.typography.bodyLarge)
                }
            }
            SearchBarStyle.entries.forEach { style ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.updateSettings { it.copy(searchBarStyle = style) } }
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = settings.searchBarStyle == style, onClick = null)
                    Spacer(Modifier.width(12.dp))
                    Text(style.label, style = MaterialTheme.typography.bodyLarge)
                }
            }
            SettingsSwitchRow(
                title = "Voice Search Mic Button",
                checked = settings.searchBarShowVoice,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(searchBarShowVoice = v) } }
            )
            SettingsSwitchRow(
                title = "Google Lens Button",
                checked = settings.searchBarShowLens,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(searchBarShowLens = v) } }
            )
        }
    }
}

@Composable
fun GesturesAndExtrasSettingsScreen(
    uiState: LauncherUiState,
    viewModel: LauncherViewModel,
    onBack: () -> Unit
) {
    val settings = uiState.settings

    SettingsSubScaffold(title = "Gestures & Extras", onBack = onBack) {
        SettingsSectionHeader("Swipe & Motion Gestures")
        SettingsCardGroup {
            SettingsSwitchRow(
                title = "Swipe Up Anywhere for Drawer",
                subtitle = "Signature Quickstep smooth drawer reveal",
                checked = settings.swipeUpToOpenDrawer,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(swipeUpToOpenDrawer = v) } }
            )
            SettingsSwitchRow(
                title = "Shake to Shuffle Wallpaper",
                subtitle = "Give your phone a firm shake on Home to cycle Pixel wallpapers",
                checked = settings.shakeToShuffleWallpaper,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(shakeToShuffleWallpaper = v) } },
                testTag = "toggle_shake_shuffle_wallpaper"
            )
        }

        SettingsSectionHeader("Swipe Down on Home")
        SettingsCardGroup {
            SwipeDownAction.entries.forEach { action ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.updateSettings { it.copy(swipeDownAction = action) } }
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = settings.swipeDownAction == action, onClick = null)
                    Spacer(Modifier.width(12.dp))
                    Text(action.label, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }

        SettingsSectionHeader("Double-Tap Empty Space")
        SettingsCardGroup {
            DoubleTapAction.entries.forEach { action ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.updateSettings { it.copy(doubleTapAction = action) } }
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = settings.doubleTapAction == action, onClick = null)
                    Spacer(Modifier.width(12.dp))
                    Text(action.label, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }

        SettingsSectionHeader("Feedback & Quick Access")
        SettingsCardGroup {
            SettingsSwitchRow(
                title = "Haptic Feedback",
                subtitle = "Crisp vibration on long-press and A–Z fast scroll",
                checked = settings.hapticFeedback,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(hapticFeedback = v) } }
            )
            SettingsSwitchRow(
                title = "Floating Customize Pill",
                subtitle = "Quick-access Customize pill in top-right of Home",
                checked = settings.showLauncherQuickTips,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(showLauncherQuickTips = v) } }
            )
        }
    }
}

@Composable
fun ContributorsScreen(
    onBack: () -> Unit,
    hapticEnabled: Boolean = true
) {
    var showFlappyEasterEgg by remember { mutableStateOf(false) }
    var versionTapCount by remember { mutableIntStateOf(0) }
    var lastVersionTapMs by remember { mutableLongStateOf(0L) }

    fun onVersionNumberTap() {
        val now = SystemClock.uptimeMillis()
        val nextCount = if (now - lastVersionTapMs <= 2000L) versionTapCount + 1 else 1
        lastVersionTapMs = now
        if (nextCount >= 5) {
            versionTapCount = 0
            showFlappyEasterEgg = true
        } else {
            versionTapCount = nextCount
        }
    }

    SettingsSubScaffold(title = "Contributors & About", onBack = onBack) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("contributors_screen")
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Khichadi Launcher",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Normal),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable { onVersionNumberTap() }
                        .testTag("about_app_version_button")
                ) {
                    Text(
                        text = "Version ${BuildConfig.VERSION_NAME} · Material 3 Expressive",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                    )
                }
                Text(
                    text = "Targeting Android 17 (API 37) with full Material 3 Expressive design, bouncy spatial spring physics, organic shapes, wavy progress indicators, frosted CPU + GPU blur everywhere, optional snowfall, Quickstep drawer, custom folders, and icon packs.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        SettingsSectionHeader("App Info")
        SettingsCardGroup {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onVersionNumberTap() }
                    .padding(horizontal = 18.dp, vertical = 14.dp)
                    .testTag("about_version_row"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "App Version",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "${BuildConfig.VERSION_NAME} (build ${BuildConfig.VERSION_CODE})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable { onVersionNumberTap() }
                        .testTag("about_version_number_badge")
                ) {
                    Text(
                        text = "v${BuildConfig.VERSION_NAME}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        SettingsSectionHeader("Contributors")
        SettingsCardGroup {
            ContributorRow(
                name = "Danger Boy",
                role = "Project Creator, Product Vision & Custom Feature Design",
                icon = Icons.Rounded.Person
            )
            ContributorRow(
                name = "Google Gemini",
                role = "Material 3 Architecture, Quickstep UI & Kotlin Implementation",
                icon = Icons.Outlined.AutoAwesome
            )
        }
    }

    if (showFlappyEasterEgg) {
        FlappyEasterEggDialog(
            hapticEnabled = hapticEnabled,
            onDismiss = { showFlappyEasterEgg = false }
        )
    }
}

@Composable
fun DockSettingsScreen(
    uiState: LauncherUiState,
    viewModel: LauncherViewModel,
    onBack: () -> Unit
) {
    val settings = uiState.settings

    SettingsSubScaffold(title = "Dock", onBack = onBack) {
        SettingsSectionHeader("Hotseat Dock")
        SettingsCardGroup {
            SettingsSwitchRow(
                title = "Show Hotseat Dock",
                subtitle = "Pin favorite apps along the bottom of Home",
                checked = settings.showHotseat,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(showHotseat = v) } }
            )
            if (settings.showHotseat) {
                SettingsChipSelectorRow(
                    title = "Dock App Slots",
                    options = listOf(4 to "4 × 1", 5 to "5 × 1", 6 to "6 × 1"),
                    selected = settings.hotseatCount,
                    onSelect = { n -> viewModel.updateSettings { it.copy(hotseatCount = n) } }
                )
                SettingsSwitchRow(
                    title = "Hotseat Dock Capsule",
                    subtitle = "Wrap dock icons inside a rounded capsule",
                    checked = settings.frostedDockPill,
                    onCheckedChange = { v -> viewModel.updateSettings { it.copy(frostedDockPill = v) } },
                    testTag = "toggle_frosted_dock_pill"
                )
            }
        }
    }
}

@Composable
fun HideAppsSettingsScreen(
    uiState: LauncherUiState,
    externalPackIcons: Map<String, Drawable>,
    viewModel: LauncherViewModel,
    onBack: () -> Unit
) {
    val settings = uiState.settings
    var query by remember { mutableStateOf("") }
    val filteredApps = remember(uiState.installedApps, query) {
        val sorted = uiState.installedApps.sortedBy { it.displayLabel.lowercase() }
        if (query.isBlank()) sorted else {
            val q = query.trim().lowercase()
            sorted.filter {
                it.displayLabel.lowercase().contains(q) || it.packageName.lowercase().contains(q)
            }
        }
    }

    ExpressiveSettingsScreen(
        title = "Hide apps",
        onBack = onBack
    ) {
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search apps to hide") },
                singleLine = true,
                shape = CircleShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            )
        }

        item {
            ExpressiveSectionLabel(
                if (settings.hiddenPackages.isEmpty()) {
                    "All apps (${filteredApps.size})"
                } else {
                    "${settings.hiddenPackages.size} hidden · ${filteredApps.size} total"
                }
            )
        }

        itemsIndexed(
            items = filteredApps,
            key = { _, app -> app.componentKey }
        ) { idx, app ->
            val isHidden = app.packageName in settings.hiddenPackages
            val shape = expressiveGroupItemShape(idx, filteredApps.size)
            Surface(
                shape = shape,
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .clickable { viewModel.toggleHideApp(app.packageName) }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AppIconBadge(
                        app = app,
                        iconShape = settings.iconShape,
                        iconPackId = settings.selectedIconPackId,
                        themedIcon = settings.themedIconsInDrawer,
                        externalDrawable = externalPackIcons[app.componentKey],
                        size = 42.dp
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = app.displayLabel,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1
                        )
                        Text(
                            text = if (isHidden) "Hidden from drawer" else app.packageName,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isHidden) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            maxLines = 1
                        )
                    }
                    val m3eHide = LocalM3ExpressiveConfig.current
                    if (m3eHide.active) {
                        M3ExpressiveSwitch(
                            checked = isHidden,
                            onCheckedChange = { viewModel.toggleHideApp(app.packageName) }
                        )
                    } else {
                        Switch(
                            checked = isHidden,
                            onCheckedChange = { viewModel.toggleHideApp(app.packageName) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ContributorRow(
    name: String,
    role: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = name,
                tint = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
        Spacer(Modifier.width(14.dp))
        Column {
            Text(name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(role, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
