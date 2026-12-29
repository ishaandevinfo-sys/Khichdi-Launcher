package com.example.data

import android.content.Context
import android.os.Build
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AccentSeed
import com.example.model.AdaptiveDarkIconMode
import com.example.model.AppEntry
import com.example.model.BlurRenderMode
import com.example.model.DoubleTapAction
import com.example.model.DrawerSortOrder
import com.example.model.GoogleSearchBehavior
import com.example.model.HomeItem
import com.example.model.IconShape
import com.example.model.LauncherSettings
import com.example.model.M3ExpressiveStyle
import com.example.model.OneUiColorPalette
import com.example.model.SearchBarStyle
import com.example.model.ShortcutSlotItem
import com.example.model.SwipeDownAction
import com.example.model.ThemeMode
import com.example.model.WallpaperSource
import com.example.model.WidgetType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

private val Context.quickstepDataStore: DataStore<Preferences> by preferencesDataStore(name = "quickstep_prefs")

class LauncherPreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val USE_DYNAMIC_COLORS = booleanPreferencesKey("use_dynamic_colors")
        val ACCENT_SEED = stringPreferencesKey("accent_seed")
        val WALLPAPER_SOURCE = stringPreferencesKey("wallpaper_source")
        val CUSTOM_WALLPAPER_URI = stringPreferencesKey("custom_wallpaper_uri")
        val WALLPAPER_DIM = floatPreferencesKey("wallpaper_dim")
        val WALLPAPER_BLUR = floatPreferencesKey("wallpaper_blur")
        val BLUR_EVERYWHERE = booleanPreferencesKey("blur_everywhere_enabled")
        val BLUR_RENDER_MODE = stringPreferencesKey("blur_render_mode")
        val CHRISTMAS_SNOW_ENABLED = booleanPreferencesKey("christmas_snow_enabled")
        val M3_EXPRESSIVE_ENABLED = booleanPreferencesKey("m3_expressive_enabled")
        val M3_EXPRESSIVE_STYLE = stringPreferencesKey("m3_expressive_style")
        val M3_EXPRESSIVE_MOTION = booleanPreferencesKey("m3_expressive_motion")
        val M3_EXPRESSIVE_SHAPES = booleanPreferencesKey("m3_expressive_shapes")

        val GRID_COLUMNS = intPreferencesKey("grid_columns")
        val GRID_ROWS = intPreferencesKey("grid_rows")
        val HOTSEAT_COUNT = intPreferencesKey("hotseat_count")
        val SHOW_HOTSEAT = booleanPreferencesKey("show_hotseat")
        val SHOW_HOME_LABELS = booleanPreferencesKey("show_home_labels")
        val HOME_LABEL_SIZE = floatPreferencesKey("home_label_size")
        val ICON_SCALE = floatPreferencesKey("icon_scale")
        val LOCK_LAYOUT = booleanPreferencesKey("lock_layout")
        val WALLPAPER_PARALLAX = booleanPreferencesKey("wallpaper_parallax")
        val HOME_PAGE_COUNT = intPreferencesKey("home_page_count")

        val ICON_SHAPE = stringPreferencesKey("icon_shape")
        val ICON_PACK_ID = stringPreferencesKey("icon_pack_id")
        val ADAPTIVE_DARK_ICON_MODE = stringPreferencesKey("adaptive_dark_icon_mode")
        val THEMED_ICONS_HOME = booleanPreferencesKey("themed_icons_home")
        val THEMED_ICONS_DRAWER = booleanPreferencesKey("themed_icons_drawer")
        val SHOW_NOTIFICATION_DOTS = booleanPreferencesKey("show_notification_dots")
        val ADAPTIVE_PADDING = floatPreferencesKey("adaptive_padding")

        val ANDROID_17_TRANSPARENCY = booleanPreferencesKey("android_17_transparency")
        val DRAWER_TRANSPARENCY = floatPreferencesKey("drawer_transparency")
        val DRAWER_BLUR = booleanPreferencesKey("drawer_blur")
        val DRAWER_COLUMNS = intPreferencesKey("drawer_columns")
        val SHOW_DRAWER_LABELS = booleanPreferencesKey("show_drawer_labels")
        val SHOW_SUGGESTED_APPS = booleanPreferencesKey("show_suggested_apps")
        val SHOW_SEARCH_IN_DRAWER = booleanPreferencesKey("show_search_in_drawer")
        val SHOW_FAST_SCROLLER = booleanPreferencesKey("show_fast_scroller")
        val AUTO_OPEN_KEYBOARD = booleanPreferencesKey("auto_open_keyboard")
        val DRAWER_SORT_ORDER = stringPreferencesKey("drawer_sort_order")
        val HIDDEN_PACKAGES = stringSetPreferencesKey("hidden_packages")

        val SHOW_AT_A_GLANCE = booleanPreferencesKey("show_at_a_glance")
        val AT_A_GLANCE_BATTERY = booleanPreferencesKey("at_a_glance_battery")
        val AT_A_GLANCE_GREETING = stringPreferencesKey("at_a_glance_greeting")
        val SHOW_DOCK_SEARCH = booleanPreferencesKey("show_dock_search")
        val SEARCH_BAR_STYLE = stringPreferencesKey("search_bar_style")
        val SEARCH_BAR_HINT = stringPreferencesKey("search_bar_hint")
        val SEARCH_BAR_RADIUS = floatPreferencesKey("search_bar_radius")
        val SEARCH_BAR_OPACITY = floatPreferencesKey("search_bar_opacity")
        val SEARCH_BAR_MONO_LOGO = booleanPreferencesKey("search_bar_mono_logo")
        val SHOW_GOOGLE_G_LOGO = booleanPreferencesKey("show_google_g_logo")
        val GOOGLE_SEARCH_BEHAVIOR = stringPreferencesKey("google_search_behavior")
        val SEARCH_SHOW_VOICE = booleanPreferencesKey("search_show_voice")
        val SEARCH_SHOW_LENS = booleanPreferencesKey("search_show_lens")

        val SWIPE_UP_DRAWER = booleanPreferencesKey("swipe_up_drawer")
        val SWIPE_DOWN_ACTION = stringPreferencesKey("swipe_down_action")
        val DOUBLE_TAP_ACTION = stringPreferencesKey("double_tap_action")
        val HAPTIC_FEEDBACK = booleanPreferencesKey("haptic_feedback")
        val SHOW_QUICK_TIPS = booleanPreferencesKey("show_quick_tips")
        val FROSTED_DOCK_PILL = booleanPreferencesKey("frosted_dock_pill")
        val DEPTH_PAGE_TRANSITION = booleanPreferencesKey("depth_page_transition")
        val WALLPAPER_ZOOM_ON_DRAWER = booleanPreferencesKey("wallpaper_zoom_on_drawer")
        val SHOW_DRAWER_SORT_CHIPS = booleanPreferencesKey("show_drawer_sort_chips")
        val SHAKE_TO_SHUFFLE_WALLPAPER = booleanPreferencesKey("shake_to_shuffle_wallpaper")
        val ENABLED_FEATURES = stringSetPreferencesKey("enabled_features")
        val DEVELOPER_MODE_ENABLED = booleanPreferencesKey("developer_mode_enabled")

        val ONE_UI_ENABLED = booleanPreferencesKey("one_ui_enabled")
        val ONE_UI_PALETTE = stringPreferencesKey("one_ui_palette")
        val ONE_UI_USE_PALETTE = booleanPreferencesKey("one_ui_use_palette")
        val ONE_UI_EXPANDABLE_HEADER = booleanPreferencesKey("one_ui_expandable_header")
        val ONE_UI_SECTION_CARDS = booleanPreferencesKey("one_ui_section_cards")
        val ONE_UI_CONTROLS = booleanPreferencesKey("one_ui_controls")
        val ONE_UI_SQUIRCLE_ICONS = booleanPreferencesKey("one_ui_squircle_icons")
        val ONE_UI_ICON_DEPTH_EFFECT = booleanPreferencesKey("one_ui_icon_depth_effect")
        val ONE_UI_ANIMATIONS = booleanPreferencesKey("one_ui_animations")
        val ONE_UI_HOME_STYLE = booleanPreferencesKey("one_ui_home_style")
        val ONE_UI_USE_PIXEL_SEARCH_BAR = booleanPreferencesKey("one_ui_use_pixel_search_bar")
        val ONE_UI_SHOW_AT_A_GLANCE = booleanPreferencesKey("one_ui_show_at_a_glance")
        val ONE_UI_HOME_SEARCH_BELOW_DOCK = booleanPreferencesKey("one_ui_home_search_below_dock")
        val ONE_UI_FROSTED_DOCK = booleanPreferencesKey("one_ui_frosted_dock")
        val ONE_UI_FOLDER_STYLE = booleanPreferencesKey("one_ui_folder_style")
        val ONE_UI_DRAWER_STYLE = booleanPreferencesKey("one_ui_drawer_style")
        val ONE_UI_BOTTOM_FINDER = booleanPreferencesKey("one_ui_bottom_finder")
        val ONE_UI_FINDER_SUGGESTIONS = booleanPreferencesKey("one_ui_finder_suggestions")
        val ONE_UI_DIALOGS = booleanPreferencesKey("one_ui_dialogs")
        val ONE_UI_CORNER_RADIUS = floatPreferencesKey("one_ui_corner_radius")
        val ONE_UI_MOTION_SCALE = floatPreferencesKey("one_ui_motion_scale")

        val HOME_LAYOUT_JSON = stringPreferencesKey("home_layout_json")
        val CUSTOM_LABELS_JSON = stringPreferencesKey("custom_labels_json")
        val LAUNCH_STATS_JSON = stringPreferencesKey("launch_stats_json")
        val LAYOUT_INITIALIZED = booleanPreferencesKey("layout_initialized")
    }

    data class ParsedBackup(
        val settings: LauncherSettings,
        val homeItems: List<HomeItem>,
        val customLabels: Map<String, String>,
        val versionName: String,
        val exportedAtMillis: Long
    )

    val settingsFlow: Flow<LauncherSettings> = context.quickstepDataStore.data.map { prefs ->
        LauncherSettings(
            themeMode = enumOrDefault(prefs[Keys.THEME_MODE], ThemeMode.SYSTEM),
            useDynamicColors = prefs[Keys.USE_DYNAMIC_COLORS] ?: true,
            accentSeed = enumOrDefault(prefs[Keys.ACCENT_SEED], AccentSeed.PIXEL_BLUE),
            wallpaperSource = enumOrDefault(prefs[Keys.WALLPAPER_SOURCE], WallpaperSource.SYSTEM_TRANSPARENT),
            customWallpaperUri = prefs[Keys.CUSTOM_WALLPAPER_URI],
            wallpaperDim = prefs[Keys.WALLPAPER_DIM] ?: 0.04f,
            wallpaperBlur = prefs[Keys.WALLPAPER_BLUR] ?: 0f,
            blurEverywhereEnabled = prefs[Keys.BLUR_EVERYWHERE] ?: true,
            blurRenderMode = enumOrDefault(prefs[Keys.BLUR_RENDER_MODE], BlurRenderMode.HYBRID_AUTO),
            christmasSnowEnabled = prefs[Keys.CHRISTMAS_SNOW_ENABLED] ?: true,
            m3ExpressiveEnabled = prefs[Keys.M3_EXPRESSIVE_ENABLED] ?: true,
            m3ExpressiveStyle = enumOrDefault(prefs[Keys.M3_EXPRESSIVE_STYLE], M3ExpressiveStyle.EXPRESSIVE),
            m3ExpressiveMotion = prefs[Keys.M3_EXPRESSIVE_MOTION] ?: true,
            m3ExpressiveShapes = prefs[Keys.M3_EXPRESSIVE_SHAPES] ?: true,

            gridColumns = prefs[Keys.GRID_COLUMNS] ?: 4,
            gridRows = prefs[Keys.GRID_ROWS] ?: 5,
            hotseatCount = prefs[Keys.HOTSEAT_COUNT] ?: 4,
            showHotseat = prefs[Keys.SHOW_HOTSEAT] ?: true,
            showHomeLabels = prefs[Keys.SHOW_HOME_LABELS] ?: true,
            homeLabelSizeSp = prefs[Keys.HOME_LABEL_SIZE] ?: 13.5f,
            iconScale = prefs[Keys.ICON_SCALE] ?: 1.0f,
            lockLayout = prefs[Keys.LOCK_LAYOUT] ?: false,
            wallpaperParallax = prefs[Keys.WALLPAPER_PARALLAX] ?: true,
            homePageCount = prefs[Keys.HOME_PAGE_COUNT] ?: 2,

            iconShape = enumOrDefault(prefs[Keys.ICON_SHAPE], IconShape.CIRCLE),
            selectedIconPackId = prefs[Keys.ICON_PACK_ID] ?: "system",
            adaptiveDarkIconMode = enumOrDefault(prefs[Keys.ADAPTIVE_DARK_ICON_MODE], AdaptiveDarkIconMode.FOLLOW_DARK_MODE),
            themedIconsOnHome = prefs[Keys.THEMED_ICONS_HOME] ?: false,
            themedIconsInDrawer = prefs[Keys.THEMED_ICONS_DRAWER] ?: false,
            showNotificationDots = prefs[Keys.SHOW_NOTIFICATION_DOTS] ?: true,
            adaptiveIconPadding = prefs[Keys.ADAPTIVE_PADDING] ?: 0f,

            android17TransparencyEnabled = prefs[Keys.ANDROID_17_TRANSPARENCY] ?: true,
            drawerTransparency = prefs[Keys.DRAWER_TRANSPARENCY]
                ?: if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) 0.68f else 0.78f,
            drawerBlurEnabled = prefs[Keys.DRAWER_BLUR] ?: true,
            drawerColumns = prefs[Keys.DRAWER_COLUMNS] ?: 4,
            showDrawerLabels = prefs[Keys.SHOW_DRAWER_LABELS] ?: true,
            showSuggestedApps = prefs[Keys.SHOW_SUGGESTED_APPS] ?: false,
            showSearchBarInDrawer = prefs[Keys.SHOW_SEARCH_IN_DRAWER] ?: true,
            showFastScroller = prefs[Keys.SHOW_FAST_SCROLLER] ?: true,
            autoOpenKeyboard = prefs[Keys.AUTO_OPEN_KEYBOARD] ?: false,
            drawerSortOrder = enumOrDefault(prefs[Keys.DRAWER_SORT_ORDER], DrawerSortOrder.A_TO_Z),
            hiddenPackages = prefs[Keys.HIDDEN_PACKAGES] ?: emptySet(),

            showAtAGlance = prefs[Keys.SHOW_AT_A_GLANCE] ?: true,
            atAGlanceShowBattery = prefs[Keys.AT_A_GLANCE_BATTERY] ?: false,
            atAGlanceCustomGreeting = prefs[Keys.AT_A_GLANCE_GREETING] ?: "",
            showDockSearchBar = prefs[Keys.SHOW_DOCK_SEARCH] ?: true,
            searchBarStyle = enumOrDefault(prefs[Keys.SEARCH_BAR_STYLE], SearchBarStyle.GLASS_TRANSLUCENT),
            searchBarHintText = prefs[Keys.SEARCH_BAR_HINT] ?: "Search",
            searchBarCornerRadiusDp = prefs[Keys.SEARCH_BAR_RADIUS] ?: 28f,
            searchBarOpacity = prefs[Keys.SEARCH_BAR_OPACITY] ?: 0.84f,
            searchBarMonochromeLogo = prefs[Keys.SEARCH_BAR_MONO_LOGO] ?: false,
            showGoogleGLogo = prefs[Keys.SHOW_GOOGLE_G_LOGO] ?: true,
            googleSearchBehavior = enumOrDefault(prefs[Keys.GOOGLE_SEARCH_BEHAVIOR], GoogleSearchBehavior.UNIFIED_PIXEL_SEARCH),
            searchBarShowVoice = prefs[Keys.SEARCH_SHOW_VOICE] ?: true,
            searchBarShowLens = prefs[Keys.SEARCH_SHOW_LENS] ?: true,

            swipeUpToOpenDrawer = prefs[Keys.SWIPE_UP_DRAWER] ?: true,
            swipeDownAction = enumOrDefault(prefs[Keys.SWIPE_DOWN_ACTION], SwipeDownAction.NONE),
            doubleTapAction = enumOrDefault(prefs[Keys.DOUBLE_TAP_ACTION], DoubleTapAction.TOGGLE_FOCUS_DIM),
            hapticFeedback = prefs[Keys.HAPTIC_FEEDBACK] ?: true,
            showLauncherQuickTips = prefs[Keys.SHOW_QUICK_TIPS] ?: false,
            frostedDockPill = prefs[Keys.FROSTED_DOCK_PILL] ?: false,
            depthPageTransition = prefs[Keys.DEPTH_PAGE_TRANSITION] ?: false,
            wallpaperZoomOnDrawer = prefs[Keys.WALLPAPER_ZOOM_ON_DRAWER] ?: false,
            showDrawerSortChips = prefs[Keys.SHOW_DRAWER_SORT_CHIPS] ?: false,
            shakeToShuffleWallpaper = prefs[Keys.SHAKE_TO_SHUFFLE_WALLPAPER] ?: false,
            enabledFeatures = prefs[Keys.ENABLED_FEATURES] ?: emptySet(),
            developerModeEnabled = prefs[Keys.DEVELOPER_MODE_ENABLED] ?: false,

            oneUiEnabled = prefs[Keys.ONE_UI_ENABLED] ?: false,
            oneUiPalette = enumOrDefault(prefs[Keys.ONE_UI_PALETTE], OneUiColorPalette.GALAXY_BLUE),
            oneUiUsePalette = prefs[Keys.ONE_UI_USE_PALETTE] ?: true,
            oneUiExpandableHeader = prefs[Keys.ONE_UI_EXPANDABLE_HEADER] ?: true,
            oneUiSectionCards = prefs[Keys.ONE_UI_SECTION_CARDS] ?: true,
            oneUiControls = prefs[Keys.ONE_UI_CONTROLS] ?: true,
            oneUiSquircleIcons = prefs[Keys.ONE_UI_SQUIRCLE_ICONS] ?: true,
            oneUiIconDepthEffect = prefs[Keys.ONE_UI_ICON_DEPTH_EFFECT] ?: true,
            oneUiAnimations = prefs[Keys.ONE_UI_ANIMATIONS] ?: true,
            oneUiHomeStyle = prefs[Keys.ONE_UI_HOME_STYLE] ?: true,
            oneUiUsePixelSearchBar = prefs[Keys.ONE_UI_USE_PIXEL_SEARCH_BAR] ?: false,
            oneUiShowAtAGlance = prefs[Keys.ONE_UI_SHOW_AT_A_GLANCE] ?: false,
            oneUiHomeSearchBelowDock = prefs[Keys.ONE_UI_HOME_SEARCH_BELOW_DOCK] ?: false,
            oneUiFrostedDock = prefs[Keys.ONE_UI_FROSTED_DOCK] ?: false,
            oneUiFolderStyle = prefs[Keys.ONE_UI_FOLDER_STYLE] ?: true,
            oneUiDrawerStyle = prefs[Keys.ONE_UI_DRAWER_STYLE] ?: true,
            oneUiBottomFinder = prefs[Keys.ONE_UI_BOTTOM_FINDER] ?: true,
            oneUiFinderSuggestions = prefs[Keys.ONE_UI_FINDER_SUGGESTIONS] ?: true,
            oneUiDialogs = prefs[Keys.ONE_UI_DIALOGS] ?: true,
            oneUiCornerRadiusDp = prefs[Keys.ONE_UI_CORNER_RADIUS] ?: 26f,
            oneUiMotionScale = prefs[Keys.ONE_UI_MOTION_SCALE] ?: 1.0f
        )
    }.distinctUntilChanged()

    val homeItemsFlow: Flow<List<HomeItem>> = context.quickstepDataStore.data
        .map { it[Keys.HOME_LAYOUT_JSON] }
        .distinctUntilChanged()
        .map { decodeHomeItems(it) }

    val customLabelsFlow: Flow<Map<String, String>> = context.quickstepDataStore.data
        .map { it[Keys.CUSTOM_LABELS_JSON] }
        .distinctUntilChanged()
        .map { decodeStringMap(it) }

    val launchStatsFlow: Flow<Map<String, Pair<Int, Long>>> = context.quickstepDataStore.data
        .map { it[Keys.LAUNCH_STATS_JSON] }
        .distinctUntilChanged()
        .map { decodeStatsMap(it) }

    suspend fun isLayoutInitialized(): Boolean {
        return context.quickstepDataStore.data.first()[Keys.LAYOUT_INITIALIZED] ?: false
    }

    suspend fun saveSettings(settings: LauncherSettings) {
        context.quickstepDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = settings.themeMode.name
            prefs[Keys.USE_DYNAMIC_COLORS] = settings.useDynamicColors
            prefs[Keys.ACCENT_SEED] = settings.accentSeed.name
            prefs[Keys.WALLPAPER_SOURCE] = settings.wallpaperSource.name
            if (settings.customWallpaperUri != null) {
                prefs[Keys.CUSTOM_WALLPAPER_URI] = settings.customWallpaperUri
            } else {
                prefs.remove(Keys.CUSTOM_WALLPAPER_URI)
            }
            prefs[Keys.WALLPAPER_DIM] = settings.wallpaperDim
            prefs[Keys.WALLPAPER_BLUR] = settings.wallpaperBlur
            prefs[Keys.BLUR_EVERYWHERE] = settings.blurEverywhereEnabled
            prefs[Keys.BLUR_RENDER_MODE] = settings.blurRenderMode.name
            prefs[Keys.CHRISTMAS_SNOW_ENABLED] = settings.christmasSnowEnabled
            prefs[Keys.M3_EXPRESSIVE_ENABLED] = settings.m3ExpressiveEnabled
            prefs[Keys.M3_EXPRESSIVE_STYLE] = settings.m3ExpressiveStyle.name
            prefs[Keys.M3_EXPRESSIVE_MOTION] = settings.m3ExpressiveMotion
            prefs[Keys.M3_EXPRESSIVE_SHAPES] = settings.m3ExpressiveShapes

            prefs[Keys.GRID_COLUMNS] = settings.gridColumns
            prefs[Keys.GRID_ROWS] = settings.gridRows
            prefs[Keys.HOTSEAT_COUNT] = settings.hotseatCount
            prefs[Keys.SHOW_HOTSEAT] = settings.showHotseat
            prefs[Keys.SHOW_HOME_LABELS] = settings.showHomeLabels
            prefs[Keys.HOME_LABEL_SIZE] = settings.homeLabelSizeSp
            prefs[Keys.ICON_SCALE] = settings.iconScale
            prefs[Keys.LOCK_LAYOUT] = settings.lockLayout
            prefs[Keys.WALLPAPER_PARALLAX] = settings.wallpaperParallax
            prefs[Keys.HOME_PAGE_COUNT] = settings.homePageCount

            prefs[Keys.ICON_SHAPE] = settings.iconShape.name
            prefs[Keys.ICON_PACK_ID] = settings.selectedIconPackId
            prefs[Keys.ADAPTIVE_DARK_ICON_MODE] = settings.adaptiveDarkIconMode.name
            prefs[Keys.THEMED_ICONS_HOME] = settings.themedIconsOnHome
            prefs[Keys.THEMED_ICONS_DRAWER] = settings.themedIconsInDrawer
            prefs[Keys.SHOW_NOTIFICATION_DOTS] = settings.showNotificationDots
            prefs[Keys.ADAPTIVE_PADDING] = settings.adaptiveIconPadding

            prefs[Keys.ANDROID_17_TRANSPARENCY] = settings.android17TransparencyEnabled
            prefs[Keys.DRAWER_TRANSPARENCY] = settings.drawerTransparency
            prefs[Keys.DRAWER_BLUR] = settings.drawerBlurEnabled
            prefs[Keys.DRAWER_COLUMNS] = settings.drawerColumns
            prefs[Keys.SHOW_DRAWER_LABELS] = settings.showDrawerLabels
            prefs[Keys.SHOW_SUGGESTED_APPS] = settings.showSuggestedApps
            prefs[Keys.SHOW_SEARCH_IN_DRAWER] = settings.showSearchBarInDrawer
            prefs[Keys.SHOW_FAST_SCROLLER] = settings.showFastScroller
            prefs[Keys.AUTO_OPEN_KEYBOARD] = settings.autoOpenKeyboard
            prefs[Keys.DRAWER_SORT_ORDER] = settings.drawerSortOrder.name
            prefs[Keys.HIDDEN_PACKAGES] = settings.hiddenPackages

            prefs[Keys.SHOW_AT_A_GLANCE] = settings.showAtAGlance
            prefs[Keys.AT_A_GLANCE_BATTERY] = settings.atAGlanceShowBattery
            prefs[Keys.AT_A_GLANCE_GREETING] = settings.atAGlanceCustomGreeting
            prefs[Keys.SHOW_DOCK_SEARCH] = settings.showDockSearchBar
            prefs[Keys.SEARCH_BAR_STYLE] = settings.searchBarStyle.name
            prefs[Keys.SEARCH_BAR_HINT] = settings.searchBarHintText
            prefs[Keys.SEARCH_BAR_RADIUS] = settings.searchBarCornerRadiusDp
            prefs[Keys.SEARCH_BAR_OPACITY] = settings.searchBarOpacity
            prefs[Keys.SEARCH_BAR_MONO_LOGO] = settings.searchBarMonochromeLogo
            prefs[Keys.SHOW_GOOGLE_G_LOGO] = settings.showGoogleGLogo
            prefs[Keys.GOOGLE_SEARCH_BEHAVIOR] = settings.googleSearchBehavior.name
            prefs[Keys.SEARCH_SHOW_VOICE] = settings.searchBarShowVoice
            prefs[Keys.SEARCH_SHOW_LENS] = settings.searchBarShowLens

            prefs[Keys.SWIPE_UP_DRAWER] = settings.swipeUpToOpenDrawer
            prefs[Keys.SWIPE_DOWN_ACTION] = settings.swipeDownAction.name
            prefs[Keys.DOUBLE_TAP_ACTION] = settings.doubleTapAction.name
            prefs[Keys.HAPTIC_FEEDBACK] = settings.hapticFeedback
            prefs[Keys.SHOW_QUICK_TIPS] = settings.showLauncherQuickTips
            prefs[Keys.FROSTED_DOCK_PILL] = settings.frostedDockPill
            prefs[Keys.DEPTH_PAGE_TRANSITION] = settings.depthPageTransition
            prefs[Keys.WALLPAPER_ZOOM_ON_DRAWER] = settings.wallpaperZoomOnDrawer
            prefs[Keys.SHOW_DRAWER_SORT_CHIPS] = settings.showDrawerSortChips
            prefs[Keys.SHAKE_TO_SHUFFLE_WALLPAPER] = settings.shakeToShuffleWallpaper
            prefs[Keys.ENABLED_FEATURES] = settings.enabledFeatures
            prefs[Keys.DEVELOPER_MODE_ENABLED] = settings.developerModeEnabled

            prefs[Keys.ONE_UI_ENABLED] = settings.oneUiEnabled
            prefs[Keys.ONE_UI_PALETTE] = settings.oneUiPalette.name
            prefs[Keys.ONE_UI_USE_PALETTE] = settings.oneUiUsePalette
            prefs[Keys.ONE_UI_EXPANDABLE_HEADER] = settings.oneUiExpandableHeader
            prefs[Keys.ONE_UI_SECTION_CARDS] = settings.oneUiSectionCards
            prefs[Keys.ONE_UI_CONTROLS] = settings.oneUiControls
            prefs[Keys.ONE_UI_SQUIRCLE_ICONS] = settings.oneUiSquircleIcons
            prefs[Keys.ONE_UI_ICON_DEPTH_EFFECT] = settings.oneUiIconDepthEffect
            prefs[Keys.ONE_UI_ANIMATIONS] = settings.oneUiAnimations
            prefs[Keys.ONE_UI_HOME_STYLE] = settings.oneUiHomeStyle
            prefs[Keys.ONE_UI_USE_PIXEL_SEARCH_BAR] = settings.oneUiUsePixelSearchBar
            prefs[Keys.ONE_UI_SHOW_AT_A_GLANCE] = settings.oneUiShowAtAGlance
            prefs[Keys.ONE_UI_HOME_SEARCH_BELOW_DOCK] = settings.oneUiHomeSearchBelowDock
            prefs[Keys.ONE_UI_FROSTED_DOCK] = settings.oneUiFrostedDock
            prefs[Keys.ONE_UI_FOLDER_STYLE] = settings.oneUiFolderStyle
            prefs[Keys.ONE_UI_DRAWER_STYLE] = settings.oneUiDrawerStyle
            prefs[Keys.ONE_UI_BOTTOM_FINDER] = settings.oneUiBottomFinder
            prefs[Keys.ONE_UI_FINDER_SUGGESTIONS] = settings.oneUiFinderSuggestions
            prefs[Keys.ONE_UI_DIALOGS] = settings.oneUiDialogs
            prefs[Keys.ONE_UI_CORNER_RADIUS] = settings.oneUiCornerRadiusDp
            prefs[Keys.ONE_UI_MOTION_SCALE] = settings.oneUiMotionScale
        }
    }

    suspend fun saveHomeItems(items: List<HomeItem>) {
        context.quickstepDataStore.edit { prefs ->
            prefs[Keys.HOME_LAYOUT_JSON] = encodeHomeItems(items)
            prefs[Keys.LAYOUT_INITIALIZED] = true
        }
    }

    suspend fun setCustomLabel(key: String, newLabel: String?) {
        context.quickstepDataStore.edit { prefs ->
            val current = decodeStringMap(prefs[Keys.CUSTOM_LABELS_JSON]).toMutableMap()
            if (newLabel.isNullOrBlank()) {
                current.remove(key)
            } else {
                current[key] = newLabel.trim()
            }
            prefs[Keys.CUSTOM_LABELS_JSON] = encodeStringMap(current)
        }
    }

    suspend fun recordAppLaunch(packageName: String) {
        context.quickstepDataStore.edit { prefs ->
            val current = decodeStatsMap(prefs[Keys.LAUNCH_STATS_JSON]).toMutableMap()
            val prev = current[packageName]
            current[packageName] = (prev?.first ?: 0) + 1 to System.currentTimeMillis()
            prefs[Keys.LAUNCH_STATS_JSON] = encodeStatsMap(current)
        }
    }

    suspend fun resetHomeLayout(installedApps: List<AppEntry>, settings: LauncherSettings) {
        val defaultItems = buildDefaultHomeLayout(installedApps, settings.gridColumns, settings.hotseatCount)
        saveHomeItems(defaultItems)
    }

    fun buildDefaultHomeLayout(
        installedApps: List<AppEntry>,
        gridColumns: Int,
        hotseatCount: Int
    ): List<HomeItem> {
        if (installedApps.isEmpty()) return emptyList()

        val items = mutableListOf<HomeItem>()
        val usedKeys = HashSet<String>()

        fun pickByKeywords(keywords: List<String>): AppEntry? {
            for (kw in keywords) {
                val match = installedApps.firstOrNull { app ->
                    !usedKeys.contains(app.componentKey) &&
                        (app.packageName.lowercase().contains(kw) || app.label.lowercase().contains(kw))
                }
                if (match != null) {
                    usedKeys.add(match.componentKey)
                    return match
                }
            }
            return null
        }

        fun pickNextFallback(): AppEntry? {
            val next = installedApps.firstOrNull { !usedKeys.contains(it.componentKey) }
            if (next != null) usedKeys.add(next.componentKey)
            return next
        }

        // 1. Hotseat Dock (Page -1)
        val dockTargets = listOf(
            listOf("dialer", "phone", "telecom"),
            listOf("messaging", "messages", "sms"),
            listOf("chrome", "browser", "webview"),
            listOf("camera"),
            listOf("photos", "gallery", "vending", "play")
        )
        for (col in 0 until hotseatCount) {
            val app = if (col < dockTargets.size) {
                pickByKeywords(dockTargets[col]) ?: pickNextFallback()
            } else {
                pickNextFallback()
            }
            if (app != null) {
                items.add(
                    HomeItem.AppShortcut(
                        id = UUID.randomUUID().toString(),
                        page = -1,
                        row = 0,
                        col = col,
                        packageName = app.packageName,
                        activityName = app.activityName
                    )
                )
            }
        }

        // 2. Page 0 bottom rows (classic Pixel look: At a Glance at top, airy space, 1-2 rows near bottom)
        items.add(
            HomeItem.WidgetCard(
                id = UUID.randomUUID().toString(),
                page = 0,
                row = 1,
                col = 0,
                widgetType = WidgetType.WEATHER_PULSE
            )
        )

        val page0Candidates = listOf(
            listOf("vending", "play"),
            listOf("photos", "gallery"),
            listOf("settings"),
            listOf("clock", "deskclock"),
            listOf("calendar"),
            listOf("contacts"),
            listOf("files", "documentsui"),
            listOf("calculator")
        )
        val bottomRowStart = 3
        var placed = 0
        for (keywords in page0Candidates) {
            if (placed >= gridColumns * 2) break
            val app = pickByKeywords(keywords) ?: pickNextFallback() ?: break
            val r = bottomRowStart + (placed / gridColumns)
            val c = placed % gridColumns
            if (placed == 0) {
                // Make the first slot a Pixel Essentials folder if enough apps exist
                val folderApps = mutableListOf(
                    ShortcutSlotItem(UUID.randomUUID().toString(), app.packageName, app.activityName)
                )
                repeat(3) {
                    val extra = pickNextFallback()
                    if (extra != null) {
                        folderApps.add(
                            ShortcutSlotItem(UUID.randomUUID().toString(), extra.packageName, extra.activityName)
                        )
                    }
                }
                items.add(
                    HomeItem.Folder(
                        id = UUID.randomUUID().toString(),
                        page = 0,
                        row = r,
                        col = c,
                        title = "Essentials",
                        items = folderApps
                    )
                )
            } else {
                items.add(
                    HomeItem.AppShortcut(
                        id = UUID.randomUUID().toString(),
                        page = 0,
                        row = r,
                        col = c,
                        packageName = app.packageName,
                        activityName = app.activityName
                    )
                )
            }
            placed++
        }

        // 3. Page 1: Expressive Clock widget + Device Vitals + remaining apps
        items.add(
            HomeItem.WidgetCard(
                id = UUID.randomUUID().toString(),
                page = 1,
                row = 0,
                col = 0,
                widgetType = WidgetType.EXPRESSIVE_CLOCK
            )
        )
        items.add(
            HomeItem.WidgetCard(
                id = UUID.randomUUID().toString(),
                page = 1,
                row = 0,
                col = 2,
                widgetType = WidgetType.DEVICE_VITALS
            )
        )
        for (i in 0 until gridColumns) {
            val app = pickNextFallback() ?: break
            items.add(
                HomeItem.AppShortcut(
                    id = UUID.randomUUID().toString(),
                    page = 1,
                    row = 2,
                    col = i,
                    packageName = app.packageName,
                    activityName = app.activityName
                )
            )
        }

        return items
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(raw: String?, fallback: T): T {
        if (raw.isNullOrBlank()) return fallback
        return runCatching { enumValueOf<T>(raw) }.getOrDefault(fallback)
    }

    private fun encodeHomeItems(items: List<HomeItem>): String {
        val arr = JSONArray()
        for (item in items) {
            val obj = JSONObject()
            obj.put("id", item.id)
            obj.put("page", item.page)
            obj.put("row", item.row)
            obj.put("col", item.col)
            when (item) {
                is HomeItem.AppShortcut -> {
                    obj.put("type", "app")
                    obj.put("pkg", item.packageName)
                    obj.put("cls", item.activityName)
                    if (item.customLabel != null) obj.put("label", item.customLabel)
                }
                is HomeItem.Folder -> {
                    obj.put("type", "folder")
                    obj.put("title", item.title)
                    val children = JSONArray()
                    for (child in item.items) {
                        val cObj = JSONObject()
                        cObj.put("id", child.id)
                        cObj.put("pkg", child.packageName)
                        cObj.put("cls", child.activityName)
                        if (child.customLabel != null) cObj.put("label", child.customLabel)
                        children.put(cObj)
                    }
                    obj.put("items", children)
                }
                is HomeItem.WidgetCard -> {
                    obj.put("type", "widget")
                    obj.put("widgetType", item.widgetType.name)
                    obj.put("customText", item.customText)
                }
            }
            arr.put(obj)
        }
        return arr.toString()
    }

    private fun decodeHomeItems(raw: String?): List<HomeItem> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            val list = mutableListOf<HomeItem>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val id = obj.getString("id")
                val page = obj.getInt("page")
                val row = obj.getInt("row")
                val col = obj.getInt("col")
                when (obj.optString("type")) {
                    "app" -> {
                        list.add(
                            HomeItem.AppShortcut(
                                id = id,
                                page = page,
                                row = row,
                                col = col,
                                packageName = obj.getString("pkg"),
                                activityName = obj.getString("cls"),
                                customLabel = obj.optString("label").takeIf { it.isNotBlank() }
                            )
                        )
                    }
                    "folder" -> {
                        val childrenArr = obj.optJSONArray("items") ?: JSONArray()
                        val children = mutableListOf<ShortcutSlotItem>()
                        for (j in 0 until childrenArr.length()) {
                            val cObj = childrenArr.getJSONObject(j)
                            children.add(
                                ShortcutSlotItem(
                                    id = cObj.getString("id"),
                                    packageName = cObj.getString("pkg"),
                                    activityName = cObj.getString("cls"),
                                    customLabel = cObj.optString("label").takeIf { it.isNotBlank() }
                                )
                            )
                        }
                        list.add(
                            HomeItem.Folder(
                                id = id,
                                page = page,
                                row = row,
                                col = col,
                                title = obj.optString("title", "Folder"),
                                items = children
                            )
                        )
                    }
                    "widget" -> {
                        val wt = enumOrDefault(obj.optString("widgetType"), WidgetType.EXPRESSIVE_CLOCK)
                        list.add(
                            HomeItem.WidgetCard(
                                id = id,
                                page = page,
                                row = row,
                                col = col,
                                widgetType = wt,
                                customText = obj.optString("customText", "")
                            )
                        )
                    }
                }
            }
            list
        }.getOrDefault(emptyList())
    }

    private fun encodeStringMap(map: Map<String, String>): String {
        val obj = JSONObject()
        map.forEach { (k, v) -> obj.put(k, v) }
        return obj.toString()
    }

    private fun decodeStringMap(raw: String?): Map<String, String> {
        if (raw.isNullOrBlank()) return emptyMap()
        return runCatching {
            val obj = JSONObject(raw)
            val result = HashMap<String, String>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                result[k] = obj.getString(k)
            }
            result
        }.getOrDefault(emptyMap())
    }

    private fun encodeStatsMap(map: Map<String, Pair<Int, Long>>): String {
        val obj = JSONObject()
        map.forEach { (k, v) ->
            val inner = JSONObject()
            inner.put("count", v.first)
            inner.put("time", v.second)
            obj.put(k, inner)
        }
        return obj.toString()
    }

    private fun decodeStatsMap(raw: String?): Map<String, Pair<Int, Long>> {
        if (raw.isNullOrBlank()) return emptyMap()
        return runCatching {
            val obj = JSONObject(raw)
            val result = HashMap<String, Pair<Int, Long>>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val inner = obj.getJSONObject(k)
                result[k] = inner.optInt("count", 0) to inner.optLong("time", 0L)
            }
            result
        }.getOrDefault(emptyMap())
    }

    suspend fun exportBackupJson(versionName: String): String {
        val settings = settingsFlow.first()
        val homeItems = homeItemsFlow.first()
        val customLabels = customLabelsFlow.first()

        val root = JSONObject().apply {
            put("schemaVersion", 1)
            put("appName", "Khichadi Launcher")
            put("versionName", versionName)
            put("exportedAtMillis", System.currentTimeMillis())
            put("settings", encodeSettingsJson(settings))
            put("homeItems", JSONArray(encodeHomeItems(homeItems)))
            put("customLabels", JSONObject().apply {
                customLabels.forEach { (k, v) -> put(k, v) }
            })
        }
        return root.toString(2)
    }

    fun parseBackupJson(
        rawJson: String,
        fallbackSettings: LauncherSettings,
        fallbackHomeItems: List<HomeItem>
    ): Result<ParsedBackup> = runCatching {
        val root = JSONObject(rawJson)
        val hasSettings = root.has("settings") && !root.isNull("settings")
        val hasHomeItems = root.has("homeItems") && !root.isNull("homeItems")
        require(hasSettings || hasHomeItems) {
            "Not a valid Khichadi Launcher backup JSON file."
        }

        val settingsObj = root.optJSONObject("settings")
        val decodedSettings = if (settingsObj != null) {
            decodeSettingsJson(settingsObj, fallbackSettings)
        } else {
            fallbackSettings
        }

        val homeItemsArr = root.optJSONArray("homeItems")
        val decodedItems = if (homeItemsArr != null) {
            decodeHomeItems(homeItemsArr.toString()).filter { item ->
                item.page >= -1 && item.row >= 0 && item.col >= 0
            }
        } else {
            fallbackHomeItems
        }

        val labelsObj = root.optJSONObject("customLabels")
        val decodedLabels = if (labelsObj != null) {
            val map = HashMap<String, String>()
            val keys = labelsObj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val v = labelsObj.optString(k)
                if (k.isNotBlank() && v.isNotBlank()) map[k] = v
            }
            map
        } else {
            emptyMap()
        }

        ParsedBackup(
            settings = decodedSettings,
            homeItems = decodedItems,
            customLabels = decodedLabels,
            versionName = root.optString("versionName", "unknown"),
            exportedAtMillis = root.optLong("exportedAtMillis", 0L)
        )
    }

    suspend fun restoreBackup(backup: ParsedBackup) {
        saveSettings(backup.settings)
        context.quickstepDataStore.edit { prefs ->
            prefs[Keys.HOME_LAYOUT_JSON] = encodeHomeItems(backup.homeItems)
            prefs[Keys.CUSTOM_LABELS_JSON] = encodeStringMap(backup.customLabels)
            prefs[Keys.LAYOUT_INITIALIZED] = true
        }
    }

    private fun encodeSettingsJson(s: LauncherSettings): JSONObject = JSONObject().apply {
        put("themeMode", s.themeMode.name)
        put("useDynamicColors", s.useDynamicColors)
        put("accentSeed", s.accentSeed.name)
        put("wallpaperSource", s.wallpaperSource.name)
        if (s.customWallpaperUri != null) put("customWallpaperUri", s.customWallpaperUri)
        put("wallpaperDim", s.wallpaperDim.toDouble())
        put("wallpaperBlur", s.wallpaperBlur.toDouble())
        put("blurEverywhereEnabled", s.blurEverywhereEnabled)
        put("blurRenderMode", s.blurRenderMode.name)
        put("christmasSnowEnabled", s.christmasSnowEnabled)
        put("m3ExpressiveEnabled", s.m3ExpressiveEnabled)
        put("m3ExpressiveStyle", s.m3ExpressiveStyle.name)
        put("m3ExpressiveMotion", s.m3ExpressiveMotion)
        put("m3ExpressiveShapes", s.m3ExpressiveShapes)

        put("gridColumns", s.gridColumns)
        put("gridRows", s.gridRows)
        put("hotseatCount", s.hotseatCount)
        put("showHotseat", s.showHotseat)
        put("showHomeLabels", s.showHomeLabels)
        put("homeLabelSizeSp", s.homeLabelSizeSp.toDouble())
        put("iconScale", s.iconScale.toDouble())
        put("lockLayout", s.lockLayout)
        put("wallpaperParallax", s.wallpaperParallax)
        put("homePageCount", s.homePageCount)

        put("iconShape", s.iconShape.name)
        put("selectedIconPackId", s.selectedIconPackId)
        put("adaptiveDarkIconMode", s.adaptiveDarkIconMode.name)
        put("themedIconsOnHome", s.themedIconsOnHome)
        put("themedIconsInDrawer", s.themedIconsInDrawer)
        put("showNotificationDots", s.showNotificationDots)
        put("adaptiveIconPadding", s.adaptiveIconPadding.toDouble())

        put("android17TransparencyEnabled", s.android17TransparencyEnabled)
        put("drawerTransparency", s.drawerTransparency.toDouble())
        put("drawerBlurEnabled", s.drawerBlurEnabled)
        put("drawerColumns", s.drawerColumns)
        put("showDrawerLabels", s.showDrawerLabels)
        put("showSuggestedApps", s.showSuggestedApps)
        put("showSearchBarInDrawer", s.showSearchBarInDrawer)
        put("showFastScroller", s.showFastScroller)
        put("autoOpenKeyboard", s.autoOpenKeyboard)
        put("drawerSortOrder", s.drawerSortOrder.name)
        put("hiddenPackages", JSONArray(s.hiddenPackages.sorted()))

        put("showAtAGlance", s.showAtAGlance)
        put("atAGlanceShowBattery", s.atAGlanceShowBattery)
        put("atAGlanceCustomGreeting", s.atAGlanceCustomGreeting)
        put("showDockSearchBar", s.showDockSearchBar)
        put("searchBarStyle", s.searchBarStyle.name)
        put("searchBarHintText", s.searchBarHintText)
        put("searchBarCornerRadiusDp", s.searchBarCornerRadiusDp.toDouble())
        put("searchBarOpacity", s.searchBarOpacity.toDouble())
        put("searchBarMonochromeLogo", s.searchBarMonochromeLogo)
        put("showGoogleGLogo", s.showGoogleGLogo)
        put("googleSearchBehavior", s.googleSearchBehavior.name)
        put("searchBarShowVoice", s.searchBarShowVoice)
        put("searchBarShowLens", s.searchBarShowLens)

        put("swipeUpToOpenDrawer", s.swipeUpToOpenDrawer)
        put("swipeDownAction", s.swipeDownAction.name)
        put("doubleTapAction", s.doubleTapAction.name)
        put("hapticFeedback", s.hapticFeedback)
        put("showLauncherQuickTips", s.showLauncherQuickTips)

        put("frostedDockPill", s.frostedDockPill)
        put("depthPageTransition", s.depthPageTransition)
        put("wallpaperZoomOnDrawer", s.wallpaperZoomOnDrawer)
        put("showDrawerSortChips", s.showDrawerSortChips)
        put("shakeToShuffleWallpaper", s.shakeToShuffleWallpaper)

        put("enabledFeatures", JSONArray(s.enabledFeatures.sorted()))
        put("developerModeEnabled", s.developerModeEnabled)

        put("oneUiEnabled", s.oneUiEnabled)
        put("oneUiPalette", s.oneUiPalette.name)
        put("oneUiUsePalette", s.oneUiUsePalette)
        put("oneUiExpandableHeader", s.oneUiExpandableHeader)
        put("oneUiSectionCards", s.oneUiSectionCards)
        put("oneUiControls", s.oneUiControls)
        put("oneUiSquircleIcons", s.oneUiSquircleIcons)
        put("oneUiIconDepthEffect", s.oneUiIconDepthEffect)
        put("oneUiAnimations", s.oneUiAnimations)
        put("oneUiHomeStyle", s.oneUiHomeStyle)
        put("oneUiUsePixelSearchBar", s.oneUiUsePixelSearchBar)
        put("oneUiShowAtAGlance", s.oneUiShowAtAGlance)
        put("oneUiHomeSearchBelowDock", s.oneUiHomeSearchBelowDock)
        put("oneUiFrostedDock", s.oneUiFrostedDock)
        put("oneUiFolderStyle", s.oneUiFolderStyle)
        put("oneUiDrawerStyle", s.oneUiDrawerStyle)
        put("oneUiBottomFinder", s.oneUiBottomFinder)
        put("oneUiFinderSuggestions", s.oneUiFinderSuggestions)
        put("oneUiDialogs", s.oneUiDialogs)
        put("oneUiCornerRadiusDp", s.oneUiCornerRadiusDp.toDouble())
        put("oneUiMotionScale", s.oneUiMotionScale.toDouble())
    }

    private fun decodeSettingsJson(obj: JSONObject, base: LauncherSettings): LauncherSettings {
        fun stringSet(key: String, fallback: Set<String>): Set<String> {
            val arr = obj.optJSONArray(key) ?: return fallback
            val out = LinkedHashSet<String>(arr.length())
            for (i in 0 until arr.length()) {
                val v = arr.optString(i)
                if (v.isNotBlank()) out.add(v)
            }
            return out
        }

        val customUri = if (obj.has("customWallpaperUri") && !obj.isNull("customWallpaperUri")) {
            obj.optString("customWallpaperUri").takeIf { it.isNotBlank() }
        } else {
            null
        }

        return base.copy(
            themeMode = enumOrDefault(obj.optString("themeMode"), base.themeMode),
            useDynamicColors = obj.optBoolean("useDynamicColors", base.useDynamicColors),
            accentSeed = enumOrDefault(obj.optString("accentSeed"), base.accentSeed),
            wallpaperSource = enumOrDefault(obj.optString("wallpaperSource"), base.wallpaperSource),
            customWallpaperUri = customUri,
            wallpaperDim = obj.optDouble("wallpaperDim", base.wallpaperDim.toDouble()).toFloat().coerceIn(0f, 0.85f),
            wallpaperBlur = obj.optDouble("wallpaperBlur", base.wallpaperBlur.toDouble()).toFloat().coerceIn(0f, 32f),
            blurEverywhereEnabled = obj.optBoolean("blurEverywhereEnabled", base.blurEverywhereEnabled),
            blurRenderMode = enumOrDefault(obj.optString("blurRenderMode"), base.blurRenderMode),
            christmasSnowEnabled = obj.optBoolean("christmasSnowEnabled", base.christmasSnowEnabled),
            m3ExpressiveEnabled = obj.optBoolean("m3ExpressiveEnabled", base.m3ExpressiveEnabled),
            m3ExpressiveStyle = enumOrDefault(obj.optString("m3ExpressiveStyle"), base.m3ExpressiveStyle),
            m3ExpressiveMotion = obj.optBoolean("m3ExpressiveMotion", base.m3ExpressiveMotion),
            m3ExpressiveShapes = obj.optBoolean("m3ExpressiveShapes", base.m3ExpressiveShapes),

            gridColumns = obj.optInt("gridColumns", base.gridColumns).coerceIn(3, 8),
            gridRows = obj.optInt("gridRows", base.gridRows).coerceIn(3, 9),
            hotseatCount = obj.optInt("hotseatCount", base.hotseatCount).coerceIn(1, 7),
            showHotseat = obj.optBoolean("showHotseat", base.showHotseat),
            showHomeLabels = obj.optBoolean("showHomeLabels", base.showHomeLabels),
            homeLabelSizeSp = obj.optDouble("homeLabelSizeSp", base.homeLabelSizeSp.toDouble()).toFloat().coerceIn(9f, 18f),
            iconScale = obj.optDouble("iconScale", base.iconScale.toDouble()).toFloat().coerceIn(0.6f, 1.4f),
            lockLayout = obj.optBoolean("lockLayout", base.lockLayout),
            wallpaperParallax = obj.optBoolean("wallpaperParallax", base.wallpaperParallax),
            homePageCount = obj.optInt("homePageCount", base.homePageCount).coerceIn(1, 6),

            iconShape = enumOrDefault(obj.optString("iconShape"), base.iconShape),
            selectedIconPackId = obj.optString("selectedIconPackId", base.selectedIconPackId).ifBlank { "system" },
            adaptiveDarkIconMode = enumOrDefault(obj.optString("adaptiveDarkIconMode"), base.adaptiveDarkIconMode),
            themedIconsOnHome = obj.optBoolean("themedIconsOnHome", base.themedIconsOnHome),
            themedIconsInDrawer = obj.optBoolean("themedIconsInDrawer", base.themedIconsInDrawer),
            showNotificationDots = obj.optBoolean("showNotificationDots", base.showNotificationDots),
            adaptiveIconPadding = obj.optDouble("adaptiveIconPadding", base.adaptiveIconPadding.toDouble()).toFloat().coerceIn(0f, 14f),

            android17TransparencyEnabled = obj.optBoolean("android17TransparencyEnabled", base.android17TransparencyEnabled),
            drawerTransparency = obj.optDouble("drawerTransparency", base.drawerTransparency.toDouble()).toFloat().coerceIn(0.15f, 1f),
            drawerBlurEnabled = obj.optBoolean("drawerBlurEnabled", base.drawerBlurEnabled),
            drawerColumns = obj.optInt("drawerColumns", base.drawerColumns).coerceIn(3, 7),
            showDrawerLabels = obj.optBoolean("showDrawerLabels", base.showDrawerLabels),
            showSuggestedApps = obj.optBoolean("showSuggestedApps", base.showSuggestedApps),
            showSearchBarInDrawer = obj.optBoolean("showSearchBarInDrawer", base.showSearchBarInDrawer),
            showFastScroller = obj.optBoolean("showFastScroller", base.showFastScroller),
            autoOpenKeyboard = obj.optBoolean("autoOpenKeyboard", base.autoOpenKeyboard),
            drawerSortOrder = enumOrDefault(obj.optString("drawerSortOrder"), base.drawerSortOrder),
            hiddenPackages = stringSet("hiddenPackages", base.hiddenPackages),

            showAtAGlance = obj.optBoolean("showAtAGlance", base.showAtAGlance),
            atAGlanceShowBattery = obj.optBoolean("atAGlanceShowBattery", base.atAGlanceShowBattery),
            atAGlanceCustomGreeting = obj.optString("atAGlanceCustomGreeting", base.atAGlanceCustomGreeting),
            showDockSearchBar = obj.optBoolean("showDockSearchBar", base.showDockSearchBar),
            searchBarStyle = enumOrDefault(obj.optString("searchBarStyle"), base.searchBarStyle),
            searchBarHintText = obj.optString("searchBarHintText", base.searchBarHintText),
            searchBarCornerRadiusDp = obj.optDouble("searchBarCornerRadiusDp", base.searchBarCornerRadiusDp.toDouble()).toFloat().coerceIn(8f, 32f),
            searchBarOpacity = obj.optDouble("searchBarOpacity", base.searchBarOpacity.toDouble()).toFloat().coerceIn(0.25f, 1f),
            searchBarMonochromeLogo = obj.optBoolean("searchBarMonochromeLogo", base.searchBarMonochromeLogo),
            showGoogleGLogo = obj.optBoolean("showGoogleGLogo", base.showGoogleGLogo),
            googleSearchBehavior = enumOrDefault(obj.optString("googleSearchBehavior"), base.googleSearchBehavior),
            searchBarShowVoice = obj.optBoolean("searchBarShowVoice", base.searchBarShowVoice),
            searchBarShowLens = obj.optBoolean("searchBarShowLens", base.searchBarShowLens),

            swipeUpToOpenDrawer = obj.optBoolean("swipeUpToOpenDrawer", base.swipeUpToOpenDrawer),
            swipeDownAction = enumOrDefault(obj.optString("swipeDownAction"), base.swipeDownAction),
            doubleTapAction = enumOrDefault(obj.optString("doubleTapAction"), base.doubleTapAction),
            hapticFeedback = obj.optBoolean("hapticFeedback", base.hapticFeedback),
            showLauncherQuickTips = obj.optBoolean("showLauncherQuickTips", base.showLauncherQuickTips),

            frostedDockPill = obj.optBoolean("frostedDockPill", base.frostedDockPill),
            depthPageTransition = obj.optBoolean("depthPageTransition", base.depthPageTransition),
            wallpaperZoomOnDrawer = obj.optBoolean("wallpaperZoomOnDrawer", base.wallpaperZoomOnDrawer),
            showDrawerSortChips = obj.optBoolean("showDrawerSortChips", base.showDrawerSortChips),
            shakeToShuffleWallpaper = obj.optBoolean("shakeToShuffleWallpaper", base.shakeToShuffleWallpaper),

            enabledFeatures = stringSet("enabledFeatures", base.enabledFeatures),
            developerModeEnabled = obj.optBoolean("developerModeEnabled", base.developerModeEnabled),

            oneUiEnabled = obj.optBoolean("oneUiEnabled", base.oneUiEnabled),
            oneUiPalette = enumOrDefault(obj.optString("oneUiPalette"), base.oneUiPalette),
            oneUiUsePalette = obj.optBoolean("oneUiUsePalette", base.oneUiUsePalette),
            oneUiExpandableHeader = obj.optBoolean("oneUiExpandableHeader", base.oneUiExpandableHeader),
            oneUiSectionCards = obj.optBoolean("oneUiSectionCards", base.oneUiSectionCards),
            oneUiControls = obj.optBoolean("oneUiControls", base.oneUiControls),
            oneUiSquircleIcons = obj.optBoolean("oneUiSquircleIcons", base.oneUiSquircleIcons),
            oneUiIconDepthEffect = obj.optBoolean("oneUiIconDepthEffect", base.oneUiIconDepthEffect),
            oneUiAnimations = obj.optBoolean("oneUiAnimations", base.oneUiAnimations),
            oneUiHomeStyle = obj.optBoolean("oneUiHomeStyle", base.oneUiHomeStyle),
            oneUiUsePixelSearchBar = obj.optBoolean("oneUiUsePixelSearchBar", base.oneUiUsePixelSearchBar),
            oneUiShowAtAGlance = obj.optBoolean("oneUiShowAtAGlance", base.oneUiShowAtAGlance),
            oneUiHomeSearchBelowDock = obj.optBoolean("oneUiHomeSearchBelowDock", base.oneUiHomeSearchBelowDock),
            oneUiFrostedDock = obj.optBoolean("oneUiFrostedDock", base.oneUiFrostedDock),
            oneUiFolderStyle = obj.optBoolean("oneUiFolderStyle", base.oneUiFolderStyle),
            oneUiDrawerStyle = obj.optBoolean("oneUiDrawerStyle", base.oneUiDrawerStyle),
            oneUiBottomFinder = obj.optBoolean("oneUiBottomFinder", base.oneUiBottomFinder),
            oneUiFinderSuggestions = obj.optBoolean("oneUiFinderSuggestions", base.oneUiFinderSuggestions),
            oneUiDialogs = obj.optBoolean("oneUiDialogs", base.oneUiDialogs),
            oneUiCornerRadiusDp = obj.optDouble("oneUiCornerRadiusDp", base.oneUiCornerRadiusDp.toDouble()).toFloat().coerceIn(14f, 34f),
            oneUiMotionScale = obj.optDouble("oneUiMotionScale", base.oneUiMotionScale.toDouble()).toFloat().coerceIn(0.5f, 1.8f)
        )
    }
}
