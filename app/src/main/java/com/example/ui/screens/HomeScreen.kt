package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Done
import androidx.compose.material.icons.rounded.DriveFileRenameOutline
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ActiveOverlay
import com.example.model.AppFolder
import com.example.model.GestureAction
import com.example.model.InstalledApp
import com.example.model.NovaNotification
import com.example.model.NovaSettings
import com.example.model.SystemStatus
import com.example.ui.components.AppIconTile
import com.example.ui.components.LauncherWidgetCard
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.theme.LocalNovaGlass
import com.example.viewmodel.NovaUiState
import kotlin.math.abs
import kotlin.math.hypot

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    uiState: NovaUiState,
    nowMs: Long,
    onLaunchApp: (InstalledApp) -> Unit,
    onOpenAppOptions: (InstalledApp) -> Unit,
    onOpenFolder: (AppFolder) -> Unit,
    onCloseFolder: () -> Unit,
    onToggleHomeEditing: () -> Unit,
    onGesture: (GestureAction) -> Unit,
    onOpenOverlay: (ActiveOverlay) -> Unit,
    onCreateFolder: (String, String?) -> Unit,
    onRemoveFromFolder: (String, String) -> Unit,
    onMediaPrev: () -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    val settings = uiState.settings
    val glass = LocalNovaGlass.current
    var showNewFolderDialog by remember { mutableStateOf(false) }

    // Filter visible apps (excluding hidden and apps inside dock if desired? Keep dock pinned + available)
    val visibleApps = remember(uiState.installedApps, settings.hiddenPackages) {
        uiState.installedApps.filterNot { it.packageName in settings.hiddenPackages }
    }
    val folderPkgSet = remember(settings.folders) {
        settings.folders.flatMap { it.packageNames }.toSet()
    }
    val homeGridApps = remember(visibleApps, folderPkgSet, settings.dockPackages) {
        visibleApps.filterNot { it.packageName in folderPkgSet || it.packageName in settings.dockPackages }
    }
    val dockApps = remember(uiState.installedApps, settings.dockPackages, settings.dockIconCount) {
        settings.dockPackages
            .mapNotNull { pkg -> uiState.installedApps.firstOrNull { it.packageName == pkg } }
            .take(settings.dockIconCount)
    }
    val badgeMap = remember(uiState.notifications, settings.notificationBadgesEnabled) {
        if (!settings.notificationBadgesEnabled) emptyMap()
        else uiState.notifications.groupingBy { it.packageName }.eachCount()
    }

    val pagerState = rememberPagerState(pageCount = { settings.pageCount.coerceIn(1, 5) })
    val itemsPerPage = (settings.gridColumns * settings.gridRows).coerceAtLeast(8)

    // Gesture tracking for pinch / two-finger swipe / vertical swipe
    var dragAccumY by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(settings.swipeUpAction, settings.swipeDownAction) {
                detectVerticalDragGestures(
                    onDragStart = { dragAccumY = 0f },
                    onDragEnd = {
                        if (dragAccumY < -110f) onGesture(settings.swipeUpAction)
                        else if (dragAccumY > 110f) onGesture(settings.swipeDownAction)
                        dragAccumY = 0f
                    },
                    onVerticalDrag = { _, dragAmount -> dragAccumY += dragAmount }
                )
            }
            .pointerInput(settings.doubleTapAction, settings.longPressEditEnabled) {
                detectTapGestures(
                    onDoubleTap = { onGesture(settings.doubleTapAction) },
                    onLongPress = { if (settings.longPressEditEnabled) onToggleHomeEditing() }
                )
            }
            .pointerInput(settings.pinchAction, settings.twoFingerSwipeAction) {
                awaitPointerEventScope {
                    var initialSpan = -1f
                    var initialMidY = -1f
                    var triggered = false
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Final)
                        val pressed = event.changes.filter { it.pressed }
                        if (pressed.size >= 2) {
                            val p1 = pressed[0].position
                            val p2 = pressed[1].position
                            val span = hypot((p1.x - p2.x).toDouble(), (p1.y - p2.y).toDouble()).toFloat()
                            val midY = (p1.y + p2.y) / 2f
                            if (initialSpan < 0f) {
                                initialSpan = span
                                initialMidY = midY
                                triggered = false
                            } else if (!triggered) {
                                if (abs(span - initialSpan) > 120f) {
                                    triggered = true
                                    onGesture(settings.pinchAction)
                                } else if (abs(midY - initialMidY) > 140f) {
                                    triggered = true
                                    onGesture(settings.twoFingerSwipeAction)
                                }
                            }
                        } else {
                            initialSpan = -1f
                            initialMidY = -1f
                            triggered = false
                        }
                    }
                }
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(top = if (settings.dynamicIslandEnabled) 54.dp else 14.dp, bottom = 10.dp)
        ) {
            // Home Edit Mode top bar
            AnimatedVisibility(visible = uiState.isHomeEditing) {
                LiquidGlassSurface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(20.dp),
                    alpha = 0.85f
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            TextButton(
                                onClick = { showNewFolderDialog = true },
                                modifier = Modifier.testTag("home_add_folder_button")
                            ) {
                                Icon(Icons.Rounded.CreateNewFolder, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Folder")
                            }
                            TextButton(
                                onClick = { onOpenOverlay(ActiveOverlay.PERSONALIZATION_STUDIO) },
                                modifier = Modifier.testTag("home_open_studio_edit_button")
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Studio")
                            }
                        }
                        Button(
                            onClick = onToggleHomeEditing,
                            modifier = Modifier.testTag("home_edit_done_button")
                        ) {
                            Icon(Icons.Rounded.Done, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Done")
                        }
                    }
                }
            }

            // Main multi-page home workspace
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { pageIndex ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp)
                ) {
                    if (pageIndex == 0 && settings.enabledWidgets.isNotEmpty()) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(top = 6.dp, bottom = 12.dp)
                        ) {
                            settings.enabledWidgets.take(2).forEach { wType ->
                                LauncherWidgetCard(
                                    widgetType = wType,
                                    systemStatus = uiState.systemStatus,
                                    nowMs = nowMs,
                                    alpha = settings.widgetTransparency,
                                    cornerRadiusDp = settings.cornerRadiusDp,
                                    reduceTransparency = settings.reduceTransparency,
                                    onOpenControlCenter = { onOpenOverlay(ActiveOverlay.CONTROL_CENTER) },
                                    onOpenStudio = { onOpenOverlay(ActiveOverlay.PERSONALIZATION_STUDIO) },
                                    onMediaPrev = onMediaPrev,
                                    onMediaPlayPause = onMediaPlayPause,
                                    onMediaNext = onMediaNext
                                )
                            }
                        }
                    } else if (pageIndex == 1 && settings.enabledWidgets.size > 2) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(top = 6.dp, bottom = 12.dp)
                        ) {
                            settings.enabledWidgets.drop(2).take(2).forEach { wType ->
                                LauncherWidgetCard(
                                    widgetType = wType,
                                    systemStatus = uiState.systemStatus,
                                    nowMs = nowMs,
                                    alpha = settings.widgetTransparency,
                                    cornerRadiusDp = settings.cornerRadiusDp,
                                    reduceTransparency = settings.reduceTransparency,
                                    onOpenControlCenter = { onOpenOverlay(ActiveOverlay.CONTROL_CENTER) },
                                    onOpenStudio = { onOpenOverlay(ActiveOverlay.PERSONALIZATION_STUDIO) },
                                    onMediaPrev = onMediaPrev,
                                    onMediaPlayPause = onMediaPlayPause,
                                    onMediaNext = onMediaNext
                                )
                            }
                        }
                    }

                    // Page folders (on page 0)
                    val pageFolders = if (pageIndex == 0) settings.folders else emptyList()
                    val page0Capacity = if (pageIndex == 0) (itemsPerPage - 8 - pageFolders.size).coerceAtLeast(4) else itemsPerPage
                    val startIdx = if (pageIndex == 0) 0 else (itemsPerPage - 8 - settings.folders.size).coerceAtLeast(4) + (pageIndex - 1) * itemsPerPage
                    val pageApps = if (startIdx in homeGridApps.indices) {
                        homeGridApps.subList(startIdx, (startIdx + page0Capacity).coerceAtMost(homeGridApps.size))
                    } else emptyList()

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(settings.gridColumns),
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        userScrollEnabled = true
                    ) {
                        items(pageFolders, key = { it.id }) { folder ->
                            FolderIconTile(
                                folder = folder,
                                allApps = uiState.installedApps,
                                settings = settings,
                                onClick = { onOpenFolder(folder) }
                            )
                        }
                        items(pageApps, key = { it.packageName }) { app ->
                            val label = settings.customLabels[app.packageName]?.takeIf { it.isNotBlank() } ?: app.label
                            AppIconTile(
                                app = app,
                                displayLabel = label,
                                iconSize = settings.iconSizeDp.dp,
                                iconShape = settings.iconShape,
                                iconPackStyle = settings.iconPackStyle,
                                customIconPath = settings.customIconPaths[app.packageName],
                                showLabel = settings.showIconLabels,
                                labelSizeSp = settings.labelSizeSp,
                                highContrastLabel = settings.highContrastLabels,
                                badgeCount = badgeMap[app.packageName] ?: 0,
                                onClick = {
                                    if (uiState.isHomeEditing) onOpenAppOptions(app)
                                    else onLaunchApp(app)
                                },
                                onLongClick = { onOpenAppOptions(app) }
                            )
                        }
                    }
                }
            }

            // Quick utility pills & page dots
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (settings.showSearchBar) {
                    LiquidGlassSurface(
                        modifier = Modifier
                            .height(48.dp)
                            .weight(1f)
                            .testTag("home_search_pill")
                            .clickable { onOpenOverlay(ActiveOverlay.APP_DRAWER) },
                        shape = CircleShape,
                        alpha = 0.56f,
                        reduceTransparency = settings.reduceTransparency
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = "Search apps",
                                tint = glass.textPrimary.copy(alpha = 0.85f),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Search",
                                style = MaterialTheme.typography.labelLarge,
                                color = glass.textPrimary.copy(alpha = 0.85f)
                            )
                        }
                    }
                } else {
                    Spacer(Modifier.width(12.dp))
                }

                Spacer(Modifier.width(12.dp))

                // Page indicators
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(settings.pageCount) { index ->
                        val selected = pagerState.currentPage == index
                        Box(
                            modifier = Modifier
                                .size(width = if (selected) 18.dp else 7.dp, height = 7.dp)
                                .clip(CircleShape)
                                .background(
                                    if (selected) glass.accent else Color.White.copy(alpha = 0.42f)
                                )
                        )
                    }
                }

                Spacer(Modifier.width(12.dp))

                // Quick Control Center pill
                LiquidGlassSurface(
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("home_control_center_button")
                        .clickable { onOpenOverlay(ActiveOverlay.CONTROL_CENTER) },
                    shape = CircleShape,
                    alpha = 0.56f,
                    reduceTransparency = settings.reduceTransparency
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = "Open Control Center",
                            tint = glass.textPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Frosted iOS-style Dock
            if (settings.showDock) {
                LiquidGlassSurface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .testTag("home_dock"),
                    shape = RoundedCornerShape((settings.cornerRadiusDp + 6f).coerceIn(22f, 36f).dp),
                    alpha = settings.dockBackgroundAlpha,
                    reduceTransparency = settings.reduceTransparency
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        dockApps.forEach { app ->
                            val label = settings.customLabels[app.packageName]?.takeIf { it.isNotBlank() } ?: app.label
                            AppIconTile(
                                app = app,
                                displayLabel = label,
                                iconSize = settings.iconSizeDp.coerceIn(48f, 60f).dp,
                                iconShape = settings.iconShape,
                                iconPackStyle = settings.iconPackStyle,
                                customIconPath = settings.customIconPaths[app.packageName],
                                showLabel = false,
                                labelSizeSp = settings.labelSizeSp,
                                highContrastLabel = false,
                                badgeCount = badgeMap[app.packageName] ?: 0,
                                onClick = { onLaunchApp(app) },
                                onLongClick = { onOpenAppOptions(app) }
                            )
                        }
                    }
                }
            }
        }

        // Expanded Folder Popup
        AnimatedVisibility(
            visible = uiState.openFolder != null,
            enter = fadeIn() + scaleIn(initialScale = 0.85f, animationSpec = spring(stiffness = Spring.StiffnessMediumLow)),
            exit = fadeOut() + scaleOut(targetScale = 0.85f)
        ) {
            val folder = uiState.openFolder
            if (folder != null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.55f))
                        .clickable { onCloseFolder() },
                    contentAlignment = Alignment.Center
                ) {
                    LiquidGlassSurface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 28.dp)
                            .clickable(enabled = false) {},
                        shape = RoundedCornerShape(32.dp),
                        alpha = 0.84f,
                        reduceTransparency = settings.reduceTransparency
                    ) {
                        Column(
                            modifier = Modifier.padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = folder.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = glass.textPrimary
                                )
                                IconButton(onClick = onCloseFolder) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Close folder", tint = glass.textSecondary)
                                }
                            }
                            Spacer(Modifier.height(14.dp))
                            val folderApps = folder.packageNames.mapNotNull { pkg ->
                                uiState.installedApps.firstOrNull { it.packageName == pkg }
                            }
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(3),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(folderApps, key = { it.packageName }) { app ->
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        AppIconTile(
                                            app = app,
                                            displayLabel = settings.customLabels[app.packageName] ?: app.label,
                                            iconSize = 56.dp,
                                            iconShape = settings.iconShape,
                                            iconPackStyle = settings.iconPackStyle,
                                            customIconPath = settings.customIconPaths[app.packageName],
                                            showLabel = true,
                                            labelSizeSp = 11.5f,
                                            highContrastLabel = false,
                                            badgeCount = badgeMap[app.packageName] ?: 0,
                                            onClick = {
                                                onCloseFolder()
                                                onLaunchApp(app)
                                            },
                                            onLongClick = { onOpenAppOptions(app) }
                                        )
                                        if (uiState.isHomeEditing) {
                                            IconButton(onClick = { onRemoveFromFolder(folder.id, app.packageName) }) {
                                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove from folder", tint = Color(0xFFFF453A), modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showNewFolderDialog) {
        var folderName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showNewFolderDialog = false },
            title = { Text("Create App Folder") },
            text = {
                OutlinedTextField(
                    value = folderName,
                    onValueChange = { folderName = it },
                    label = { Text("Folder name") },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    onCreateFolder(folderName, null)
                    showNewFolderDialog = false
                }) { Text("Create") }
            },
            dismissButton = {
                TextButton(onClick = { showNewFolderDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun FolderIconTile(
    folder: AppFolder,
    allApps: List<InstalledApp>,
    settings: NovaSettings,
    onClick: () -> Unit
) {
    val glass = LocalNovaGlass.current
    val previewApps = remember(folder, allApps) {
        folder.packageNames.take(4).mapNotNull { pkg -> allApps.firstOrNull { it.packageName == pkg } }
    }
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LiquidGlassSurface(
            modifier = Modifier.size(settings.iconSizeDp.coerceAtLeast(52f).dp),
            shape = RoundedCornerShape(18.dp),
            alpha = 0.56f,
            reduceTransparency = settings.reduceTransparency
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    previewApps.getOrNull(0)?.let {
                        Box(Modifier.weight(1f).clip(RoundedCornerShape(6.dp)).background(glass.accent.copy(alpha = 0.55f)).fillMaxSize())
                    } ?: Spacer(Modifier.weight(1f))
                    previewApps.getOrNull(1)?.let {
                        Box(Modifier.weight(1f).clip(RoundedCornerShape(6.dp)).background(Color(0xFF6366F1).copy(alpha = 0.65f)).fillMaxSize())
                    } ?: Spacer(Modifier.weight(1f))
                }
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    previewApps.getOrNull(2)?.let {
                        Box(Modifier.weight(1f).clip(RoundedCornerShape(6.dp)).background(Color(0xFF2DD4BF).copy(alpha = 0.65f)).fillMaxSize())
                    } ?: Spacer(Modifier.weight(1f))
                    previewApps.getOrNull(3)?.let {
                        Box(Modifier.weight(1f).clip(RoundedCornerShape(6.dp)).background(Color(0xFFEC4899).copy(alpha = 0.55f)).fillMaxSize())
                    } ?: Spacer(Modifier.weight(1f))
                }
            }
        }
        if (settings.showIconLabels) {
            Spacer(Modifier.height(5.dp))
            Text(
                text = folder.name,
                fontSize = settings.labelSizeSp.sp,
                color = Color.White.copy(alpha = 0.92f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(settings.iconSizeDp.dp + 18.dp)
            )
        }
    }
}

@Composable
fun AppOptionsDialog(
    app: InstalledApp,
    settings: NovaSettings,
    onDismiss: () -> Unit,
    onRename: (String) -> Unit,
    onToggleHide: () -> Unit,
    onToggleFavorite: () -> Unit,
    onTogglePinDock: () -> Unit,
    onAddToFolder: (String) -> Unit,
    onPickCustomIcon: () -> Unit,
    onClearCustomIcon: () -> Unit,
    onOpenSystemInfo: () -> Unit
) {
    var showRename by remember { mutableStateOf(false) }
    var renameText by remember(app) { mutableStateOf(settings.customLabels[app.packageName] ?: app.label) }
    val isHidden = app.packageName in settings.hiddenPackages
    val isFav = app.packageName in settings.favoritePackages
    val isDocked = app.packageName in settings.dockPackages
    val hasCustomIcon = app.packageName in settings.customIconPaths

    if (showRename) {
        AlertDialog(
            onDismissRequest = { showRename = false },
            title = { Text("Rename App") },
            text = {
                OutlinedTextField(
                    value = renameText,
                    onValueChange = { renameText = it },
                    label = { Text("Display label") },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    onRename(renameText)
                    showRename = false
                    onDismiss()
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = {
                    onRename("")
                    showRename = false
                    onDismiss()
                }) { Text("Reset") }
            }
        )
    } else {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = {
                Text(
                    text = settings.customLabels[app.packageName] ?: app.label,
                    fontWeight = FontWeight.SemiBold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    OptionRow(Icons.Rounded.DriveFileRenameOutline, "Rename label") { showRename = true }
                    OptionRow(Icons.Rounded.Image, if (hasCustomIcon) "Replace custom PNG icon" else "Import custom PNG icon") {
                        onPickCustomIcon()
                        onDismiss()
                    }
                    if (hasCustomIcon) {
                        OptionRow(Icons.Rounded.Close, "Restore original icon") {
                            onClearCustomIcon()
                            onDismiss()
                        }
                    }
                    OptionRow(
                        if (isFav) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                        if (isFav) "Remove from favorites" else "Add to favorites"
                    ) { onToggleFavorite(); onDismiss() }
                    OptionRow(Icons.Rounded.PushPin, if (isDocked) "Remove from dock" else "Pin to dock") {
                        onTogglePinDock(); onDismiss()
                    }
                    OptionRow(
                        if (isHidden) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                        if (isHidden) "Unhide app" else "Hide app"
                    ) { onToggleHide(); onDismiss() }
                    if (settings.folders.isNotEmpty()) {
                        settings.folders.take(2).forEach { folder ->
                            if (app.packageName !in folder.packageNames) {
                                OptionRow(Icons.Rounded.CreateNewFolder, "Add to \"${folder.name}\"") {
                                    onAddToFolder(folder.id); onDismiss()
                                }
                            }
                        }
                    }
                    if (app.novaToolId == null) {
                        OptionRow(Icons.Rounded.Info, "Android App Info") {
                            onOpenSystemInfo(); onDismiss()
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = onDismiss) { Text("Close") }
            }
        )
    }
}

@Composable
private fun OptionRow(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Text(label, style = MaterialTheme.typography.bodyLarge)
    }
}
