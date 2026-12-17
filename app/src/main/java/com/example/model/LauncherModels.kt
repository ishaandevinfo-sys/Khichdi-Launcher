package com.example.model

import android.graphics.drawable.Drawable

enum class ThemeMode(val label: String) {
    SYSTEM("Follow system"),
    LIGHT("Light"),
    DARK("Dark")
}

enum class AccentSeed(val label: String) {
    PIXEL_BLUE("Pixel Cobalt"),
    MINT_SAGE("Sage Mint"),
    LAVENDER_IRIS("Lavender Iris"),
    CORAL_BLUSH("Coral Blush"),
    AMOLED_MONO("AMOLED Mono")
}

enum class WallpaperSource(val label: String, val subtitle: String) {
    PIXEL_CANYON("Pixel Canyon", "Starry twilight & terracotta ridges"),
    PIXEL_BLOOM("Pixel Bloom", "Android Material You ribbons"),
    PIXEL_OBSIDIAN("Pixel Obsidian", "Sculptural dark flagship waves"),
    SYSTEM_TRANSPARENT("System Live Wallpaper", "Transparent window showing device wallpaper"),
    CUSTOM_PHOTO("Custom Photo", "Selected via Android Photo Picker")
}

enum class IconShape(val label: String) {
    CIRCLE("Circle"),
    SQUIRCLE("Squircle"),
    ROUNDED_SQUARE("Rounded"),
    TEARDROP("Teardrop"),
    PEBBLE("Pebble"),
    HEXAGON("Hexagon"),
    FLOWER("M3 Flower")
}

enum class DrawerSortOrder(val label: String) {
    A_TO_Z("Alphabetical (A–Z)"),
    MOST_USED("Most Used"),
    RECENTLY_INSTALLED("Recently Installed")
}

enum class SearchBarStyle(val label: String) {
    PILL_M3("Pixel Material You Pill"),
    GLASS_TRANSLUCENT("Frosted Quickstep Glass"),
    OUTLINED_MINIMAL("Outlined Minimal")
}

enum class GoogleSearchBehavior(val label: String) {
    UNIFIED_PIXEL_SEARCH("Unified App & Google Search"),
    GOOGLE_APP_DIRECT("Launch Google Search Directly")
}

enum class SwipeDownAction(val label: String) {
    NONE("Disabled"),
    HOME_SETTINGS("Open Home Settings"),
    WALLPAPER_PICKER("Wallpaper & Style")
}

enum class DoubleTapAction(val label: String) {
    NONE("Disabled"),
    OPEN_SETTINGS("Open Home Settings"),
    OPEN_RECENT_APP("Launch Last Used App"),
    TOGGLE_FOCUS_DIM("Toggle Dim / Focus Overlay")
}

enum class WidgetType(val title: String, val description: String, val spanCols: Int, val spanRows: Int) {
    EXPRESSIVE_CLOCK("Pixel Clock", "Material 3 Expressive digital & date card", 2, 2),
    WEATHER_PULSE("Weather & Air", "Local sky & ambient forecast card", 2, 1),
    DEVICE_VITALS("Battery & Storage", "Live battery percentage & quick health", 2, 1),
    QUICK_NOTES("Quick Note", "Tap-to-edit pinned scratchpad", 2, 2)
}

data class IconPackOption(
    val id: String,
    val label: String,
    val description: String,
    val isBuiltIn: Boolean,
    val packageName: String? = null,
    val previewIcon: Drawable? = null
)

data class AppEntry(
    val packageName: String,
    val activityName: String,
    val label: String,
    val customLabel: String? = null,
    val icon: Drawable? = null,
    val isSystemApp: Boolean = false,
    val firstInstallTime: Long = 0L,
    val launchCount: Int = 0,
    val lastLaunchTime: Long = 0L
) {
    val displayLabel: String
        get() = customLabel?.takeIf { it.isNotBlank() } ?: label

    val componentKey: String
        get() = "$packageName/$activityName"
}

data class ShortcutSlotItem(
    val id: String,
    val packageName: String,
    val activityName: String,
    val customLabel: String? = null
) {
    val componentKey: String
        get() = "$packageName/$activityName"
}

sealed class HomeItem {
    abstract val id: String
    abstract val page: Int // -1 = Hotseat Dock, 0..N = Workspace pages
    abstract val row: Int
    abstract val col: Int

