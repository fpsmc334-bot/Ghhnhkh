package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.AppCategory
import com.example.model.InstalledApp
import com.example.model.SearchProvider
import com.example.ui.components.AppIconTile
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.theme.LocalNovaGlass
import com.example.viewmodel.NovaUiState

@Composable
fun AppDrawerSheet(
    uiState: NovaUiState,
    onQueryChange: (String) -> Unit,
    onToggleCategoryMode: () -> Unit,
    onToggleShowHidden: () -> Unit,
    onLaunchApp: (InstalledApp) -> Unit,
    onOpenAppOptions: (InstalledApp) -> Unit,
    onWebSearch: (String) -> Unit,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)
    val settings = uiState.settings
    val glass = LocalNovaGlass.current

    val filteredApps = remember(
        uiState.installedApps,
        uiState.drawerSearchQuery,
        settings.hiddenPackages,
        uiState.showHiddenInDrawer,
        settings.drawerSortAscending,
        settings.customLabels
    ) {
        val base = uiState.installedApps.filter { app ->
            val hidden = app.packageName in settings.hiddenPackages
            if (uiState.showHiddenInDrawer) hidden else !hidden
        }
        val query = uiState.drawerSearchQuery.trim().lowercase()
        val matched = if (query.isEmpty()) base else base.filter { app ->
            val lbl = (settings.customLabels[app.packageName] ?: app.label).lowercase()
            lbl.contains(query) || app.packageName.lowercase().contains(query)
        }
        if (settings.drawerSortAscending) {
            matched.sortedBy { (settings.customLabels[it.packageName] ?: it.label).lowercase() }
        } else {
            matched.sortedByDescending { (settings.customLabels[it.packageName] ?: it.label).lowercase() }
        }
    }

    val recentApps = remember(uiState.installedApps, settings.hiddenPackages) {
        uiState.installedApps
            .filter { it.packageName !in settings.hiddenPackages && it.novaToolId == null }
            .sortedByDescending { it.installTimeMs }
            .take(6)
    }

    val favApps = remember(uiState.installedApps, settings.favoritePackages) {
        uiState.installedApps.filter { it.packageName in settings.favoritePackages }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(glass.scrimColor.copy(alpha = if (glass.isDark) 0.78f else 0.55f))
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (uiState.showHiddenInDrawer) "Hidden Apps Vault" else "App Library",
                    style = MaterialTheme.typography.headlineMedium,
                    color = glass.textPrimary
                )
                Row {
                    if (settings.hiddenPackages.isNotEmpty()) {
                        IconButton(
                            onClick = onToggleShowHidden,
                            modifier = Modifier.testTag("drawer_hidden_toggle")
                        ) {
                            Icon(
                                if (uiState.showHiddenInDrawer) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                                contentDescription = "Toggle hidden apps vault",
                                tint = if (uiState.showHiddenInDrawer) glass.accent else glass.textSecondary
                            )
                        }
                    }
                    IconButton(
                        onClick = onToggleCategoryMode,
                        modifier = Modifier.testTag("drawer_view_mode_toggle")
                    ) {
                        Icon(
                            if (settings.drawerCategoryView) Icons.Rounded.Apps else Icons.Rounded.GridView,
                            contentDescription = "Switch category or grid layout",
                            tint = glass.textPrimary
                        )
                    }
                    IconButton(onClick = onClose, modifier = Modifier.testTag("drawer_close_button")) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close App Drawer", tint = glass.textPrimary)
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Instant Search Field
            LiquidGlassSurface(
                modifier = Modifier.fillMaxWidth(),
                shape = CircleShape,
                alpha = 0.74f,
                reduceTransparency = settings.reduceTransparency
            ) {
                OutlinedTextField(
                    value = uiState.drawerSearchQuery,
                    onValueChange = onQueryChange,
                    placeholder = { Text("Search ${uiState.installedApps.size} apps...", color = glass.textSecondary) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = glass.accent) },
                    trailingIcon = {
                        if (uiState.drawerSearchQuery.isNotBlank()) {
                            IconButton(onClick = { onQueryChange("") }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear search", tint = glass.textSecondary)
                            }
                        }
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedTextColor = glass.textPrimary,
                        unfocusedTextColor = glass.textPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("drawer_search_input")
                )
            }

            // Optional Web Search trigger
            if (uiState.drawerSearchQuery.isNotBlank() && settings.searchProvider != SearchProvider.APPS_ONLY) {
                Spacer(Modifier.height(8.dp))
                FilterChip(
                    selected = true,
                    onClick = { onWebSearch(uiState.drawerSearchQuery) },
                    leadingIcon = { Icon(Icons.Rounded.Public, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text("Search \"${uiState.drawerSearchQuery}\" on ${settings.searchProvider.title}") }
                )
            }

            Spacer(Modifier.height(14.dp))

            if (uiState.showHiddenInDrawer && filteredApps.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = glass.textSecondary, modifier = Modifier.size(44.dp))
                        Spacer(Modifier.height(10.dp))
                        Text("No hidden apps", style = MaterialTheme.typography.titleMedium, color = glass.textPrimary)
                        Text("Long-press any app to hide it here.", style = MaterialTheme.typography.bodyMedium, color = glass.textSecondary)
                    }
                }
            } else if (settings.drawerCategoryView && uiState.drawerSearchQuery.isBlank() && !uiState.showHiddenInDrawer) {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    if (settings.drawerShowFavorites && favApps.isNotEmpty()) {
                        item {
                            DrawerSectionStrip(
                                title = "Favorites",
                                apps = favApps,
                                settings = settings,
                                onLaunchApp = onLaunchApp,
                                onOpenAppOptions = onOpenAppOptions
                            )
                        }
                    }
                    if (settings.drawerShowRecent && recentApps.isNotEmpty()) {
                        item {
                            DrawerSectionStrip(
                                title = "Recently Installed",
                                apps = recentApps,
                                settings = settings,
                                onLaunchApp = onLaunchApp,
                                onOpenAppOptions = onOpenAppOptions
                            )
                        }
                    }
                    val grouped = filteredApps.groupBy { it.category }
                    items(AppCategory.entries.filter { grouped[it].orEmpty().isNotEmpty() }) { category ->
                        val catApps = grouped[category].orEmpty()
                        LiquidGlassSurface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(26.dp),
                            alpha = 0.68f,
                            reduceTransparency = settings.reduceTransparency
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(category.title, style = MaterialTheme.typography.titleMedium, color = glass.textPrimary, fontWeight = FontWeight.SemiBold)
                                    Text("${catApps.size}", style = MaterialTheme.typography.labelMedium, color = glass.accent)
                                }
                                Spacer(Modifier.height(12.dp))
                                val chunked = catApps.chunked(settings.drawerColumns)
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    chunked.forEach { rowApps ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceEvenly
                                        ) {
                                            rowApps.forEach { app ->
                                                AppIconTile(
                                                    app = app,
                                                    displayLabel = settings.customLabels[app.packageName] ?: app.label,
                                                    iconSize = 52.dp,
                                                    iconShape = settings.iconShape,
                                                    iconPackStyle = settings.iconPackStyle,
                                                    customIconPath = settings.customIconPaths[app.packageName],
                                                    showLabel = true,
                                                    labelSizeSp = 11f,
                                                    highContrastLabel = false,
                                                    badgeCount = 0,
                                                    onClick = { onLaunchApp(app) },
                                                    onLongClick = { onOpenAppOptions(app) },
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                            repeat((settings.drawerColumns - rowApps.size).coerceAtLeast(0)) {
                                                Spacer(Modifier.weight(1f))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(settings.drawerColumns),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredApps, key = { it.packageName }) { app ->
                        AppIconTile(
                            app = app,
                            displayLabel = settings.customLabels[app.packageName] ?: app.label,
                            iconSize = 54.dp,
                            iconShape = settings.iconShape,
                            iconPackStyle = settings.iconPackStyle,
                            customIconPath = settings.customIconPaths[app.packageName],
                            showLabel = true,
                            labelSizeSp = 11.5f,
                            highContrastLabel = false,
                            badgeCount = 0,
                            onClick = { onLaunchApp(app) },
                            onLongClick = { onOpenAppOptions(app) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DrawerSectionStrip(
    title: String,
    apps: List<InstalledApp>,
    settings: com.example.model.NovaSettings,
    onLaunchApp: (InstalledApp) -> Unit,
    onOpenAppOptions: (InstalledApp) -> Unit
) {
    val glass = LocalNovaGlass.current
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = glass.textSecondary,
            modifier = Modifier.padding(start = 6.dp, bottom = 8.dp)
        )
        LiquidGlassSurface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            alpha = 0.62f,
            reduceTransparency = settings.reduceTransparency
        ) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(apps, key = { it.packageName }) { app ->
                    AppIconTile(
                        app = app,
                        displayLabel = settings.customLabels[app.packageName] ?: app.label,
                        iconSize = 50.dp,
                        iconShape = settings.iconShape,
                        iconPackStyle = settings.iconPackStyle,
                        customIconPath = settings.customIconPaths[app.packageName],
                        showLabel = true,
                        labelSizeSp = 11f,
                        highContrastLabel = false,
                        badgeCount = 0,
                        onClick = { onLaunchApp(app) },
                        onLongClick = { onOpenAppOptions(app) }
                    )
                }
            }
        }
    }
}
