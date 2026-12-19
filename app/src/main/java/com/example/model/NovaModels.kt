package com.example.model

import android.graphics.drawable.Drawable
import androidx.compose.runtime.Immutable
import com.example.ui.theme.NovaFontChoice

enum class ThemePreset(val title: String, val subtitle: String) {
    LIQUID_GLASS("iOS Liquid Glass", "Translucent sapphire frost & fluid depth"),
    COLOR_OS("ColorOS Inspired", "Crystal light refraction & soft geometry"),
    MINIMAL_VOID("Minimal Void", "Matte obsidian slate & crisp monochrome"),
    AMOLED_BLACK("AMOLED Black", "True #000000 OLED contrast & cyan glow"),
    CUSTOM("Custom Theme", "Your personalized palette & layout")
}

enum class ThemeMode(val title: String) {
    DARK("Dark"),
    LIGHT("Light"),
    AUTO("Auto")
}

enum class IconShape(val title: String) {
    SQUIRCLE("Squircle"),
    ROUNDED("Rounded"),
    CIRCLE("Circle"),
    TEARDROP("Teardrop"),
    HEXAGON("Hexagon")
}

enum class IconPackStyle(val title: String, val subtitle: String) {
    SYSTEM("Original", "Authentic app icons"),
    LIQUID_GLASS("Liquid Glass", "Frosted rim & sapphire glaze"),
    COLOR_OS("ColorOS Vivid", "High-contrast smooth tile frame"),
    VOID_MINIMAL("Minimal Void", "Desaturated architectural mono"),
    COLORFUL_MONO("Tinted Accent", "Adaptive accent color wash")
}

enum class WallpaperId(val title: String, val subtitle: String, val isBuiltInImage: Boolean) {
    LIQUID_GLASS("Liquid Glass", "Sapphire glass waves", true),
    COLOR_OS("ColorOS Fluid", "Refractive crystal ocean", true),
    VOID_MINIMAL("Minimal Void", "Matte obsidian arches", true),
    AMOLED("AMOLED Eclipse", "True black cyan arc", true),
    GRADIENT_AURORA("Aurora Mesh", "Animated cyan & indigo", false),
    GRADIENT_SUNSET("Amber Dusk", "Warm coral & violet", false),
    CUSTOM_URI("Custom Photo", "Imported from device", false)
}

enum class GestureAction(val title: String) {
    NONE("Disabled"),
    APP_DRAWER("Open App Drawer"),
    CONTROL_CENTER("Open Control Center"),
    NOTIFICATIONS("System Notifications"),
    SEARCH("Universal Search"),
    PERSONALIZATION("Personalization Studio"),
    LOCK_COMPANION("Lock Screen Companion"),
    VOLUME_PANEL("Custom Volume Panel"),
    SETTINGS("NOVA OS Settings")
}

enum class VolumeOrientation(val title: String) {
    VERTICAL("Vertical"),
    HORIZONTAL("Horizontal")
}

enum class ClockStyle(val title: String) {
    LARGE_IOS("Large Glass"),
    MINIMAL_VOID("Minimal Void"),
    COLOROS_SPLIT("ColorOS Split"),
    VERTICAL_STACK("Vertical Stack"),
    EDITORIAL("Editorial Serif")
}

enum class IslandPosition(val title: String) {
    TOP_CENTER("Center"),
    TOP_LEFT("Left"),
    TOP_RIGHT("Right")
}

enum class ControlTileId(val label: String) {
    WIFI("Wi-Fi"),
    BLUETOOTH("Bluetooth"),
    MOBILE_DATA("Mobile Data"),
    AIRPLANE("Airplane"),
    DND("Do Not Disturb"),
    FLASHLIGHT("Flashlight"),
    SCREEN_RECORD("Screen Record"),
    SCREENSHOT("Screenshot"),
    ROTATION_LOCK("Rotation Lock"),
    DARK_MODE("Dark Mode"),
    BATTERY_SAVER("Battery Saver"),
    INTERNET("Internet Panel"),
    ALARM("Alarm"),
    SETTINGS("Settings")
}

enum class WidgetType(val title: String, val description: String) {
    WEATHER("Weather & Date", "Ambient sky condition & day"),
    CLOCK("Digital Clock", "Live time & weekday"),
    BATTERY("Battery Meter", "Live level, plug & temp"),
    CALENDAR("Calendar Day", "Compact agenda date card"),
    MUSIC("Music Control", "Active track & playback"),
    QUICK_ACTIONS("Quick Launch", "Control Center & Studio")
}

