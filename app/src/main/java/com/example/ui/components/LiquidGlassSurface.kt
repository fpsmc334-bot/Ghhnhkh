package com.example.ui.components

import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalNovaGlass

/**
 * Reusable Liquid Glass surface with directional specular border sheen,
 * translucent frosting, and AMOLED-aware depth.
 */
@Composable
fun LiquidGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    alpha: Float = 0.72f,
    accentGlow: Color? = null,
    reduceTransparency: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val glass = LocalNovaGlass.current
    val effectiveAlpha = if (reduceTransparency) 0.96f else alpha.coerceIn(0.18f, 0.98f)
    val baseFill = glass.surfaceColor.copy(alpha = effectiveAlpha)

    val sheenBrush = Brush.linearGradient(
        colors = listOf(
            glass.highlightColor.copy(alpha = if (glass.isDark) 0.30f else 0.75f),
            glass.borderColor.copy(alpha = if (glass.isDark) 0.14f else 0.25f),
            (accentGlow ?: glass.borderColor).copy(alpha = if (accentGlow != null) 0.30f else 0.08f)
        )
    )

    val innerWash = if (accentGlow != null) {
        Brush.verticalGradient(
            colors = listOf(
                accentGlow.copy(alpha = if (glass.isDark) 0.16f else 0.10f),
                Color.Transparent
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = if (glass.isDark) 0.08f else 0.38f),
                Color.Transparent
            )
        )
    }

    Surface(
        modifier = modifier,
        shape = shape,
        color = baseFill,
        border = BorderStroke(1.dp, sheenBrush),
        tonalElevation = 0.dp,
        shadowElevation = if (glass.isAmoled) 0.dp else 10.dp
    ) {
        Box(
            modifier = Modifier
                .clip(shape)
                .background(innerWash),
            content = content
        )
    }
}

/**
 * Hardware-accelerated blur modifier used on wallpaper backgrounds on Android 12+.
 */
fun Modifier.novaBackdropBlur(radiusDp: Dp): Modifier {
    return if (radiusDp.value > 0.5f && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        this.graphicsLayer {
            val px = radiusDp.toPx()
            renderEffect = RenderEffect.createBlurEffect(px, px, Shader.TileMode.CLAMP)
                .asComposeRenderEffect()
        }
    } else {
        this
    }
}
