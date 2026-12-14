package com.abitusd.app.feature.workout.ui.active

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.AppButtonStyle
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppShapes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme

/** The tools of the whole session, four small tiles above the exercises. */
@Composable
internal fun SessionTools(
    onClock: () -> Unit,
    onPlates: () -> Unit,
    onAdd: () -> Unit,
    onHistory: (() -> Unit)?,
    onGym: (() -> Unit)?,
) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = AppSpacing.md),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
    ) {
        Tool(AppIcons.Timer, stringResource(R.string.clock_title), onClock, Modifier.weight(1f))
        Tool(AppIcons.Calculator, stringResource(R.string.tools_plates_short), onPlates, Modifier.weight(1f))
        Tool(AppIcons.Add, stringResource(R.string.tools_add_short), onAdd, Modifier.weight(1f))
        Tool(AppIcons.Undo, stringResource(R.string.workout_undo), onHistory, Modifier.weight(1f))
    }
    onGym?.let {
        AppButton(
            stringResource(R.string.gym_mode),
            it,
            Modifier.padding(horizontal = AppSpacing.md, vertical = AppSpacing.xs),
            AppButtonStyle.Tonal,
            icon = AppIcons.Train,
        )
    }
}

@Composable
private fun Tool(
    @DrawableRes icon: Int,
    label: String,
    onClick: (() -> Unit)?,
    modifier: Modifier,
) {
    val colors = AppTheme.colors
    val tint = if (onClick != null) colors.primary else colors.textDisabled
    Column(
        modifier
            .clip(AppShapes.field)
            .background(colors.surfaceSoft)
            .clickable(enabled = onClick != null, role = Role.Button) { onClick?.invoke() }
            .padding(vertical = AppSpacing.xs),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(painterResource(icon), null, tint = tint)
        Text(label, style = AppTheme.typography.caption, color = colors.textSecondary, maxLines = 1)
    }
}