enum class SearchProvider(val title: String, val searchUrlPrefix: String?) {
    APPS_ONLY("Apps Only", null),
    GOOGLE("Google", "https://www.google.com/search?q="),
    DUCKDUCKGO("DuckDuckGo", "https://duckduckgo.com/?q="),
    BRAVE("Brave Search", "https://search.brave.com/search?q=")
}

enum class RefreshTarget(val fps: Int, val label: String, val note: String) {
    FPS_60(60, "60 FPS", "Maximum battery conservation"),
    FPS_90(90, "90 FPS", "Balanced smoothness"),
    FPS_120(120, "120 FPS", "Flagship ProMotion / LTPO pace"),
    FPS_144(144, "144 FPS", "High-refresh gaming panels"),
    FPS_165(165, "165 FPS", "Ultra-fast display target"),
    FPS_240(240, "240 FPS", "Competitive frame target"),
    FPS_260_EXP(260, "260 FPS (Exp.)", "Experimental software target — capped by hardware display Hz")
}

enum class SettingsCategory(val title: String, val subtitle: String) {
    HOME_SCREEN("Home Screen", "Grid, dock, labels & pages"),
    LOCK_WALLPAPER("Lock Screen & Wallpaper", "Clock styles, widgets & backdrops"),
    CONTROL_CENTER("Control Center", "Tiles, blur, radius & gestures"),
    VOLUME_PANEL("Volume Panel", "Orientation, channels & glass"),
    DYNAMIC_ISLAND("Dynamic Island", "Position, size & live alerts"),
    ICONS_THEMES("Icons & Themes", "Presets, shapes, packs & fonts"),
    WIDGETS("Widgets", "Enabled cards & translucency"),
    GESTURES_ANIMATIONS("Gestures & Animations", "Swipes, springs & speed"),
    DISPLAY_PERFORMANCE("Display & Performance", "FPS target, Hz monitor & RAM"),
    APP_DRAWER("App Drawer", "Layout, categories & sorting"),
    NOTIFICATIONS("Notifications", "Badges & listener access"),
    PRIVACY("Privacy", "Hidden apps vault & local data"),
    BACKUP_RESTORE("Backup & Restore", "Export, import & category reset"),
    ABOUT("About NOVA OS", "Default launcher & Android limits")
}

enum class ActiveOverlay {
    NONE,
    APP_DRAWER,
    CONTROL_CENTER,
    VOLUME_PANEL,
    LOCK_COMPANION,
    PERSONALIZATION_STUDIO,
    THEME_STORE,
    SETTINGS
}

enum class AppCategory(val title: String) {
    SOCIAL("Social"),
    MEDIA("Media & Photo"),
    PRODUCTIVITY("Productivity"),
    TOOLS("System & Tools"),
    GAMES("Games"),
    NOVA("NOVA OS")
}

enum class NovaToolId(val packageKey: String, val defaultLabel: String) {
    STUDIO("nova.tool.studio", "Studio"),
    SETTINGS("nova.tool.settings", "Settings"),
    LOCK_COMPANION("nova.tool.lock", "Lock View"),
    CONTROL_CENTER("nova.tool.control", "Control"),
    VOLUME_PANEL("nova.tool.volume", "Volume"),
    THEME_STORE("nova.tool.themes", "Themes")
}

@Immutable
data class InstalledApp(
    val packageName: String,
    val activityName: String,
    val label: String,
    val category: AppCategory,
    val iconDrawable: Drawable? = null,
    val isSystemApp: Boolean = false,
    val novaToolId: NovaToolId? = null,
    val installTimeMs: Long = 0L
)

@Immutable
data class AppFolder(
    val id: String,
    val name: String,
    val packageNames: List<String>
)

@Immutable
data class SavedPresetSlot(
    val id: String,
    val name: String,
    val accentHex: Long,
    val preset: ThemePreset,
    val fontChoice: NovaFontChoice,
    val iconShape: IconShape,
    val wallpaperId: WallpaperId,
    val clockStyle: ClockStyle,
    val glassAlpha: Float
)

@Immutable
data class NovaNotification(
    val key: String,
    val packageName: String,
    val appName: String,
    val title: String,
    val text: String,
    val postTime: Long
)

