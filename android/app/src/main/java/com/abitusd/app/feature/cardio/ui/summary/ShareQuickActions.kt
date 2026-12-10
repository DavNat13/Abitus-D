package com.abitusd.app.feature.cardio.ui.summary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.AppButtonStyle
import com.abitusd.app.core.designsystem.theme.AppSpacing

private const val COLUMNS = 2

/** Quick actions under the template grid, two per row so labels fit; actions for apps not installed are left out. */
@Composable
internal fun ShareQuickActions(
    enabled: Boolean,
    onAction: (ShareAction) -> Unit,
) {
    val context = LocalContext.current
    val actions =
        remember(context) {
            ShareAction.entries.filter { it.pkg == null || ShareActions.installed(context, it.pkg) }
        }
    Column(
        verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        modifier = Modifier.fillMaxWidth(),
    ) {
        actions.chunked(COLUMNS).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                row.forEach { action ->
                    AppButton(
                        stringResource(action.label),
                        { onAction(action) },
                        modifier = Modifier.weight(1f),
                        style = AppButtonStyle.Tonal,
                        enabled = enabled,
                        icon = action.icon,
                    )
                }
                repeat(COLUMNS - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}
