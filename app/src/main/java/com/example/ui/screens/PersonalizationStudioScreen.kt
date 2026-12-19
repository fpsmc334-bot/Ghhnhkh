package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Colorize
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ActiveOverlay
import com.example.model.IconShape
import com.example.model.NovaSettings
import com.example.model.SavedPresetSlot
import com.example.model.SettingsCategory
import com.example.model.ThemePreset
import com.example.model.WallpaperId
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.NovaWallpaperBackdrop
import com.example.ui.components.toComposeShape
import com.example.ui.theme.LocalNovaGlass
import com.example.ui.theme.NovaAccentPalette
import com.example.ui.theme.NovaFontChoice

@Composable
fun PersonalizationStudioScreen(
    settings: NovaSettings,
    isThemeStoreFocus: Boolean,
    onApplyPreset: (ThemePreset) -> Unit,
    onUpdateSettings: ((NovaSettings) -> NovaSettings) -> Unit,
    onSaveSlot: (String) -> Unit,
    onApplySlot: (SavedPresetSlot) -> Unit,
    onDeleteSlot: (String) -> Unit,
    onPickHomeWallpaper: () -> Unit,
    onPickLockWallpaper: () -> Unit,
    onExtractAccent: () -> Unit,
    onOpenOverlay: (ActiveOverlay, SettingsCategory?) -> Unit,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)
    val glass = LocalNovaGlass.current
    val accent = Color(settings.accentHex)
    var showSaveDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onClose, modifier = Modifier.testTag("studio_back_button")) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                        }
                        Spacer(Modifier.width(4.dp))
                        Column {
                            Text(
                                text = if (isThemeStoreFocus) "Theme Store" else "Personalization Studio",
                                style = MaterialTheme.typography.headlineMedium,
                                color = glass.textPrimary
                            )
                            Text(
                                text = "Live previews & one-tap ColorOS / Liquid Glass presets",
                                style = MaterialTheme.typography.labelMedium,
                                color = glass.textSecondary
                            )
                        }
                    }
                    IconButton(onClick = { showSaveDialog = true }, modifier = Modifier.testTag("studio_save_preset_button")) {
                        Icon(Icons.Rounded.BookmarkAdd, contentDescription = "Save configuration", tint = accent)
                    }
                }
            }

            // Live interactive preview trio (Home, Lock Screen, Control Center)
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        StudioMiniPreviewCard(
                            title = "Home Screen",
                            subtitle = "${settings.gridColumns}×${settings.gridRows} • ${settings.iconShape.title}",
                            wallpaperId = settings.homeWallpaper,
                            customPath = settings.customHomeWallpaperPath,
                            accent = accent,
                            amoled = settings.amoledMode,
                            onClick = onClose
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize().padding(10.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.CenterHorizontally)
                                        .width(56.dp)
                                        .height(10.dp)
                                        .clip(CircleShape)
                                        .background(Color.Black)
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    repeat(3) {
                                        Box(
                                            Modifier
                                                .size(22.dp)
                                                .clip(settings.iconShape.toComposeShape())
                                                .background(accent.copy(alpha = 0.75f))
                                        )
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(22.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color.White.copy(alpha = settings.dockBackgroundAlpha * 0.45f))
                                )
                            }
                        }
                    }
                    item {
                        StudioMiniPreviewCard(
                            title = "Lock Screen",
                            subtitle = settings.lockClockStyle.title,
                            wallpaperId = settings.lockWallpaper,
                            customPath = settings.customLockWallpaperPath,
                            accent = accent,
                            amoled = settings.lockAmoledBlack,
                            onClick = { onOpenOverlay(ActiveOverlay.LOCK_COMPANION, null) }
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize().padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "09:41",
                                    fontFamily = settings.lockClockFont.toFontFamily(),
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(settings.lockClockColorHex)
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                    Text("Tap to open", fontSize = 10.sp, color = Color.White.copy(alpha = 0.85f))
                                }
                            }
                        }
                    }
                    item {
                        StudioMiniPreviewCard(
                            title = "Control & Vol",
                            subtitle = settings.volumeOrientation.title,
                            wallpaperId = settings.homeWallpaper,
                            customPath = settings.customHomeWallpaperPath,
                            accent = Color(settings.controlCenterAccentHex),
                            amoled = settings.amoledMode,
                            onClick = { onOpenOverlay(ActiveOverlay.CONTROL_CENTER, null) }
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize().padding(10.dp),
                                verticalArrangement = Arrangement.SpaceEvenly
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                    Box(Modifier.weight(1f).height(26.dp).clip(RoundedCornerShape(8.dp)).background(accent.copy(alpha = 0.55f)))
                                    Box(Modifier.weight(1f).height(26.dp).clip(RoundedCornerShape(8.dp)).background(Color.White.copy(alpha = 0.28f)))
                                }
                                Box(Modifier.fillMaxWidth().height(16.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.22f)))
                                Box(Modifier.fillMaxWidth(0.7f).height(16.dp).clip(CircleShape).background(accent.copy(alpha = 0.65f)))
                            }
                        }
                    }
                }
            }

            // One-tap Theme Presets (Store)
            item {
                Text("Featured Presets", style = MaterialTheme.typography.titleLarge, color = glass.textPrimary)
                Spacer(Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ThemePreset.entries.forEach { preset ->
                        val active = settings.activePreset == preset
                        LiquidGlassSurface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onApplyPreset(preset) }
                                .testTag("preset_card_${preset.name.lowercase()}"),
                            shape = RoundedCornerShape(22.dp),
                            alpha = if (active) 0.92f else 0.66f,
                            accentGlow = if (active) accent else null
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(preset.title, style = MaterialTheme.typography.titleMedium, color = glass.textPrimary, fontWeight = FontWeight.SemiBold)
                                    Text(preset.subtitle, style = MaterialTheme.typography.bodyMedium, color = glass.textSecondary)
                                }
                                if (active) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = "Active preset", tint = accent)
                                } else {
                                    FilledTonalButton(onClick = { onApplyPreset(preset) }) { Text("Apply") }
                                }
                            }
                        }
                    }
                }
            }

            // Wallpapers gallery + Photo Picker + Dynamic Color Extraction
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Wallpapers & Color Engine", style = MaterialTheme.typography.titleLarge, color = glass.textPrimary)
                    TextButton(onClick = onExtractAccent, modifier = Modifier.testTag("studio_extract_accent")) {
                        Icon(Icons.Rounded.Colorize, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Extract Color")
                    }
                }
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(WallpaperId.entries.filter { it != WallpaperId.CUSTOM_URI }) { wp ->
                        val selected = settings.homeWallpaper == wp
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .width(104.dp)
                                .clickable { onUpdateSettings { it.copy(homeWallpaper = wp, activePreset = ThemePreset.CUSTOM) } }
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(104.dp)
                                    .height(152.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .border(if (selected) 2.5.dp else 1.dp, if (selected) accent else glass.borderColor, RoundedCornerShape(18.dp))
                            ) {
                                NovaWallpaperBackdrop(
                                    wallpaperId = wp,
                                    customPath = null,
                                    blurDp = 0f,
                                    dimAlpha = 0f,
                                    amoledBlack = false,
                                    liveEffect = false,
                                    accentColor = accent
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(wp.title, style = MaterialTheme.typography.labelMedium, color = glass.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onPickHomeWallpaper, modifier = Modifier.weight(1f).testTag("studio_pick_home_wp")) {
                        Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Home Photo")
                    }
                    OutlinedButton(onClick = onPickLockWallpaper, modifier = Modifier.weight(1f).testTag("studio_pick_lock_wp")) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Lock Photo")
                    }
                }
            }

            // Accent Swatches + Font Picker + Icon Shapes
            item {
                LiquidGlassSurface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    alpha = 0.72f
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Text("Accent Color", style = MaterialTheme.typography.titleMedium, color = glass.textPrimary)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            NovaAccentPalette.forEach { swatch ->
                                val hex = (swatch.value shr 32).toLong() and 0xFFFFFFFFL
                                val isSel = settings.accentHex == hex
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(swatch)
                                        .border(if (isSel) 3.dp else 1.dp, if (isSel) Color.White else Color.Black.copy(alpha = 0.25f), CircleShape)
                                        .clickable {
                                            onUpdateSettings {
                                                it.copy(
                                                    activePreset = ThemePreset.CUSTOM,
                                                    useDynamicColor = false,
                                                    accentHex = hex,
                                                    controlCenterAccentHex = hex,
                                                    volumeAccentHex = hex,
                                                    islandAccentHex = hex
                                                )
                                            }
                                        }
                                )
                            }
                        }

                        Text("Icon Shape", style = MaterialTheme.typography.titleMedium, color = glass.textPrimary)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(IconShape.entries) { shapeOpt ->
                                val sel = settings.iconShape == shapeOpt
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { onUpdateSettings { it.copy(iconShape = shapeOpt, activePreset = ThemePreset.CUSTOM) } }
                                        .padding(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(shapeOpt.toComposeShape())
                                            .background(if (sel) accent else glass.textSecondary.copy(alpha = 0.24f))
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(shapeOpt.title, style = MaterialTheme.typography.labelSmall, color = if (sel) accent else glass.textSecondary)
                                }
                            }
                        }

                        Text("Typography", style = MaterialTheme.typography.titleMedium, color = glass.textPrimary)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(NovaFontChoice.entries) { f ->
                                val sel = settings.fontChoice == f
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (sel) accent.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.08f))
                                        .border(1.dp, if (sel) accent else glass.borderColor, RoundedCornerShape(14.dp))
                                        .clickable { onUpdateSettings { it.copy(fontChoice = f, lockClockFont = f, activePreset = ThemePreset.CUSTOM) } }
                                        .padding(horizontal = 14.dp, vertical = 10.dp)
                                ) {
                                    Text(f.displayName, fontFamily = f.toFontFamily(), color = glass.textPrimary, fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal)
                                }
                            }
                        }
                    }
                }
            }

            // Saved Configurations
            if (settings.savedPresets.isNotEmpty()) {
                item {
                    Text("Saved Configurations", style = MaterialTheme.typography.titleLarge, color = glass.textPrimary)
                    Spacer(Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        settings.savedPresets.forEach { slot ->
                            LiquidGlassSurface(
                                modifier = Modifier.fillMaxWidth().clickable { onApplySlot(slot) },
                                shape = RoundedCornerShape(18.dp),
                                alpha = 0.68f
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(Modifier.size(22.dp).clip(CircleShape).background(Color(slot.accentHex)))
                                        Spacer(Modifier.width(12.dp))
                                        Column {
                                            Text(slot.name, style = MaterialTheme.typography.titleMedium, color = glass.textPrimary)
                                            Text("${slot.fontChoice.displayName} • ${slot.iconShape.title}", style = MaterialTheme.typography.labelSmall, color = glass.textSecondary)
                                        }
                                    }
                                    IconButton(onClick = { onDeleteSlot(slot.id) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete saved theme", tint = glass.textSecondary)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Quick Links into deep settings
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    FilledTonalButton(
                        onClick = { onOpenOverlay(ActiveOverlay.SETTINGS, SettingsCategory.BACKUP_RESTORE) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Settings, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Import / Export")
                    }
                    FilledTonalButton(
                        onClick = { onOpenOverlay(ActiveOverlay.VOLUME_PANEL, null) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Volume Preview")
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    if (showSaveDialog) {
        var name by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text("Save Theme Configuration") },
            text = {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Preset name") },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    onSaveSlot(name)
                    showSaveDialog = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun StudioMiniPreviewCard(
    title: String,
    subtitle: String,
    wallpaperId: WallpaperId,
    customPath: String?,
    accent: Color,
    amoled: Boolean,
    onClick: () -> Unit,
    overlayContent: @Composable () -> Unit
) {
    val glass = LocalNovaGlass.current
    Column(
        modifier = Modifier
            .width(136.dp)
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .width(136.dp)
                .height(198.dp)
                .clip(RoundedCornerShape(22.dp))
                .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
        ) {
            NovaWallpaperBackdrop(
                wallpaperId = wallpaperId,
                customPath = customPath,
                blurDp = 0f,
                dimAlpha = 0.15f,
                amoledBlack = amoled,
                liveEffect = false,
                accentColor = accent
            )
            overlayContent()
        }
        Spacer(Modifier.height(6.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, color = glass.textPrimary, maxLines = 1)
        Text(subtitle, style = MaterialTheme.typography.labelSmall, color = glass.textSecondary, maxLines = 1)
    }
}
