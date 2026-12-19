package com.example.ui

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.DeviceSystemController
import com.example.model.ActiveOverlay
import com.example.model.ThemeMode
import com.example.ui.components.NovaWallpaperBackdrop
import com.example.ui.screens.AppDrawerSheet
import com.example.ui.screens.AppOptionsDialog
import com.example.ui.screens.ControlCenterOverlay
import com.example.ui.screens.DynamicIslandOverlay
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LockScreenCompanionScreen
import com.example.ui.screens.PersonalizationStudioScreen
import com.example.ui.screens.VolumePanelOverlay
import com.example.ui.screens.settings.SettingsScreen
import com.example.ui.theme.NovaOsTheme
import com.example.viewmodel.NovaViewModel
import kotlinx.coroutines.delay

@Composable
fun NovaAppRoot(viewModel: NovaViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val settings = uiState.settings
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    val darkTheme = when (settings.themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.AUTO -> isSystemInDarkTheme()
    }

    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(15_000L)
        }
    }

    // Real frame-pacing monitor when enabled in Performance Settings
    var measuredFps by remember { mutableFloatStateOf(uiState.systemStatus.displayRefreshRateHz) }
    LaunchedEffect(settings.showPerformanceMonitor) {
        if (!settings.showPerformanceMonitor) return@LaunchedEffect
        var last = 0L
        var frames = 0
        var accumNs = 0L
        while (true) {
            withFrameNanos { ns ->
                if (last > 0L) {
                    accumNs += (ns - last)
                    frames++
                    if (accumNs >= 500_000_000L) {
                        measuredFps = frames / (accumNs / 1_000_000_000f)
                        frames = 0
                        accumNs = 0L
                    }
                }
                last = ns
            }
        }
    }

    // Show feedback banners
    LaunchedEffect(uiState.statusBanner) {
        val msg = uiState.statusBanner ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearBanner()
    }

    // Zero-permission Photo Picker launchers
    val homeWallpaperPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) viewModel.importCustomWallpaper(uri, forLockScreen = false)
    }
    val lockWallpaperPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) viewModel.importCustomWallpaper(uri, forLockScreen = true)
    }
    val customIconPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        val pkg = uiState.pendingIconPickPackage
        if (uri != null && pkg != null) {
            viewModel.importCustomAppIcon(pkg, uri)
        }
        viewModel.setPendingIconPickPackage(null)
    }

    // SAF Backup Export / Import JSON file launchers
    val exportBackupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(viewModel.exportBackupJson().toByteArray(Charsets.UTF_8))
                }
                viewModel.postBanner("Backup saved to file")
            }.onFailure {
                viewModel.postBanner("Export failed: ${it.message}")
            }
        }
    }
    val importBackupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                val content = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }.orEmpty()
                viewModel.importBackupJson(content)
            }.onFailure {
                viewModel.postBanner("Import failed: ${it.message}")
            }
        }
    }

    val defaultLauncherIntent = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        viewModel.refreshSystemStatus()
    }

    val animEnabled = !settings.animationsDisabled
    val springStiff = (Spring.StiffnessMediumLow * settings.animationSpeed.coerceIn(0.4f, 2f))

    NovaOsTheme(
        darkTheme = darkTheme,
        amoledMode = settings.amoledMode,
        useDynamicColor = settings.useDynamicColor,
        accentColor = Color(settings.accentHex),
        fontChoice = settings.fontChoice
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Persistent Wallpaper Backdrop behind Home Screen
            NovaWallpaperBackdrop(
                wallpaperId = settings.homeWallpaper,
                customPath = settings.customHomeWallpaperPath,
                blurDp = if (uiState.activeOverlay == ActiveOverlay.CONTROL_CENTER || uiState.activeOverlay == ActiveOverlay.APP_DRAWER) {
                    maxOf(settings.wallpaperBlurDp, settings.controlCenterBlurDp * 0.7f)
                } else settings.wallpaperBlurDp,
                dimAlpha = settings.wallpaperDim,
                amoledBlack = settings.amoledMode,
                liveEffect = settings.liveWallpaperEffect && !settings.batterySavingAnimations && animEnabled,
                accentColor = Color(settings.accentHex)
            )

            // Home Screen Workspace
            HomeScreen(
                uiState = uiState,
                nowMs = nowMs,
                onLaunchApp = viewModel::launchApp,
                onOpenAppOptions = viewModel::setAppForOptions,
                onOpenFolder = viewModel::setOpenFolder,
                onCloseFolder = { viewModel.setOpenFolder(null) },
                onToggleHomeEditing = viewModel::toggleHomeEditing,
                onGesture = viewModel::onGesture,
                onOpenOverlay = { overlay -> viewModel.setOverlay(overlay) },
                onCreateFolder = viewModel::createFolder,
                onRemoveFromFolder = viewModel::removeAppFromFolder,
                onMediaPrev = viewModel::mediaPrevious,
                onMediaPlayPause = viewModel::mediaPlayPause,
                onMediaNext = viewModel::mediaNext
            )

            // Overlay Screens
            AnimatedVisibility(
                visible = uiState.activeOverlay == ActiveOverlay.APP_DRAWER,
                enter = if (animEnabled) fadeIn() + slideInVertically(spring(stiffness = springStiff)) { it / 2 } else fadeIn(),
                exit = if (animEnabled) fadeOut() + slideOutVertically { it / 2 } else fadeOut()
            ) {
                AppDrawerSheet(
                    uiState = uiState,
                    onQueryChange = viewModel::setDrawerSearchQuery,
                    onToggleCategoryMode = { viewModel.updateSettings { it.copy(drawerCategoryView = !it.drawerCategoryView) } },
                    onToggleShowHidden = viewModel::toggleShowHiddenInDrawer,
                    onLaunchApp = {
                        viewModel.setOverlay(ActiveOverlay.NONE)
                        viewModel.launchApp(it)
                    },
                    onOpenAppOptions = viewModel::setAppForOptions,
                    onWebSearch = viewModel::performWebSearch,
                    onClose = { viewModel.setOverlay(ActiveOverlay.NONE) }
                )
            }

            AnimatedVisibility(
                visible = uiState.activeOverlay == ActiveOverlay.CONTROL_CENTER,
                enter = if (animEnabled) fadeIn() + slideInVertically(spring(stiffness = springStiff)) { -it / 3 } else fadeIn(),
                exit = if (animEnabled) fadeOut() + slideOutVertically { -it / 3 } else fadeOut()
            ) {
                ControlCenterOverlay(
                    settings = settings,
                    status = uiState.systemStatus,
                    onTileTap = viewModel::handleControlTileTap,
                    onBrightnessChange = viewModel::setBrightness,
                    onVolumeChange = viewModel::setStreamVolume,
                    onMediaPrev = viewModel::mediaPrevious,
                    onMediaPlayPause = viewModel::mediaPlayPause,
                    onMediaNext = viewModel::mediaNext,
                    onOpenSettings = { viewModel.setOverlay(ActiveOverlay.SETTINGS, com.example.model.SettingsCategory.CONTROL_CENTER) },
                    onClose = { viewModel.setOverlay(ActiveOverlay.NONE) }
                )
            }

            AnimatedVisibility(
                visible = uiState.activeOverlay == ActiveOverlay.VOLUME_PANEL,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                VolumePanelOverlay(
                    settings = settings,
                    status = uiState.systemStatus,
                    onVolumeChange = viewModel::setStreamVolume,
                    onOpenVolumeSettings = { viewModel.setOverlay(ActiveOverlay.SETTINGS, com.example.model.SettingsCategory.VOLUME_PANEL) },
                    onClose = { viewModel.setOverlay(ActiveOverlay.NONE) }
                )
            }

            AnimatedVisibility(
                visible = uiState.activeOverlay == ActiveOverlay.LOCK_COMPANION,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                LockScreenCompanionScreen(
                    settings = settings,
                    status = uiState.systemStatus,
                    notifications = uiState.notifications,
                    nowMs = nowMs,
                    onToggleAod = { viewModel.updateSettings { it.copy(lockAodPreview = !it.lockAodPreview) } },
                    onToggleFlashlight = viewModel::toggleFlashlight,
                    onOpenCamera = { DeviceSystemController.openCameraShortcut(context) },
                    onMediaPlayPause = viewModel::mediaPlayPause,
                    onApplyLockWallpaper = { viewModel.applyWallpaperToSystem(forLockScreen = true, both = false) },
                    onOpenLockSettings = { viewModel.setOverlay(ActiveOverlay.SETTINGS, com.example.model.SettingsCategory.LOCK_WALLPAPER) },
                    onClose = { viewModel.setOverlay(ActiveOverlay.NONE) }
                )
            }

            AnimatedVisibility(
                visible = uiState.activeOverlay == ActiveOverlay.PERSONALIZATION_STUDIO || uiState.activeOverlay == ActiveOverlay.THEME_STORE,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                PersonalizationStudioScreen(
                    settings = settings,
                    isThemeStoreFocus = uiState.activeOverlay == ActiveOverlay.THEME_STORE,
                    onApplyPreset = viewModel::applyThemePreset,
                    onUpdateSettings = viewModel::updateSettings,
                    onSaveSlot = viewModel::saveCustomPresetSlot,
                    onApplySlot = viewModel::applySavedPresetSlot,
                    onDeleteSlot = viewModel::deleteSavedPresetSlot,
                    onPickHomeWallpaper = {
                        homeWallpaperPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    onPickLockWallpaper = {
                        lockWallpaperPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    onExtractAccent = viewModel::extractAccentFromCurrentWallpaper,
                    onOpenOverlay = viewModel::setOverlay,
                    onClose = { viewModel.setOverlay(ActiveOverlay.NONE) }
                )
            }

            AnimatedVisibility(
                visible = uiState.activeOverlay == ActiveOverlay.SETTINGS,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                SettingsScreen(
                    uiState = uiState,
                    context = context,
                    onSelectCategory = viewModel::selectSettingsCategory,
                    onUpdate = viewModel::updateSettings,
                    onMoveControlTile = viewModel::moveControlTile,
                    onApplyPreset = viewModel::applyThemePreset,
                    onPickHomeWallpaper = {
                        homeWallpaperPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    onPickLockWallpaper = {
                        lockWallpaperPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    onApplySystemWallpaper = viewModel::applyWallpaperToSystem,
                    onUnhideApp = viewModel::toggleHideApp,
                    onExportJson = viewModel::exportBackupJson,
                    onExportJsonToFile = { exportBackupLauncher.launch("nova_os_backup.json") },
                    onImportJsonFromFile = { importBackupLauncher.launch(arrayOf("application/json", "text/plain")) },
                    onImportJsonString = viewModel::importBackupJson,
                    onResetCategory = viewModel::resetSettingsCategory,
                    onResetAll = viewModel::resetAllSettings,
                    onPostBanner = viewModel::postBanner,
                    onRequestDefaultLauncher = {
                        runCatching {
                            defaultLauncherIntent.launch(DeviceSystemController.createDefaultLauncherIntent(context))
                        }.onFailure {
                            Toast.makeText(context, "Open Android Settings → Apps → Default apps → Home app", Toast.LENGTH_LONG).show()
                        }
                    },
                    onClose = { viewModel.setOverlay(ActiveOverlay.NONE) }
                )
            }

            // Persistent Dynamic Island pill above Home & Drawer
            if (uiState.activeOverlay == ActiveOverlay.NONE || uiState.activeOverlay == ActiveOverlay.APP_DRAWER) {
                DynamicIslandOverlay(
                    settings = settings,
                    status = uiState.systemStatus,
                    notifications = uiState.notifications,
                    expanded = uiState.isIslandExpanded,
                    timerRemainingSec = uiState.activeTimerRemainingSec,
                    isTimerRunning = uiState.isTimerRunning,
                    onToggleExpanded = viewModel::toggleIslandExpanded,
                    onMediaPrev = viewModel::mediaPrevious,
                    onMediaPlayPause = viewModel::mediaPlayPause,
                    onMediaNext = viewModel::mediaNext,
                    onStartTimer = viewModel::startTimer,
                    onToggleTimerPause = viewModel::toggleTimerPause,
                    onResetTimer = viewModel::resetTimer,
                    modifier = Modifier.align(Alignment.TopCenter)
                )
            }

            // Optional Live Performance Monitor HUD
            if (settings.showPerformanceMonitor) {
                Text(
                    text = "${measuredFps.toInt()} FPS • ${uiState.systemStatus.displayRefreshRateHz.toInt()}Hz • ${uiState.systemStatus.memoryUsedMb}MB",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(settings.accentHex),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .padding(top = 48.dp, end = 12.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Black.copy(alpha = 0.72f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            // Long-press App Options Dialog
            uiState.selectedAppForOptions?.let { app ->
                AppOptionsDialog(
                    app = app,
                    settings = settings,
                    onDismiss = { viewModel.setAppForOptions(null) },
                    onRename = { newName -> viewModel.renameApp(app.packageName, newName) },
                    onToggleHide = { viewModel.toggleHideApp(app.packageName) },
                    onToggleFavorite = { viewModel.toggleFavoriteApp(app.packageName) },
                    onTogglePinDock = { viewModel.togglePinToDock(app.packageName) },
                    onAddToFolder = { fId -> viewModel.addAppToFolder(fId, app.packageName) },
                    onPickCustomIcon = {
                        viewModel.setPendingIconPickPackage(app.packageName)
                        customIconPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    onClearCustomIcon = { viewModel.clearCustomAppIcon(app.packageName) },
                    onOpenSystemInfo = { DeviceSystemController.openAppInfo(context, app.packageName) }
                )
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 108.dp)
            )
        }
    }
}
