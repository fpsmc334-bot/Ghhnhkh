package com.example.ui.components

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.SystemStatus
import com.example.model.WidgetType
import com.example.ui.theme.LocalNovaGlass
import com.example.ui.theme.StatusSuccess
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LauncherWidgetCard(
    widgetType: WidgetType,
    systemStatus: SystemStatus,
    nowMs: Long,
    alpha: Float,
    cornerRadiusDp: Float,
    reduceTransparency: Boolean,
    onOpenControlCenter: () -> Unit,
    onOpenStudio: () -> Unit,
    onMediaPrev: () -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = LocalNovaGlass.current
    val shape = RoundedCornerShape(cornerRadiusDp.coerceIn(16f, 32f).dp)
    val timeStr = SimpleDateFormat("h:mm", Locale.getDefault()).format(Date(nowMs))
    val amPmStr = SimpleDateFormat("a", Locale.getDefault()).format(Date(nowMs))
    val dateStr = SimpleDateFormat("EEEE, MMM d", Locale.getDefault()).format(Date(nowMs))
    val dayNum = SimpleDateFormat("d", Locale.getDefault()).format(Date(nowMs))
    val monthStr = SimpleDateFormat("MMM", Locale.getDefault()).format(Date(nowMs)).uppercase()

    LiquidGlassSurface(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        alpha = alpha,
        reduceTransparency = reduceTransparency
    ) {
        when (widgetType) {
            WidgetType.CLOCK -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = timeStr,
                                fontSize = 44.sp,
                                lineHeight = 46.sp,
                                fontWeight = FontWeight.Light,
                                color = glass.textPrimary
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = amPmStr,
                                style = MaterialTheme.typography.labelLarge,
                                color = glass.accent,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                        }
                        Text(
                            text = dateStr,
                            style = MaterialTheme.typography.bodyMedium,
                            color = glass.textSecondary
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(glass.accent.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = "NOVA Clock",
                            tint = glass.accent
                        )
                    }
                }
            }

            WidgetType.WEATHER -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(glass.accent.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CloudQueue,
                                contentDescription = "Weather",
                                tint = glass.accent
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = dateStr,
                                style = MaterialTheme.typography.titleMedium,
                                color = glass.textPrimary
                            )
                            Text(
                                text = "Display ${systemStatus.displayRefreshRateHz.toInt()} Hz • ${systemStatus.wifiLabel}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = glass.textSecondary
                            )
                        }
                    }
                    Text(
                        text = "${systemStatus.batteryTempC.toInt()}°",
                        style = MaterialTheme.typography.headlineMedium,
                        color = glass.textPrimary
                    )
                }
            }

            WidgetType.BATTERY -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (systemStatus.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                                contentDescription = "Battery",
                                tint = if (systemStatus.isCharging) StatusSuccess else glass.accent
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (systemStatus.isCharging) "Charging • ${systemStatus.chargingType}" else "Battery Level",
                                style = MaterialTheme.typography.titleMedium,
                                color = glass.textPrimary
                            )
                        }
                        Text(
                            text = "${systemStatus.batteryPercent}%",
                            style = MaterialTheme.typography.titleLarge,
                            color = if (systemStatus.isCharging) StatusSuccess else glass.accent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { systemStatus.batteryPercent / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape),
                        color = if (systemStatus.isCharging) StatusSuccess else glass.accent,
                        trackColor = glass.textSecondary.copy(alpha = 0.2f)
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "RAM ${systemStatus.memoryUsedMb} / ${systemStatus.memoryTotalMb} MB • ${systemStatus.batteryTempC}°C",
                        style = MaterialTheme.typography.labelMedium,
                        color = glass.textSecondary
                    )
                }
            }

            WidgetType.CALENDAR -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(glass.accent.copy(alpha = 0.2f)),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(monthStr, style = MaterialTheme.typography.labelSmall, color = glass.accent, fontWeight = FontWeight.Bold)
                        Text(dayNum, style = MaterialTheme.typography.titleLarge, color = glass.textPrimary, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(dateStr, style = MaterialTheme.typography.titleMedium, color = glass.textPrimary)
                        Text("Tap Studio to customize calendar & widgets", style = MaterialTheme.typography.bodyMedium, color = glass.textSecondary)
                    }
                    Icon(Icons.Rounded.CalendarMonth, contentDescription = "Calendar", tint = glass.textSecondary)
                }
            }

            WidgetType.MUSIC -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(glass.accent.copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.MusicNote, contentDescription = "Music", tint = glass.accent)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = systemStatus.mediaTitle.ifBlank { if (systemStatus.mediaIsPlaying) "Playing Media" else "Media Ready" },
                            style = MaterialTheme.typography.titleMedium,
                            color = glass.textPrimary,
                            maxLines = 1
                        )
                        Text(
                            text = systemStatus.mediaArtist.ifBlank { "Controls active audio player" },
                            style = MaterialTheme.typography.labelMedium,
                            color = glass.textSecondary,
                            maxLines = 1
                        )
                    }
                    IconButton(onClick = onMediaPrev) {
                        Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous", tint = glass.textPrimary)
                    }
                    IconButton(onClick = onMediaPlayPause) {
                        Icon(
                            if (systemStatus.mediaIsPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = "Play or Pause",
                            tint = glass.accent
                        )
                    }
                    IconButton(onClick = onMediaNext) {
                        Icon(Icons.Rounded.SkipNext, contentDescription = "Next", tint = glass.textPrimary)
                    }
                }
            }

            WidgetType.QUICK_ACTIONS -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(glass.accent.copy(alpha = 0.20f))
                            .clickable(onClick = onOpenControlCenter)
                            .padding(vertical = 12.dp, horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Rounded.Tune, contentDescription = "Control Center", tint = glass.accent, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Control", style = MaterialTheme.typography.labelLarge, color = glass.textPrimary)
                    }
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(glass.textPrimary.copy(alpha = 0.10f))
                            .clickable(onClick = onOpenStudio)
                            .padding(vertical = 12.dp, horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = "Studio", tint = glass.textPrimary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Studio", style = MaterialTheme.typography.labelLarge, color = glass.textPrimary)
                    }
                }
            }
        }
    }
}
