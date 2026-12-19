package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppFolder
import com.example.model.ClockStyle
import com.example.model.ControlTileId
import com.example.model.GestureAction
import com.example.model.IconPackStyle
import com.example.model.IconShape
import com.example.model.IslandPosition
import com.example.model.NovaSettings
import com.example.model.RefreshTarget
import com.example.model.SavedPresetSlot
import com.example.model.SearchProvider
import com.example.model.SettingsCategory
import com.example.model.ThemeMode
import com.example.model.ThemePreset
import com.example.model.VolumeOrientation
import com.example.model.WallpaperId
import com.example.model.WidgetType
import com.example.ui.theme.NovaFontChoice
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

private val Context.novaDataStore by preferencesDataStore(name = "nova_os_prefs")

class NovaPreferencesRepository(private val context: Context) {

    private val settingsKey = stringPreferencesKey("nova_settings_json_v1")

    val settingsFlow: Flow<NovaSettings> = context.novaDataStore.data.map { prefs ->
        val raw = prefs[settingsKey]
        if (raw.isNullOrBlank()) {
            NovaSettings()
        } else {
            runCatching { decodeSettings(raw) }.getOrElse { NovaSettings() }
        }
    }

    suspend fun saveSettings(settings: NovaSettings) {
        context.novaDataStore.edit { prefs ->
            prefs[settingsKey] = encodeSettings(settings)
        }
    }

    fun exportBackupJson(settings: NovaSettings): String = encodeSettings(settings)

    suspend fun importBackupJson(rawJson: String): Result<NovaSettings> = withContext(Dispatchers.Default) {
        runCatching {
            val trimmed = rawJson.trim()
            require(trimmed.startsWith("{") && trimmed.endsWith("}")) { "Invalid JSON backup format." }
            val parsed = decodeSettings(trimmed)
            saveSettings(parsed)
            parsed
        }
    }

