package com.example.ui.screens.settings

import android.content.Context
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.DynamicFeed
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.NovaSettings
import com.example.model.SettingsCategory
import com.example.model.ThemePreset
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.theme.LocalNovaGlass
import com.example.viewmodel.NovaUiState

private fun categoryIconAndColor(category: SettingsCategory): Pair<ImageVector, Color> = when (category) {
    SettingsCategory.HOME_SCREEN -> Icons.Rounded.Home to Color(0xFF38BDF8)
    SettingsCategory.LOCK_WALLPAPER -> Icons.Rounded.Lock to Color(0xFF6366F1)
    SettingsCategory.CONTROL_CENTER -> Icons.Rounded.Tune to Color(0xFF0EA5E9)
    SettingsCategory.VOLUME_PANEL -> Icons.Rounded.VolumeUp to Color(0xFF8B5CF6)
    SettingsCategory.DYNAMIC_ISLAND -> Icons.Rounded.DynamicFeed to Color(0xFF14B8A6)
    SettingsCategory.ICONS_THEMES -> Icons.Rounded.Palette to Color(0xFFEC4899)
    SettingsCategory.WIDGETS -> Icons.Rounded.Widgets to Color(0xFF22C55E)
    SettingsCategory.GESTURES_ANIMATIONS -> Icons.Rounded.Animation to Color(0xFFF59E0B)
    SettingsCategory.DISPLAY_PERFORMANCE -> Icons.Rounded.Speed to Color(0xFF06B6D4)
    SettingsCategory.APP_DRAWER -> Icons.Rounded.Apps to Color(0xFF3B82F6)
    SettingsCategory.NOTIFICATIONS -> Icons.Rounded.Notifications to Color(0xFFEF4444)
    SettingsCategory.PRIVACY -> Icons.Rounded.PrivacyTip to Color(0xFF10B981)
    SettingsCategory.BACKUP_RESTORE -> Icons.Rounded.Backup to Color(0xFF64748B)
    SettingsCategory.ABOUT -> Icons.Rounded.Info to Color(0xFF94A3B8)
}

@Composable
fun SettingsScreen(
    uiState: NovaUiState,
    context: Context,
    onSelectCategory: (SettingsCategory?) -> Unit,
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
    onResetCategory: (SettingsCategory) -> Unit,
    onResetAll: () -> Unit,
    onPostBanner: (String) -> Unit,
    onRequestDefaultLauncher: () -> Unit,
    onClose: () -> Unit
) {
    val selected = uiState.selectedSettingsCategory
    BackHandler {
        if (selected != null) onSelectCategory(null) else onClose()
    }
    val glass = LocalNovaGlass.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { if (selected != null) onSelectCategory(null) else onClose() },
                    modifier = Modifier.testTag("settings_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = glass.textPrimary)
                }
                Spacer(Modifier.width(4.dp))
                Column {
                    Text(
                        text = selected?.title ?: "NOVA OS Settings",
                        style = MaterialTheme.typography.headlineMedium,
                        color = glass.textPrimary
                    )
                    Text(
                        text = selected?.subtitle ?: "${uiState.settings.activePreset.title} • ${uiState.systemStatus.displayRefreshRateHz.toInt()} Hz",
                        style = MaterialTheme.typography.labelMedium,
                        color = glass.textSecondary
                    )
                }
            }

            if (selected == null) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(SettingsCategory.entries) { category ->
                        val (icon, tint) = categoryIconAndColor(category)
                        LiquidGlassSurface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectCategory(category) }
                                .testTag("settings_row_${category.name.lowercase()}"),
                            shape = RoundedCornerShape(22.dp),
                            alpha = 0.72f
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(tint.copy(alpha = 0.22f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
                                }
                                Spacer(Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(category.title, style = MaterialTheme.typography.titleMedium, color = glass.textPrimary, fontWeight = FontWeight.SemiBold)
                                    Text(category.subtitle, style = MaterialTheme.typography.labelMedium, color = glass.textSecondary)
                                }
                                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = glass.textSecondary)
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    item {
                        SettingsCategoryContent(
                            category = selected,
                            uiState = uiState,
                            context = context,
                            onUpdate = onUpdate,
                            onMoveControlTile = onMoveControlTile,
                            onApplyPreset = onApplyPreset,
                            onPickHomeWallpaper = onPickHomeWallpaper,
                            onPickLockWallpaper = onPickLockWallpaper,
                            onApplySystemWallpaper = onApplySystemWallpaper,
                            onUnhideApp = onUnhideApp,
                            onExportJson = onExportJson,
                            onExportJsonToFile = onExportJsonToFile,
                            onImportJsonFromFile = onImportJsonFromFile,
                            onImportJsonString = onImportJsonString,
                            onResetCategory = { onResetCategory(selected) },
                            onResetAll = onResetAll,
                            onPostBanner = onPostBanner,
                            onRequestDefaultLauncher = onRequestDefaultLauncher
                        )
                    }
                }
            }
        }
    }
}
