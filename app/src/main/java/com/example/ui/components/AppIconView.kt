package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import androidx.compose.foundation.Canvas as ComposeCanvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.IconPackStyle
import com.example.model.IconShape
import com.example.model.InstalledApp
import com.example.model.NovaToolId
import com.example.ui.theme.LocalNovaGlass
import java.io.File
import kotlin.math.cos
import kotlin.math.sin

fun IconShape.toComposeShape(): Shape = when (this) {
    IconShape.SQUIRCLE -> RoundedCornerShape(percent = 28)
    IconShape.ROUNDED -> RoundedCornerShape(percent = 20)
    IconShape.CIRCLE -> CircleShape
    IconShape.TEARDROP -> RoundedCornerShape(topStartPercent = 50, topEndPercent = 50, bottomStartPercent = 50, bottomEndPercent = 14)
    IconShape.HEXAGON -> object : Shape {
        override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
            val path = Path()
            val cx = size.width / 2f
            val cy = size.height / 2f
            val r = minOf(cx, cy)
            for (i in 0 until 6) {
                val angle = Math.toRadians((60 * i - 30).toDouble())
                val x = (cx + r * cos(angle)).toFloat()
                val y = (cy + r * sin(angle)).toFloat()
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
            return Outline.Generic(path)
        }
    }
}

private fun novaToolVisual(tool: NovaToolId, accent: Color): Pair<ImageVector, List<Color>> = when (tool) {
    NovaToolId.STUDIO -> Icons.Rounded.AutoAwesome to listOf(accent, Color(0xFF6366F1))
    NovaToolId.SETTINGS -> Icons.Rounded.Settings to listOf(Color(0xFF475569), Color(0xFF1E293B))
    NovaToolId.LOCK_COMPANION -> Icons.Rounded.Lock to listOf(Color(0xFF2563EB), Color(0xFF38BDF8))
    NovaToolId.CONTROL_CENTER -> Icons.Rounded.Tune to listOf(Color(0xFF0EA5E9), Color(0xFF2DD4BF))
    NovaToolId.VOLUME_PANEL -> Icons.Rounded.VolumeUp to listOf(Color(0xFF7C3AED), Color(0xFF38BDF8))
    NovaToolId.THEME_STORE -> Icons.Rounded.Palette to listOf(Color(0xFFEC4899), Color(0xFF6366F1))
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppIconTile(
    app: InstalledApp,
    displayLabel: String,
    iconSize: Dp,
    iconShape: IconShape,
    iconPackStyle: IconPackStyle,
    customIconPath: String?,
    showLabel: Boolean,
    labelSizeSp: Float,
    highContrastLabel: Boolean,
    badgeCount: Int,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val glass = LocalNovaGlass.current
    val shape = remember(iconShape) { iconShape.toComposeShape() }

    val colorFilter = remember(iconPackStyle, glass.accent) {
        when (iconPackStyle) {
            IconPackStyle.VOID_MINIMAL -> ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0.08f) })
            IconPackStyle.COLORFUL_MONO -> ColorFilter.tint(glass.accent.copy(alpha = 0.28f), androidx.compose.ui.graphics.BlendMode.SrcAtop)
            else -> null
        }
    }

    val bitmap = remember(app.packageName, app.iconDrawable) {
        app.iconDrawable?.let { drawableToBitmap(it, 128) }?.asImageBitmap()
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(vertical = 4.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(modifier = Modifier.size(iconSize.coerceAtLeast(48.dp)), contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(iconSize)
                    .clip(shape)
                    .then(
                        when (iconPackStyle) {
                            IconPackStyle.LIQUID_GLASS -> Modifier.border(
                                width = 1.dp,
                                brush = Brush.linearGradient(
                                    listOf(Color.White.copy(alpha = 0.55f), glass.accent.copy(alpha = 0.35f))
                                ),
                                shape = shape
                            )
                            IconPackStyle.COLOR_OS -> Modifier.border(
                                width = 1.dp,
                                color = Color.White.copy(alpha = 0.32f),
                                shape = shape
                            )
                            IconPackStyle.VOID_MINIMAL -> Modifier.border(
                                width = 1.dp,
                                color = Color.White.copy(alpha = 0.18f),
                                shape = shape
                            )
                            else -> Modifier
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                when {
                    !customIconPath.isNullOrBlank() && File(customIconPath).exists() -> {
                        AsyncImage(
                            model = File(customIconPath),
                            contentDescription = displayLabel,
                            contentScale = ContentScale.Crop,
                            colorFilter = colorFilter,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    app.novaToolId != null -> {
                        val (vec, colors) = novaToolVisual(app.novaToolId, glass.accent)
                        val grad = if (iconPackStyle == IconPackStyle.VOID_MINIMAL) {
                            listOf(Color(0xFF1E222A), Color(0xFF0E1014))
                        } else {
                            colors
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Brush.linearGradient(grad)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = vec,
                                contentDescription = displayLabel,
                                tint = Color.White,
                                modifier = Modifier.size(iconSize * 0.48f)
                            )
                        }
                    }
                    bitmap != null -> {
                        Image(
                            bitmap = bitmap,
                            contentDescription = displayLabel,
                            contentScale = ContentScale.Crop,
                            colorFilter = colorFilter,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    else -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(glass.elevatedSurface),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = displayLabel.take(1).uppercase(),
                                style = MaterialTheme.typography.titleMedium,
                                color = glass.accent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            if (badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 2.dp, y = (-2).dp)
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFF453A))
                        .border(1.5.dp, Color.Black.copy(alpha = 0.5f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (badgeCount > 9) "9+" else badgeCount.toString(),
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (showLabel) {
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = displayLabel,
                fontSize = labelSizeSp.sp,
                lineHeight = (labelSizeSp + 3f).sp,
                color = if (highContrastLabel) Color.White else Color.White.copy(alpha = 0.92f),
                fontWeight = if (highContrastLabel) FontWeight.SemiBold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .width(iconSize + 18.dp)
                    .then(
                        if (highContrastLabel) {
                            Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color.Black.copy(alpha = 0.52f))
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        } else Modifier
                    )
            )
        }
    }
}

private fun drawableToBitmap(drawable: Drawable, sizePx: Int): Bitmap {
    val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)
    drawable.setBounds(0, 0, sizePx, sizePx)
    drawable.draw(canvas)
    return bmp
}
