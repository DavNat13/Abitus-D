package com.abitusd.app.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView

private val LocalAppColors = staticCompositionLocalOf { LightAppColors }
private val LocalAppTypography = staticCompositionLocalOf { DefaultAppTypography }

/** Access point to the design tokens from any composable. */
object AppTheme {
    val colors: AppColors
        @Composable @ReadOnlyComposable
        get() = LocalAppColors.current

    val typography: AppTypography
        @Composable @ReadOnlyComposable
        get() = LocalAppTypography.current
}

/** Light theme by default; dark derived from ink (05b). Material 3 receives the same tokens. */
@Composable
fun AbitusTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    pureBlack: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colors =
        when {
            darkTheme && pureBlack -> PureBlackAppColors
            darkTheme -> DarkAppColors
            else -> LightAppColors
        }
    val material =
        remember(darkTheme, pureBlack) {
            (if (darkTheme) darkColorScheme() else lightColorScheme()).copy(
                primary = colors.primary,
                onPrimary = colors.onPrimary,
                primaryContainer = colors.primaryContainer,
                onPrimaryContainer = colors.onPrimaryContainer,
                background = colors.background,
                onBackground = colors.textPrimary,
                surface = colors.surface,
                onSurface = colors.textPrimary,
                surfaceVariant = colors.surfaceSoft,
                onSurfaceVariant = colors.textSecondary,
                outline = colors.inputBorder,
                outlineVariant = colors.outline,
                // Track of an unchecked switch; undefined it kept Material's purple tint.
                surfaceContainerHighest = colors.surfaceSoft,
                error = colors.error,
                errorContainer = colors.errorContainer,
            )
        }
    // The window background follows the app theme, so dark mode never flashes light (05e).
    val view = LocalView.current
    SideEffect { view.rootView.setBackgroundColor(colors.background.toArgb()) }
    CompositionLocalProvider(
        LocalAppColors provides colors,
        LocalAppTypography provides DefaultAppTypography,
    ) {
        MaterialTheme(colorScheme = material) {
            // Text without an explicit color follows the theme instead of falling back to black (05e).
            CompositionLocalProvider(LocalContentColor provides colors.textPrimary, content = content)
        }
    }
}
