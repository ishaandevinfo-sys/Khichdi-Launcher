package com.example.ui.screens

import android.graphics.drawable.Drawable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.LaptopMac
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.RocketLaunch
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.model.LabFeature
import com.example.model.ThemeMode
import com.example.model.hasFeature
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

    val hideWarningBanner = settings.hasFeature(LabFeature.POWER_HIDE_SETTINGS_WARNING)
    val hideSubtitles = settings.hasFeature(LabFeature.POWER_HIDE_SETTINGS_SUBTITLES)
    val showTelemetryFooter = settings.hasFeature(LabFeature.POWER_SETTINGS_SHOW_KEYS)

    ExpressiveSettingsScreen(
        title = "Settings",
        onBack = onBack,
        modifier = Modifier.testTag("settings_hub_screen")
    ) {
        // Big Unstable Build Warning Banner at top of Settings (dismissible via Lab flag)
        if (!hideWarningBanner) {
            item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.errorContainer,
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.55f)),
                tonalElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .clickable { onNavigate("settings/contributors") }
                    .testTag("settings_unstable_warning_banner")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 18.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.error),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = "Unstable build warning",
                            tint = MaterialTheme.colorScheme.onError,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "UNSTABLE BUILD",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.error
                            ) {
                                Text(
                                    text = "v${BuildConfig.VERSION_NAME}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onError,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Text(
                            text = "This is a very unstable build. Use it at your own risk.",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Text(
                            text = "Experimental features, layout glitches, or unexpected crashes may occur.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }
        }

        // Top Featured Group (Wallpaper & style + Default home app)
        item {
            ExpressiveSettingsRow(
                title = "Wallpaper & style",
                subtitle = if (hideSubtitles) null else "Appearance, transparency, lock layout & theme",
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
                subtitle = if (hideSubtitles) null else if (uiState.isDefaultHome) {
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

        // Home screen group
        item {
            ExpressiveSectionLabel("Home screen")
        }
        item {
            ExpressiveSettingsRow(
                title = "Desktop",
                subtitle = if (hideSubtitles) null else "Size: ${settings.gridColumns} x ${settings.gridRows}",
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
                subtitle = if (hideSubtitles) null else if (settings.showHotseat) {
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
                subtitle = if (hideSubtitles) null else "Vertical · ${settings.drawerColumns} columns",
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
                subtitle = if (hideSubtitles) null else if (settings.hiddenPackages.isEmpty()) {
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

        // Customize group
        item {
            ExpressiveSectionLabel("Customize")
        }
        item {
            ExpressiveSettingsRow(
                title = "Icon shapes & packs",
                subtitle = if (hideSubtitles) null else "${settings.iconShape.label} · $packLabel",
                icon = Icons.Outlined.Style,
                badgeColors = SettingsBadgePalette.iconsPacks(isDark),
                shape = expressiveGroupItemShape(0, 6),
                onClick = { onNavigate("settings/icons") },
                modifier = Modifier.testTag("settings_cat_settings/icons")
            )
        }
        item {
            ExpressiveSettingsRow(
                title = "At a Glance & Google search",
                subtitle = if (hideSubtitles) null else "${settings.searchBarStyle.label} · Search bar",
                icon = Icons.Outlined.Search,
                badgeColors = SettingsBadgePalette.searchGlance(isDark),
                shape = expressiveGroupItemShape(1, 6),
                onClick = { onNavigate("settings/at_a_glance") },
                modifier = Modifier.testTag("settings_cat_settings/at_a_glance")
            )
        }
        item {
            ExpressiveSettingsRow(
                title = "Gestures & extras",
                subtitle = if (hideSubtitles) null else "Swipe up/down · Double tap · Haptics",
                icon = Icons.Outlined.TouchApp,
                badgeColors = SettingsBadgePalette.gestures(isDark),
                shape = expressiveGroupItemShape(2, 6),
                onClick = { onNavigate("settings/gestures") },
                modifier = Modifier.testTag("settings_cat_settings/gestures")
            )
        }
        item {
            ExpressiveSettingsRow(
                title = "Experimental features",
                subtitle = if (hideSubtitles) null else "${settings.enabledFeatures.size} active · Off by default",
                icon = Icons.Outlined.Science,
                badgeColors = SettingsBadgePalette.labFeatures(isDark),
                shape = expressiveGroupItemShape(3, 6),
                onClick = { onNavigate("settings/lab") },
                modifier = Modifier.testTag("settings_cat_settings/lab")
            )
        }
        item {
            ExpressiveSettingsRow(
                title = "Backup & restore",
                subtitle = if (hideSubtitles) null else "Export or import layout & settings as JSON",
                icon = Icons.Outlined.Backup,
                badgeColors = SettingsBadgePalette.backupRestore(isDark),
                shape = expressiveGroupItemShape(4, 6),
                onClick = { onNavigate("settings/backup") },
                modifier = Modifier.testTag("settings_cat_settings/backup")
            )
        }
        item {
            ExpressiveSettingsRow(
                title = "Contributors & About",
                subtitle = if (hideSubtitles) null else "Danger Boy & Google Gemini",
                icon = Icons.Outlined.AutoAwesome,
                badgeColors = SettingsBadgePalette.contributors(isDark),
                shape = expressiveGroupItemShape(5, 6),
                onClick = { onNavigate("settings/contributors") },
                modifier = Modifier.testTag("settings_cat_settings/contributors")
            )
        }

        item {
            Spacer(Modifier.height(16.dp))
            val footerBase = "Khichadi Launcher · Rootless Edition · v${BuildConfig.VERSION_NAME}"
            val footerText = if (showTelemetryFooter) {
                "$footerBase\nbuild 90 · ${settings.enabledFeatures.size} experimental flags active"
            } else {
                footerBase
            }
            Text(
                text = footerText,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            )
        }
    }
}