    data class AppShortcut(
        override val id: String,
        override val page: Int,
        override val row: Int,
        override val col: Int,
        val packageName: String,
        val activityName: String,
        val customLabel: String? = null
    ) : HomeItem() {
        val componentKey: String get() = "$packageName/$activityName"
    }

    data class Folder(
        override val id: String,
        override val page: Int,
        override val row: Int,
        override val col: Int,
        val title: String,
        val items: List<ShortcutSlotItem>
    ) : HomeItem()

    data class WidgetCard(
        override val id: String,
        override val page: Int,
        override val row: Int,
        override val col: Int,
        val widgetType: WidgetType,
        val customText: String = ""
    ) : HomeItem()
}

data class LauncherSettings(
    // Theme & Wallpaper
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val useDynamicColors: Boolean = true,
    val accentSeed: AccentSeed = AccentSeed.PIXEL_BLUE,
    val wallpaperSource: WallpaperSource = WallpaperSource.PIXEL_CANYON,
    val customWallpaperUri: String? = null,
    val wallpaperDim: Float = 0.04f,
    val wallpaperBlur: Float = 0f,

    // Home Screen & Grid
    val gridColumns: Int = 4,
    val gridRows: Int = 5,
    val hotseatCount: Int = 4,
    val showHotseat: Boolean = true,
    val showHomeLabels: Boolean = true,
    val homeLabelSizeSp: Float = 13.5f,
    val iconScale: Float = 1.0f,
    val lockLayout: Boolean = false,
    val wallpaperParallax: Boolean = true,
    val homePageCount: Int = 2,

    // Icons & Packs
    val iconShape: IconShape = IconShape.CIRCLE,
    val selectedIconPackId: String = "system",
    val themedIconsOnHome: Boolean = false,
    val themedIconsInDrawer: Boolean = false,
    val showNotificationDots: Boolean = true,
    val adaptiveIconPadding: Float = 0f,

    // Quickstep App Drawer & Android 17 Transparency
    val android17TransparencyEnabled: Boolean = true,
    val drawerTransparency: Float = 0.84f,
    val drawerBlurEnabled: Boolean = true,
    val drawerColumns: Int = 4,
    val showDrawerLabels: Boolean = true,
    val showSuggestedApps: Boolean = false,
    val showSearchBarInDrawer: Boolean = true,
    val showFastScroller: Boolean = true,
    val autoOpenKeyboard: Boolean = false,
    val drawerSortOrder: DrawerSortOrder = DrawerSortOrder.A_TO_Z,
    val hiddenPackages: Set<String> = emptySet(),

    // At a Glance & Google Search Bar
    val showAtAGlance: Boolean = true,
    val atAGlanceShowBattery: Boolean = false,
    val atAGlanceCustomGreeting: String = "",
    val showDockSearchBar: Boolean = true,
    val searchBarStyle: SearchBarStyle = SearchBarStyle.GLASS_TRANSLUCENT,
    val searchBarHintText: String = "Search",
    val searchBarCornerRadiusDp: Float = 28f,
    val searchBarOpacity: Float = 0.84f,
    val searchBarMonochromeLogo: Boolean = false,
    val showGoogleGLogo: Boolean = true,
    val googleSearchBehavior: GoogleSearchBehavior = GoogleSearchBehavior.UNIFIED_PIXEL_SEARCH,
    val searchBarShowVoice: Boolean = true,
    val searchBarShowLens: Boolean = true,

    // Gestures & Extras
    val swipeUpToOpenDrawer: Boolean = true,
    val swipeDownAction: SwipeDownAction = SwipeDownAction.NONE,
    val doubleTapAction: DoubleTapAction = DoubleTapAction.TOGGLE_FOCUS_DIM,
    val hapticFeedback: Boolean = true,
    val showLauncherQuickTips: Boolean = false,

    // Opt-in Cool Features (Disabled by default)
    val frostedDockPill: Boolean = false,
    val depthPageTransition: Boolean = false,
    val wallpaperZoomOnDrawer: Boolean = false,
    val showDrawerSortChips: Boolean = false,
    val shakeToShuffleWallpaper: Boolean = false,

    // 100 Lab Features (All disabled by default)
    val enabledFeatures: Set<String> = emptySet()
)
