package com.example.ui.screens.settings

import android.content.Context
import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.DeviceSystemController
import com.example.model.ClockStyle
import com.example.model.GestureAction
import com.example.model.IconPackStyle
import com.example.model.IconShape
import com.example.model.IslandPosition
import com.example.model.NovaSettings
import com.example.model.RefreshTarget
import com.example.model.SearchProvider
import com.example.model.SettingsCategory
import com.example.model.ThemeMode
import com.example.model.ThemePreset
import com.example.model.VolumeOrientation
import com.example.model.WallpaperId
import com.example.model.WidgetType
import com.example.ui.theme.LocalNovaGlass
import com.example.ui.theme.NovaFontChoice
import com.example.viewmodel.NovaUiState
import kotlin.math.roundToInt

@Composable
fun SettingsCategoryContent(
    category: SettingsCategory,
    uiState: NovaUiState,
    context: Context,
    onUpdate: ((NovaSettings) -> NovaSettings) -> Unit,
    onMoveControlTile: (Int, Int) -> Unit,
    onApplyPreset: (ThemePreset) -> Unit,
    onPickHomeWallpaper: () -> Unit,
    onPickLockWallpaper: () -> Unit,
    onApplySystemWallpaper: (forLock: Boolean, both: Boolean) -> Unit,
    onUnhideApp: (String) -> Unit,
    onExportJson: () -> String,
    onExportJsonToFile: () -> Unit,
    onImportJsonFromFile: () -> Unit,
    onImportJsonString: (String) -> Unit,
    onResetCategory: () -> Unit,
    onResetAll: () -> Unit,
    onPostBanner: (String) -> Unit,
    onRequestDefaultLauncher: () -> Unit
) {
    val s = uiState.settings
    val status = uiState.systemStatus
    val glass = LocalNovaGlass.current
    val clipboard = LocalClipboardManager.current

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        when (category) {
            SettingsCategory.HOME_SCREEN -> {
                SettingsSectionCard("Grid & Pages") {
                    SettingsSliderRow("Columns", s.gridColumns.toFloat(), 3f..6f, "${s.gridColumns}", steps = 2, onValueChange = { v -> onUpdate { it.copy(gridColumns = v.roundToInt()) } })
                    SettingsSliderRow("Rows", s.gridRows.toFloat(), 4f..7f, "${s.gridRows}", steps = 2, onValueChange = { v -> onUpdate { it.copy(gridRows = v.roundToInt()) } })
                    SettingsSliderRow("Home Pages", s.pageCount.toFloat(), 1f..5f, "${s.pageCount}", steps = 3, onValueChange = { v -> onUpdate { it.copy(pageCount = v.roundToInt()) } })
                }
                SettingsSectionCard("Icons & Labels") {
                    SettingsSliderRow("Icon Size", s.iconSizeDp, 44f..72f, "${s.iconSizeDp.roundToInt()} dp", onValueChange = { v -> onUpdate { it.copy(iconSizeDp = v) } })
                    SettingsToggleRow("Show Icon Labels", checked = s.showIconLabels, onCheckedChange = { c -> onUpdate { it.copy(showIconLabels = c) } })
                    SettingsSliderRow("Label Size", s.labelSizeSp, 9f..15f, "${"%.1f".format(s.labelSizeSp)} sp", onValueChange = { v -> onUpdate { it.copy(labelSizeSp = v) } })
                }
                SettingsSectionCard("Dock & Search") {
                    SettingsToggleRow("Show iOS-style Dock", checked = s.showDock, onCheckedChange = { c -> onUpdate { it.copy(showDock = c) } })
                    SettingsSliderRow("Dock Capacity", s.dockIconCount.toFloat(), 3f..5f, "${s.dockIconCount} apps", steps = 1, onValueChange = { v -> onUpdate { it.copy(dockIconCount = v.roundToInt()) } })
                    SettingsSliderRow("Dock Opacity", s.dockBackgroundAlpha, 0.2f..0.95f, "${(s.dockBackgroundAlpha * 100).roundToInt()}%", onValueChange = { v -> onUpdate { it.copy(dockBackgroundAlpha = v) } })
                    SettingsToggleRow("Show Search Pill", checked = s.showSearchBar, onCheckedChange = { c -> onUpdate { it.copy(showSearchBar = c) } })
                    SettingsChipRow("Search Provider", SearchProvider.entries, s.searchProvider, { it.title }) { p -> onUpdate { it.copy(searchProvider = p) } }
                }
            }

            SettingsCategory.LOCK_WALLPAPER -> {
                SettingsSectionCard("Lock Screen Clock") {
                    SettingsChipRow("Clock Style", ClockStyle.entries, s.lockClockStyle, { it.title }) { st -> onUpdate { it.copy(lockClockStyle = st) } }
                    SettingsChipRow("Clock Font", NovaFontChoice.entries, s.lockClockFont, { it.displayName }) { f -> onUpdate { it.copy(lockClockFont = f) } }
                    SettingsSliderRow("Clock Size", s.lockClockSizeSp, 48f..108f, "${s.lockClockSizeSp.roundToInt()} sp", onValueChange = { v -> onUpdate { it.copy(lockClockSizeSp = v) } })
                    SettingsSliderRow("Vertical Position", s.lockClockOffsetY, -40f..70f, "${s.lockClockOffsetY.roundToInt()} dp", onValueChange = { v -> onUpdate { it.copy(lockClockOffsetY = v) } })
                    SettingsToggleRow("Gradient Clock Effect", checked = s.lockClockGradient, onCheckedChange = { c -> onUpdate { it.copy(lockClockGradient = c) } })
                    SettingsToggleRow("Compact Date Format", checked = s.lockDateStyleCompact, onCheckedChange = { c -> onUpdate { it.copy(lockDateStyleCompact = c) } })
                    SettingsColorRow("Clock Color", s.lockClockColorHex) { hex -> onUpdate { it.copy(lockClockColorHex = hex) } }
                    OutlinedTextField(
                        value = s.lockCustomText,
                        onValueChange = { txt -> onUpdate { it.copy(lockCustomText = txt.take(48)) } },
                        label = { Text("Custom tagline below clock") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                SettingsSectionCard("Lock Screen Widgets & Effects") {
                    SettingsToggleRow("Battery Widget", checked = s.lockShowBattery, onCheckedChange = { c -> onUpdate { it.copy(lockShowBattery = c) } })
                    SettingsToggleRow("Weather / Temp Widget", checked = s.lockShowWeather, onCheckedChange = { c -> onUpdate { it.copy(lockShowWeather = c) } })
                    SettingsToggleRow("Calendar Date", checked = s.lockShowCalendar, onCheckedChange = { c -> onUpdate { it.copy(lockShowCalendar = c) } })
                    SettingsToggleRow("Music Player", checked = s.lockShowMusic, onCheckedChange = { c -> onUpdate { it.copy(lockShowMusic = c) } })
                    SettingsToggleRow("Notification Previews", checked = s.lockShowNotifications, onCheckedChange = { c -> onUpdate { it.copy(lockShowNotifications = c) } })
                    SettingsToggleRow("Subtle Glow Particles", checked = s.lockParticlesEnabled, onCheckedChange = { c -> onUpdate { it.copy(lockParticlesEnabled = c) } })
                    SettingsToggleRow("Charging Aura Animation", checked = s.lockChargingAnimation, onCheckedChange = { c -> onUpdate { it.copy(lockChargingAnimation = c) } })
                    SettingsToggleRow("AMOLED Black Lock Mode", checked = s.lockAmoledBlack, onCheckedChange = { c -> onUpdate { it.copy(lockAmoledBlack = c) } })
                }
                SettingsSectionCard("Wallpapers") {
                    SettingsChipRow("Home Wallpaper", WallpaperId.entries.filter { it != WallpaperId.CUSTOM_URI }, s.homeWallpaper, { it.title }) { wp -> onUpdate { it.copy(homeWallpaper = wp) } }
                    SettingsChipRow("Lock Wallpaper", WallpaperId.entries.filter { it != WallpaperId.CUSTOM_URI }, s.lockWallpaper, { it.title }) { wp -> onUpdate { it.copy(lockWallpaper = wp) } }
                    SettingsSliderRow("Home Blur (Android 12+)", s.wallpaperBlurDp, 0f..32f, "${s.wallpaperBlurDp.roundToInt()} dp", onValueChange = { v -> onUpdate { it.copy(wallpaperBlurDp = v) } })
                    SettingsSliderRow("Home Dim", s.wallpaperDim, 0f..0.75f, "${(s.wallpaperDim * 100).roundToInt()}%", onValueChange = { v -> onUpdate { it.copy(wallpaperDim = v) } })
                    SettingsSliderRow("Lock Brightness", s.lockWallpaperBrightness, 0.25f..1f, "${(s.lockWallpaperBrightness * 100).roundToInt()}%", onValueChange = { v -> onUpdate { it.copy(lockWallpaperBrightness = v) } })
                    SettingsToggleRow("Live Aurora Effect", checked = s.liveWallpaperEffect, onCheckedChange = { c -> onUpdate { it.copy(liveWallpaperEffect = c) } })
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(onClick = onPickHomeWallpaper, modifier = Modifier.weight(1f)) { Text("Pick Home") }
                        OutlinedButton(onClick = onPickLockWallpaper, modifier = Modifier.weight(1f)) { Text("Pick Lock") }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        FilledTonalButton(onClick = { onApplySystemWallpaper(false, false) }, modifier = Modifier.weight(1f)) { Text("Set Home") }
                        FilledTonalButton(onClick = { onApplySystemWallpaper(true, false) }, modifier = Modifier.weight(1f)) { Text("Set Lock") }
                    }
                    Button(onClick = { onApplySystemWallpaper(false, true) }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Rounded.Wallpaper, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Apply to Both System Screens")
                    }
                }
            }

            SettingsCategory.CONTROL_CENTER -> {
                SettingsSectionCard("Appearance") {
                    SettingsToggleRow("Enable Control Center", checked = s.controlCenterEnabled, onCheckedChange = { c -> onUpdate { it.copy(controlCenterEnabled = c) } })
                    SettingsSliderRow("Glass Transparency", s.controlCenterAlpha, 0.35f..0.96f, "${(s.controlCenterAlpha * 100).roundToInt()}%", onValueChange = { v -> onUpdate { it.copy(controlCenterAlpha = v) } })
                    SettingsSliderRow("Blur Radius", s.controlCenterBlurDp, 0f..36f, "${s.controlCenterBlurDp.roundToInt()} dp", onValueChange = { v -> onUpdate { it.copy(controlCenterBlurDp = v) } })
                    SettingsSliderRow("Corner Radius", s.controlCenterCornerDp, 14f..36f, "${s.controlCenterCornerDp.roundToInt()} dp", onValueChange = { v -> onUpdate { it.copy(controlCenterCornerDp = v) } })
                    SettingsSliderRow("Tile Height", s.controlCenterTileSizeDp, 58f..90f, "${s.controlCenterTileSizeDp.roundToInt()} dp", onValueChange = { v -> onUpdate { it.copy(controlCenterTileSizeDp = v) } })
                    SettingsColorRow("Active Tile Accent", s.controlCenterAccentHex) { hex -> onUpdate { it.copy(controlCenterAccentHex = hex) } }
                }
                SettingsSectionCard("Reorder Quick Settings Tiles") {
                    s.controlCenterTileOrder.forEachIndexed { idx, tile ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("${idx + 1}. ${tile.label}", style = MaterialTheme.typography.bodyLarge, color = glass.textPrimary)
                            Row {
                                IconButton(
                                    onClick = { onMoveControlTile(idx, idx - 1) },
                                    enabled = idx > 0
                                ) { Icon(Icons.Rounded.ArrowUpward, contentDescription = "Move up") }
                                IconButton(
                                    onClick = { onMoveControlTile(idx, idx + 1) },
                                    enabled = idx < s.controlCenterTileOrder.lastIndex
                                ) { Icon(Icons.Rounded.ArrowDownward, contentDescription = "Move down") }
                            }
                        }
                    }
                }
            }

            SettingsCategory.VOLUME_PANEL -> {
                SettingsSectionCard("Custom Volume Interface") {
                    SettingsToggleRow("Enable Custom Volume Panel", checked = s.volumePanelEnabled, onCheckedChange = { c -> onUpdate { it.copy(volumePanelEnabled = c) } })
                    SettingsChipRow("Slider Orientation", VolumeOrientation.entries, s.volumeOrientation, { it.title }) { o -> onUpdate { it.copy(volumeOrientation = o) } }
                    SettingsSliderRow("Panel Scale", s.volumePanelSize, 0.85f..1.2f, "${(s.volumePanelSize * 100).roundToInt()}%", onValueChange = { v -> onUpdate { it.copy(volumePanelSize = v) } })
                    SettingsSliderRow("Transparency", s.volumePanelAlpha, 0.35f..0.96f, "${(s.volumePanelAlpha * 100).roundToInt()}%", onValueChange = { v -> onUpdate { it.copy(volumePanelAlpha = v) } })
                    SettingsColorRow("Slider Accent", s.volumeAccentHex) { hex -> onUpdate { it.copy(volumeAccentHex = hex) } }
                    SettingsToggleRow("Haptic Feedback on Adjust", checked = s.volumeHapticsEnabled, onCheckedChange = { c -> onUpdate { it.copy(volumeHapticsEnabled = c) } })
                }
                SettingsSectionCard("Visible Audio Channels") {
                    SettingsToggleRow("Media Volume", checked = s.showMediaVolume, onCheckedChange = { c -> onUpdate { it.copy(showMediaVolume = c) } })
                    SettingsToggleRow("Ringtone Volume", checked = s.showRingVolume, onCheckedChange = { c -> onUpdate { it.copy(showRingVolume = c) } })
                    SettingsToggleRow("Notification Volume", checked = s.showNotificationVolume, onCheckedChange = { c -> onUpdate { it.copy(showNotificationVolume = c) } })
                    SettingsToggleRow("Alarm Volume", checked = s.showAlarmVolume, onCheckedChange = { c -> onUpdate { it.copy(showAlarmVolume = c) } })
                }
            }

            SettingsCategory.DYNAMIC_ISLAND -> {
                SettingsSectionCard("Island Appearance") {
                    SettingsToggleRow("Enable Dynamic Island", checked = s.dynamicIslandEnabled, onCheckedChange = { c -> onUpdate { it.copy(dynamicIslandEnabled = c) } })
                    SettingsChipRow("Position", IslandPosition.entries, s.islandPosition, { it.title }) { p -> onUpdate { it.copy(islandPosition = p) } }
                    SettingsSliderRow("Scale", s.islandScale, 0.85f..1.2f, "${(s.islandScale * 100).roundToInt()}%", onValueChange = { v -> onUpdate { it.copy(islandScale = v) } })
                    SettingsColorRow("Indicator Accent", s.islandAccentHex) { hex -> onUpdate { it.copy(islandAccentHex = hex) } }
                }
                SettingsSectionCard("Live Modules") {
                    SettingsToggleRow("Battery & Charging Alerts", checked = s.islandShowBattery, onCheckedChange = { c -> onUpdate { it.copy(islandShowBattery = c) } })
                    SettingsToggleRow("Media Playback Controls", checked = s.islandShowMedia, onCheckedChange = { c -> onUpdate { it.copy(islandShowMedia = c) } })
                    SettingsToggleRow("Countdown Timer", checked = s.islandShowTimer, onCheckedChange = { c -> onUpdate { it.copy(islandShowTimer = c) } })
                    SettingsToggleRow("Notification Previews", checked = s.islandShowNotifications, onCheckedChange = { c -> onUpdate { it.copy(islandShowNotifications = c) } })
                }
            }

            SettingsCategory.ICONS_THEMES -> {
                SettingsSectionCard("Theme & Colors") {
                    SettingsChipRow("Preset", ThemePreset.entries, s.activePreset, { it.title }) { onApplyPreset(it) }
                    SettingsChipRow("Appearance", ThemeMode.entries, s.themeMode, { it.title }) { m -> onUpdate { it.copy(themeMode = m) } }
                    SettingsToggleRow("AMOLED True Black", checked = s.amoledMode, onCheckedChange = { c -> onUpdate { it.copy(amoledMode = c) } })
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        SettingsToggleRow("Material You Dynamic Colors", "Uses system wallpaper palette", s.useDynamicColor) { c -> onUpdate { it.copy(useDynamicColor = c) } }
                    }
                    SettingsColorRow("Custom Accent Color", s.accentHex) { hex -> onUpdate { it.copy(accentHex = hex, useDynamicColor = false, activePreset = ThemePreset.CUSTOM) } }
                    SettingsChipRow("Launcher Font", NovaFontChoice.entries, s.fontChoice, { it.displayName }) { f -> onUpdate { it.copy(fontChoice = f) } }
                }
                SettingsSectionCard("Icons") {
                    SettingsChipRow("Icon Shape", IconShape.entries, s.iconShape, { it.title }) { sh -> onUpdate { it.copy(iconShape = sh) } }
                    SettingsChipRow("Icon Theme Style", IconPackStyle.entries, s.iconPackStyle, { it.title }) { st -> onUpdate { it.copy(iconPackStyle = st) } }
                    SettingsToggleRow("Adaptive Icon Masking", checked = s.iconMaskingEnabled, onCheckedChange = { c -> onUpdate { it.copy(iconMaskingEnabled = c) } })
                    if (uiState.discoveredIconPacks.isNotEmpty()) {
                        Text("Installed Android Icon Packs (${uiState.discoveredIconPacks.size})", style = MaterialTheme.typography.labelLarge, color = glass.accent)
                        uiState.discoveredIconPacks.forEach { (pkg, label) ->
                            SettingsActionRow(
                                title = label,
                                subtitle = if (s.customIconPackPackage == pkg) "Selected" else pkg,
                                onClick = { onUpdate { it.copy(customIconPackPackage = pkg) } }
                            )
                        }
                    } else {
                        Text("No third-party ADW/Nova icon packs detected. Long-press any app to import a custom PNG icon.", style = MaterialTheme.typography.labelMedium, color = glass.textSecondary)
                    }
                }
            }

            SettingsCategory.WIDGETS -> {
                SettingsSectionCard("Active Home Widgets") {
                    WidgetType.entries.forEach { w ->
                        val enabled = w in s.enabledWidgets
                        SettingsToggleRow(w.title, w.description, enabled) { check ->
                            onUpdate { curr ->
                                val list = if (check) (curr.enabledWidgets + w).distinct() else curr.enabledWidgets - w
                                curr.copy(enabledWidgets = list)
                            }
                        }
                    }
                }
                SettingsSectionCard("Widget Surface") {
                    SettingsSliderRow("Transparency", s.widgetTransparency, 0.25f..0.95f, "${(s.widgetTransparency * 100).roundToInt()}%", onValueChange = { v -> onUpdate { it.copy(widgetTransparency = v) } })
                    SettingsToggleRow("Liquid Glass Blur Styling", checked = s.widgetBlurEnabled, onCheckedChange = { c -> onUpdate { it.copy(widgetBlurEnabled = c) } })
                }
            }

            SettingsCategory.GESTURES_ANIMATIONS -> {
                SettingsSectionCard("Gestures") {
                    SettingsChipRow("Swipe Up", GestureAction.entries, s.swipeUpAction, { it.title }) { a -> onUpdate { it.copy(swipeUpAction = a) } }
                    SettingsChipRow("Swipe Down", GestureAction.entries, s.swipeDownAction, { it.title }) { a -> onUpdate { it.copy(swipeDownAction = a) } }
                    SettingsChipRow("Double Tap", GestureAction.entries, s.doubleTapAction, { it.title }) { a -> onUpdate { it.copy(doubleTapAction = a) } }
                    SettingsChipRow("Two-Finger Swipe", GestureAction.entries, s.twoFingerSwipeAction, { it.title }) { a -> onUpdate { it.copy(twoFingerSwipeAction = a) } }
                    SettingsChipRow("Pinch", GestureAction.entries, s.pinchAction, { it.title }) { a -> onUpdate { it.copy(pinchAction = a) } }
                    SettingsToggleRow("Long-Press Edit Mode", checked = s.longPressEditEnabled, onCheckedChange = { c -> onUpdate { it.copy(longPressEditEnabled = c) } })
                }
                SettingsSectionCard("Animations") {
                    SettingsToggleRow("Disable Animations", checked = s.animationsDisabled, onCheckedChange = { c -> onUpdate { it.copy(animationsDisabled = c) } })
                    SettingsSliderRow("Global Speed", s.animationSpeed, 0.4f..2.0f, "${"%.1f".format(s.animationSpeed)}×", onValueChange = { v -> onUpdate { it.copy(animationSpeed = v) } })
                    SettingsSliderRow("Home Transition Speed", s.homeAnimSpeed, 0.4f..2.0f, "${"%.1f".format(s.homeAnimSpeed)}×", onValueChange = { v -> onUpdate { it.copy(homeAnimSpeed = v) } })
                    SettingsSliderRow("App Open / Close Speed", s.appOpenAnimSpeed, 0.4f..2.0f, "${"%.1f".format(s.appOpenAnimSpeed)}×", onValueChange = { v -> onUpdate { it.copy(appOpenAnimSpeed = v) } })
                    SettingsSliderRow("Folder & Dock Speed", s.folderAnimSpeed, 0.4f..2.0f, "${"%.1f".format(s.folderAnimSpeed)}×", onValueChange = { v -> onUpdate { it.copy(folderAnimSpeed = v) } })
                    SettingsSliderRow("Control Center Speed", s.controlAnimSpeed, 0.4f..2.0f, "${"%.1f".format(s.controlAnimSpeed)}×", onValueChange = { v -> onUpdate { it.copy(controlAnimSpeed = v) } })
                }
            }

            SettingsCategory.DISPLAY_PERFORMANCE -> {
                SettingsSectionCard("Animation Rendering Target") {
                    SettingsChipRow("Target FPS", RefreshTarget.entries, s.refreshTarget, { it.label }) { t -> onUpdate { it.copy(refreshTarget = t) } }
                    Text(
                        text = "Note: 260 FPS is an experimental rendering target, not a guaranteed physical display refresh rate. Actual pacing obeys your hardware panel Hz and Android Choreographer.",
                        style = MaterialTheme.typography.labelSmall,
                        color = glass.textSecondary
                    )
                }
                SettingsSectionCard("Hardware Telemetry (Live)") {
                    Text("Display Refresh Rate: ${status.displayRefreshRateHz.roundToInt()} Hz", style = MaterialTheme.typography.bodyLarge, color = glass.textPrimary)
                    Text("Supported Panel Rates: ${status.supportedRefreshRates.joinToString { "${it.roundToInt()} Hz" }}", style = MaterialTheme.typography.labelMedium, color = glass.textSecondary)
                    Text("Device RAM: ${status.memoryUsedMb} / ${status.memoryTotalMb} MB used", style = MaterialTheme.typography.bodyLarge, color = glass.textPrimary)
                    SettingsToggleRow("Show Live Performance HUD", "Displays measured frame rate overlay", s.showPerformanceMonitor) { c -> onUpdate { it.copy(showPerformanceMonitor = c) } }
                }
                SettingsSectionCard("Efficiency & Accessibility") {
                    SettingsToggleRow("Battery-Saving Animations", checked = s.batterySavingAnimations, onCheckedChange = { c -> onUpdate { it.copy(batterySavingAnimations = c) } })
                    SettingsToggleRow("Low-Memory Mode", checked = s.lowMemoryMode, onCheckedChange = { c -> onUpdate { it.copy(lowMemoryMode = c) } })
                    SettingsToggleRow("Hardware Acceleration Hint", checked = s.hardwareAccelerationEnabled, onCheckedChange = { c -> onUpdate { it.copy(hardwareAccelerationEnabled = c) } })
                    SettingsToggleRow("Haptic Feedback", checked = s.hapticsEnabled, onCheckedChange = { c -> onUpdate { it.copy(hapticsEnabled = c) } })
                    SettingsToggleRow("Reduce Transparency", checked = s.reduceTransparency, onCheckedChange = { c -> onUpdate { it.copy(reduceTransparency = c) } })
                    SettingsToggleRow("High-Contrast App Labels", checked = s.highContrastLabels, onCheckedChange = { c -> onUpdate { it.copy(highContrastLabels = c) } })
                }
            }

            SettingsCategory.APP_DRAWER -> {
                SettingsSectionCard("App Library Layout") {
                    SettingsToggleRow("Category Folders View", checked = s.drawerCategoryView, onCheckedChange = { c -> onUpdate { it.copy(drawerCategoryView = c) } })
                    SettingsSliderRow("Drawer Columns", s.drawerColumns.toFloat(), 3f..5f, "${s.drawerColumns}", steps = 1, onValueChange = { v -> onUpdate { it.copy(drawerColumns = v.roundToInt()) } })
                    SettingsToggleRow("Show Favorites Strip", checked = s.drawerShowFavorites, onCheckedChange = { c -> onUpdate { it.copy(drawerShowFavorites = c) } })
                    SettingsToggleRow("Show Recently Installed", checked = s.drawerShowRecent, onCheckedChange = { c -> onUpdate { it.copy(drawerShowRecent = c) } })
                    SettingsToggleRow("Sort Alphabetically (A–Z)", checked = s.drawerSortAscending, onCheckedChange = { c -> onUpdate { it.copy(drawerSortAscending = c) } })
                }
            }

            SettingsCategory.NOTIFICATIONS -> {
                SettingsSectionCard("Notification Integration") {
                    SettingsToggleRow("Launcher Icon Badges", checked = s.notificationBadgesEnabled, onCheckedChange = { c -> onUpdate { it.copy(notificationBadgesEnabled = c) } })
                    SettingsActionRow(
                        title = "Notification Access",
                        subtitle = if (status.hasNotificationAccess) "Granted — Dynamic Island & Lock previews active" else "Tap to grant Notification Listener access",
                        icon = Icons.Rounded.NotificationsActive,
                        onClick = { DeviceSystemController.openNotificationListenerSettings(context) }
                    )
                }
            }

            SettingsCategory.PRIVACY -> {
                SettingsSectionCard("Hidden Apps Vault (${s.hiddenPackages.size})") {
                    if (s.hiddenPackages.isEmpty()) {
                        Text("No apps are currently hidden. Long-press any app icon on Home or in App Library to hide it.", style = MaterialTheme.typography.bodyMedium, color = glass.textSecondary)
                    } else {
                        s.hiddenPackages.forEach { pkg ->
                            val label = uiState.installedApps.firstOrNull { it.packageName == pkg }?.label ?: pkg
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(label, style = MaterialTheme.typography.bodyLarge, color = glass.textPrimary)
                                FilledTonalButton(onClick = { onUnhideApp(pkg) }) {
                                    Icon(Icons.Rounded.Visibility, contentDescription = null)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Unhide")
                                }
                            }
                        }
                    }
                    Text("Privacy notice: NOVA OS stores all settings, labels, hidden apps, and imported wallpapers strictly on-device with zero tracking or cloud upload.", style = MaterialTheme.typography.labelSmall, color = glass.textSecondary)
                }
            }

            SettingsCategory.BACKUP_RESTORE -> {
                var pasteJson by remember { mutableStateOf("") }
                SettingsSectionCard("Backup & Restore Configuration") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(onClick = onExportJsonToFile, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Rounded.Backup, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Export File")
                        }
                        FilledTonalButton(onClick = onImportJsonFromFile, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Rounded.Restore, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Import File")
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = {
                                val json = onExportJson()
                                clipboard.setText(AnnotatedString(json))
                                onPostBanner("Copied NOVA OS JSON backup to clipboard")
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Copy JSON")
                        }
                        OutlinedButton(
                            onClick = {
                                val clip = clipboard.getText()?.text.orEmpty()
                                if (clip.isNotBlank()) onImportJsonString(clip)
                                else onPostBanner("Clipboard is empty")
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.ContentPaste, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Paste JSON")
                        }
                    }
                    OutlinedTextField(
                        value = pasteJson,
                        onValueChange = { pasteJson = it },
                        label = { Text("Or paste backup JSON manually") },
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (pasteJson.isNotBlank()) {
                        Button(onClick = { onImportJsonString(pasteJson); pasteJson = "" }, modifier = Modifier.fillMaxWidth()) {
                            Text("Restore from Text")
                        }
                    }
                }
                SettingsSectionCard("Factory Reset") {
                    OutlinedButton(onClick = onResetAll, modifier = Modifier.fillMaxWidth()) {
                        Text("Reset All NOVA OS Settings")
                    }
                }
            }

            SettingsCategory.ABOUT -> {
                SettingsSectionCard("NOVA OS Launcher") {
                    Text("NOVA OS • Version 1.0", style = MaterialTheme.typography.titleLarge, color = glass.textPrimary, fontWeight = FontWeight.Bold)
                    Text("Inspired by iOS Liquid Glass, OPPO ColorOS 15/16, Void Launcher, and Comet Launcher.", style = MaterialTheme.typography.bodyMedium, color = glass.textSecondary)
                    Spacer(Modifier.height(6.dp))
                    SettingsActionRow(
                        title = if (status.isDefaultLauncher) "NOVA OS is your Default Home App" else "Set NOVA OS as Default Launcher",
                        subtitle = if (status.isDefaultLauncher) "Active" else "Tap to open Android Default Home picker",
                        icon = Icons.Rounded.Home,
                        onClick = onRequestDefaultLauncher
                    )
                }
                SettingsSectionCard("Android Platform Compatibility Guide") {
                    Text(
                        text = "• Wi-Fi / Mobile Data / Airplane Mode: Android 10+ restricts silent background toggling; NOVA OS opens official Android system panels.\n" +
                            "• Brightness & Rotation Lock: Requires Modify System Settings permission.\n" +
                            "• Do Not Disturb: Requires Notification Policy Access.\n" +
                            "• Lock Screen Companion: Runs safely as a customizable preview companion without replacing Android's secure biometric/PIN lock screen.\n" +
                            "• Screenshot & Screen Recording: Protected by Android OS security; use system hardware keys or Quick Settings recorder.\n" +
                            "• 260 FPS Mode: Experimental frame target only; real frame rate matches your device's physical panel refresh rate.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = glass.textSecondary
                    )
                }
            }
        }

        if (category != SettingsCategory.BACKUP_RESTORE && category != SettingsCategory.ABOUT) {
            OutlinedButton(onClick = onResetCategory, modifier = Modifier.fillMaxWidth()) {
                Text("Reset ${category.title} to Default")
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}
