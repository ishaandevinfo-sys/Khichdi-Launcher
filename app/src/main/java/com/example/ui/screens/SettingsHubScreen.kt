package com.example.ui.screens

import android.graphics.drawable.Drawable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.LaptopMac
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.RocketLaunch
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.example.BuildConfig
import com.example.model.ThemeMode
import com.example.ui.LauncherUiState
import com.example.ui.theme.SettingsBadgePalette

@Composable
fun SettingsHubScreen(
    uiState: LauncherUiState,
    externalPackIcons: Map<String, Drawable>,
    onBack: () -> Unit,
    onNavigate: (String) -> Unit,
    onRequestDefaultLauncher: () -> Unit
) {
    val settings = uiState.settings
    val isDark = when (settings.themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val packLabel = remember(uiState.availableIconPacks, settings.selectedIconPackId) {
        uiState.availableIconPacks.firstOrNull { it.id == settings.selectedIconPackId }?.label
            ?: "System Default"
    }

    ExpressiveSettingsScreen(
        title = "Settings",
        onBack = onBack,
        modifier = Modifier.testTag("settings_hub_screen")
    ) {
        // Top Group (2 cards — matches reference layout)
        item {
            ExpressiveSettingsRow(
                title = "Wallpaper & style",
                subtitle = "Colors, theme, blur and appearance",
                icon = Icons.Outlined.Palette,
                badgeColors = SettingsBadgePalette.wallpaper(isDark),
                shape = expressiveGroupItemShape(0, 2),
                onClick = { onNavigate("settings/wallpaper") },
                modifier = Modifier.testTag("settings_cat_settings/wallpaper")
            )
        }
        item {
            ExpressiveSettingsRow(
                title = "Default home app",
                subtitle = if (uiState.isDefaultHome) {
                    "Khichadi Launcher is active as default."
                } else {
                    "Set Khichadi Launcher as default."
                },
                icon = Icons.Outlined.RocketLaunch,
                badgeColors = SettingsBadgePalette.defaultHome(isDark),
                shape = expressiveGroupItemShape(1, 2),
                onClick = onRequestDefaultLauncher,
                trailingContent = if (uiState.isDefaultHome) {
                    {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = "Default active",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                } else null,
                modifier = Modifier.testTag("settings_default_home")
            )
        }

        // Home screen group (4 cards)
        item {
            ExpressiveSectionLabel("Home screen")
        }
        item {
            ExpressiveSettingsRow(
                title = "Desktop",
                subtitle = "Size: ${settings.gridColumns} x ${settings.gridRows}",
                icon = Icons.Outlined.LaptopMac,
                badgeColors = SettingsBadgePalette.desktop(isDark),
                shape = expressiveGroupItemShape(0, 4),
                onClick = { onNavigate("settings/home_grid") },
                modifier = Modifier.testTag("settings_cat_settings/home_grid")
            )
        }
        item {
            ExpressiveSettingsRow(
                title = "Dock",
                subtitle = if (settings.showHotseat) {
                    "Size: ${settings.hotseatCount} x 1"
                } else {
                    "Hidden"
                },
                icon = Icons.Outlined.Smartphone,
                badgeColors = SettingsBadgePalette.dock(isDark),
                shape = expressiveGroupItemShape(1, 4),
                onClick = { onNavigate("settings/dock") },
                modifier = Modifier.testTag("settings_cat_settings/dock")
            )
        }
        item {
            ExpressiveSettingsRow(
                title = "App drawer",
                subtitle = "Style: Vertical",
                icon = Icons.Outlined.GridView,
                badgeColors = SettingsBadgePalette.appDrawer(isDark),
                shape = expressiveGroupItemShape(2, 4),
                onClick = { onNavigate("settings/app_drawer") },
                modifier = Modifier.testTag("settings_cat_settings/app_drawer")
            )
        }
        item {
            ExpressiveSettingsRow(
                title = "Hide apps",
                subtitle = if (settings.hiddenPackages.isEmpty()) {
                    "Hide apps from drawer"
                } else {
                    "${settings.hiddenPackages.size} hidden"
                },
                icon = Icons.Outlined.Visibility,
                badgeColors = SettingsBadgePalette.hideApps(isDark),
                shape = expressiveGroupItemShape(3, 4),
                onClick = { onNavigate("settings/hide_apps") },
                modifier = Modifier.testTag("settings_cat_settings/hide_apps")
            )
        }

        // Customize group (4 cards — One UI theme visible by default, off by default)
        item {
            ExpressiveSectionLabel("Customize")
        }
        item {
            ExpressiveSettingsRow(
                title = "One UI theme",
                subtitle = if (settings.oneUiEnabled) "On" else "Off",
                icon = Icons.Outlined.PhoneAndroid,
                badgeColors = SettingsBadgePalette.labFeatures(isDark),
                shape = expressiveGroupItemShape(0, 4),
                onClick = { onNavigate("settings/one_ui") },
                modifier = Modifier.testTag("settings_cat_settings/one_ui")
            )
        }
        item {
            ExpressiveSettingsRow(
                title = "Icon shapes & packs",
                subtitle = "${settings.iconShape.label} · $packLabel",
                icon = Icons.Outlined.Style,
                badgeColors = SettingsBadgePalette.gestures(isDark),
                shape = expressiveGroupItemShape(1, 4),
                onClick = { onNavigate("settings/icons") },
                modifier = Modifier.testTag("settings_cat_settings/icons")
            )
        }
        item {
            ExpressiveSettingsRow(
                title = "At a Glance & Google search",
                subtitle = "${settings.searchBarStyle.label} · Search bar",
                icon = Icons.Outlined.Search,
                badgeColors = SettingsBadgePalette.iconsPacks(isDark),
                shape = expressiveGroupItemShape(2, 4),
                onClick = { onNavigate("settings/at_a_glance") },
                modifier = Modifier.testTag("settings_cat_settings/at_a_glance")
            )
        }
        item {
            ExpressiveSettingsRow(
                title = "Gestures & extras",
                subtitle = "Swipe, double tap & haptics",
                icon = Icons.Outlined.TouchApp,
                badgeColors = SettingsBadgePalette.searchGlance(isDark),
                shape = expressiveGroupItemShape(3, 4),
                onClick = { onNavigate("settings/gestures") },
                modifier = Modifier.testTag("settings_cat_settings/gestures")
            )
        }

        // System group (2 cards — Experimental features visible by default)
        item {
            ExpressiveSectionLabel("System")
        }
        item {
            ExpressiveSettingsRow(
                title = "Experimental features",
                subtitle = if (settings.enabledFeatures.isEmpty()) {
                    "Labs & tweaks"
                } else {
                    "${settings.enabledFeatures.size} enabled"
                },
                icon = Icons.Outlined.Science,
                badgeColors = SettingsBadgePalette.experimentalRose(isDark),
                shape = expressiveGroupItemShape(0, 2),
                onClick = { onNavigate("settings/lab") },
                modifier = Modifier.testTag("settings_cat_settings/lab")
            )
        }
        item {
            ExpressiveSettingsRow(
                title = "Backup & restore",
                subtitle = "Export or import settings",
                icon = Icons.Outlined.Backup,
                badgeColors = SettingsBadgePalette.systemNeutral(isDark),
                shape = expressiveGroupItemShape(1, 2),
                onClick = { onNavigate("settings/backup") },
                modifier = Modifier.testTag("settings_cat_settings/backup")
            )
        }

        // About group (1 card)
        item {
            ExpressiveSectionLabel("About")
        }
        item {
            ExpressiveSettingsRow(
                title = "Contributors & About",
                subtitle = "Khichadi Launcher v${BuildConfig.VERSION_NAME} · Danger Boy & Google Gemini",
                icon = Icons.Outlined.AutoAwesome,
                badgeColors = SettingsBadgePalette.contributors(isDark),
                shape = expressiveGroupItemShape(0, 1),
                onClick = { onNavigate("settings/contributors") },
                modifier = Modifier.testTag("settings_cat_settings/contributors")
            )
        }
    }
}
