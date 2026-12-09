package com.abitusd.app.core.designsystem.component

import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppTheme

/** Opens the glossary from every "How to use" sheet; null where no navigation exists (sign in). */
val LocalOpenGlossary = androidx.compose.runtime.staticCompositionLocalOf<(() -> Unit)?> { null }

/** Opens the clock from the active session without passing callbacks through every layer. */
val LocalOpenClock = androidx.compose.runtime.staticCompositionLocalOf<(() -> Unit)?> { null }

/**
 * Header info button (author's request, 2026-11-23): headers show only the screen name and this
 * button, which opens the [InfoSheet] that explains the screen.
 */
@Composable
fun InfoButton(
    info: ScreenInfo,
    tint: Color = AppTheme.colors.primary,
) {
    var open by rememberSaveable { mutableStateOf(false) }
    IconButton(onClick = { open = true }) {
        Icon(painterResource(AppIcons.ScreenInfo), stringResource(R.string.info_button), tint = tint)
    }
    if (open) InfoSheet(info) { open = false }
}
