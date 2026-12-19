package com.example.ui.screens

import android.media.AudioManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PhoneInTalk
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.NovaSettings
import com.example.model.SystemStatus
import com.example.model.VolumeOrientation
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.theme.LocalNovaGlass

private data class VolumeChannel(
    val streamType: Int,
    val label: String,
    val icon: ImageVector,
    val value: Int,
    val max: Int
)

@Composable
fun VolumePanelOverlay(
    settings: NovaSettings,
    status: SystemStatus,
    onVolumeChange: (Int, Int) -> Unit,
    onOpenVolumeSettings: () -> Unit,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)
    val glass = LocalNovaGlass.current
    val accent = Color(settings.volumeAccentHex)
    var expanded by remember { mutableStateOf(true) }

    val allChannels = listOfNotNull(
        if (settings.showMediaVolume) VolumeChannel(AudioManager.STREAM_MUSIC, "Media", Icons.Rounded.MusicNote, status.mediaVolume, status.mediaMaxVolume) else null,
        if (settings.showRingVolume) VolumeChannel(AudioManager.STREAM_RING, "Ring", Icons.Rounded.PhoneInTalk, status.ringVolume, status.ringMaxVolume) else null,
        if (settings.showNotificationVolume) VolumeChannel(AudioManager.STREAM_NOTIFICATION, "Notif", Icons.Rounded.Notifications, status.notificationVolume, status.notificationMaxVolume) else null,
        if (settings.showAlarmVolume) VolumeChannel(AudioManager.STREAM_ALARM, "Alarm", Icons.Rounded.Alarm, status.alarmVolume, status.alarmMaxVolume) else null
    ).ifEmpty {
        listOf(VolumeChannel(AudioManager.STREAM_MUSIC, "Media", Icons.Rounded.MusicNote, status.mediaVolume, status.mediaMaxVolume))
    }

    val visibleChannels = if (expanded) allChannels else allChannels.take(1)
    val scale = settings.volumePanelSize.coerceIn(0.85f, 1.2f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.35f))
            .clickable(onClick = onClose)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(20.dp),
        contentAlignment = if (settings.volumeOrientation == VolumeOrientation.VERTICAL) Alignment.CenterEnd else Alignment.TopCenter
    ) {
        LiquidGlassSurface(
            modifier = Modifier
                .then(
                    if (settings.volumeOrientation == VolumeOrientation.HORIZONTAL) Modifier.fillMaxWidth()
                    else Modifier
                )
                .clickable(enabled = false) {}
                .testTag("volume_panel_surface"),
            shape = RoundedCornerShape(30.dp),
            alpha = settings.volumePanelAlpha,
            accentGlow = accent,
            reduceTransparency = settings.reduceTransparency
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = if (settings.volumeOrientation == VolumeOrientation.HORIZONTAL) Modifier.fillMaxWidth() else Modifier,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Volume",
                        style = MaterialTheme.typography.titleMedium,
                        color = glass.textPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row {
                        IconButton(onClick = { expanded = !expanded }) {
                            Icon(
                                if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = "Expand volume controls",
                                tint = glass.textPrimary
                            )
                        }
                        IconButton(onClick = onOpenVolumeSettings) {
                            Icon(Icons.Rounded.Settings, contentDescription = "Volume panel settings", tint = glass.textSecondary)
                        }
                        IconButton(onClick = onClose) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close volume panel", tint = glass.textSecondary)
                        }
                    }
                }

                if (settings.volumeOrientation == VolumeOrientation.VERTICAL) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        visibleChannels.forEach { ch ->
                            VerticalVolumeCapsule(
                                channel = ch,
                                accent = accent,
                                capsuleWidthDp = (52f * scale).dp.value,
                                capsuleHeightDp = (196f * scale).dp.value,
                                onValueChange = { onVolumeChange(ch.streamType, it) }
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        visibleChannels.forEach { ch ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(ch.icon, contentDescription = ch.label, tint = accent, modifier = Modifier.size(22.dp))
                                Spacer(Modifier.width(10.dp))
                                Text(ch.label, style = MaterialTheme.typography.labelLarge, color = glass.textPrimary, modifier = Modifier.width(48.dp))
                                Slider(
                                    value = ch.value.toFloat(),
                                    onValueChange = { onVolumeChange(ch.streamType, it.toInt()) },
                                    valueRange = 0f..ch.max.toFloat(),
                                    colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = accent),
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    "${(ch.value * 100 / ch.max.coerceAtLeast(1))}%",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = glass.textSecondary,
                                    modifier = Modifier.width(36.dp)
                                )
                            }
                        }
                    }
                }

                AnimatedVisibility(visible = expanded) {
                    Text(
                        text = "Synced directly with Android AudioManager streams",
                        style = MaterialTheme.typography.labelSmall,
                        color = glass.textSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun VerticalVolumeCapsule(
    channel: VolumeChannel,
    accent: Color,
    capsuleWidthDp: Float,
    capsuleHeightDp: Float,
    onValueChange: (Int) -> Unit
) {
    val glass = LocalNovaGlass.current
    val fraction = (channel.value.toFloat() / channel.max.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .width(capsuleWidthDp.dp)
                .height(capsuleHeightDp.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color.White.copy(alpha = 0.14f))
                .pointerInput(channel.streamType, channel.max) {
                    detectVerticalDragGestures { change, _ ->
                        val rel = 1f - (change.position.y / size.height.toFloat()).coerceIn(0f, 1f)
                        onValueChange((rel * channel.max).toInt().coerceIn(0, channel.max))
                    }
                }
                .clickable {
                    val next = if (channel.value >= channel.max) 0 else (channel.value + 1).coerceAtMost(channel.max)
                    onValueChange(next)
                },
            contentAlignment = Alignment.BottomCenter
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(fraction)
                    .background(accent.copy(alpha = 0.88f))
            )
            Icon(
                imageVector = channel.icon,
                contentDescription = channel.label,
                tint = if (fraction > 0.22f) Color(0xFF06101B) else glass.textPrimary,
                modifier = Modifier
                    .padding(bottom = 14.dp)
                    .size(22.dp)
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = "${(fraction * 100).toInt()}%",
            style = MaterialTheme.typography.labelSmall,
            color = glass.textPrimary,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = channel.label,
            style = MaterialTheme.typography.labelSmall,
            color = glass.textSecondary
        )
    }
}
