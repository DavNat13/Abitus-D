package com.abitusd.app.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/** Semantic color tokens (05b-UI-TOKENS.md). Screens never use raw colors. */
@Immutable
data class AppColors(
    val background: Color,
    val surface: Color,
    val surfaceSoft: Color,
    val outline: Color,
    val outlineStrong: Color,
    val inputBorder: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textDisabled: Color,
    val primary: Color,
    val primaryPressed: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val success: Color,
    val successText: Color,
    val successContainer: Color,
    val error: Color,
    val errorContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val ink: Color,
    val navy: Color,
    // Data palette safe for color blindness (18b item 5): low, in range and high always differ in
    // hue and lightness and are shown with their word.
    val dataLow: Color,
    val dataInRange: Color,
    val dataHigh: Color,
    // Cardio accent (phase 7, ui-ux-pro-max: running and GPS apps): route, pace charts, highlights.
    val cardio: Color,
    val cardioContainer: Color,
    val onCardioContainer: Color,
    val heroStart: Color,
    val heroEnd: Color,
    val onHero: Color,
    val heroAccent: Color,
    val isDark: Boolean,
)

private val Ink = Color(0xFF101512)
private val Navy = Color(0xFF06402E)
private val Primary = Color(0xFF0B6E4F)
private val Mist = Color(0xFFF4F4F2)
private val Stone = Color(0xFFE4E6E2)
private val White = Color(0xFFFFFFFF)
private val NightBg = Color(0xFF0E1310)

val LightAppColors =
    AppColors(
        background = White,
        surface = Mist,
        surfaceSoft = Stone,
        outline = Stone,
        outlineStrong = Color(0xFF7B837C),
        inputBorder = Color(0xFF7B837C),
        textPrimary = Ink,
        textSecondary = Color(0xFF4F5A54),
        textDisabled = Color(0xFF8E948D),
        primary = Primary,
        primaryPressed = Navy,
        onPrimary = White,
        primaryContainer = Color(0xFFD0F3E0),
        onPrimaryContainer = Color(0xFF00543E),
        success = Primary,
        successText = Primary,
        successContainer = Color(0xFFEAFBF1),
        error = Color(0xFF610013),
        errorContainer = Mist,
        warning = Color(0xFF8A6212),
        warningContainer = Color(0xFFFFF6E1),
        ink = Ink,
        navy = Navy,
        dataLow = Color(0xFF8A6212),
        dataInRange = Primary,
        dataHigh = Color(0xFFB00020),
        cardio = Color(0xFFB00020),
        cardioContainer = Color(0xFFFFE2E0),
        onCardioContainer = Color(0xFF850E1A),
        heroStart = Navy,
        heroEnd = Color(0xFF00543E),
        onHero = White,
        heroAccent = Color(0xFFF1C458),
        isDark = false,
    )

/** Dark theme on true black for OLED screens; surfaces stay a step lighter so cards still read. */
val PureBlackAppColors by lazy {
    DarkAppColors.copy(
        background = Color.Black,
        surface = Color(0xFF111713),
        surfaceSoft = Color(0xFF1B231E),
        outline = Color(0xFF2A352F),
    )
}

val DarkAppColors =
    AppColors(
        background = NightBg,
        surface = Color(0xFF17201B),
        surfaceSoft = Color(0xFF222C26),
        outline = Color(0xFF2A352F),
        outlineStrong = Color(0xFF6B746D),
        inputBorder = Color(0xFF727B74),
        textPrimary = Mist,
        textSecondary = Color(0xFFABB4AC),
        textDisabled = Color(0xFF6B746D),
        primary = Color(0xFF4DBC92),
        primaryPressed = Color(0xFF8FE0BE),
        onPrimary = NightBg,
        primaryContainer = Color(0xFF0B3D2C),
        onPrimaryContainer = Color(0xFFD0F3E0),
        success = Color(0xFF4DBC92),
        successText = Color(0xFF4DBC92),
        successContainer = Color(0xFF0F2B20),
        error = Color(0xFFFEC4BC),
        errorContainer = Color(0xFF17201B),
        warning = Color(0xFFE0B856),
        warningContainer = Color(0xFF2B2410),
        ink = NightBg,
        navy = Navy,
        dataLow = Color(0xFFE0B856),
        dataInRange = Color(0xFF4DBC92),
        dataHigh = Color(0xFFE75F66),
        cardio = Color(0xFFE75F66),
        cardioContainer = Color(0xFF3A1A1E),
        onCardioContainer = Color(0xFFFFD5D0),
        heroStart = Color(0xFF0B3D2C),
        heroEnd = Color(0xFF0D5139),
        onHero = Mist,
        heroAccent = Color(0xFFE0B856),
        isDark = true,
    )
