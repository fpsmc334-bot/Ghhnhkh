package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.DeviceSystemController
import com.example.model.WallpaperId
import java.io.File
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun NovaWallpaperBackdrop(
    wallpaperId: WallpaperId,
    customPath: String?,
    blurDp: Float,
    dimAlpha: Float,
    amoledBlack: Boolean,
    liveEffect: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize().background(Color.Black)) {
        if (!amoledBlack) {
            when {
                wallpaperId == WallpaperId.CUSTOM_URI && !customPath.isNullOrBlank() && File(customPath).exists() -> {
                    AsyncImage(
                        model = File(customPath),
                        contentDescription = "Custom Wallpaper",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .novaBackdropBlur(blurDp.dp)
                    )
                }
                wallpaperId == WallpaperId.GRADIENT_AURORA -> {
                    AnimatedGradientWallpaper(
                        colors = listOf(Color(0xFF040914), Color(0xFF0F2958), accentColor.copy(alpha = 0.65f), Color(0xFF312E81)),
                        animated = liveEffect,
                        modifier = Modifier.fillMaxSize().novaBackdropBlur(blurDp.dp)
                    )
                }
                wallpaperId == WallpaperId.GRADIENT_SUNSET -> {
                    AnimatedGradientWallpaper(
                        colors = listOf(Color(0xFF140718), Color(0xFF4C1D4E), Color(0xFFBE3455), Color(0xFFF59E0B).copy(alpha = 0.65f)),
                        animated = liveEffect,
                        modifier = Modifier.fillMaxSize().novaBackdropBlur(blurDp.dp)
                    )
                }
                else -> {
                    Image(
                        painter = painterResource(DeviceSystemController.getWallpaperDrawableRes(wallpaperId)),
                        contentDescription = wallpaperId.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .novaBackdropBlur(blurDp.dp)
                    )
                }
            }

            if (liveEffect && wallpaperId.isBuiltInImage) {
                val inf = rememberInfiniteTransition(label = "wp_shimmer")
                val phase by inf.animateFloat(
                    initialValue = 0f,
                    targetValue = (Math.PI * 2).toFloat(),
                    animationSpec = infiniteRepeatable(tween(14000, easing = LinearEasing), RepeatMode.Restart),
                    label = "phase"
                )
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width * (0.5f + 0.2f * cos(phase))
                    val cy = size.height * (0.35f + 0.14f * sin(phase))
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(accentColor.copy(alpha = 0.12f), Color.Transparent),
                            center = Offset(cx, cy),
                            radius = size.minDimension * 0.72f
                        ),
                        center = Offset(cx, cy),
                        radius = size.minDimension * 0.72f
                    )
                }
            }
        }

        if (dimAlpha > 0.01f && !amoledBlack) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = dimAlpha.coerceIn(0f, 0.85f)))
            )
        }
    }
}

@Composable
private fun AnimatedGradientWallpaper(
    colors: List<Color>,
    animated: Boolean,
    modifier: Modifier = Modifier
) {
    val phase = if (animated) {
        val inf = rememberInfiniteTransition(label = "grad_wp")
        inf.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(12000, easing = LinearEasing), RepeatMode.Reverse),
            label = "shift"
        ).value
    } else 0.3f

    Canvas(modifier = modifier) {
        drawRect(
            brush = Brush.linearGradient(
                colors = colors,
                start = Offset(0f, size.height * phase * 0.4f),
                end = Offset(size.width, size.height * (1f - phase * 0.2f))
            )
        )
    }
}
