package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class NovaGlassTokens(
    val isDark: Boolean,
    val isAmoled: Boolean,
    val surfaceColor: Color,
    val elevatedSurface: Color,
    val borderColor: Color,
    val highlightColor: Color,
    val accent: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val scrimColor: Color
)

val LocalNovaGlass = staticCompositionLocalOf {
    NovaGlassTokens(
        isDark = true,
        isAmoled = false,
        surfaceColor = GlassTintDark,
        elevatedSurface = MidnightSlate,
        borderColor = GlassBorderDark,
        highlightColor = Color.White.copy(alpha = 0.28f),
        accent = NovaAccentCyan,
        textPrimary = OnDarkPrimary,
        textSecondary = OnDarkSecondary,
        scrimColor = Color.Black.copy(alpha = 0.45f)
    )
}

fun buildNovaTypography(fontFamily: FontFamily): Typography = Typography(
    displayLarge = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Light,
        fontSize = 60.sp,
        lineHeight = 64.sp,
        letterSpacing = (-1.5).sp
    ),
    displayMedium = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 40.sp,
        lineHeight = 46.sp,
        letterSpacing = (-0.8).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.3).sp
    ),
    titleLarge = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelLarge = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelMedium = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp
    ),
    labelSmall = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 10.sp,
        lineHeight = 12.sp
    )
)

val NovaShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun NovaOsTheme(
    darkTheme: Boolean,
    amoledMode: Boolean = false,
    useDynamicColor: Boolean = false,
    accentColor: Color = NovaAccentCyan,
    fontChoice: NovaFontChoice = NovaFontChoice.INTER,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val effectiveAccent = if (useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        if (darkTheme) dynamicDarkColorScheme(context).primary else dynamicLightColorScheme(context).primary
    } else {
        accentColor
    }

    val colorScheme = when {
        useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val base = if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            if (darkTheme && amoledMode) base.copy(background = VoidBlack, surface = VoidBlack) else base
        }
        darkTheme -> darkColorScheme(
            primary = effectiveAccent,
            onPrimary = Color(0xFF04101A),
            secondary = NovaAccentIndigo,
            onSecondary = Color.White,
            tertiary = NovaAccentTeal,
            background = if (amoledMode) VoidBlack else ObsidianNight,
            onBackground = OnDarkPrimary,
            surface = if (amoledMode) Color(0xFF080A0F) else MidnightSlate,
            onSurface = OnDarkPrimary,
            surfaceVariant = if (amoledMode) Color(0xFF12141B) else GlassTintDark,
            onSurfaceVariant = OnDarkSecondary,
            outline = GlassBorderDark
        )
        else -> lightColorScheme(
            primary = effectiveAccent,
            onPrimary = Color.White,
            secondary = NovaAccentSapphire,
            onSecondary = Color.White,
            tertiary = NovaAccentTeal,
            background = PearlCanvas,
            onBackground = OnLightPrimary,
            surface = FrostWhite,
            onSurface = OnLightPrimary,
            surfaceVariant = GlassTintLight,
            onSurfaceVariant = OnLightSecondary,
            outline = Color(0x28182235)
        )
    }

    val glassTokens = NovaGlassTokens(
        isDark = darkTheme,
        isAmoled = amoledMode,
        surfaceColor = when {
            darkTheme && amoledMode -> Color(0xFF0B0E14)
            darkTheme -> Color(0xFF141C2E)
            else -> Color(0xFFF6F8FD)
        },
        elevatedSurface = when {
            darkTheme && amoledMode -> Color(0xFF141821)
            darkTheme -> Color(0xFF1E2942)
            else -> Color.White
        },
        borderColor = if (darkTheme) Color.White.copy(alpha = if (amoledMode) 0.14f else 0.22f) else Color.Black.copy(alpha = 0.08f),
        highlightColor = if (darkTheme) Color.White.copy(alpha = 0.30f) else Color.White.copy(alpha = 0.85f),
        accent = effectiveAccent,
        textPrimary = if (darkTheme) OnDarkPrimary else OnLightPrimary,
        textSecondary = if (darkTheme) OnDarkSecondary else OnLightSecondary,
        scrimColor = if (darkTheme) Color.Black.copy(alpha = 0.48f) else Color(0xFF142038).copy(alpha = 0.28f)
    )

    CompositionLocalProvider(LocalNovaGlass provides glassTokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildNovaTypography(fontChoice.toFontFamily()),
            shapes = NovaShapes,
            content = content
        )
    }
}
