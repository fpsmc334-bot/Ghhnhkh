package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.IslandPosition
import com.example.model.NovaNotification
import com.example.model.NovaSettings
import com.example.model.SystemStatus
import com.example.ui.theme.StatusSuccess

@Composable
fun DynamicIslandOverlay(
    settings: NovaSettings,
    status: SystemStatus,
    notifications: List<NovaNotification>,
    expanded: Boolean,
    timerRemainingSec: Int,
    isTimerRunning: Boolean,
    onToggleExpanded: () -> Unit,
    onMediaPrev: () -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaNext: () -> Unit,
    onStartTimer: (Int) -> Unit,
    onToggleTimerPause: () -> Unit,
    onResetTimer: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (!settings.dynamicIslandEnabled) return

    val accent = Color(settings.islandAccentHex)
    val bgColor = Color(settings.islandColorHex)
    val scale = settings.islandScale.coerceIn(0.85f, 1.2f)
    val topNotif = if (settings.islandShowNotifications) notifications.firstOrNull() else null
    val hasTimer = settings.islandShowTimer && timerRemainingSec > 0

    val alignment = when (settings.islandPosition) {
        IslandPosition.TOP_LEFT -> Alignment.TopStart
        IslandPosition.TOP_CENTER -> Alignment.TopCenter
        IslandPosition.TOP_RIGHT -> Alignment.TopEnd
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        contentAlignment = alignment
    ) {
        AnimatedContent(
            targetState = expanded,
            transitionSpec = {
                fadeIn(spring(stiffness = Spring.StiffnessMediumLow)) togetherWith
                    fadeOut(spring(stiffness = Spring.StiffnessMedium))
            },
            label = "dynamic_island"
        ) { isExpanded ->
            if (!isExpanded) {
                Row(
                    modifier = Modifier
                        .height((36f * scale).dp)
                        .clip(CircleShape)
                        .background(bgColor)
                        .border(1.dp, accent.copy(alpha = 0.35f), CircleShape)
                        .clickable(onClick = onToggleExpanded)
                        .padding(horizontal = 14.dp)
                        .testTag("dynamic_island_pill"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    when {
                        hasTimer -> {
                            Icon(Icons.Rounded.Timer, contentDescription = "Timer", tint = accent, modifier = Modifier.size(16.dp))
                            Text(formatTimer(timerRemainingSec), style = MaterialTheme.typography.labelLarge, color = accent, fontWeight = FontWeight.Bold)
                        }
                        topNotif != null -> {
                            Icon(Icons.Rounded.NotificationsActive, contentDescription = "Notification", tint = accent, modifier = Modifier.size(15.dp))
                            Text(
                                text = topNotif.title,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(end = 4.dp)
                            )
                        }
                        settings.islandShowMedia && status.mediaIsPlaying -> {
                            Icon(Icons.Rounded.MusicNote, contentDescription = "Music", tint = accent, modifier = Modifier.size(15.dp))
                            Text("Playing", style = MaterialTheme.typography.labelMedium, color = Color.White)
                        }
                        else -> {
                            Icon(
                                if (status.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                                contentDescription = "Battery",
                                tint = if (status.isCharging) StatusSuccess else accent,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "${status.batteryPercent}%",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (status.isCharging) StatusSuccess else accent)
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(30.dp))
                        .background(bgColor.copy(alpha = 0.96f))
                        .border(1.dp, accent.copy(alpha = 0.42f), RoundedCornerShape(30.dp))
                        .clickable(onClick = onToggleExpanded)
                        .padding(16.dp)
                        .testTag("dynamic_island_expanded"),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Header: Battery + Status
                    if (settings.islandShowBattery) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    if (status.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                                    contentDescription = "Battery",
                                    tint = if (status.isCharging) StatusSuccess else accent,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (status.isCharging) "Charging • ${status.chargingType}" else "Battery Ready",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White
                                )
                            }
                            Text(
                                text = "${status.batteryPercent}%",
                                style = MaterialTheme.typography.titleLarge,
                                color = if (status.isCharging) StatusSuccess else accent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Timer Controls
                    if (settings.islandShowTimer) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(Color.White.copy(alpha = 0.08f))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Timer, contentDescription = "Timer", tint = accent, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (timerRemainingSec > 0) formatTimer(timerRemainingSec) else "Timer",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White
                                )
                            }
                            if (timerRemainingSec > 0) {
                                Row {
                                    IconButton(onClick = onToggleTimerPause) {
                                        Icon(
                                            if (isTimerRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                            contentDescription = "Pause or resume timer",
                                            tint = accent
                                        )
                                    }
                                    IconButton(onClick = onResetTimer) {
                                        Icon(Icons.Rounded.Refresh, contentDescription = "Reset timer", tint = Color.White.copy(alpha = 0.8f))
                                    }
                                }
                            } else {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    FilledTonalButton(onClick = { onStartTimer(60) }) { Text("1m") }
                                    FilledTonalButton(onClick = { onStartTimer(300) }) { Text("5m") }
                                }
                            }
                        }
                    }

                    // Media Controls
                    if (settings.islandShowMedia) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = accent)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = status.mediaTitle.ifBlank { if (status.mediaIsPlaying) "Playing Media" else "Media Controls" },
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Row {
                                IconButton(onClick = onMediaPrev) { Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous", tint = Color.White) }
                                IconButton(onClick = onMediaPlayPause) {
                                    Icon(
                                        if (status.mediaIsPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = "Play/Pause",
                                        tint = accent
                                    )
                                }
                                IconButton(onClick = onMediaNext) { Icon(Icons.Rounded.SkipNext, contentDescription = "Next", tint = Color.White) }
                            }
                        }
                    }

                    // Live Notification Preview
                    if (settings.islandShowNotifications && topNotif != null) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(accent.copy(alpha = 0.14f))
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(topNotif.title, style = MaterialTheme.typography.labelLarge, color = Color.White, maxLines = 1)
                                if (topNotif.text.isNotBlank()) {
                                    Text(topNotif.text, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.78f), maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatTimer(totalSec: Int): String {
    val m = totalSec / 60
    val s = totalSec % 60
    return "%02d:%02d".format(m, s)
}
