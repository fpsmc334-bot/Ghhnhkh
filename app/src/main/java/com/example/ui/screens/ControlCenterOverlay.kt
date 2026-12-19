package com.example.ui.screens

import android.media.AudioManager
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.CellTower
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.FiberManualRecord
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.ScreenLockRotation
import androidx.compose.material.icons.rounded.Screenshot
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ControlTileId
import com.example.model.NovaSettings
import com.example.model.SystemStatus
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.theme.LocalNovaGlass
import com.example.ui.theme.StatusSuccess

@Composable
fun ControlCenterOverlay(
    settings: NovaSettings,
    status: SystemStatus,
    onTileTap: (ControlTileId) -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onVolumeChange: (Int, Int) -> Unit,
    onMediaPrev: () -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaNext: () -> Unit,
    onOpenSettings: () -> Unit,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)
    val baseGlass = LocalNovaGlass.current
    val ccAccent = Color(settings.controlCenterAccentHex)
    val ccAlpha = settings.controlCenterAlpha
    val ccRadius = RoundedCornerShape(settings.controlCenterCornerDp.coerceIn(14f, 36f).dp)
    val textColor = when (settings.controlCenterLightOverride) {
        true -> Color(0xFF0E1420)
        false -> Color(0xFFF5F8FF)
        null -> baseGlass.textPrimary
    }
    val subTextColor = textColor.copy(alpha = 0.72f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f))
            .clickable(onClick = onClose)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 18.dp, vertical = 14.dp)
                .verticalScroll(rememberScrollState())
                .clickable(enabled = false) {},
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top bar: Battery status + Quick Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LiquidGlassSurface(
                    shape = CircleShape,
                    alpha = ccAlpha * 0.85f,
                    reduceTransparency = settings.reduceTransparency
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            if (status.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                            contentDescription = "Battery",
                            tint = if (status.isCharging) StatusSuccess else ccAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "${status.batteryPercent}% • ${status.chargingType}",
                            style = MaterialTheme.typography.labelLarge,
                            color = textColor
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f))
                            .testTag("cc_settings_button")
                    ) {
                        Icon(Icons.Rounded.Settings, contentDescription = "Control Center Settings", tint = Color.White)
                    }
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f))
                            .testTag("cc_close_button")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close Control Center", tint = Color.White)
                    }
                }
            }

            // Primary Top Pair: Connectivity 2x2 + Media Player
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LiquidGlassSurface(
                    modifier = Modifier.weight(1f),
                    shape = ccRadius,
                    alpha = ccAlpha,
                    reduceTransparency = settings.reduceTransparency
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            ConnectivityBubble(
                                icon = Icons.Rounded.AirplanemodeActive,
                                active = status.airplaneMode,
                                activeColor = Color(0xFFFF9F0A),
                                label = "Airplane",
                                onClick = { onTileTap(ControlTileId.AIRPLANE) }
                            )
                            ConnectivityBubble(
                                icon = Icons.Rounded.CellTower,
                                active = !status.airplaneMode,
                                activeColor = StatusSuccess,
                                label = "Cellular",
                                onClick = { onTileTap(ControlTileId.MOBILE_DATA) }
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            ConnectivityBubble(
                                icon = Icons.Rounded.Wifi,
                                active = status.wifiEnabled,
                                activeColor = ccAccent,
                                label = "Wi-Fi",
                                onClick = { onTileTap(ControlTileId.WIFI) }
                            )
                            ConnectivityBubble(
                                icon = Icons.Rounded.Bluetooth,
                                active = status.bluetoothEnabled,
                                activeColor = Color(0xFF3B82F6),
                                label = "Bluetooth",
                                onClick = { onTileTap(ControlTileId.BLUETOOTH) }
                            )
                        }
                    }
                }

                // Media Player Card
                LiquidGlassSurface(
                    modifier = Modifier.weight(1f),
                    shape = ccRadius,
                    alpha = ccAlpha,
                    reduceTransparency = settings.reduceTransparency
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(ccAccent.copy(alpha = 0.24f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = ccAccent, modifier = Modifier.size(20.dp))
                            }
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = status.mediaTitle.ifBlank { if (status.mediaIsPlaying) "Playing" else "Not Playing" },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = textColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = status.mediaArtist.ifBlank { "Media Control" },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = subTextColor,
                                    maxLines = 1
                                )
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            IconButton(onClick = onMediaPrev) {
                                Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous track", tint = textColor)
                            }
                            IconButton(onClick = onMediaPlayPause) {
                                Icon(
                                    if (status.mediaIsPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = "Play or pause",
                                    tint = ccAccent
                                )
                            }
                            IconButton(onClick = onMediaNext) {
                                Icon(Icons.Rounded.SkipNext, contentDescription = "Next track", tint = textColor)
                            }
                        }
                    }
                }
            }

            // Brightness & Volume Sliders Card
            LiquidGlassSurface(
                modifier = Modifier.fillMaxWidth(),
                shape = ccRadius,
                alpha = ccAlpha,
                reduceTransparency = settings.reduceTransparency
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.BrightnessHigh, contentDescription = "Brightness", tint = ccAccent, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(10.dp))
                        Slider(
                            value = status.screenBrightness,
                            onValueChange = onBrightnessChange,
                            valueRange = 0.05f..1f,
                            colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = ccAccent),
                            modifier = Modifier.weight(1f).testTag("cc_brightness_slider")
                        )
                        Text("${(status.screenBrightness * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = subTextColor, modifier = Modifier.width(38.dp), textAlign = TextAlign.End)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.VolumeUp, contentDescription = "Media Volume", tint = ccAccent, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(10.dp))
                        Slider(
                            value = status.mediaVolume.toFloat(),
                            onValueChange = { onVolumeChange(AudioManager.STREAM_MUSIC, it.toInt()) },
                            valueRange = 0f..status.mediaMaxVolume.toFloat(),
                            colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = ccAccent),
                            modifier = Modifier.weight(1f).testTag("cc_volume_slider")
                        )
                        Text(
                            "${(status.mediaVolume * 100 / status.mediaMaxVolume.coerceAtLeast(1))}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = subTextColor,
                            modifier = Modifier.width(38.dp),
                            textAlign = TextAlign.End
                        )
                    }
                }
            }

            // Reorderable Quick Settings Tiles Grid
            val rows = settings.controlCenterTileOrder.chunked(4)
            rows.forEach { rowTiles ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowTiles.forEach { tile ->
                        val active = when (tile) {
                            ControlTileId.FLASHLIGHT -> status.isTorchOn
                            ControlTileId.DND -> status.dndEnabled
                            ControlTileId.ROTATION_LOCK -> status.rotationLocked
                            ControlTileId.DARK_MODE -> baseGlass.isDark
                            ControlTileId.WIFI -> status.wifiEnabled
                            ControlTileId.BLUETOOTH -> status.bluetoothEnabled
                            ControlTileId.AIRPLANE -> status.airplaneMode
                            else -> false
                        }
                        QuickTileButton(
                            tile = tile,
                            active = active,
                            activeColor = ccAccent,
                            alpha = ccAlpha,
                            tileHeightDp = settings.controlCenterTileSizeDp,
                            cornerDp = (settings.controlCenterCornerDp - 6f).coerceIn(14f, 28f),
                            textColor = textColor,
                            reduceTransparency = settings.reduceTransparency,
                            onClick = { onTileTap(tile) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    repeat((4 - rowTiles.size).coerceAtLeast(0)) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }

            // Transparent Android API Permission Notice
            if (!status.hasWriteSettings || !status.hasDndAccess) {
                LiquidGlassSurface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    alpha = 0.56f,
                    reduceTransparency = settings.reduceTransparency
                ) {
                    Text(
                        text = buildString {
                            append("System notes: ")
                            if (!status.hasWriteSettings) append("Brightness & Rotation Lock need Modify System Settings. ")
                            if (!status.hasDndAccess) append("DND needs Policy Access. ")
                            append("Wi-Fi & Airplane open Android system panels per OS security rules.")
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = subTextColor,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ConnectivityBubble(
    icon: ImageVector,
    active: Boolean,
    activeColor: Color,
    label: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(54.dp)
            .clip(CircleShape)
            .background(if (active) activeColor else Color.White.copy(alpha = 0.14f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(24.dp))
    }
}

@Composable
private fun QuickTileButton(
    tile: ControlTileId,
    active: Boolean,
    activeColor: Color,
    alpha: Float,
    tileHeightDp: Float,
    cornerDp: Float,
    textColor: Color,
    reduceTransparency: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val icon = when (tile) {
        ControlTileId.WIFI -> Icons.Rounded.Wifi
        ControlTileId.BLUETOOTH -> Icons.Rounded.Bluetooth
        ControlTileId.MOBILE_DATA -> Icons.Rounded.CellTower
        ControlTileId.AIRPLANE -> Icons.Rounded.AirplanemodeActive
        ControlTileId.DND -> Icons.Rounded.DoNotDisturbOn
        ControlTileId.FLASHLIGHT -> Icons.Rounded.FlashlightOn
        ControlTileId.SCREEN_RECORD -> Icons.Rounded.FiberManualRecord
        ControlTileId.SCREENSHOT -> Icons.Rounded.Screenshot
        ControlTileId.ROTATION_LOCK -> Icons.Rounded.ScreenLockRotation
        ControlTileId.DARK_MODE -> Icons.Rounded.DarkMode
        ControlTileId.BATTERY_SAVER -> Icons.Rounded.BatterySaver
        ControlTileId.INTERNET -> Icons.Rounded.Language
        ControlTileId.ALARM -> Icons.Rounded.Alarm
        ControlTileId.SETTINGS -> Icons.Rounded.Settings
    }

    LiquidGlassSurface(
        modifier = modifier
            .height(tileHeightDp.coerceIn(58f, 92f).dp)
            .clickable(onClick = onClick)
            .testTag("cc_tile_${tile.name.lowercase()}"),
        shape = RoundedCornerShape(cornerDp.dp),
        alpha = if (active) 0.92f else alpha,
        accentGlow = if (active) activeColor else null,
        reduceTransparency = reduceTransparency
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(if (active) activeColor.copy(alpha = 0.25f) else Color.Transparent)
                .padding(horizontal = 4.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = tile.label,
                tint = if (active) activeColor else textColor,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = tile.label,
                fontSize = 10.sp,
                lineHeight = 11.sp,
                color = if (active) activeColor else textColor.copy(alpha = 0.85f),
                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}
