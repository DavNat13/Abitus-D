package com.abitusd.app.core.security

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.fragment.app.FragmentActivity
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.IconBadge
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme

/** Covers the whole app until the phone confirms it is the owner; asks once on its own. */
@Composable
fun LockScreen(onUnlocked: () -> Unit) {
    val activity = androidx.activity.compose.LocalActivity.current as FragmentActivity
    val title = stringResource(R.string.lock_title)
    val ask = { LockPrompt.show(activity, title, onUnlocked) }
    // Without a screen lock on the phone there is nothing to check; never lock the owner out.
    LaunchedEffect(Unit) { if (LockPrompt.available(activity)) ask() else onUnlocked() }
    Column(
        Modifier.fillMaxSize().background(AppTheme.colors.background).padding(AppSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.md, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        IconBadge(AppIcons.Safety)
        Text(title, style = AppTheme.typography.titleLarge, textAlign = TextAlign.Center)
        Text(
            stringResource(R.string.lock_note),
            color = AppTheme.colors.textSecondary,
            textAlign = TextAlign.Center,
        )
        AppButton(stringResource(R.string.lock_unlock), onClick = ask, icon = AppIcons.Safety)
    }
}
