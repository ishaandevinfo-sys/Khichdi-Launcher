package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Animation
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Dock
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SmartButton
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material.icons.outlined.ViewAgenda
import androidx.compose.material.icons.outlined.ViewCarousel
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.LauncherSettings
import com.example.model.OneUiColorPalette
import com.example.model.ThemeMode
import com.example.ui.LauncherUiState
import com.example.ui.LauncherViewModel
import com.example.ui.components.GoogleGLogo
import com.example.ui.theme.LocalOneUiConfig
import com.example.ui.theme.OneUiMotion
import com.example.ui.theme.OneUiSeslSwitch
import com.example.ui.theme.OneUiSquircleShape
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.SeslTokens
import com.example.ui.theme.oneUi95GlassSurface
import com.example.ui.theme.oneUiPressScale
import com.example.ui.theme.reloadLauncherApp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun OneUiSettingsScreen(
    uiState: LauncherUiState,
    viewModel: LauncherViewModel,
    onBack: () -> Unit
) {
    val s = uiState.settings
    val oneUi = LocalOneUiConfig.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var reloadingMessage by remember { mutableStateOf<String?>(null) }

    val isDark = when (s.themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    fun applyAndReload(
        message: String,
        transform: (LauncherSettings) -> LauncherSettings
    ) {
        if (reloadingMessage != null) return
        reloadingMessage = message
        scope.launch {
            viewModel.updateSettingsAndCommit(transform)
            delay(300L)
            reloadLauncherApp(context)
        }
    }

    val masterBannerBg by animateColorAsState(
        targetValue = if (s.oneUiEnabled) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.surfaceContainerLowest
        },
        animationSpec = tween(
            durationMillis = OneUiMotion.scaledDuration(260, oneUi.motionScale),
            easing = OneUiMotion.SineInOut80
        ),
        label = "one_ui_master_banner_bg"
    )
    val masterBannerFg by animateColorAsState(
        targetValue = if (s.oneUiEnabled) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            MaterialTheme.colorScheme.onSurface
        },
        animationSpec = tween(
            durationMillis = OneUiMotion.scaledDuration(260, oneUi.motionScale),
            easing = OneUiMotion.SineInOut80
        ),
        label = "one_ui_master_banner_fg"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        ExpressiveSettingsScreen(
            title = "One UI theme",
            onBack = onBack,
            modifier = Modifier.testTag("one_ui_settings_screen")
        ) {
            // 1. Master ON/OFF Capsule Banner (commits & reloads full launcher)
            item(key = "one_ui_master_banner") {
                val bannerShape = RoundedCornerShape(s.oneUiCornerRadiusDp.coerceIn(14f, 34f).dp)
                Surface(
                    shape = bannerShape,
                    color = masterBannerBg,
                    border = if (!s.oneUiEnabled) {
                        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    } else null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp)
                        .oneUiPressScale(enabled = oneUi.animations, motionScale = oneUi.motionScale)
                        .clip(bannerShape)
                        .clickable {
                            val nextEnabled = !s.oneUiEnabled
                            applyAndReload(
                                message = if (nextEnabled) {
                                    "Applying One UI theme…"
                                } else {
                                    "Restoring Khichadi Launcher…"
                                }
                            ) { it.copy(oneUiEnabled = nextEnabled) }
                        }
                        .testTag("one_ui_master_toggle")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = if (s.oneUiEnabled) "One UI theme" else "Off · Khichadi v${com.example.BuildConfig.VERSION_NAME}",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontFamily = OutfitFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 19.sp
                                    ),
                                    color = masterBannerFg
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = masterBannerFg.copy(alpha = 0.16f)
                                ) {
                                    Text(
                                        text = "Experimental",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = masterBannerFg,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Text(
                                text = if (s.oneUiEnabled) {
                                    "Experimental look · Reloads launcher when switched · Turn off to return to Khichadi Launcher"
                                } else {
                                    "Khichadi Launcher v${com.example.BuildConfig.VERSION_NAME} is the default · Switch on & reload to try the experimental One UI theme"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = masterBannerFg.copy(alpha = 0.86f)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        OneUiSeslSwitch(
                            checked = s.oneUiEnabled,
                            onCheckedChange = { checked ->
                                applyAndReload(
                                    message = if (checked) {
                                        "Applying One UI theme…"
                                    } else {
                                        "Restoring Khichadi Launcher…"
                                    }
                                ) { it.copy(oneUiEnabled = checked) }
                            },
                            motionScale = s.oneUiMotionScale
                        )
                    }
                }
            }

            // 2. Live Interactive Preview Card (full dock-width search bar & mix-and-match reflection)
            item(key = "one_ui_live_preview") {
                OneUiLivePreviewCard(
                    isEnabled = s.oneUiEnabled,
                    useSquircle = s.oneUiEnabled && s.oneUiSquircleIcons,
                    iconDepthEffect = s.oneUiIconDepthEffect,
                    usePixelSearchBar = s.oneUiUsePixelSearchBar,
                    showAtAGlance = s.oneUiShowAtAGlance,
                    homeSearchBelowDock = s.oneUiHomeSearchBelowDock,
                    frostedDock = s.oneUiFrostedDock,
                    palette = s.oneUiPalette,
                    cornerRadiusDp = s.oneUiCornerRadiusDp,
                    isDark = isDark
                )
                Spacer(Modifier.height(10.dp))
            }

            // 3. Color Palette Section
            item(key = "one_ui_palette_header") {
                SettingsSectionHeader("Color Palette")
            }
            item(key = "one_ui_palette_card") {
                SettingsCardGroup {
                    SettingsSwitchRow(
                        title = "Use One UI color tokens",
                        subtitle = "SESL light #F6F6F8 / AMOLED #010102 dark canvas. Turn off to mix One UI geometry with Material You colors.",
                        checked = s.oneUiUsePalette,
                        onCheckedChange = { checked ->
                            viewModel.updateSettings { it.copy(oneUiEnabled = true, oneUiUsePalette = checked) }
                        },
                        icon = Icons.Outlined.Palette,
                        testTag = "one_ui_use_palette_toggle"
                    )
                    AnimatedVisibility(visible = s.oneUiUsePalette) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 16.dp, bottom = 14.dp, top = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(OneUiColorPalette.entries, key = { it.name }) { palette ->
                                    val selected = s.oneUiPalette == palette
                                    val swatchColor = oneUiSwatchColor(palette, isDark)
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .width(74.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .clickable {
                                                viewModel.updateSettings {
                                                    it.copy(
                                                        oneUiEnabled = true,
                                                        oneUiUsePalette = true,
                                                        oneUiPalette = palette
                                                    )
                                                }
                                            }
                                            .padding(vertical = 6.dp)
                                            .testTag("one_ui_palette_${palette.name}")
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(OneUiSquircleShape)
                                                .background(swatchColor)
                                                .then(
                                                    if (selected) {
                                                        Modifier.border(2.5.dp, MaterialTheme.colorScheme.onSurface, OneUiSquircleShape)
                                                    } else Modifier
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (selected) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = "Selected",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            text = palette.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (selected) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            maxLines = 2,
                                            textAlign = TextAlign.Center,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. Mix & Match Toggles (e.g. Pixel search bar or At a Glance on One UI theme)
            item(key = "one_ui_mix_header") {
                SettingsSectionHeader("Mix & Match")
            }
            item(key = "one_ui_mix_card") {
                SettingsCardGroup {
                    SettingsSwitchRow(
                        title = "Use Pixel search bar on One UI",
                        subtitle = "Show the Pixel Google G search pill on One UI Home & App Drawer instead of Finder",
                        checked = s.oneUiUsePixelSearchBar,
                        onCheckedChange = { checked ->
                            viewModel.updateSettings { it.copy(oneUiEnabled = true, oneUiUsePixelSearchBar = checked) }
                        },
                        icon = Icons.Outlined.Search,
                        testTag = "one_ui_pixel_search_toggle"
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = SeslTokens.ListDividerInset),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                    )
                    SettingsSwitchRow(
                        title = "Show At a Glance on One UI Home",
                        subtitle = "Keep the Pixel date, weather & battery header at the top of One UI Home",
                        checked = s.oneUiShowAtAGlance,
                        onCheckedChange = { checked ->
                            viewModel.updateSettings { it.copy(oneUiEnabled = true, oneUiShowAtAGlance = checked) }
                        },
                        icon = Icons.Outlined.WbSunny,
                        testTag = "one_ui_at_a_glance_toggle"
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = SeslTokens.ListDividerInset),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                    )
                    SettingsSwitchRow(
                        title = "Search bar below dock",
                        subtitle = "Place the full-width Home search bar below the favorite apps dock instead of above it",
                        checked = s.oneUiHomeSearchBelowDock,
                        onCheckedChange = { checked ->
                            viewModel.updateSettings { it.copy(oneUiEnabled = true, oneUiHomeSearchBelowDock = checked) }
                        },
                        icon = Icons.Outlined.SwapVert,
                        testTag = "one_ui_search_below_dock_toggle"
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = SeslTokens.ListDividerInset),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                    )
                    SettingsSwitchRow(
                        title = "Frosted dock background",
                        subtitle = "Wrap the One UI favorite apps dock in a translucent rounded tray",
                        checked = s.oneUiFrostedDock,
                        onCheckedChange = { checked ->
                            viewModel.updateSettings { it.copy(oneUiEnabled = true, oneUiFrostedDock = checked) }
                        },
                        icon = Icons.Outlined.Dock,
                        testTag = "one_ui_frosted_dock_toggle"
                    )
                }
            }

            // 5. Open-Source Samsung SESL System & Settings UI Toggles
            item(key = "one_ui_surfaces_header") {
                SettingsSectionHeader("SESL System & Settings UI")
            }
            item(key = "one_ui_surfaces_card") {
                SettingsCardGroup {
                    SettingsSwitchRow(
                        title = "SESL expandable app bar",
                        subtitle = "Open-source Samsung proportional expanded title & 56dp collapsed toolbar",
                        checked = s.oneUiExpandableHeader,
                        onCheckedChange = { checked ->
                            viewModel.updateSettings { it.copy(oneUiEnabled = true, oneUiExpandableHeader = checked) }
                        },
                        icon = Icons.Outlined.ViewAgenda,
                        testTag = "one_ui_expandable_header_toggle"
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = SeslTokens.ListDividerInset),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                    )
                    SettingsSwitchRow(
                        title = "SESL rounded section cards",
                        subtitle = "Grouped 26dp rounded cards with 18dp inset dividers & squircle badges",
                        checked = s.oneUiSectionCards,
                        onCheckedChange = { checked ->
                            viewModel.updateSettings { it.copy(oneUiEnabled = true, oneUiSectionCards = checked) }
                        },
                        icon = Icons.Outlined.ViewCarousel,
                        testTag = "one_ui_section_cards_toggle"
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = SeslTokens.ListDividerInset),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                    )
                    SettingsSwitchRow(
                        title = "SESL switches & seekbars",
                        subtitle = "Samsung overhanging circular switch thumbs and thick track seekbars",
                        checked = s.oneUiControls,
                        onCheckedChange = { checked ->
                            viewModel.updateSettings { it.copy(oneUiEnabled = true, oneUiControls = checked) }
                        },
                        icon = Icons.Outlined.SmartButton,
                        testTag = "one_ui_controls_toggle"
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = SeslTokens.ListDividerInset),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                    )
                    SettingsSwitchRow(
                        title = "One UI bottom action tray",
                        subtitle = "Thumb-zone frosted bottom action tray on Home long-press",
                        checked = s.oneUiDialogs,
                        onCheckedChange = { checked ->
                            viewModel.updateSettings { it.copy(oneUiEnabled = true, oneUiDialogs = checked) }
                        },
                        icon = Icons.Outlined.ChatBubbleOutline,
                        testTag = "one_ui_dialogs_toggle"
                    )
                }
            }

            // 6. Home, Icons, Folders & Finder Toggles
            item(key = "one_ui_launcher_header") {
                SettingsSectionHeader("Home, Icons, Folders & Finder")
            }
            item(key = "one_ui_launcher_card") {
                SettingsCardGroup {
                    SettingsSwitchRow(
                        title = "One UI squircle icons",
                        subtitle = "Samsung continuous superellipse squircle shape for app icons",
                        checked = s.oneUiSquircleIcons,
                        onCheckedChange = { checked ->
                            viewModel.updateSettings { it.copy(oneUiEnabled = true, oneUiSquircleIcons = checked) }
                        },
                        icon = Icons.Outlined.AutoAwesome,
                        testTag = "one_ui_squircle_icons_toggle"
                    )
                    AnimatedVisibility(visible = s.oneUiSquircleIcons) {
                        Column {
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = SeslTokens.ListDividerInset),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                            )
                            SettingsSwitchRow(
                                title = "3D icon depth shading",
                                subtitle = "Subtle top light rim and bottom depth shadow on squircle icons",
                                checked = s.oneUiIconDepthEffect,
                                onCheckedChange = { checked ->
                                    viewModel.updateSettings {
                                        it.copy(
                                            oneUiEnabled = true,
                                            oneUiSquircleIcons = true,
                                            oneUiIconDepthEffect = checked
                                        )
                                    }
                                },
                                icon = Icons.Outlined.LightMode,
                                testTag = "one_ui_icon_depth_toggle"
                            )
                        }
                    }
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = SeslTokens.ListDividerInset),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                    )
                    SettingsSwitchRow(
                        title = "One UI Home layout",
                        subtitle = "Full dock-width Finder bar, Home house page indicator & One UI widgets",
                        checked = s.oneUiHomeStyle,
                        onCheckedChange = { checked ->
                            viewModel.updateSettings { it.copy(oneUiEnabled = true, oneUiHomeStyle = checked) }
                        },
                        icon = Icons.Outlined.Home,
                        testTag = "one_ui_home_style_toggle"
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = SeslTokens.ListDividerInset),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                    )
                    SettingsSwitchRow(
                        title = "One UI folder style",
                        subtitle = "Wide frosted folders with top-centered title & 4-column app grid",
                        checked = s.oneUiFolderStyle,
                        onCheckedChange = { checked ->
                            viewModel.updateSettings { it.copy(oneUiEnabled = true, oneUiFolderStyle = checked) }
                        },
                        icon = Icons.Outlined.Folder,
                        testTag = "one_ui_folder_style_toggle"
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = SeslTokens.ListDividerInset),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                    )
                    SettingsSwitchRow(
                        title = "One UI Finder app drawer",
                        subtitle = "Full-screen blurred drawer with full-width Finder bar & live app filter",
                        checked = s.oneUiDrawerStyle,
                        onCheckedChange = { checked ->
                            viewModel.updateSettings { it.copy(oneUiEnabled = true, oneUiDrawerStyle = checked) }
                        },
                        icon = Icons.Outlined.Apps,
                        testTag = "one_ui_drawer_style_toggle"
                    )
                    AnimatedVisibility(visible = s.oneUiDrawerStyle) {
                        Column {
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = SeslTokens.ListDividerInset),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                            )
                            SettingsSwitchRow(
                                title = "Bottom Finder bar in drawer",
                                subtitle = "Anchor the full-width Finder search bar at the bottom thumb zone",
                                checked = s.oneUiBottomFinder,
                                onCheckedChange = { checked ->
                                    viewModel.updateSettings {
                                        it.copy(
                                            oneUiEnabled = true,
                                            oneUiDrawerStyle = true,
                                            oneUiBottomFinder = checked
                                        )
                                    }
                                },
                                icon = Icons.Outlined.Search,
                                testTag = "one_ui_bottom_finder_toggle"
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = SeslTokens.ListDividerInset),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                            )
                            SettingsSwitchRow(
                                title = "Show Finder app suggestions",
                                subtitle = "Display a quick suggested apps row at the top of the Finder drawer",
                                checked = s.oneUiFinderSuggestions,
                                onCheckedChange = { checked ->
                                    viewModel.updateSettings {
                                        it.copy(
                                            oneUiEnabled = true,
                                            oneUiDrawerStyle = true,
                                            oneUiFinderSuggestions = checked
                                        )
                                    }
                                },
                                icon = Icons.Outlined.AutoAwesome,
                                testTag = "one_ui_finder_suggestions_toggle"
                            )
                        }
                    }
                }
            }

            // 7. Motion Curves & Geometry Tuning
            item(key = "one_ui_motion_header") {
                SettingsSectionHeader("Motion & Geometry")
            }
            item(key = "one_ui_motion_card") {
                SettingsCardGroup {
                    SettingsSwitchRow(
                        title = "SESL SineInOut animations",
                        subtitle = "Samsung SineInOut90/80/70/60 curves for screens, drawer, folders & press bounce",
                        checked = s.oneUiAnimations,
                        onCheckedChange = { checked ->
                            viewModel.updateSettings { it.copy(oneUiEnabled = true, oneUiAnimations = checked) }
                        },
                        icon = Icons.Outlined.Animation,
                        testTag = "one_ui_animations_toggle"
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = SeslTokens.ListDividerInset),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                    )
                    SettingsSliderRow(
                        title = "Corner radius",
                        valueLabel = "${s.oneUiCornerRadiusDp.roundToInt()} dp",
                        value = s.oneUiCornerRadiusDp,
                        valueRange = 14f..34f,
                        onValueChange = { v ->
                            viewModel.updateSettings { it.copy(oneUiEnabled = true, oneUiCornerRadiusDp = v) }
                        }
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = SeslTokens.ListDividerInset),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                    )
                    SettingsSliderRow(
                        title = "Animation speed scale",
                        valueLabel = "${((s.oneUiMotionScale * 100f).roundToInt() / 100f)}×",
                        value = s.oneUiMotionScale,
                        valueRange = 0.5f..1.8f,
                        onValueChange = { v ->
                            viewModel.updateSettings {
                                it.copy(
                                    oneUiEnabled = true,
                                    oneUiAnimations = true,
                                    oneUiMotionScale = v
                                )
                            }
                        }
                    )
                }
            }

            // 8. Apply & Reload Button
            item(key = "one_ui_actions_footer") {
                Spacer(Modifier.height(12.dp))
                val btnShape = RoundedCornerShape(s.oneUiCornerRadiusDp.coerceIn(14f, 34f).dp)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        shape = btnShape,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .oneUiPressScale(enabled = oneUi.animations, motionScale = oneUi.motionScale)
                            .clip(btnShape)
                            .clickable {
                                applyAndReload(
                                    message = if (s.oneUiEnabled) {
                                        "Reloading One UI theme…"
                                    } else {
                                        "Reloading Khichadi Launcher…"
                                    }
                                ) { it }
                            }
                            .testTag("one_ui_reload_button")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Apply & Reload Launcher",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }
            }
        }

        // Smooth full-screen reload transition curtain while DataStore flushes & Activity restarts
        AnimatedVisibility(
            visible = reloadingMessage != null,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(180)),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background.copy(alpha = 0.96f)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.primary,
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(38.dp)
                    )
                    Text(
                        text = reloadingMessage.orEmpty(),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }
    }
}

