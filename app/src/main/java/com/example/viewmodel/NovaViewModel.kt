package com.example.viewmodel

import android.app.Application
import android.app.WallpaperManager
import android.media.AudioManager
import android.net.Uri
import android.provider.Settings
import android.view.KeyEvent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DeviceSystemController
import com.example.data.NovaNotificationListenerService
import com.example.data.NovaPreferencesRepository
import com.example.model.ActiveOverlay
import com.example.model.AppFolder
import com.example.model.ControlTileId
import com.example.model.GestureAction
import com.example.model.InstalledApp
import com.example.model.NovaNotification
import com.example.model.NovaSettings
import com.example.model.NovaToolId
import com.example.model.SavedPresetSlot
import com.example.model.SettingsCategory
import com.example.model.SystemStatus
import com.example.model.ThemeMode
import com.example.model.ThemePreset
import com.example.model.WallpaperId
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class NovaUiState(
    val settings: NovaSettings = NovaSettings(),
    val systemStatus: SystemStatus = SystemStatus(),
    val installedApps: List<InstalledApp> = emptyList(),
    val discoveredIconPacks: List<Pair<String, String>> = emptyList(),
    val notifications: List<NovaNotification> = emptyList(),
    val activeOverlay: ActiveOverlay = ActiveOverlay.NONE,
    val selectedSettingsCategory: SettingsCategory? = null,
    val isHomeEditing: Boolean = false,
    val isIslandExpanded: Boolean = false,
    val openFolder: AppFolder? = null,
    val selectedAppForOptions: InstalledApp? = null,
    val pendingIconPickPackage: String? = null,
    val searchQuery: String = "",
    val drawerSearchQuery: String = "",
    val showHiddenInDrawer: Boolean = false,
    val activeTimerRemainingSec: Int = 0,
    val isTimerRunning: Boolean = false,
    val statusBanner: String? = null,
    val isAppsLoaded: Boolean = false
)

class NovaViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = NovaPreferencesRepository(application.applicationContext)
    private val _uiState = MutableStateFlow(NovaUiState())
    val uiState: StateFlow<NovaUiState> = _uiState.asStateFlow()

    private var torchEnabled = false

    init {
        viewModelScope.launch {
            repo.settingsFlow.collect { loaded ->
                _uiState.update { it.copy(settings = loaded) }
            }
        }
        viewModelScope.launch {
            NovaNotificationListenerService.notifications.collect { list ->
                _uiState.update { it.copy(notifications = list) }
            }
        }
        refreshApps()
        refreshSystemStatus()

        // Light periodic status poll (only battery/audio/connectivity snapshots)
        viewModelScope.launch {
            while (true) {
                delay(4000L)
                refreshSystemStatus()
            }
        }

        // Dynamic Island countdown timer tick
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                val s = _uiState.value
                if (s.isTimerRunning && s.activeTimerRemainingSec > 0) {
                    val next = s.activeTimerRemainingSec - 1
                    _uiState.update {
                        it.copy(
                            activeTimerRemainingSec = next,
                            isTimerRunning = next > 0
                        )
                    }
                    if (next == 0) {
                        DeviceSystemController.performHaptic(getApplication(), s.settings.hapticsEnabled, 60L)
                        postBanner("Timer finished")
                    }
                }
            }
        }
    }

    fun refreshApps() {
        viewModelScope.launch {
            val ctx = getApplication<Application>()
            val apps = DeviceSystemController.loadInstalledApps(ctx)
            val packs = DeviceSystemController.discoverIconPacks(ctx)
            _uiState.update {
                it.copy(
                    installedApps = apps,
                    discoveredIconPacks = packs,
                    isAppsLoaded = true
                )
            }
        }
    }

    fun refreshSystemStatus() {
        val ctx = getApplication<Application>()
        val status = DeviceSystemController.readSystemStatus(ctx, torchEnabled)
        _uiState.update { it.copy(systemStatus = status) }
    }

    fun updateSettings(transform: (NovaSettings) -> NovaSettings) {
        val updated = transform(_uiState.value.settings)
        _uiState.update { it.copy(settings = updated) }
        viewModelScope.launch {
            repo.saveSettings(updated)
        }
    }

    fun applyThemePreset(preset: ThemePreset) {
        DeviceSystemController.performHaptic(getApplication(), _uiState.value.settings.hapticsEnabled)
        updateSettings { NovaPreferencesRepository.applyPreset(it, preset) }
        postBanner("Applied ${preset.title} preset")
    }

    fun resetSettingsCategory(category: SettingsCategory) {
        updateSettings { NovaPreferencesRepository.resetCategory(it, category) }
        postBanner("Reset ${category.title} to defaults")
    }

    fun resetAllSettings() {
        updateSettings { NovaSettings() }
        postBanner("All NOVA OS settings reset to defaults")
    }

    fun saveCustomPresetSlot(name: String) {
        val s = _uiState.value.settings
        val cleanName = name.trim().ifBlank { "Custom ${s.savedPresets.size + 1}" }
        val slot = SavedPresetSlot(
            id = UUID.randomUUID().toString(),
            name = cleanName,
            accentHex = s.accentHex,
            preset = s.activePreset,
            fontChoice = s.fontChoice,
            iconShape = s.iconShape,
            wallpaperId = s.homeWallpaper,
            clockStyle = s.lockClockStyle,
            glassAlpha = s.glassTransparency
        )
        updateSettings { it.copy(savedPresets = (it.savedPresets + slot).takeLast(12)) }
        postBanner("Saved configuration \"$cleanName\"")
    }

    fun applySavedPresetSlot(slot: SavedPresetSlot) {
        updateSettings {
            it.copy(
                activePreset = ThemePreset.CUSTOM,
                accentHex = slot.accentHex,
                fontChoice = slot.fontChoice,
                iconShape = slot.iconShape,
                homeWallpaper = slot.wallpaperId,
                lockClockStyle = slot.clockStyle,
                glassTransparency = slot.glassAlpha
            )
        }
        postBanner("Loaded \"${slot.name}\"")
    }

    fun deleteSavedPresetSlot(id: String) {
        updateSettings { it.copy(savedPresets = it.savedPresets.filterNot { s -> s.id == id }) }
    }

    fun exportBackupJson(): String = repo.exportBackupJson(_uiState.value.settings)

    fun importBackupJson(rawJson: String) {
        viewModelScope.launch {
            repo.importBackupJson(rawJson)
                .onSuccess {
                    _uiState.update { state -> state.copy(settings = it) }
                    postBanner("Backup restored successfully")
                }
                .onFailure { err ->
                    postBanner("Import failed: ${err.message ?: "Invalid JSON"}")
                }
        }
    }

    fun importCustomWallpaper(uri: Uri, forLockScreen: Boolean) {
        viewModelScope.launch {
            val fileName = if (forLockScreen) "custom_lock_wp.jpg" else "custom_home_wp.jpg"
            repo.copyPickedImageToInternal(uri, fileName)
                .onSuccess { path ->
                    updateSettings {
                        if (forLockScreen) {
                            it.copy(lockWallpaper = WallpaperId.CUSTOM_URI, customLockWallpaperPath = path)
                        } else {
                            it.copy(homeWallpaper = WallpaperId.CUSTOM_URI, customHomeWallpaperPath = path)
                        }
                    }
                    postBanner(if (forLockScreen) "Lock screen wallpaper updated" else "Home wallpaper updated")
                }
                .onFailure {
                    postBanner("Could not import image: ${it.message}")
                }
        }
    }

    fun importCustomAppIcon(packageName: String, uri: Uri) {
        viewModelScope.launch {
            val safeName = "icon_${packageName.replace('.', '_')}.png"
            repo.copyPickedImageToInternal(uri, safeName)
                .onSuccess { path ->
                    updateSettings {
                        it.copy(customIconPaths = it.customIconPaths + (packageName to path))
                    }
                    postBanner("Custom icon applied")
                }
                .onFailure {
                    postBanner("Could not import icon image")
                }
        }
    }

    fun clearCustomAppIcon(packageName: String) {
        updateSettings {
            it.copy(customIconPaths = it.customIconPaths - packageName)
        }
        postBanner("Restored original icon")
    }

    fun extractAccentFromCurrentWallpaper() {
        viewModelScope.launch {
            val s = _uiState.value.settings
            val hex = if (s.homeWallpaper == WallpaperId.CUSTOM_URI && !s.customHomeWallpaperPath.isNullOrBlank()) {
                repo.extractDominantAccentFromPath(s.customHomeWallpaperPath)
            } else {
                val res = DeviceSystemController.getWallpaperDrawableRes(s.homeWallpaper)
                repo.extractDominantAccentFromDrawable(res)
            }
            updateSettings {
                it.copy(
                    activePreset = ThemePreset.CUSTOM,
                    useDynamicColor = false,
                    accentHex = hex,
                    controlCenterAccentHex = hex,
                    volumeAccentHex = hex,
                    islandAccentHex = hex
                )
            }
            postBanner("Extracted accent color from wallpaper")
        }
    }

    fun applyWallpaperToSystem(forLockScreen: Boolean, both: Boolean) {
        viewModelScope.launch {
            val s = _uiState.value.settings
            val wpId = if (forLockScreen) s.lockWallpaper else s.homeWallpaper
            val path = if (forLockScreen) s.customLockWallpaperPath else s.customHomeWallpaperPath
            val flag = when {
                both -> WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK
                forLockScreen -> WallpaperManager.FLAG_LOCK
                else -> WallpaperManager.FLAG_SYSTEM
            }
            DeviceSystemController.applySystemWallpaper(getApplication(), wpId, path, flag)
                .onSuccess {
                    postBanner(
                        when {
                            both -> "Applied to home & lock screen"
                            forLockScreen -> "Applied to system lock screen"
                            else -> "Applied to system home screen"
                        }
                    )
                }
                .onFailure { postBanner("Wallpaper apply failed: ${it.message}") }
        }
    }

    fun setOverlay(overlay: ActiveOverlay, settingsCategory: SettingsCategory? = null) {
        DeviceSystemController.performHaptic(getApplication(), _uiState.value.settings.hapticsEnabled, 12L)
        _uiState.update {
            it.copy(
                activeOverlay = overlay,
                selectedSettingsCategory = settingsCategory,
                isIslandExpanded = false,
                openFolder = null,
                isHomeEditing = false
            )
        }
        if (overlay == ActiveOverlay.CONTROL_CENTER || overlay == ActiveOverlay.VOLUME_PANEL || overlay == ActiveOverlay.SETTINGS) {
            refreshSystemStatus()
        }
    }

    fun closeOverlay() {
        val current = _uiState.value
        when {
            current.selectedAppForOptions != null -> _uiState.update { it.copy(selectedAppForOptions = null) }
            current.openFolder != null -> _uiState.update { it.copy(openFolder = null) }
            current.isIslandExpanded -> _uiState.update { it.copy(isIslandExpanded = false) }
            current.selectedSettingsCategory != null -> _uiState.update { it.copy(selectedSettingsCategory = null) }
            current.activeOverlay != ActiveOverlay.NONE -> _uiState.update { it.copy(activeOverlay = ActiveOverlay.NONE) }
            current.isHomeEditing -> _uiState.update { it.copy(isHomeEditing = false) }
        }
    }

    fun selectSettingsCategory(category: SettingsCategory?) {
        _uiState.update { it.copy(selectedSettingsCategory = category) }
    }

    fun toggleHomeEditing() {
        DeviceSystemController.performHaptic(getApplication(), _uiState.value.settings.hapticsEnabled, 20L)
        _uiState.update { it.copy(isHomeEditing = !it.isHomeEditing) }
    }

    fun toggleIslandExpanded() {
        DeviceSystemController.performHaptic(getApplication(), _uiState.value.settings.hapticsEnabled, 12L)
        _uiState.update { it.copy(isIslandExpanded = !it.isIslandExpanded) }
    }

    fun setOpenFolder(folder: AppFolder?) {
        _uiState.update { it.copy(openFolder = folder) }
    }

    fun setAppForOptions(app: InstalledApp?) {
        _uiState.update { it.copy(selectedAppForOptions = app) }
    }

    fun setPendingIconPickPackage(packageName: String?) {
        _uiState.update { it.copy(pendingIconPickPackage = packageName) }
    }

    fun setSearchQuery(q: String) {
        _uiState.update { it.copy(searchQuery = q) }
    }

    fun setDrawerSearchQuery(q: String) {
        _uiState.update { it.copy(drawerSearchQuery = q) }
    }

    fun toggleShowHiddenInDrawer() {
        _uiState.update { it.copy(showHiddenInDrawer = !it.showHiddenInDrawer) }
    }

    fun onGesture(action: GestureAction) {
        val ctx = getApplication<Application>()
        when (action) {
            GestureAction.NONE -> Unit
            GestureAction.APP_DRAWER -> setOverlay(ActiveOverlay.APP_DRAWER)
            GestureAction.CONTROL_CENTER -> {
                if (_uiState.value.settings.controlCenterEnabled) setOverlay(ActiveOverlay.CONTROL_CENTER)
            }
            GestureAction.NOTIFICATIONS -> {
                if (!DeviceSystemController.expandSystemNotifications(ctx)) {
                    postBanner("System notification shade restricted; swipe from status bar or enable access.")
                }
            }
            GestureAction.SEARCH -> setOverlay(ActiveOverlay.APP_DRAWER)
            GestureAction.PERSONALIZATION -> setOverlay(ActiveOverlay.PERSONALIZATION_STUDIO)
            GestureAction.LOCK_COMPANION -> setOverlay(ActiveOverlay.LOCK_COMPANION)
            GestureAction.VOLUME_PANEL -> {
                if (_uiState.value.settings.volumePanelEnabled) setOverlay(ActiveOverlay.VOLUME_PANEL)
            }
            GestureAction.SETTINGS -> setOverlay(ActiveOverlay.SETTINGS)
        }
    }

    fun launchApp(app: InstalledApp) {
        DeviceSystemController.performHaptic(getApplication(), _uiState.value.settings.hapticsEnabled, 10L)
        val tool = app.novaToolId
        if (tool != null) {
            when (tool) {
                NovaToolId.STUDIO -> setOverlay(ActiveOverlay.PERSONALIZATION_STUDIO)
                NovaToolId.SETTINGS -> setOverlay(ActiveOverlay.SETTINGS)
                NovaToolId.LOCK_COMPANION -> setOverlay(ActiveOverlay.LOCK_COMPANION)
                NovaToolId.CONTROL_CENTER -> setOverlay(ActiveOverlay.CONTROL_CENTER)
                NovaToolId.VOLUME_PANEL -> setOverlay(ActiveOverlay.VOLUME_PANEL)
                NovaToolId.THEME_STORE -> setOverlay(ActiveOverlay.THEME_STORE)
            }
            return
        }
        val ok = DeviceSystemController.launchApp(getApplication(), app)
        if (!ok) {
            postBanner("Unable to launch ${app.label}")
        }
    }

    fun renameApp(packageName: String, newName: String) {
        val clean = newName.trim()
        updateSettings { s ->
            val map = if (clean.isEmpty()) s.customLabels - packageName else s.customLabels + (packageName to clean)
            s.copy(customLabels = map)
        }
        postBanner(if (clean.isEmpty()) "Restored original label" else "Renamed to $clean")
    }

    fun toggleHideApp(packageName: String) {
        updateSettings { s ->
            val next = if (packageName in s.hiddenPackages) s.hiddenPackages - packageName else s.hiddenPackages + packageName
            s.copy(hiddenPackages = next)
        }
    }

    fun toggleFavoriteApp(packageName: String) {
        updateSettings { s ->
            val next = if (packageName in s.favoritePackages) s.favoritePackages - packageName else s.favoritePackages + packageName
            s.copy(favoritePackages = next)
        }
    }

    fun togglePinToDock(packageName: String) {
        updateSettings { s ->
            val current = s.dockPackages.toMutableList()
            if (packageName in current) {
                current.remove(packageName)
                postBanner("Removed from dock")
            } else {
                if (current.size >= s.dockIconCount) current.removeAt(current.lastIndex)
                current.add(packageName)
                postBanner("Pinned to dock")
            }
            s.copy(dockPackages = current)
        }
    }

    fun createFolder(name: String, initialPackage: String?) {
        val folder = AppFolder(
            id = "folder_${UUID.randomUUID().toString().take(8)}",
            name = name.trim().ifBlank { "New Folder" },
            packageNames = listOfNotNull(initialPackage)
        )
        updateSettings { it.copy(folders = it.folders + folder) }
        postBanner("Created folder \"${folder.name}\"")
    }

    fun addAppToFolder(folderId: String, packageName: String) {
        updateSettings { s ->
            s.copy(
                folders = s.folders.map { f ->
                    if (f.id == folderId && packageName !in f.packageNames) {
                        f.copy(packageNames = f.packageNames + packageName)
                    } else f
                }
            )
        }
        postBanner("Added to folder")
    }

    fun removeAppFromFolder(folderId: String, packageName: String) {
        updateSettings { s ->
            s.copy(
                folders = s.folders.mapNotNull { f ->
                    if (f.id == folderId) {
                        val updated = f.packageNames - packageName
                        if (updated.isEmpty()) null else f.copy(packageNames = updated)
                    } else f
                }
            )
        }
        _uiState.update { st ->
            st.copy(openFolder = st.openFolder?.let { of ->
                if (of.id == folderId) of.copy(packageNames = of.packageNames - packageName).takeIf { it.packageNames.isNotEmpty() } else of
            })
        }
    }

    fun moveControlTile(fromIndex: Int, toIndex: Int) {
        val list = _uiState.value.settings.controlCenterTileOrder.toMutableList()
        if (fromIndex !in list.indices || toIndex !in list.indices) return
        val item = list.removeAt(fromIndex)
        list.add(toIndex, item)
        updateSettings { it.copy(controlCenterTileOrder = list) }
    }

    fun handleControlTileTap(tile: ControlTileId) {
        val ctx = getApplication<Application>()
        DeviceSystemController.performHaptic(ctx, _uiState.value.settings.hapticsEnabled, 14L)
        when (tile) {
            ControlTileId.WIFI -> DeviceSystemController.openInternetPanel(ctx)
            ControlTileId.MOBILE_DATA, ControlTileId.INTERNET -> DeviceSystemController.openInternetPanel(ctx)
            ControlTileId.BLUETOOTH -> DeviceSystemController.openSystemAction(ctx, Settings.ACTION_BLUETOOTH_SETTINGS)
            ControlTileId.AIRPLANE -> DeviceSystemController.openSystemAction(ctx, Settings.ACTION_AIRPLANE_MODE_SETTINGS)
            ControlTileId.FLASHLIGHT -> toggleFlashlight()
            ControlTileId.DND -> {
                val target = !_uiState.value.systemStatus.dndEnabled
                if (DeviceSystemController.toggleDnd(ctx, target)) {
                    refreshSystemStatus()
                    postBanner(if (target) "Do Not Disturb enabled" else "Do Not Disturb disabled")
                } else {
                    DeviceSystemController.openDndAccessSettings(ctx)
                    postBanner("Grant Do Not Disturb access to toggle directly")
                }
            }
            ControlTileId.ROTATION_LOCK -> {
                val target = !_uiState.value.systemStatus.rotationLocked
                if (DeviceSystemController.setRotationLock(ctx, target)) {
                    refreshSystemStatus()
                    postBanner(if (target) "Rotation locked" else "Auto-rotate enabled")
                } else {
                    DeviceSystemController.openWriteSettingsPermission(ctx)
                    postBanner("Grant Modify System Settings to control rotation lock")
                }
            }
            ControlTileId.DARK_MODE -> {
                updateSettings {
                    val next = if (it.themeMode == ThemeMode.DARK) ThemeMode.LIGHT else ThemeMode.DARK
                    it.copy(themeMode = next)
                }
            }
            ControlTileId.BATTERY_SAVER -> DeviceSystemController.openSystemAction(ctx, Settings.ACTION_BATTERY_SAVER_SETTINGS)
            ControlTileId.SCREEN_RECORD -> {
                DeviceSystemController.openSystemAction(ctx, Settings.ACTION_CAST_SETTINGS)
                postBanner("Android restricts silent screen recording — use system quick tile or Cast settings")
            }
            ControlTileId.SCREENSHOT -> {
                postBanner("Android protects direct screenshot capture without Accessibility Service; use Power + Volume Down")
            }
            ControlTileId.ALARM -> DeviceSystemController.openAlarmShortcut(ctx)
            ControlTileId.SETTINGS -> setOverlay(ActiveOverlay.SETTINGS)
        }
    }

    fun toggleFlashlight() {
        val ctx = getApplication<Application>()
        val target = !torchEnabled
        DeviceSystemController.toggleFlashlight(ctx, target)
            .onSuccess {
                torchEnabled = it
                refreshSystemStatus()
            }
            .onFailure {
                postBanner(it.message ?: "Flashlight unavailable on this device")
            }
    }

    fun setBrightness(fraction: Float) {
        val ctx = getApplication<Application>()
        _uiState.update { it.copy(systemStatus = it.systemStatus.copy(screenBrightness = fraction.coerceIn(0.05f, 1f))) }
        val ok = DeviceSystemController.setScreenBrightness(ctx, fraction)
        if (!ok && !_uiState.value.systemStatus.hasWriteSettings) {
            postBanner("Grant Modify System Settings for hardware brightness")
        }
    }

    fun setStreamVolume(streamType: Int, value: Int) {
        val ctx = getApplication<Application>()
        DeviceSystemController.setStreamVolume(ctx, streamType, value)
        if (_uiState.value.settings.volumeHapticsEnabled) {
            DeviceSystemController.performHaptic(ctx, _uiState.value.settings.hapticsEnabled, 6L)
        }
        _uiState.update { state ->
            val st = state.systemStatus
            val updated = when (streamType) {
                AudioManager.STREAM_MUSIC -> st.copy(mediaVolume = value.coerceIn(0, st.mediaMaxVolume))
                AudioManager.STREAM_RING -> st.copy(ringVolume = value.coerceIn(0, st.ringMaxVolume))
                AudioManager.STREAM_NOTIFICATION -> st.copy(notificationVolume = value.coerceIn(0, st.notificationMaxVolume))
                AudioManager.STREAM_ALARM -> st.copy(alarmVolume = value.coerceIn(0, st.alarmMaxVolume))
                else -> st
            }
            state.copy(systemStatus = updated)
        }
    }

    fun mediaPlayPause() {
        DeviceSystemController.dispatchMediaKey(getApplication(), KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
        postBanner("Sent play/pause command")
    }

    fun mediaNext() {
        DeviceSystemController.dispatchMediaKey(getApplication(), KeyEvent.KEYCODE_MEDIA_NEXT)
    }

    fun mediaPrevious() {
        DeviceSystemController.dispatchMediaKey(getApplication(), KeyEvent.KEYCODE_MEDIA_PREVIOUS)
    }

    fun startTimer(seconds: Int) {
        _uiState.update { it.copy(activeTimerRemainingSec = seconds, isTimerRunning = true) }
        postBanner("Dynamic Island timer started")
    }

    fun toggleTimerPause() {
        _uiState.update { st ->
            if (st.activeTimerRemainingSec > 0) st.copy(isTimerRunning = !st.isTimerRunning) else st
        }
    }

    fun resetTimer() {
        _uiState.update { it.copy(activeTimerRemainingSec = 0, isTimerRunning = false) }
    }

    fun performWebSearch(query: String) {
        if (query.isBlank()) return
        DeviceSystemController.openWebSearch(getApplication(), _uiState.value.settings.searchProvider, query)
    }

    fun postBanner(message: String) {
        _uiState.update { it.copy(statusBanner = message) }
    }

    fun clearBanner() {
        _uiState.update { it.copy(statusBanner = null) }
    }

    fun displayLabel(app: InstalledApp): String =
        _uiState.value.settings.customLabels[app.packageName]?.takeIf { it.isNotBlank() } ?: app.label
}
