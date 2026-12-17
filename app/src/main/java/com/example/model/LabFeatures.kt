package com.example.model

enum class LabCategory(val label: String) {
    HOME("Home & Grid"),
    DOCK("Dock & Search"),
    DRAWER("App Drawer"),
    ICONS("Icons & Badges"),
    FOLDERS("Folders & Popups"),
    ANIMATIONS("Animations"),
    GESTURES("Gestures"),
    WALLPAPER("Atmosphere"),
    HUD("Live HUD"),
    POWER("Power & Debug")
}

enum class LabFeature(
    val key: String,
    val category: LabCategory,
    val title: String,
    val subtitle: String
) {
    // 1. Home Workspace & Grid (10)
    HOME_HIDE_STATUS_BAR_SHADOW(
        "home_hide_shadow",
        LabCategory.HOME,
        "Shadowless workspace labels",
        "Remove drop shadow behind Home icon & folder text"
    ),
    HOME_BOLD_LABELS(
        "home_bold_labels",
        LabCategory.HOME,
        "Bold workspace labels",
        "Render Home icon and folder labels in SemiBold weight"
    ),
    HOME_TWO_LINE_LABELS(
        "home_two_line_labels",
        LabCategory.HOME,
        "Two-line workspace labels",
        "Wrap long app names onto 2 lines on workspace pages"
    ),
    HOME_HIDE_FOLDER_LABELS(
        "home_hide_folder_labels",
        LabCategory.HOME,
        "Hide closed folder titles",
        "Show clean icon-only folder badges on the Home grid"
    ),
    HOME_CAPS_LABELS(
        "home_caps_labels",
        LabCategory.HOME,
        "Uppercase Home labels",
        "Transform Home shortcut & folder titles to ALL CAPS"
    ),
    HOME_CELL_GLASS_TILES(
        "home_cell_glass_tiles",
        LabCategory.HOME,
        "Frosted workspace cell tiles",
        "Draw subtle rounded glass tiles behind Home grid shortcuts"
    ),
    HOME_GRID_GUIDE_DOTS(
        "home_grid_guide_dots",
        LabCategory.HOME,
        "Alignment grid dots",
        "Show subtle precision alignment dots across grid intersections"
    ),
    HOME_COMPACT_TOP_MARGIN(
        "home_compact_top_margin",
        LabCategory.HOME,
        "Compact top margin",
        "Pull At a Glance and grid layout closer to the status bar"
    ),
    HOME_HIDE_PAGE_INDICATOR(
        "home_hide_page_indicator",
        LabCategory.HOME,
        "Auto-hide page indicator",
        "Hide workspace page dots while resting on a page"
    ),
    HOME_PILL_PAGE_INDICATOR(
        "home_pill_page_indicator",
        LabCategory.HOME,
        "Capsule active page dot",
        "Expand the active workspace page indicator into a pill capsule"
    ),

    // 2. Dock & Search Bar (10)
    DOCK_HIDE_DIVIDER_GAP(
        "dock_tight_gap",
        LabCategory.DOCK,
        "Tighter dock vertical gap",
        "Compress vertical spacing around hotseat dock and search pill"
    ),
    DOCK_ELEVATED_SHADOW(
        "dock_elevated_shadow",
        LabCategory.DOCK,
        "Boosted dock pill shadow",
        "Raise elevation shadow depth on the Pixel search pill"
    ),
    DOCK_ACCENT_BORDER(
        "dock_accent_border",
        LabCategory.DOCK,
        "Accent search bar rim",
        "Outline dock search pill with Material You primary color"
    ),
    DOCK_DARK_SEARCH_PILL(
        "dock_dark_search_pill",
        LabCategory.DOCK,
        "Obsidian dark search pill",
        "Force high-contrast dark surface tint on the dock search bar"
    ),
    DOCK_PILL_SEARCH_COUNT(
        "dock_pill_search_count",
        LabCategory.DOCK,
        "App count in search hint",
        "Append live installed app count inside the dock search placeholder"
    ),
    DOCK_HIDE_IN_EDIT_MODE(
        "dock_hide_in_edit_mode",
        LabCategory.DOCK,
        "Hide search in edit mode",
        "Collapse dock search pill while arranging Home screen items"
    ),
    DOCK_SWAP_SEARCH_ABOVE_ICONS(
        "dock_swap_search_above",
        LabCategory.DOCK,
        "Search bar above dock icons",
        "Place dock search pill above the hotseat shortcut row in portrait"
    ),
    DOCK_DIM_UNFOCUSED_ICONS(
        "dock_dim_icons",
        LabCategory.DOCK,
        "Calm docked icon opacity",
        "Soften hotseat dock icons to 78% opacity when idle"
    ),
    DOCK_CENTER_SEARCH_TEXT(
        "dock_center_search_text",
        LabCategory.DOCK,
        "Centered search hint text",
        "Center-align the search placeholder inside the dock bar"
    ),
    DOCK_CAPSULE_BADGE_GLOW(
        "dock_capsule_glow",
        LabCategory.DOCK,
        "Glowing hotseat dock border",
        "Draw an accent outline rim around the hotseat dock row"
    ),

    // 3. App Drawer & Sorting (10)
    DRAWER_BOLD_LABELS(
        "drawer_bold_labels",
        LabCategory.DRAWER,
        "Bold drawer labels",
        "Use SemiBold font weight on all app drawer labels"
    ),
    DRAWER_TWO_LINE_LABELS(
        "drawer_two_line_labels",
        LabCategory.DRAWER,
        "Two-line drawer labels",
        "Allow app drawer names to wrap onto 2 lines"
    ),
    DRAWER_HIDE_SYSTEM_APPS(
        "drawer_hide_system_apps",
        LabCategory.DRAWER,
        "Hide system apps in drawer",
        "Show only user-installed packages inside the app drawer grid"
    ),
    DRAWER_USER_APPS_ONLY_SEARCH(
        "drawer_prefix_search",
        LabCategory.DRAWER,
        "Prefix-strict drawer search",
        "Filter search results only when app names start with query"
    ),
    DRAWER_SHOW_PACKAGE_SUBTITLE(
        "drawer_package_subtitle",
        LabCategory.DRAWER,
        "Show package ID subtitles",
        "Display compact package name beneath each drawer icon label"
    ),
    DRAWER_ROUNDED_APP_TILES(
        "drawer_rounded_tiles",
        LabCategory.DRAWER,
        "Rounded app card tiles",
        "Place soft translucent Material cards behind drawer items"
    ),
    DRAWER_HIDE_HANDLE_PILL(
        "drawer_hide_handle_pill",
        LabCategory.DRAWER,
        "Hide drawer handle pill",
        "Remove top drag pill indicator in the Quickstep app drawer"
    ),
    DRAWER_WIDE_SPACING(
        "drawer_wide_spacing",
        LabCategory.DRAWER,
        "Airy drawer grid spacing",
        "Increase vertical & horizontal gaps between app drawer icons"
    ),
    DRAWER_REVERSE_SORT(
        "drawer_reverse_sort",
        LabCategory.DRAWER,
        "Reverse drawer sort order",
        "Flip the active sort direction (Z–A / Least Used / Oldest)"
    ),
    DRAWER_FLOATING_SEARCH_SHADOW(
        "drawer_search_shadow",
        LabCategory.DRAWER,
        "Elevated drawer search pill",
        "Increase floating elevation shadow on the drawer search bar"
    ),

    // 4. Icons & Badges (10)
    ICON_GRAYSCALE_HOME(
        "icon_grayscale_home",
        LabCategory.ICONS,
        "Monochrome Home icons",
        "Desaturate Home screen & dock app icons to clean grayscale"
    ),
    ICON_GRAYSCALE_DRAWER(
        "icon_grayscale_drawer",
        LabCategory.ICONS,
        "Monochrome drawer icons",
        "Desaturate app drawer icons to clean grayscale"
    ),
    ICON_HIGH_CONTRAST_BORDER(
        "icon_white_rim",
        LabCategory.ICONS,
        "Crisp white icon rim",
        "Add 1dp luminous white border around every app badge"
    ),
    ICON_ACCENT_BORDER(
        "icon_accent_rim",
        LabCategory.ICONS,
        "Accent primary icon rim",
        "Outline app icon shapes using Material You primary color"
    ),
    ICON_EXTRA_LARGE(
        "icon_extra_large",
        LabCategory.ICONS,
        "Zoomed +12% icon scale",
        "Boost rendered icon badge sizes across Home and Drawer"
    ),
    ICON_COMPACT_MINI(
        "icon_compact_mini",
        LabCategory.ICONS,
        "Compact -12% icon scale",
        "Shrink rendered icon badge sizes across Home and Drawer"
    ),
    ICON_HIDE_DOT_BORDERS(
        "icon_borderless_dots",
        LabCategory.ICONS,
        "Borderless notification dots",
        "Remove surface cutout border around unread notification dots"
    ),
    ICON_ERROR_BADGE_DOTS(
        "icon_error_dots",
        LabCategory.ICONS,
        "Alert-red notification dots",
        "Use high-visibility Material error tone for unread dots"
    ),
    ICON_LARGE_DOTS(
        "icon_large_dots",
        LabCategory.ICONS,
        "Oversized notification dots",
        "Increase unread badge dot diameter from 10dp to 13dp"
    ),
    ICON_SUBTLE_TILT(
        "icon_subtle_tilt",
        LabCategory.ICONS,
        "Playful -2° icon tilt",
        "Apply a subtle 2-degree stylized tilt to app icon badges"
    ),

    // 5. Folders & Popups (10)
    FOLDER_CIRCULAR_BADGE(
        "folder_circle_badge",
        LabCategory.FOLDERS,
        "Always-round folder wells",
        "Force circular outer folder shape even with square app icons"
    ),
    FOLDER_SOLID_PREVIEW_BG(
        "folder_solid_preview",
        LabCategory.FOLDERS,
        "Primary-tinted folder well",
        "Fill closed folder wells with Material primaryContainer tint"
    ),
    FOLDER_BORDER_GLOW(
        "folder_border_glow",
        LabCategory.FOLDERS,
        "Accent open folder outline",
        "Highlight expanding inline mini-folder card with primary rim"
    ),
    FOLDER_SHOW_APP_COUNT(
        "folder_show_count",
        LabCategory.FOLDERS,
        "Item count in folder title",
        "Append child shortcut count next to expanded folder title"
    ),
    FOLDER_HIDE_CLOSE_TITLE(
        "folder_hide_title",
        LabCategory.FOLDERS,
        "Minimal headerless folder",
        "Hide expanded folder title row unless actively renaming"
    ),
    FOLDER_LARGER_POPUP_ICONS(
        "folder_large_popup_icons",
        LabCategory.FOLDERS,
        "Larger mini-folder icons",
        "Enlarge icons inside expanded mini-folders from 36dp to 42dp"
    ),
    FOLDER_DARK_POPUP_CARD(
        "folder_dark_popup",
        LabCategory.FOLDERS,
        "High-contrast inverse folder",
        "Render inline mini-folder card with inverse dark surface"
    ),
    FOLDER_BOLD_POPUP_LABELS(
        "folder_bold_labels",
        LabCategory.FOLDERS,
        "Bold mini-folder labels",
        "Use SemiBold font weight inside expanded folder grids"
    ),
    FOLDER_AUTO_ENTER_EDIT_EMPTY(
        "folder_four_cols",
        LabCategory.FOLDERS,
        "4-column wide mini-folder",
        "Use 4 compact columns when folder holds 5 or more apps"
    ),
    FOLDER_HIDE_MINI_BADGE_GRID(
        "folder_lead_preview",
        LabCategory.FOLDERS,
        "Lead icon folder preview",
        "Render the primary first app icon on closed folder badges"
    ),

    // 6. Animations & Physics (10)
    ANIM_SNAPPY_SPRINGS(
        "anim_snappy_springs",
        LabCategory.ANIMATIONS,
        "Snappy 720 stiffness springs",
        "Speed up app drawer and inline folder spring physics"
    ),
    ANIM_SLOW_CINEMATIC(
        "anim_slow_cinematic",
        LabCategory.ANIMATIONS,
        "Slow cinematic springs",
        "Use relaxed 240-stiffness motion on drawer & folder opens"
    ),
    ANIM_BOUNCY_DRAWER(
        "anim_bouncy_drawer",
        LabCategory.ANIMATIONS,
        "Playful bouncy drawer",
        "Reduce damping ratio for gentle spring overshoot on drawer open"
    ),
    ANIM_FADE_ONLY_DRAWER(
        "anim_fade_only_drawer",
        LabCategory.ANIMATIONS,
        "In-place drawer crossfade",
        "Open app drawer via clean opacity fade without vertical slide"
    ),
    ANIM_HOME_ROTATE_TILT(
        "anim_home_tilt",
        LabCategory.ANIMATIONS,
        "Workspace 3D drawer tilt",
        "Subtly tilt Home workspace canvas as the drawer rises"
    ),
    ANIM_SCALE_FOLDERS_FAST(
        "anim_fast_folders",
        LabCategory.ANIMATIONS,
        "Instant 900-stiffness folders",
        "Ultra-fast zero-bounce expansion for inline folder popups"
    ),
    ANIM_PULSE_EDIT_ICONS(
        "anim_edit_outlines",
        LabCategory.ANIMATIONS,
        "Edit mode slot highlights",
        "Draw primary outlines around shortcuts while editing layout"
    ),
    ANIM_DRAWER_DIM_BEHIND(
        "anim_drawer_dim",
        LabCategory.ANIMATIONS,
        "Deep scrim behind drawer",
        "Add extra dark scrim behind the open Quickstep app drawer"
    ),
    ANIM_SMOOTH_PAGE_FADE(
        "anim_page_fade",
        LabCategory.ANIMATIONS,
        "Fade workspace page swipes",
        "Smoothly fade Home workspace opacity when swiping pages"
    ),
    ANIM_DISABLE_WALLPAPER_CROSSFADE(
        "anim_instant_wallpaper",
        LabCategory.ANIMATIONS,
        "Instant wallpaper switch",
        "Disable 320ms crossfade transition between wallpapers"
    ),

    // 7. Gestures & Shortcuts (10)
    GESTURE_DISABLE_LONG_PRESS_HOME(
        "gesture_guard_menu",
        LabCategory.GESTURES,
        "Guard Home long-press menu",
        "Only allow blank-space Home menu popup while edit mode is on"
    ),
    GESTURE_LOCK_DRAWER_SWIPE_CLOSE(
        "gesture_lock_grid_close",
        LabCategory.GESTURES,
        "Lock grid swipe-down close",
        "Disable accidental drawer dismissal when scrolling grid top"
    ),
    GESTURE_DOUBLE_TAP_DRAWER(
        "gesture_dtap_close_drawer",
        LabCategory.GESTURES,
        "Double-tap drawer header",
        "Double-tap anywhere on the drawer header area to close"
    ),
    GESTURE_EXTRA_STRONG_HAPTIC(
        "gesture_folder_haptic",
        LabCategory.GESTURES,
        "Haptic pulse on folder open",
        "Trigger tactile confirmation vibration on folder expansion"
    ),
    GESTURE_TAP_SEARCH_OPENS_WEB(
        "gesture_ime_web_search",
        LabCategory.GESTURES,
        "IME Search opens web directly",
        "Keyboard Search submits directly to web search instead of 1st app"
    ),
    GESTURE_TAP_DOTS_SWITCH_PAGE(
        "gesture_tap_page_dots",
        LabCategory.GESTURES,
        "Clickable workspace page dots",
        "Tap any bottom page dot to animate directly to that page"
    ),
    GESTURE_AT_A_GLANCE_OPENS_SETTINGS(
        "gesture_glance_settings",
        LabCategory.GESTURES,
        "At a Glance opens Settings",
        "Tap At a Glance header to jump straight into Launcher Settings"
    ),
    GESTURE_AT_A_GLANCE_SHUFFLES_WALLPAPER(
        "gesture_g_shuffles_wall",
        LabCategory.GESTURES,
        "G logo cycles wallpapers",
        "Tap dock Google G logo to cycle built-in Pixel wallpapers"
    ),
    GESTURE_DRAWER_CLOSE_ON_SCROLL_UP(
        "gesture_drawer_footer",
        LabCategory.GESTURES,
        "Drawer bottom count footer",
        "Show live app total summary pill at the bottom of the drawer"
    ),
    GESTURE_PINCH_PROTECT_DRAG(
        "gesture_edit_only_drag",
        LabCategory.GESTURES,
        "Edit-mode-only icon drag",
        "Require active Home edit mode before dragging Home icons"
    ),

    // 8. Wallpaper & Atmosphere (10)
    WALL_NIGHT_OLED_OVERLAY(
        "wall_night_oled",
        LabCategory.WALLPAPER,
        "Deep AMOLED night veil",
        "Add extra +25% black dim scrim over active wallpaper"
    ),
    WALL_WARM_AMBER_TINT(
        "wall_warm_tint",
        LabCategory.WALLPAPER,
        "Warm tertiary ambient glaze",
        "Overlay a soft sunset Material tint wash above wallpaper"
    ),
    WALL_COOL_NIGHT_TINT(
        "wall_cool_tint",
        LabCategory.WALLPAPER,
        "Cool primary twilight glaze",
        "Overlay a subtle cobalt/twilight tint wash above wallpaper"
    ),
    WALL_MATTE_VIGNETTE(
        "wall_vignette",
        LabCategory.WALLPAPER,
        "Cinematic edge vignette",
        "Darken wallpaper edges smoothly with a radial gradient vignette"
    ),
    WALL_EXTRA_BLUR_28DP(
        "wall_extra_blur",
        LabCategory.WALLPAPER,
        "Extra +12dp frosted blur",
        "Boost ambient wallpaper RenderEffect blur on Home workspace"
    ),
    WALL_MONOCHROME_WALLPAPER(
        "wall_monochrome",
        LabCategory.WALLPAPER,
        "Black & White wallpaper",
        "Render built-in Pixel and custom wallpapers in monochrome"
    ),
    WALL_HIDE_DRAWER_BLUR(
        "wall_hide_drawer_blur",
        LabCategory.WALLPAPER,
        "Crisp unblurred drawer backdrop",
        "Skip background blur pass while app drawer is visible"
    ),
    WALL_STATIC_NO_ZOOM(
        "wall_static_crop",
        LabCategory.WALLPAPER,
        "Exact 1.0x wallpaper crop",
        "Disable extra 8% over-scan buffer when parallax zoom is off"
    ),
    WALL_DIM_HOTSEAT_BAND(
        "wall_dock_scrim",
        LabCategory.WALLPAPER,
        "Bottom dock contrast gradient",
        "Add subtle dark gradient behind dock and bottom labels"
    ),
    WALL_SUBTLE_TOP_STATUS_SCRIM(
        "wall_status_scrim",
        LabCategory.WALLPAPER,
        "Top status bar gradient",
        "Improve clock and At a Glance legibility with top edge scrim"
    ),

    // 9. At a Glance & Live HUD (10)
    HUD_SHOW_SECONDS_CLOCK(
        "hud_seconds_clock",
        LabCategory.HUD,
        "Live seconds ticker clock",
        "Display real-time HH:mm:ss clock in At a Glance header"
    ),
    HUD_SHOW_24H_FORMAT(
        "hud_24h_clock",
        LabCategory.HUD,
        "24-hour At a Glance time",
        "Show compact HH:mm 24h timestamp alongside the date"
    ),
    HUD_SHOW_DAY_PROGRESS(
        "hud_day_progress",
        LabCategory.HUD,
        "Day progress percentage",
        "Compute live percentage of current 24-hour day elapsed"
    ),
    HUD_SHOW_BATTERY_TEMP_VOLT(
        "hud_battery_temp",
        LabCategory.HUD,
        "Battery thermal sensor °C",
        "Read real BatteryManager °C temperature in At a Glance"
    ),
    HUD_CENTER_AT_A_GLANCE(
        "hud_center_glance",
        LabCategory.HUD,
        "Centered At a Glance header",
        "Center-align date, weather greeting, and telemetry line"
    ),
    HUD_PILL_AT_A_GLANCE(
        "hud_pill_glance",
        LabCategory.HUD,
        "Frosted pill At a Glance",
        "Wrap At a Glance inside a translucent Material 3 glass pill"
    ),
    HUD_SHOW_RAM_MONITOR_CHIP(
        "hud_ram_chip",
        LabCategory.HUD,
        "Live RAM usage HUD chip",
        "Display real ActivityManager available/total RAM on Home"
    ),
    HUD_SHOW_STORAGE_PILL(
        "hud_storage_chip",
        LabCategory.HUD,
        "Live storage free HUD chip",
        "Display real StatFs internal storage remaining GB on Home"
    ),
    HUD_SHOW_UPTIME_CHIP(
        "hud_page_chip",
        LabCategory.HUD,
        "Workspace page telemetry chip",
        "Show live current/total workspace page pill at top of Home"
    ),
    HUD_SHOW_FPS_HZ_BADGE(
        "hud_hz_chip",
        LabCategory.HUD,
        "Display refresh rate Hz chip",
        "Read live hardware Display.refreshRate Hz badge on Home"
    ),

    // 10. Power User & Diagnostics (10)
    POWER_HIDE_SETTINGS_WARNING(
        "power_hide_warning",
        LabCategory.POWER,
        "Dismiss v2.0 warning banner",
        "Hide the red unstable build alert card at top of Settings"
    ),
    POWER_HIDE_SETTINGS_SUBTITLES(
        "power_compact_settings",
        LabCategory.POWER,
        "Compact Settings Hub rows",
        "Hide descriptive subtitles on main Settings Hub categories"
    ),
    POWER_SETTINGS_SHOW_KEYS(
        "power_settings_telemetry",
        LabCategory.POWER,
        "Experimental flag count in footer",
        "Display build 90 & active experimental flag count in Settings footer"
    ),
    POWER_AUTO_CLOSE_FOLDER_AFTER_EDIT(
        "power_auto_close_folder",
        LabCategory.POWER,
        "Auto-close folder on remove",
        "Dismiss mini-folder popup automatically after removing an item"
    ),
    POWER_SNACKBAR_LAUNCH_TOAST(
        "power_launch_toast",
        LabCategory.POWER,
        "App launch snackbar feedback",
        "Show a compact snackbar readout whenever launching an app"
    ),
    POWER_SHOW_HIDDEN_COUNT_BADGE(
        "power_hidden_count_badge",
        LabCategory.POWER,
        "Hidden app count in drawer",
        "Show how many packages are hidden in the drawer footer"
    ),
    POWER_QUICK_SETTINGS_FAB(
        "power_quick_settings_fab",
        LabCategory.POWER,
        "Floating Settings shortcut orb",
        "Pin a compact circular Home Settings button above bottom-right"
    ),
    POWER_SHOW_INSTALL_YEAR(
        "power_drawer_breakdown",
        LabCategory.POWER,
        "User vs system app badge",
        "Display user/system app counts below drawer search bar"
    ),
    POWER_PREVENT_SCREEN_TIMEOUT(
        "power_keep_screen_on",
        LabCategory.POWER,
        "Keep screen awake on Home",
        "Hold Window keepScreenOn active while viewing Home workspace"
    ),
    POWER_EXPERT_CLEAR_ICON_CACHE(
        "power_hires_icon_cache",
        LabCategory.POWER,
        "256px hi-res icon bitmap cache",
        "Render cached app icons at 256px super-sampled resolution"
    )
}

fun LauncherSettings.hasFeature(feature: LabFeature): Boolean =
    feature.key in enabledFeatures
