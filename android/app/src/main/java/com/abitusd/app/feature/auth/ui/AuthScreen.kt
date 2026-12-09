package com.abitusd.app.feature.auth.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.abitusd.app.core.designsystem.theme.AppSizes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme

private val SheetOverlap = 24.dp

/**
 * Access screens (login and register). The status bar sits on the app background, then a full-bleed
 * track band with the title, and one sheet that rises over it with the subtitle, the form and the
 * security strip. Everything scrolls together under a background-colored cap, so the status icons
 * always read against the app's own surface, in light and dark themes alike.
 */
@Composable
fun AuthScreen(
    title: String,
    subtitle: String,
    onBack: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = AppTheme.colors
    // App-tinted text selection and handles, instead of the platform default.
    val selection = TextSelectionColors(handleColor = colors.primary, backgroundColor = colors.primary.copy(alpha = 0.25f))
    CompositionLocalProvider(LocalTextSelectionColors provides selection) {
        Box(Modifier.fillMaxSize().background(colors.background)) {
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .imePadding()
                    .navigationBarsPadding(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(Modifier.fillMaxWidth().windowInsetsTopHeight(WindowInsets.statusBars))
                AuthTrackBand(title = title, onBack = onBack)
                Column(
                    Modifier
                        .widthIn(max = AppSizes.maxContentWidth)
                        .fillMaxWidth()
                        .offset(y = -SheetOverlap)
                        .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                        .background(colors.surface)
                        .padding(start = AppSpacing.screenMargin, end = AppSpacing.screenMargin, top = 24.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                ) {
                    Text(subtitle, style = AppTheme.typography.body, color = colors.textSecondary)
                    content()
                    AuthSecureStrip(Modifier.padding(top = AppSpacing.xs))
                }
            }
            // Background-colored cap over the status bar: scrolled content passes beneath it, never under the clock.
            Box(
                Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .windowInsetsTopHeight(WindowInsets.statusBars)
                    .background(colors.background),
            )
        }
    }
}