    suspend fun copyPickedImageToInternal(uri: Uri, targetName: String): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val folder = File(context.filesDir, "nova_assets").apply { mkdirs() }
            val dest = File(folder, targetName)
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(dest).use { output ->
                    input.copyTo(output)
                }
            } ?: error("Could not read selected image.")
            dest.absolutePath
        }
    }

    suspend fun extractDominantAccentFromDrawable(@DrawableRes resId: Int): Long = withContext(Dispatchers.Default) {
        runCatching {
            val opts = BitmapFactory.Options().apply { inSampleSize = 8 }
            val bmp = BitmapFactory.decodeResource(context.resources, resId, opts) ?: return@runCatching 0xFF38BDF8
            sampleVibrantAccent(bmp).also { bmp.recycle() }
        }.getOrDefault(0xFF38BDF8)
    }

    suspend fun extractDominantAccentFromPath(path: String): Long = withContext(Dispatchers.Default) {
        runCatching {
            val opts = BitmapFactory.Options().apply { inSampleSize = 8 }
            val bmp = BitmapFactory.decodeFile(path, opts) ?: return@runCatching 0xFF38BDF8
            sampleVibrantAccent(bmp).also { bmp.recycle() }
        }.getOrDefault(0xFF38BDF8)
    }

    private fun sampleVibrantAccent(bitmap: Bitmap): Long {
        val hsv = FloatArray(3)
        var bestColor = 0xFF38BDF8L
        var bestScore = -1f
        val stepX = (bitmap.width / 16).coerceAtLeast(1)
        val stepY = (bitmap.height / 16).coerceAtLeast(1)
        for (x in 0 until bitmap.width step stepX) {
            for (y in 0 until bitmap.height step stepY) {
                val px = bitmap.getPixel(x, y)
                Color.colorToHSV(px, hsv)
                val sat = hsv[1]
                val valB = hsv[2]
                // Prefer luminous saturated tones that read clearly on glass surfaces
                if (valB > 0.35f && sat > 0.25f) {
                    val score = sat * 0.7f + valB * 0.3f
                    if (score > bestScore) {
                        bestScore = score
                        bestColor = Color.HSVToColor(floatArrayOf(hsv[0], sat.coerceIn(0.45f, 0.85f), valB.coerceIn(0.75f, 0.96f))).toLong() and 0xFFFFFFFFL
                    }
                }
            }
        }
        return bestColor
    }

    companion object {
        fun applyPreset(current: NovaSettings, preset: ThemePreset): NovaSettings = when (preset) {
            ThemePreset.LIQUID_GLASS -> current.copy(
                activePreset = preset,
                themeMode = ThemeMode.DARK,
                amoledMode = false,
                useDynamicColor = false,
                accentHex = 0xFF38BDF8,
                fontChoice = NovaFontChoice.INTER,
                iconShape = IconShape.SQUIRCLE,
                iconPackStyle = IconPackStyle.LIQUID_GLASS,
                homeWallpaper = WallpaperId.LIQUID_GLASS,
                lockWallpaper = WallpaperId.LIQUID_GLASS,
                glassBlurDp = 24f,
                glassTransparency = 0.72f,
                cornerRadiusDp = 26f,
                lockClockStyle = ClockStyle.LARGE_IOS,
                lockClockFont = NovaFontChoice.INTER,
                lockClockGradient = true,
                lockAmoledBlack = false,
                controlCenterAccentHex = 0xFF38BDF8,
                volumeAccentHex = 0xFF38BDF8,
                islandAccentHex = 0xFF38BDF8
            )
            ThemePreset.COLOR_OS -> current.copy(
                activePreset = preset,
                themeMode = ThemeMode.LIGHT,
                amoledMode = false,
                useDynamicColor = false,
                accentHex = 0xFF3B82F6,
                fontChoice = NovaFontChoice.PLUS_JAKARTA,
                iconShape = IconShape.ROUNDED,
                iconPackStyle = IconPackStyle.COLOR_OS,
                homeWallpaper = WallpaperId.COLOR_OS,
                lockWallpaper = WallpaperId.COLOR_OS,
                glassBlurDp = 20f,
                glassTransparency = 0.78f,
                cornerRadiusDp = 24f,
                lockClockStyle = ClockStyle.COLOROS_SPLIT,
                lockClockFont = NovaFontChoice.PLUS_JAKARTA,
                lockClockGradient = true,
                lockAmoledBlack = false,
                controlCenterAccentHex = 0xFF3B82F6,
                volumeAccentHex = 0xFF3B82F6,
                islandAccentHex = 0xFF60A5FA
            )
            ThemePreset.MINIMAL_VOID -> current.copy(
                activePreset = preset,
                themeMode = ThemeMode.DARK,
                amoledMode = false,
                useDynamicColor = false,
                accentHex = 0xFFE2E8F0,
                fontChoice = NovaFontChoice.SPACE_GROTESK,
                iconShape = IconShape.CIRCLE,
                iconPackStyle = IconPackStyle.VOID_MINIMAL,
                homeWallpaper = WallpaperId.VOID_MINIMAL,
                lockWallpaper = WallpaperId.VOID_MINIMAL,
                glassBlurDp = 16f,
                glassTransparency = 0.80f,
                cornerRadiusDp = 20f,
                lockClockStyle = ClockStyle.MINIMAL_VOID,
                lockClockFont = NovaFontChoice.SPACE_GROTESK,
                lockClockGradient = false,
                lockAmoledBlack = false,
                controlCenterAccentHex = 0xFFE2E8F0,
                volumeAccentHex = 0xFFE2E8F0,
                islandAccentHex = 0xFFE2E8F0
            )
            ThemePreset.AMOLED_BLACK -> current.copy(
                activePreset = preset,
                themeMode = ThemeMode.DARK,
                amoledMode = true,
                useDynamicColor = false,
                accentHex = 0xFF22D3EE,
                fontChoice = NovaFontChoice.JETBRAINS_MONO,
                iconShape = IconShape.SQUIRCLE,
                iconPackStyle = IconPackStyle.COLORFUL_MONO,
                homeWallpaper = WallpaperId.AMOLED,
                lockWallpaper = WallpaperId.AMOLED,
                glassBlurDp = 14f,
                glassTransparency = 0.88f,
                cornerRadiusDp = 22f,
                lockClockStyle = ClockStyle.VERTICAL_STACK,
                lockClockFont = NovaFontChoice.SPACE_GROTESK,
                lockClockGradient = true,
                lockAmoledBlack = true,
                controlCenterAccentHex = 0xFF22D3EE,
                volumeAccentHex = 0xFF22D3EE,
                islandAccentHex = 0xFF22D3EE
            )
            ThemePreset.CUSTOM -> current.copy(activePreset = ThemePreset.CUSTOM)
        }

        fun resetCategory(current: NovaSettings, category: SettingsCategory): NovaSettings {
            val d = NovaSettings()
            return when (category) {
                SettingsCategory.HOME_SCREEN -> current.copy(
                    gridColumns = d.gridColumns, gridRows = d.gridRows, pageCount = d.pageCount,
                    iconSizeDp = d.iconSizeDp, showIconLabels = d.showIconLabels, labelSizeSp = d.labelSizeSp,
                    showSearchBar = d.showSearchBar, searchProvider = d.searchProvider,
                    showDock = d.showDock, dockBackgroundAlpha = d.dockBackgroundAlpha,
                    dockIconCount = d.dockIconCount
                )
                SettingsCategory.LOCK_WALLPAPER -> current.copy(
                    homeWallpaper = d.homeWallpaper, lockWallpaper = d.lockWallpaper,
                    wallpaperBlurDp = d.wallpaperBlurDp, wallpaperDim = d.wallpaperDim,
                    autoRotateWallpaper = d.autoRotateWallpaper, liveWallpaperEffect = d.liveWallpaperEffect,
                    lockClockStyle = d.lockClockStyle, lockClockFont = d.lockClockFont,
                    lockClockSizeSp = d.lockClockSizeSp, lockClockColorHex = d.lockClockColorHex,
                    lockClockGradient = d.lockClockGradient, lockClockOffsetY = d.lockClockOffsetY,
                    lockDateStyleCompact = d.lockDateStyleCompact, lockCustomText = d.lockCustomText,
                    lockShowWeather = d.lockShowWeather, lockShowBattery = d.lockShowBattery,
                    lockShowCalendar = d.lockShowCalendar, lockShowMusic = d.lockShowMusic,
                    lockShowNotifications = d.lockShowNotifications, lockWallpaperBlurDp = d.lockWallpaperBlurDp,
                    lockWallpaperBrightness = d.lockWallpaperBrightness, lockAmoledBlack = d.lockAmoledBlack,
                    lockParticlesEnabled = d.lockParticlesEnabled, lockChargingAnimation = d.lockChargingAnimation,
                    lockAodPreview = d.lockAodPreview, lockLeftShortcut = d.lockLeftShortcut,
                    lockRightShortcut = d.lockRightShortcut
                )
                SettingsCategory.CONTROL_CENTER -> current.copy(
                    controlCenterEnabled = d.controlCenterEnabled, controlCenterBlurDp = d.controlCenterBlurDp,
                    controlCenterAlpha = d.controlCenterAlpha, controlCenterCornerDp = d.controlCenterCornerDp,
                    controlCenterTileSizeDp = d.controlCenterTileSizeDp, controlCenterLightOverride = d.controlCenterLightOverride,
                    controlCenterAccentHex = d.controlCenterAccentHex, controlCenterTileOrder = d.controlCenterTileOrder
                )
                SettingsCategory.VOLUME_PANEL -> current.copy(
                    volumePanelEnabled = d.volumePanelEnabled, volumeOrientation = d.volumeOrientation,
                    volumePanelSize = d.volumePanelSize, volumePanelAlpha = d.volumePanelAlpha,
                    volumeAccentHex = d.volumeAccentHex, volumeAnimationSpeed = d.volumeAnimationSpeed,
                    showMediaVolume = d.showMediaVolume, showRingVolume = d.showRingVolume,
                    showNotificationVolume = d.showNotificationVolume, showAlarmVolume = d.showAlarmVolume,
                    volumeHapticsEnabled = d.volumeHapticsEnabled
                )
                SettingsCategory.DYNAMIC_ISLAND -> current.copy(
                    dynamicIslandEnabled = d.dynamicIslandEnabled, islandPosition = d.islandPosition,
                    islandScale = d.islandScale, islandAccentHex = d.islandAccentHex,
                    islandColorHex = d.islandColorHex, islandShowBattery = d.islandShowBattery,
                    islandShowMedia = d.islandShowMedia, islandShowTimer = d.islandShowTimer,
                    islandShowNotifications = d.islandShowNotifications
                )
                SettingsCategory.ICONS_THEMES -> current.copy(
                    activePreset = d.activePreset, themeMode = d.themeMode, amoledMode = d.amoledMode,
                    useDynamicColor = d.useDynamicColor, accentHex = d.accentHex, fontChoice = d.fontChoice,
                    iconShape = d.iconShape, iconPackStyle = d.iconPackStyle, iconMaskingEnabled = d.iconMaskingEnabled,
                    glassBlurDp = d.glassBlurDp, glassTransparency = d.glassTransparency,
                    cornerRadiusDp = d.cornerRadiusDp
                )
                SettingsCategory.WIDGETS -> current.copy(
                    enabledWidgets = d.enabledWidgets, widgetTransparency = d.widgetTransparency,
                    widgetBlurEnabled = d.widgetBlurEnabled
                )
                SettingsCategory.GESTURES_ANIMATIONS -> current.copy(
                    swipeUpAction = d.swipeUpAction, swipeDownAction = d.swipeDownAction,
                    doubleTapAction = d.doubleTapAction, twoFingerSwipeAction = d.twoFingerSwipeAction,
                    pinchAction = d.pinchAction, longPressEditEnabled = d.longPressEditEnabled,
                    animationsDisabled = d.animationsDisabled, animationSpeed = d.animationSpeed,
                    homeAnimSpeed = d.homeAnimSpeed, appOpenAnimSpeed = d.appOpenAnimSpeed,
                    folderAnimSpeed = d.folderAnimSpeed, dockAnimSpeed = d.dockAnimSpeed,
                    controlAnimSpeed = d.controlAnimSpeed, widgetAnimSpeed = d.widgetAnimSpeed,
                    lockAnimSpeed = d.lockAnimSpeed
                )
                SettingsCategory.DISPLAY_PERFORMANCE -> current.copy(
                    refreshTarget = d.refreshTarget, batterySavingAnimations = d.batterySavingAnimations,
                    lowMemoryMode = d.lowMemoryMode, hardwareAccelerationEnabled = d.hardwareAccelerationEnabled,
                    showPerformanceMonitor = d.showPerformanceMonitor, hapticsEnabled = d.hapticsEnabled,
                    reduceTransparency = d.reduceTransparency, highContrastLabels = d.highContrastLabels
                )
                SettingsCategory.APP_DRAWER -> current.copy(
                    drawerCategoryView = d.drawerCategoryView, drawerColumns = d.drawerColumns,
                    drawerShowRecent = d.drawerShowRecent, drawerShowFavorites = d.drawerShowFavorites,
                    drawerSortAscending = d.drawerSortAscending
                )
                SettingsCategory.NOTIFICATIONS -> current.copy(
                    notificationBadgesEnabled = d.notificationBadgesEnabled,
                    islandShowNotifications = d.islandShowNotifications,
                    lockShowNotifications = d.lockShowNotifications
                )
                SettingsCategory.PRIVACY -> current.copy(
                    hiddenPackages = emptySet(), requireVaultToggle = d.requireVaultToggle
                )
                SettingsCategory.BACKUP_RESTORE, SettingsCategory.ABOUT -> d
            }
        }
    }

    private fun encodeSettings(s: NovaSettings): String {
        val o = JSONObject()
        o.put("schemaVersion", 1)
        o.put("activePreset", s.activePreset.name)
        o.put("themeMode", s.themeMode.name)
        o.put("amoledMode", s.amoledMode)
        o.put("useDynamicColor", s.useDynamicColor)
        o.put("accentHex", s.accentHex)
        o.put("fontChoice", s.fontChoice.name)
        o.put("glassBlurDp", s.glassBlurDp.toDouble())
        o.put("glassTransparency", s.glassTransparency.toDouble())
        o.put("cornerRadiusDp", s.cornerRadiusDp.toDouble())
        o.put("notificationBadgesEnabled", s.notificationBadgesEnabled)

        o.put("homeWallpaper", s.homeWallpaper.name)
        o.put("lockWallpaper", s.lockWallpaper.name)
        s.customHomeWallpaperPath?.let { o.put("customHomeWallpaperPath", it) }
        s.customLockWallpaperPath?.let { o.put("customLockWallpaperPath", it) }
        o.put("wallpaperBlurDp", s.wallpaperBlurDp.toDouble())
        o.put("wallpaperDim", s.wallpaperDim.toDouble())
        o.put("autoRotateWallpaper", s.autoRotateWallpaper)
        o.put("liveWallpaperEffect", s.liveWallpaperEffect)

        o.put("gridColumns", s.gridColumns)
        o.put("gridRows", s.gridRows)
        o.put("pageCount", s.pageCount)
        o.put("iconSizeDp", s.iconSizeDp.toDouble())
        o.put("showIconLabels", s.showIconLabels)
        o.put("labelSizeSp", s.labelSizeSp.toDouble())
        o.put("showSearchBar", s.showSearchBar)
        o.put("searchProvider", s.searchProvider.name)
        o.put("showDock", s.showDock)
        o.put("dockBackgroundAlpha", s.dockBackgroundAlpha.toDouble())
        o.put("dockIconCount", s.dockIconCount)
        o.put("dockPackages", JSONArray(s.dockPackages))
        o.put("iconShape", s.iconShape.name)
        o.put("iconPackStyle", s.iconPackStyle.name)
        o.put("iconMaskingEnabled", s.iconMaskingEnabled)
        s.customIconPackPackage?.let { o.put("customIconPackPackage", it) }
        o.put("customLabels", JSONObject(s.customLabels))
        o.put("customIconPaths", JSONObject(s.customIconPaths))
        o.put("hiddenPackages", JSONArray(s.hiddenPackages.toList()))
        o.put("favoritePackages", JSONArray(s.favoritePackages.toList()))

        val foldersArr = JSONArray()
        s.folders.forEach { f ->
            foldersArr.put(
                JSONObject()
                    .put("id", f.id)
                    .put("name", f.name)
                    .put("packageNames", JSONArray(f.packageNames))
            )
        }
        o.put("folders", foldersArr)

        o.put("enabledWidgets", JSONArray(s.enabledWidgets.map { it.name }))
        o.put("widgetTransparency", s.widgetTransparency.toDouble())
        o.put("widgetBlurEnabled", s.widgetBlurEnabled)

        o.put("drawerCategoryView", s.drawerCategoryView)
        o.put("drawerColumns", s.drawerColumns)
        o.put("drawerShowRecent", s.drawerShowRecent)
        o.put("drawerShowFavorites", s.drawerShowFavorites)
        o.put("drawerSortAscending", s.drawerSortAscending)

        o.put("controlCenterEnabled", s.controlCenterEnabled)
        o.put("controlCenterBlurDp", s.controlCenterBlurDp.toDouble())
        o.put("controlCenterAlpha", s.controlCenterAlpha.toDouble())
        o.put("controlCenterCornerDp", s.controlCenterCornerDp.toDouble())
        o.put("controlCenterTileSizeDp", s.controlCenterTileSizeDp.toDouble())
        s.controlCenterLightOverride?.let { o.put("controlCenterLightOverride", it) }
        o.put("controlCenterAccentHex", s.controlCenterAccentHex)
        o.put("controlCenterTileOrder", JSONArray(s.controlCenterTileOrder.map { it.name }))

        o.put("volumePanelEnabled", s.volumePanelEnabled)
        o.put("volumeOrientation", s.volumeOrientation.name)
        o.put("volumePanelSize", s.volumePanelSize.toDouble())
        o.put("volumePanelAlpha", s.volumePanelAlpha.toDouble())
        o.put("volumeAccentHex", s.volumeAccentHex)
        o.put("volumeAnimationSpeed", s.volumeAnimationSpeed.toDouble())
        o.put("showMediaVolume", s.showMediaVolume)
        o.put("showRingVolume", s.showRingVolume)
        o.put("showNotificationVolume", s.showNotificationVolume)
        o.put("showAlarmVolume", s.showAlarmVolume)
        o.put("volumeHapticsEnabled", s.volumeHapticsEnabled)

        o.put("dynamicIslandEnabled", s.dynamicIslandEnabled)
        o.put("islandPosition", s.islandPosition.name)
        o.put("islandScale", s.islandScale.toDouble())
        o.put("islandAccentHex", s.islandAccentHex)
        o.put("islandColorHex", s.islandColorHex)
        o.put("islandShowBattery", s.islandShowBattery)
        o.put("islandShowMedia", s.islandShowMedia)
        o.put("islandShowTimer", s.islandShowTimer)
        o.put("islandShowNotifications", s.islandShowNotifications)

        o.put("lockClockStyle", s.lockClockStyle.name)
        o.put("lockClockFont", s.lockClockFont.name)
        o.put("lockClockSizeSp", s.lockClockSizeSp.toDouble())
        o.put("lockClockColorHex", s.lockClockColorHex)
        o.put("lockClockGradient", s.lockClockGradient)
        o.put("lockClockOffsetY", s.lockClockOffsetY.toDouble())
        o.put("lockDateStyleCompact", s.lockDateStyleCompact)
        o.put("lockCustomText", s.lockCustomText)
        o.put("lockShowWeather", s.lockShowWeather)
        o.put("lockShowBattery", s.lockShowBattery)
        o.put("lockShowCalendar", s.lockShowCalendar)
        o.put("lockShowMusic", s.lockShowMusic)
        o.put("lockShowNotifications", s.lockShowNotifications)
        o.put("lockWallpaperBlurDp", s.lockWallpaperBlurDp.toDouble())
        o.put("lockWallpaperBrightness", s.lockWallpaperBrightness.toDouble())
        o.put("lockAmoledBlack", s.lockAmoledBlack)
        o.put("lockParticlesEnabled", s.lockParticlesEnabled)
        o.put("lockChargingAnimation", s.lockChargingAnimation)
        o.put("lockAodPreview", s.lockAodPreview)
        o.put("lockLeftShortcut", s.lockLeftShortcut)
        o.put("lockRightShortcut", s.lockRightShortcut)

        o.put("swipeUpAction", s.swipeUpAction.name)
        o.put("swipeDownAction", s.swipeDownAction.name)
        o.put("doubleTapAction", s.doubleTapAction.name)
        o.put("twoFingerSwipeAction", s.twoFingerSwipeAction.name)
        o.put("pinchAction", s.pinchAction.name)
        o.put("longPressEditEnabled", s.longPressEditEnabled)
        o.put("animationsDisabled", s.animationsDisabled)
        o.put("animationSpeed", s.animationSpeed.toDouble())
        o.put("homeAnimSpeed", s.homeAnimSpeed.toDouble())
        o.put("appOpenAnimSpeed", s.appOpenAnimSpeed.toDouble())
        o.put("folderAnimSpeed", s.folderAnimSpeed.toDouble())
        o.put("dockAnimSpeed", s.dockAnimSpeed.toDouble())
        o.put("controlAnimSpeed", s.controlAnimSpeed.toDouble())
        o.put("widgetAnimSpeed", s.widgetAnimSpeed.toDouble())
        o.put("lockAnimSpeed", s.lockAnimSpeed.toDouble())

        o.put("refreshTarget", s.refreshTarget.name)
        o.put("batterySavingAnimations", s.batterySavingAnimations)
        o.put("lowMemoryMode", s.lowMemoryMode)
        o.put("hardwareAccelerationEnabled", s.hardwareAccelerationEnabled)
        o.put("showPerformanceMonitor", s.showPerformanceMonitor)
        o.put("hapticsEnabled", s.hapticsEnabled)
        o.put("reduceTransparency", s.reduceTransparency)
        o.put("highContrastLabels", s.highContrastLabels)
        o.put("requireVaultToggle", s.requireVaultToggle)

        val presetsArr = JSONArray()
        s.savedPresets.forEach { p ->
            presetsArr.put(
                JSONObject()
                    .put("id", p.id)
                    .put("name", p.name)
                    .put("accentHex", p.accentHex)
                    .put("preset", p.preset.name)
                    .put("fontChoice", p.fontChoice.name)
                    .put("iconShape", p.iconShape.name)
                    .put("wallpaperId", p.wallpaperId.name)
                    .put("clockStyle", p.clockStyle.name)
                    .put("glassAlpha", p.glassAlpha.toDouble())
            )
        }
        o.put("savedPresets", presetsArr)
        return o.toString(2)
    }

    private fun decodeSettings(raw: String): NovaSettings {
        val o = JSONObject(raw)
        val d = NovaSettings()
        fun <T : Enum<T>> enumVal(key: String, default: T, values: Array<T>): T {
            val name = o.optString(key, default.name)
            return values.firstOrNull { it.name == name } ?: default
        }
        fun stringList(key: String, default: List<String>): List<String> {
            val arr = o.optJSONArray(key) ?: return default
            return List(arr.length()) { arr.optString(it) }
        }
        fun stringMap(key: String): Map<String, String> {
            val obj = o.optJSONObject(key) ?: return emptyMap()
            val out = mutableMapOf<String, String>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                out[k] = obj.optString(k)
            }
            return out
        }

        val folders = o.optJSONArray("folders")?.let { arr ->
            List(arr.length()) { idx ->
                val f = arr.getJSONObject(idx)
                val pkgs = f.optJSONArray("packageNames")?.let { pa ->
                    List(pa.length()) { pa.optString(it) }
                }.orEmpty()
                AppFolder(f.optString("id", "folder_$idx"), f.optString("name", "Folder"), pkgs)
            }
        } ?: d.folders

        val widgets = o.optJSONArray("enabledWidgets")?.let { arr ->
            (0 until arr.length()).mapNotNull { idx ->
                val n = arr.optString(idx)
                WidgetType.entries.firstOrNull { it.name == n }
            }
        } ?: d.enabledWidgets

        val tiles = o.optJSONArray("controlCenterTileOrder")?.let { arr ->
            val list = (0 until arr.length()).mapNotNull { idx ->
                val n = arr.optString(idx)
                ControlTileId.entries.firstOrNull { it.name == n }
            }
            if (list.isEmpty()) d.controlCenterTileOrder else list
        } ?: d.controlCenterTileOrder

        val saved = o.optJSONArray("savedPresets")?.let { arr ->
            List(arr.length()) { idx ->
                val p = arr.getJSONObject(idx)
                SavedPresetSlot(
                    id = p.optString("id", "slot_$idx"),
                    name = p.optString("name", "Saved Theme"),
                    accentHex = p.optLong("accentHex", 0xFF38BDF8),
                    preset = ThemePreset.entries.firstOrNull { it.name == p.optString("preset") } ?: ThemePreset.CUSTOM,
                    fontChoice = NovaFontChoice.entries.firstOrNull { it.name == p.optString("fontChoice") } ?: NovaFontChoice.INTER,
                    iconShape = IconShape.entries.firstOrNull { it.name == p.optString("iconShape") } ?: IconShape.SQUIRCLE,
                    wallpaperId = WallpaperId.entries.firstOrNull { it.name == p.optString("wallpaperId") } ?: WallpaperId.LIQUID_GLASS,
                    clockStyle = ClockStyle.entries.firstOrNull { it.name == p.optString("clockStyle") } ?: ClockStyle.LARGE_IOS,
                    glassAlpha = p.optDouble("glassAlpha", 0.72).toFloat()
                )
            }
        } ?: d.savedPresets

        return NovaSettings(
            activePreset = enumVal("activePreset", d.activePreset, ThemePreset.entries.toTypedArray()),
            themeMode = enumVal("themeMode", d.themeMode, ThemeMode.entries.toTypedArray()),
            amoledMode = o.optBoolean("amoledMode", d.amoledMode),
            useDynamicColor = o.optBoolean("useDynamicColor", d.useDynamicColor),
            accentHex = o.optLong("accentHex", d.accentHex),
            fontChoice = enumVal("fontChoice", d.fontChoice, NovaFontChoice.entries.toTypedArray()),
            glassBlurDp = o.optDouble("glassBlurDp", d.glassBlurDp.toDouble()).toFloat(),
            glassTransparency = o.optDouble("glassTransparency", d.glassTransparency.toDouble()).toFloat(),
            cornerRadiusDp = o.optDouble("cornerRadiusDp", d.cornerRadiusDp.toDouble()).toFloat(),
            notificationBadgesEnabled = o.optBoolean("notificationBadgesEnabled", d.notificationBadgesEnabled),

            homeWallpaper = enumVal("homeWallpaper", d.homeWallpaper, WallpaperId.entries.toTypedArray()),
            lockWallpaper = enumVal("lockWallpaper", d.lockWallpaper, WallpaperId.entries.toTypedArray()),
            customHomeWallpaperPath = o.optString("customHomeWallpaperPath").takeIf { it.isNotBlank() },
            customLockWallpaperPath = o.optString("customLockWallpaperPath").takeIf { it.isNotBlank() },
            wallpaperBlurDp = o.optDouble("wallpaperBlurDp", d.wallpaperBlurDp.toDouble()).toFloat(),
            wallpaperDim = o.optDouble("wallpaperDim", d.wallpaperDim.toDouble()).toFloat(),
            autoRotateWallpaper = o.optBoolean("autoRotateWallpaper", d.autoRotateWallpaper),
            liveWallpaperEffect = o.optBoolean("liveWallpaperEffect", d.liveWallpaperEffect),

            gridColumns = o.optInt("gridColumns", d.gridColumns).coerceIn(3, 6),
            gridRows = o.optInt("gridRows", d.gridRows).coerceIn(4, 7),
            pageCount = o.optInt("pageCount", d.pageCount).coerceIn(1, 5),
            iconSizeDp = o.optDouble("iconSizeDp", d.iconSizeDp.toDouble()).toFloat().coerceIn(44f, 72f),
            showIconLabels = o.optBoolean("showIconLabels", d.showIconLabels),
            labelSizeSp = o.optDouble("labelSizeSp", d.labelSizeSp.toDouble()).toFloat().coerceIn(9f, 15f),
            showSearchBar = o.optBoolean("showSearchBar", d.showSearchBar),
            searchProvider = enumVal("searchProvider", d.searchProvider, SearchProvider.entries.toTypedArray()),
            showDock = o.optBoolean("showDock", d.showDock),
            dockBackgroundAlpha = o.optDouble("dockBackgroundAlpha", d.dockBackgroundAlpha.toDouble()).toFloat(),
            dockIconCount = o.optInt("dockIconCount", d.dockIconCount).coerceIn(3, 5),
            dockPackages = stringList("dockPackages", d.dockPackages),
            iconShape = enumVal("iconShape", d.iconShape, IconShape.entries.toTypedArray()),
            iconPackStyle = enumVal("iconPackStyle", d.iconPackStyle, IconPackStyle.entries.toTypedArray()),
            iconMaskingEnabled = o.optBoolean("iconMaskingEnabled", d.iconMaskingEnabled),
            customIconPackPackage = o.optString("customIconPackPackage").takeIf { it.isNotBlank() },
            customLabels = stringMap("customLabels"),
            customIconPaths = stringMap("customIconPaths"),
            hiddenPackages = stringList("hiddenPackages", emptyList()).toSet(),
            favoritePackages = stringList("favoritePackages", emptyList()).toSet(),
            folders = folders,

            enabledWidgets = widgets,
            widgetTransparency = o.optDouble("widgetTransparency", d.widgetTransparency.toDouble()).toFloat(),
            widgetBlurEnabled = o.optBoolean("widgetBlurEnabled", d.widgetBlurEnabled),

            drawerCategoryView = o.optBoolean("drawerCategoryView", d.drawerCategoryView),
            drawerColumns = o.optInt("drawerColumns", d.drawerColumns).coerceIn(3, 5),
            drawerShowRecent = o.optBoolean("drawerShowRecent", d.drawerShowRecent),
            drawerShowFavorites = o.optBoolean("drawerShowFavorites", d.drawerShowFavorites),
            drawerSortAscending = o.optBoolean("drawerSortAscending", d.drawerSortAscending),

            controlCenterEnabled = o.optBoolean("controlCenterEnabled", d.controlCenterEnabled),
            controlCenterBlurDp = o.optDouble("controlCenterBlurDp", d.controlCenterBlurDp.toDouble()).toFloat(),
            controlCenterAlpha = o.optDouble("controlCenterAlpha", d.controlCenterAlpha.toDouble()).toFloat(),
            controlCenterCornerDp = o.optDouble("controlCenterCornerDp", d.controlCenterCornerDp.toDouble()).toFloat(),
            controlCenterTileSizeDp = o.optDouble("controlCenterTileSizeDp", d.controlCenterTileSizeDp.toDouble()).toFloat(),
            controlCenterLightOverride = if (o.has("controlCenterLightOverride")) o.optBoolean("controlCenterLightOverride") else null,
            controlCenterAccentHex = o.optLong("controlCenterAccentHex", d.controlCenterAccentHex),
            controlCenterTileOrder = tiles,

            volumePanelEnabled = o.optBoolean("volumePanelEnabled", d.volumePanelEnabled),
            volumeOrientation = enumVal("volumeOrientation", d.volumeOrientation, VolumeOrientation.entries.toTypedArray()),
            volumePanelSize = o.optDouble("volumePanelSize", d.volumePanelSize.toDouble()).toFloat().coerceIn(0.8f, 1.25f),
            volumePanelAlpha = o.optDouble("volumePanelAlpha", d.volumePanelAlpha.toDouble()).toFloat(),
            volumeAccentHex = o.optLong("volumeAccentHex", d.volumeAccentHex),
            volumeAnimationSpeed = o.optDouble("volumeAnimationSpeed", d.volumeAnimationSpeed.toDouble()).toFloat(),
            showMediaVolume = o.optBoolean("showMediaVolume", d.showMediaVolume),
            showRingVolume = o.optBoolean("showRingVolume", d.showRingVolume),
            showNotificationVolume = o.optBoolean("showNotificationVolume", d.showNotificationVolume),
            showAlarmVolume = o.optBoolean("showAlarmVolume", d.showAlarmVolume),
            volumeHapticsEnabled = o.optBoolean("volumeHapticsEnabled", d.volumeHapticsEnabled),

            dynamicIslandEnabled = o.optBoolean("dynamicIslandEnabled", d.dynamicIslandEnabled),
            islandPosition = enumVal("islandPosition", d.islandPosition, IslandPosition.entries.toTypedArray()),
            islandScale = o.optDouble("islandScale", d.islandScale.toDouble()).toFloat().coerceIn(0.8f, 1.25f),
            islandAccentHex = o.optLong("islandAccentHex", d.islandAccentHex),
            islandColorHex = o.optLong("islandColorHex", d.islandColorHex),
            islandShowBattery = o.optBoolean("islandShowBattery", d.islandShowBattery),
            islandShowMedia = o.optBoolean("islandShowMedia", d.islandShowMedia),
            islandShowTimer = o.optBoolean("islandShowTimer", d.islandShowTimer),
            islandShowNotifications = o.optBoolean("islandShowNotifications", d.islandShowNotifications),

            lockClockStyle = enumVal("lockClockStyle", d.lockClockStyle, ClockStyle.entries.toTypedArray()),
            lockClockFont = enumVal("lockClockFont", d.lockClockFont, NovaFontChoice.entries.toTypedArray()),
            lockClockSizeSp = o.optDouble("lockClockSizeSp", d.lockClockSizeSp.toDouble()).toFloat().coerceIn(48f, 108f),
            lockClockColorHex = o.optLong("lockClockColorHex", d.lockClockColorHex),
            lockClockGradient = o.optBoolean("lockClockGradient", d.lockClockGradient),
            lockClockOffsetY = o.optDouble("lockClockOffsetY", d.lockClockOffsetY.toDouble()).toFloat().coerceIn(-60f, 80f),
            lockDateStyleCompact = o.optBoolean("lockDateStyleCompact", d.lockDateStyleCompact),
            lockCustomText = o.optString("lockCustomText", d.lockCustomText),
            lockShowWeather = o.optBoolean("lockShowWeather", d.lockShowWeather),
            lockShowBattery = o.optBoolean("lockShowBattery", d.lockShowBattery),
            lockShowCalendar = o.optBoolean("lockShowCalendar", d.lockShowCalendar),
            lockShowMusic = o.optBoolean("lockShowMusic", d.lockShowMusic),
            lockShowNotifications = o.optBoolean("lockShowNotifications", d.lockShowNotifications),
            lockWallpaperBlurDp = o.optDouble("lockWallpaperBlurDp", d.lockWallpaperBlurDp.toDouble()).toFloat(),
            lockWallpaperBrightness = o.optDouble("lockWallpaperBrightness", d.lockWallpaperBrightness.toDouble()).toFloat(),
            lockAmoledBlack = o.optBoolean("lockAmoledBlack", d.lockAmoledBlack),
            lockParticlesEnabled = o.optBoolean("lockParticlesEnabled", d.lockParticlesEnabled),
            lockChargingAnimation = o.optBoolean("lockChargingAnimation", d.lockChargingAnimation),
            lockAodPreview = o.optBoolean("lockAodPreview", d.lockAodPreview),
            lockLeftShortcut = o.optString("lockLeftShortcut", d.lockLeftShortcut),
            lockRightShortcut = o.optString("lockRightShortcut", d.lockRightShortcut),

            swipeUpAction = enumVal("swipeUpAction", d.swipeUpAction, GestureAction.entries.toTypedArray()),
            swipeDownAction = enumVal("swipeDownAction", d.swipeDownAction, GestureAction.entries.toTypedArray()),
            doubleTapAction = enumVal("doubleTapAction", d.doubleTapAction, GestureAction.entries.toTypedArray()),
            twoFingerSwipeAction = enumVal("twoFingerSwipeAction", d.twoFingerSwipeAction, GestureAction.entries.toTypedArray()),
            pinchAction = enumVal("pinchAction", d.pinchAction, GestureAction.entries.toTypedArray()),
            longPressEditEnabled = o.optBoolean("longPressEditEnabled", d.longPressEditEnabled),
            animationsDisabled = o.optBoolean("animationsDisabled", d.animationsDisabled),
            animationSpeed = o.optDouble("animationSpeed", d.animationSpeed.toDouble()).toFloat().coerceIn(0.4f, 2.0f),
            homeAnimSpeed = o.optDouble("homeAnimSpeed", d.homeAnimSpeed.toDouble()).toFloat().coerceIn(0.4f, 2.0f),
            appOpenAnimSpeed = o.optDouble("appOpenAnimSpeed", d.appOpenAnimSpeed.toDouble()).toFloat().coerceIn(0.4f, 2.0f),
            folderAnimSpeed = o.optDouble("folderAnimSpeed", d.folderAnimSpeed.toDouble()).toFloat().coerceIn(0.4f, 2.0f),
            dockAnimSpeed = o.optDouble("dockAnimSpeed", d.dockAnimSpeed.toDouble()).toFloat().coerceIn(0.4f, 2.0f),
            controlAnimSpeed = o.optDouble("controlAnimSpeed", d.controlAnimSpeed.toDouble()).toFloat().coerceIn(0.4f, 2.0f),
            widgetAnimSpeed = o.optDouble("widgetAnimSpeed", d.widgetAnimSpeed.toDouble()).toFloat().coerceIn(0.4f, 2.0f),
            lockAnimSpeed = o.optDouble("lockAnimSpeed", d.lockAnimSpeed.toDouble()).toFloat().coerceIn(0.4f, 2.0f),

            refreshTarget = enumVal("refreshTarget", d.refreshTarget, RefreshTarget.entries.toTypedArray()),
            batterySavingAnimations = o.optBoolean("batterySavingAnimations", d.batterySavingAnimations),
            lowMemoryMode = o.optBoolean("lowMemoryMode", d.lowMemoryMode),
            hardwareAccelerationEnabled = o.optBoolean("hardwareAccelerationEnabled", d.hardwareAccelerationEnabled),
            showPerformanceMonitor = o.optBoolean("showPerformanceMonitor", d.showPerformanceMonitor),
            hapticsEnabled = o.optBoolean("hapticsEnabled", d.hapticsEnabled),
            reduceTransparency = o.optBoolean("reduceTransparency", d.reduceTransparency),
            highContrastLabels = o.optBoolean("highContrastLabels", d.highContrastLabels),
            requireVaultToggle = o.optBoolean("requireVaultToggle", d.requireVaultToggle),
            savedPresets = saved
        )
    }
}
