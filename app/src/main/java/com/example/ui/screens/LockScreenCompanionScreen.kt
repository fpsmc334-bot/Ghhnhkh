package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ClockStyle
import com.example.model.NovaNotification
import com.example.model.NovaSettings
import com.example.model.SystemStatus
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.NovaWallpaperBackdrop
import com.example.ui.theme.LocalNovaGlass
import com.example.ui.theme.StatusSuccess
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.sin

@Composable
fun LockScreenCompanionScreen(
    settings: NovaSettings,
    status: SystemStatus,
    notifications: List<NovaNotification>,
    nowMs: Long,
    onToggleAod: () -> Unit,
    onToggleFlashlight: () -> Unit,
    onOpenCamera: () -> Unit,
    onMediaPlayPause: () -> Unit,
    onApplyLockWallpaper: () -> Unit,
    onOpenLockSettings: () -> Unit,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)
    val glass = LocalNovaGlass.current
    val accent = Color(settings.accentHex)
    val clockColor = Color(settings.lockClockColorHex)
    val fontFamily = settings.lockClockFont.toFontFamily()
    val aod = settings.lockAodPreview

    val hourStr = SimpleDateFormat("HH", Locale.getDefault()).format(Date(nowMs))
    val minStr = SimpleDateFormat("mm", Locale.getDefault()).format(Date(nowMs))
    val timeFull = SimpleDateFormat("h:mm", Locale.getDefault()).format(Date(nowMs))
    val dateStr = SimpleDateFormat(
        if (settings.lockDateStyleCompact) "EEE, MMM d" else "EEEE, MMMM d",
        Locale.getDefault()
    ).format(Date(nowMs))

    val clockBrush = if (settings.lockClockGradient) {
        Brush.verticalGradient(listOf(clockColor, accent.copy(alpha = 0.85f)))
    } else {
        Brush.verticalGradient(listOf(clockColor, clockColor))
    }

    Box(modifier = Modifier.fillMaxSize()) {
        NovaWallpaperBackdrop(
            wallpaperId = settings.lockWallpaper,
            customPath = settings.customLockWallpaperPath,
            blurDp = if (aod) 0f else settings.lockWallpaperBlurDp,
            dimAlpha = if (aod) 0.92f else (1f - settings.lockWallpaperBrightness).coerceIn(0f, 0.85f),
            amoledBlack = settings.lockAmoledBlack || aod,
            liveEffect = !aod && !settings.batterySavingAnimations,
            accentColor = accent
        )

        // Subtle atmospheric particle & charging glow canvas
        if (settings.lockParticlesEnabled && !settings.batterySavingAnimations && !settings.animationsDisabled) {
            val inf = rememberInfiniteTransition(label = "lock_glow")
            val t by inf.animateFloat(
                initialValue = 0f,
                targetValue = (Math.PI * 2).toFloat(),
                animationSpec = infiniteRepeatable(tween(8000, easing = LinearEasing), RepeatMode.Restart),
                label = "t"
            )
            Canvas(modifier = Modifier.fillMaxSize()) {
                for (i in 0 until 12) {
                    val x = size.width * ((i * 0.19f + 0.1f) % 1f)
                    val y = size.height * (((i * 0.13f + 0.15f) + 0.04f * sin(t + i)) % 0.85f)
                    drawCircle(
                        color = accent.copy(alpha = if (aod) 0.08f else 0.18f),
                        radius = (3f + (i % 4) * 2f),
                        center = Offset(x, y)
                    )
                }
                if (settings.lockChargingAnimation && status.isCharging) {
                    val pulse = (0.5f + 0.5f * sin(t * 2f))
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(StatusSuccess.copy(alpha = 0.25f * pulse), Color.Transparent),
                            center = Offset(size.width / 2f, size.height * 0.88f),
                            radius = size.width * 0.58f
                        ),
                        center = Offset(size.width / 2f, size.height * 0.88f),
                        radius = size.width * 0.58f
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 22.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = aod,
                    onClick = onToggleAod,
                    leadingIcon = { Icon(Icons.Rounded.Bedtime, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text(if (aod) "AOD On" else "AOD") },
                    modifier = Modifier.testTag("lock_aod_toggle")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconButton(onClick = onApplyLockWallpaper, modifier = Modifier.testTag("lock_apply_wp_button")) {
                        Icon(Icons.Rounded.Wallpaper, contentDescription = "Apply Wallpaper to Lock Screen", tint = Color.White)
                    }
                    IconButton(onClick = onOpenLockSettings, modifier = Modifier.testTag("lock_customize_button")) {
                        Icon(Icons.Rounded.Tune, contentDescription = "Customize Lock Screen", tint = Color.White)
                    }
                    IconButton(onClick = onClose, modifier = Modifier.testTag("lock_close_button")) {
                        Icon(Icons.Rounded.Close, contentDescription = "Exit Lock Screen Companion", tint = Color.White)
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Customizable Clock Block
            Column(
                modifier = Modifier
                    .offset(y = settings.lockClockOffsetY.dp)
                    .alpha(if (aod) 0.72f else 1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = dateStr,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White.copy(alpha = 0.88f),
                    fontWeight = FontWeight.Medium
                )
                Spacer(Modifier.height(4.dp))

                when (settings.lockClockStyle) {
                    ClockStyle.LARGE_IOS -> {
                        Text(
                            text = timeFull,
                            style = TextStyle(
                                fontFamily = fontFamily,
                                fontSize = settings.lockClockSizeSp.sp,
                                fontWeight = FontWeight.Bold,
                                brush = clockBrush,
                                letterSpacing = (-2).sp
                            )
                        )
                    }
                    ClockStyle.MINIMAL_VOID -> {
                        Text(
                            text = "$hourStr:$minStr",
                            style = TextStyle(
                                fontFamily = fontFamily,
                                fontSize = (settings.lockClockSizeSp * 0.86f).sp,
                                fontWeight = FontWeight.Light,
                                brush = clockBrush,
                                letterSpacing = 4.sp
                            )
                        )
                    }
                    ClockStyle.COLOROS_SPLIT -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = hourStr,
                                style = TextStyle(
                                    fontFamily = fontFamily,
                                    fontSize = (settings.lockClockSizeSp * 1.05f).sp,
                                    fontWeight = FontWeight.Bold,
                                    color = clockColor
                                )
                            )
                            Text(
                                text = ":",
                                style = TextStyle(
                                    fontFamily = fontFamily,
                                    fontSize = (settings.lockClockSizeSp * 0.9f).sp,
                                    fontWeight = FontWeight.Light,
                                    color = accent
                                )
                            )
                            Text(
                                text = minStr,
                                style = TextStyle(
                                    fontFamily = fontFamily,
                                    fontSize = (settings.lockClockSizeSp * 1.05f).sp,
                                    fontWeight = FontWeight.Light,
                                    brush = clockBrush
                                )
                            )
                        }
                    }
                    ClockStyle.VERTICAL_STACK -> {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = hourStr,
                                style = TextStyle(
                                    fontFamily = fontFamily,
                                    fontSize = (settings.lockClockSizeSp * 0.98f).sp,
                                    lineHeight = (settings.lockClockSizeSp * 0.92f).sp,
                                    fontWeight = FontWeight.Bold,
                                    color = clockColor
                                )
                            )
                            Text(
                                text = minStr,
                                style = TextStyle(
                                    fontFamily = fontFamily,
                                    fontSize = (settings.lockClockSizeSp * 0.98f).sp,
                                    lineHeight = (settings.lockClockSizeSp * 0.92f).sp,
                                    fontWeight = FontWeight.Light,
                                    brush = clockBrush
                                )
                            )
                        }
                    }
                    ClockStyle.EDITORIAL -> {
                        Text(
                            text = timeFull,
                            style = TextStyle(
                                fontFamily = com.example.ui.theme.PlayfairFontFamily,
                                fontSize = (settings.lockClockSizeSp * 1.05f).sp,
                                fontWeight = FontWeight.Normal,
                                brush = clockBrush
                            )
                        )
                    }
                }

                if (settings.lockCustomText.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = settings.lockCustomText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.72f),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            // Lock Screen Widgets Row
            if (!aod && (settings.lockShowWeather || settings.lockShowBattery || settings.lockShowCalendar)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (settings.lockShowBattery) {
                        LiquidGlassSurface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(18.dp),
                            alpha = 0.42f
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    if (status.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                                    contentDescription = "Battery",
                                    tint = if (status.isCharging) StatusSuccess else accent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("${status.batteryPercent}%", color = Color.White, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                    if (settings.lockShowWeather) {
                        LiquidGlassSurface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(18.dp),
                            alpha = 0.42f
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(Icons.Rounded.CloudQueue, contentDescription = "Temp", tint = accent, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("${status.batteryTempC.toInt()}°C", color = Color.White, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.weight(1f))

            // Lock Screen Music Card
            if (!aod && settings.lockShowMusic) {
                LiquidGlassSurface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    alpha = 0.48f
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = accent)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = status.mediaTitle.ifBlank { if (status.mediaIsPlaying) "Playing Media" else "No active media" },
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                maxLines = 1
                            )
                            Text("Lock screen media control", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.7f))
                        }
                        IconButton(onClick = onMediaPlayPause) {
                            Icon(
                                if (status.mediaIsPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = "Play or pause",
                                tint = accent
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
            }

            // Notification Previews
            if (!aod && settings.lockShowNotifications && notifications.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    notifications.take(2).forEach { n ->
                        LiquidGlassSurface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            alpha = 0.48f
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Notifications, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(n.title, style = MaterialTheme.typography.labelLarge, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    if (n.text.isNotBlank()) {
                                        Text(n.text, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.78f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }

            // Transparent Android security notice
            Text(
                text = "Companion preview — Android's secure lock screen remains active.",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.62f),
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(16.dp))

            // Bottom Left / Unlock / Right Shortcuts
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(if (status.isTorchOn) accent else Color.White.copy(alpha = 0.16f))
                        .clickable(onClick = onToggleFlashlight)
                        .testTag("lock_shortcut_left"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Rounded.FlashlightOn,
                        contentDescription = "Flashlight shortcut",
                        tint = if (status.isTorchOn) Color.Black else Color.White
                    )
                }

                LiquidGlassSurface(
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onClose)
                        .testTag("lock_return_home"),
                    shape = CircleShape,
                    alpha = 0.44f
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.LockOpen, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Return Home", style = MaterialTheme.typography.labelLarge, color = Color.White)
                    }
                }

                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.16f))
                        .clickable(onClick = onOpenCamera)
                        .testTag("lock_shortcut_right"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.CameraAlt, contentDescription = "Camera shortcut", tint = Color.White)
                }
            }
        }
    }
}