@Immutable
data class SystemStatus(
    val batteryPercent: Int = 86,
    val isCharging: Boolean = false,
    val chargingType: String = "Battery",
    val batteryTempC: Float = 29.4f,
    val wifiEnabled: Boolean = false,
    val wifiLabel: String = "Wi-Fi",
    val bluetoothEnabled: Boolean = false,
    val airplaneMode: Boolean = false,
    val dndEnabled: Boolean = false,
    val isTorchOn: Boolean = false,
    val rotationLocked: Boolean = false,
    val screenBrightness: Float = 0.65f,
    val mediaVolume: Int = 7,
    val mediaMaxVolume: Int = 15,
    val ringVolume: Int = 5,
    val ringMaxVolume: Int = 7,
    val notificationVolume: Int = 4,
    val notificationMaxVolume: Int = 7,
    val alarmVolume: Int = 6,
    val alarmMaxVolume: Int = 7,
    val displayRefreshRateHz: Float = 60f,
    val supportedRefreshRates: List<Float> = listOf(60f),
    val memoryUsedMb: Long = 0L,
    val memoryTotalMb: Long = 0L,
    val isDefaultLauncher: Boolean = false,
    val hasWriteSettings: Boolean = false,
    val hasDndAccess: Boolean = false,
    val hasNotificationAccess: Boolean = false,
    val mediaTitle: String = "",
    val mediaArtist: String = "",
    val mediaIsPlaying: Boolean = false
)

