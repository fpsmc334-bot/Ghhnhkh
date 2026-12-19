package com.example.ui.theme

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.example.R

enum class NovaFontChoice(val displayName: String, val subtitle: String) {
    INTER("Inter", "iOS-style clean neo-grotesk"),
    PLUS_JAKARTA("Plus Jakarta Sans", "ColorOS-inspired soft geometric"),
    SPACE_GROTESK("Space Grotesk", "Void architectural minimalism"),
    PLAYFAIR("Playfair Display", "Editorial luxury serif"),
    JETBRAINS_MONO("JetBrains Mono", "Technical precision mono");

    fun toFontFamily(): FontFamily = when (this) {
        INTER -> InterFontFamily
        PLUS_JAKARTA -> PlusJakartaFontFamily
        SPACE_GROTESK -> SpaceGroteskFontFamily
        PLAYFAIR -> PlayfairFontFamily
        JETBRAINS_MONO -> JetBrainsMonoFontFamily
    }
}

val InterFontFamily = FontFamily(
    Font(R.font.inter, FontWeight.Normal),
    Font(R.font.inter, FontWeight.Medium),
    Font(R.font.inter, FontWeight.SemiBold),
    Font(R.font.inter, FontWeight.Bold)
)

val PlusJakartaFontFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold)
)

val SpaceGroteskFontFamily = FontFamily(
    Font(R.font.space_grotesk, FontWeight.Normal),
    Font(R.font.space_grotesk, FontWeight.Medium),
    Font(R.font.space_grotesk, FontWeight.SemiBold),
    Font(R.font.space_grotesk, FontWeight.Bold)
)

val PlayfairFontFamily = FontFamily(
    Font(R.font.playfair_display, FontWeight.Normal),
    Font(R.font.playfair_display, FontWeight.Medium),
    Font(R.font.playfair_display, FontWeight.SemiBold),
    Font(R.font.playfair_display, FontWeight.Bold)
)

val JetBrainsMonoFontFamily = FontFamily(
    Font(R.font.jetbrains_mono, FontWeight.Normal),
    Font(R.font.jetbrains_mono, FontWeight.Medium),
    Font(R.font.jetbrains_mono, FontWeight.SemiBold),
    Font(R.font.jetbrains_mono, FontWeight.Bold)
)