private fun oneUiSwatchColor(palette: OneUiColorPalette, isDark: Boolean): Color = when (palette) {
    OneUiColorPalette.GALAXY_BLUE -> if (isDark) Color(0xFF387AFF) else Color(0xFF0381FE)
    OneUiColorPalette.TITANIUM_ICE -> if (isDark) Color(0xFF5A9BFF) else Color(0xFF1E6FFF)
    OneUiColorPalette.GALAXY_MINT -> if (isDark) Color(0xFF2CE0AA) else Color(0xFF00A878)
    OneUiColorPalette.BORA_VIOLET -> if (isDark) Color(0xFF9E82FF) else Color(0xFF6D4AFF)
    OneUiColorPalette.SUNSET_AMBER -> if (isDark) Color(0xFFFF9F43) else Color(0xFFE66E00)
    OneUiColorPalette.WALLPAPER_PALETTE -> if (isDark) Color(0xFF7CA7FF) else Color(0xFF3E6CE8)
}

@Composable
private fun OneUiLivePreviewCard(
    isEnabled: Boolean,
    useSquircle: Boolean,
    iconDepthEffect: Boolean,
    usePixelSearchBar: Boolean,
    showAtAGlance: Boolean,
    homeSearchBelowDock: Boolean,
    frostedDock: Boolean,
    palette: OneUiColorPalette,
    cornerRadiusDp: Float,
    isDark: Boolean
) {
    val accent = oneUiSwatchColor(palette, isDark)
    val previewShape = RoundedCornerShape(cornerRadiusDp.coerceIn(14f, 34f).dp)
    val iconShape = if (useSquircle) OneUiSquircleShape else CircleShape
    val iconTints = listOf(
        accent,
        Color(0xFF00B884),
        Color(0xFFFF7A30),
        Color(0xFF8358FF)
    )

    Surface(
        shape = previewShape,
        color = Color(0xFF0F131C),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            accent.copy(alpha = 0.45f),
                            Color(0xFF131926),
                            Color(0xFF0A0D14)
                        )
                    )
                )
                .padding(18.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(iconShape)
                                .background(accent),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Layers,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "One UI theme preview",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                            Text(
                                text = if (isEnabled) {
                                    val barLabel = if (usePixelSearchBar) "Pixel Search" else "Finder"
                                    "${palette.label} · ${cornerRadiusDp.roundToInt()}dp · $barLabel"
                                } else {
                                    "Currently in Khichadi Launcher v${com.example.BuildConfig.VERSION_NAME}"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.72f)
                            )
                        }
                    }
                }

                if (showAtAGlance) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Thu, 18 Dec",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Medium,
                            color = Color.White
                        )
                        Text(
                            text = "· 22°",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.80f)
                        )
                    }
                }

                @Composable
                fun PreviewSearchBar() {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp)
                            .oneUi95GlassSurface(
                                shape = CircleShape,
                                fillColor = if (usePixelSearchBar) {
                                    Color.White.copy(alpha = 0.90f)
                                } else {
                                    Color(0xFF1A1E28).copy(alpha = 0.56f)
                                },
                                topHighlightAlpha = 0.44f,
                                bottomBorderAlpha = 0.16f
                            )
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (usePixelSearchBar) {
                                GoogleGLogo(size = 16.dp)
                                Text(
                                    text = "Search",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFF3C4043)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Outlined.Search,
                                    contentDescription = null,
                                    tint = Color.White.copy(alpha = 0.92f),
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Search",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.White.copy(alpha = 0.88f)
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.Outlined.Mic,
                            contentDescription = null,
                            tint = if (usePixelSearchBar) Color(0xFF3C4043) else Color.White.copy(alpha = 0.86f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                @Composable
                fun PreviewDockRow() {
                    val dockMod = if (frostedDock) {
                        Modifier
                            .fillMaxWidth()
                            .oneUi95GlassSurface(
                                shape = RoundedCornerShape(22.dp),
                                fillColor = Color(0xFF161B26).copy(alpha = 0.48f),
                                topHighlightAlpha = 0.34f,
                                bottomBorderAlpha = 0.14f
                            )
                            .padding(vertical = 8.dp, horizontal = 4.dp)
                    } else {
                        Modifier.fillMaxWidth()
                    }
                    Row(
                        modifier = dockMod,
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        iconTints.forEachIndexed { idx, tint ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(iconShape)
                                        .background(tint.copy(alpha = 0.92f))
                                        .then(
                                            if (iconDepthEffect && useSquircle) {
                                                Modifier.background(
                                                    Brush.verticalGradient(
                                                        listOf(
                                                            Color.White.copy(alpha = 0.24f),
                                                            Color.Transparent,
                                                            Color.Black.copy(alpha = 0.18f)
                                                        )
                                                    )
                                                )
                                            } else Modifier
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(18.dp)
                                            .clip(iconShape)
                                            .background(Color.White.copy(alpha = 0.88f))
                                    )
                                }
                                Text(
                                    text = listOf("Phone", "Messages", "Camera", "Gallery")[idx],
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.86f)
                                )
                            }
                        }
                    }
                }

                if (homeSearchBelowDock) {
                    PreviewDockRow()
                    PreviewSearchBar()
                } else {
                    PreviewSearchBar()
                    PreviewDockRow()
                }
            }
        }
    }
}