@Immutable
data class NovaSettings(
    // Theme & Personalization
    val activePreset: ThemePreset = ThemePreset.LIQUID_GLASS,
    val themeMode: ThemeMode = ThemeMode.DARK,
    val amoledMode: Boolean = false,
    val useDynamicColor: Boolean = false,
    val accentHex: Long = 0xFF38BDF8,
    val fontChoice: NovaFontChoice = NovaFontChoice.INTER,
    val glassBlurDp: Float = 22f,
    val glassTransparency: Float = 0.72f,
    val cornerRadiusDp: Float = 24f,
    val notificationBadgesEnabled: Boolean = true,

    // Wallpaper
    val homeWallpaper: WallpaperId = WallpaperId.LIQUID_GLASS,
    val lockWallpaper: WallpaperId = WallpaperId.COLOR_OS,
    val customHomeWallpaperPath: String? = null,
    val customLockWallpaperPath: String? = null,
    val wallpaperBlurDp: Float = 0f,
    val wallpaperDim: Float = 0.14f,
    val autoRotateWallpaper: Boolean = false,
    val liveWallpaperEffect: Boolean = true,

    // Home Screen
    val gridColumns: Int = 4,
    val gridRows: Int = 5,
    val pageCount: Int = 2,
    val iconSizeDp: Float = 58f,
    val showIconLabels: Boolean = true,
    val labelSizeSp: Float = 11.5f,
    val showSearchBar: Boolean = true,
    val searchProvider: SearchProvider = SearchProvider.APPS_ONLY,
    val showDock: Boolean = true,
    val dockBackgroundAlpha: Float = 0.65f,
    val dockIconCount: Int = 4,
    val dockPackages: List<String> = listOf(
        NovaToolId.STUDIO.packageKey,
        NovaToolId.CONTROL_CENTER.packageKey,
        NovaToolId.LOCK_COMPANION.packageKey,
        NovaToolId.SETTINGS.packageKey
    ),
    val iconShape: IconShape = IconShape.SQUIRCLE,
    val iconPackStyle: IconPackStyle = IconPackStyle.LIQUID_GLASS,
    val iconMaskingEnabled: Boolean = true,
    val customIconPackPackage: String? = null,
    val customLabels: Map<String, String> = emptyMap(),
    val customIconPaths: Map<String, String> = emptyMap(),
    val hiddenPackages: Set<String> = emptySet(),
    val favoritePackages: Set<String> = emptySet(),
    val folders: List<AppFolder> = listOf(
        AppFolder(
            id = "folder_nova_suite",
            name = "NOVA Suite",
            packageNames = listOf(
                NovaToolId.STUDIO.packageKey,
                NovaToolId.THEME_STORE.packageKey,
                NovaToolId.LOCK_COMPANION.packageKey,
                NovaToolId.VOLUME_PANEL.packageKey
            )
        )
    ),

    // Widgets
    val enabledWidgets: List<WidgetType> = listOf(WidgetType.CLOCK, WidgetType.WEATHER, WidgetType.BATTERY),
    val widgetTransparency: Float = 0.62f,
    val widgetBlurEnabled: Boolean = true,

    // App Drawer
    val drawerCategoryView: Boolean = true,
    val drawerColumns: Int = 4,
    val drawerShowRecent: Boolean = true,
    val drawerShowFavorites: Boolean = true,
    val drawerSortAscending: Boolean = true,

    // Control Center
    val controlCenterEnabled: Boolean = true,
    val controlCenterBlurDp: Float = 26f,
    val controlCenterAlpha: Float = 0.78f,
    val controlCenterCornerDp: Float = 28f,
    val controlCenterTileSizeDp: Float = 66f,
    val controlCenterLightOverride: Boolean? = null,
    val controlCenterAccentHex: Long = 0xFF38BDF8,
    val controlCenterTileOrder: List<ControlTileId> = listOf(
        ControlTileId.FLASHLIGHT,
        ControlTileId.DND,
        ControlTileId.ROTATION_LOCK,
        ControlTileId.DARK_MODE,
        ControlTileId.BATTERY_SAVER,
        ControlTileId.SCREEN_RECORD,
        ControlTileId.SCREENSHOT,
        ControlTileId.INTERNET,
        ControlTileId.ALARM,
        ControlTileId.SETTINGS
    ),

    // Volume Panel
    val volumePanelEnabled: Boolean = true,
    val volumeOrientation: VolumeOrientation = VolumeOrientation.VERTICAL,
    val volumePanelSize: Float = 1.0f,
    val volumePanelAlpha: Float = 0.80f,
    val volumeAccentHex: Long = 0xFF38BDF8,
    val volumeAnimationSpeed: Float = 1.0f,
    val showMediaVolume: Boolean = true,
    val showRingVolume: Boolean = true,
    val showNotificationVolume: Boolean = true,
    val showAlarmVolume: Boolean = true,
    val volumeHapticsEnabled: Boolean = true,

    // Dynamic Island
    val dynamicIslandEnabled: Boolean = true,
    val islandPosition: IslandPosition = IslandPosition.TOP_CENTER,
    val islandScale: Float = 1.0f,
    val islandAccentHex: Long = 0xFF38BDF8,
    val islandColorHex: Long = 0xFF0A0D14,
    val islandShowBattery: Boolean = true,
    val islandShowMedia: Boolean = true,
    val islandShowTimer: Boolean = true,
    val islandShowNotifications: Boolean = true,

    // Lock Screen Companion
    val lockClockStyle: ClockStyle = ClockStyle.LARGE_IOS,
    val lockClockFont: NovaFontChoice = NovaFontChoice.INTER,
    val lockClockSizeSp: Float = 74f,
    val lockClockColorHex: Long = 0xFFFFFFFF,
    val lockClockGradient: Boolean = true,
    val lockClockOffsetY: Float = 0.0f,
    val lockDateStyleCompact: Boolean = false,
    val lockCustomText: String = "NOVA OS • Liquid Glass",
    val lockShowWeather: Boolean = true,
    val lockShowBattery: Boolean = true,
    val lockShowCalendar: Boolean = true,
    val lockShowMusic: Boolean = true,
    val lockShowNotifications: Boolean = true,
    val lockWallpaperBlurDp: Float = 0f,
    val lockWallpaperBrightness: Float = 0.88f,
    val lockAmoledBlack: Boolean = false,
    val lockParticlesEnabled: Boolean = true,
    val lockChargingAnimation: Boolean = true,
    val lockAodPreview: Boolean = false,
    val lockLeftShortcut: String = "FLASHLIGHT",
    val lockRightShortcut: String = "CAMERA",

    // Gestures & Animations
    val swipeUpAction: GestureAction = GestureAction.APP_DRAWER,
    val swipeDownAction: GestureAction = GestureAction.CONTROL_CENTER,
    val doubleTapAction: GestureAction = GestureAction.LOCK_COMPANION,
    val twoFingerSwipeAction: GestureAction = GestureAction.VOLUME_PANEL,
    val pinchAction: GestureAction = GestureAction.PERSONALIZATION,
    val longPressEditEnabled: Boolean = true,
    val animationsDisabled: Boolean = false,
    val animationSpeed: Float = 1.0f,
    val homeAnimSpeed: Float = 1.0f,
    val appOpenAnimSpeed: Float = 1.0f,
    val folderAnimSpeed: Float = 1.0f,
    val dockAnimSpeed: Float = 1.0f,
    val controlAnimSpeed: Float = 1.0f,
    val widgetAnimSpeed: Float = 1.0f,
    val lockAnimSpeed: Float = 1.0f,

    // Display & Performance
    val refreshTarget: RefreshTarget = RefreshTarget.FPS_120,
    val batterySavingAnimations: Boolean = false,
    val lowMemoryMode: Boolean = false,
    val hardwareAccelerationEnabled: Boolean = true,
    val showPerformanceMonitor: Boolean = false,

    // Accessibility & Haptics
    val hapticsEnabled: Boolean = true,
    val reduceTransparency: Boolean = false,
    val highContrastLabels: Boolean = false,

    // Privacy
    val requireVaultToggle: Boolean = true,

    // Saved custom configurations
    val savedPresets: List<SavedPresetSlot> = emptyList()
)
