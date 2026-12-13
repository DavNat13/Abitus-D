package com.abitusd.app.feature.workout.ui.active

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppChip
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme

/** One tap starts a rest of a usual length. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ClockPresets(onStart: (Int) -> Unit) {
    Text(
        stringResource(R.string.clock_start_rest),
        style = AppTheme.typography.label,
        color = AppTheme.colors.textSecondary,
    )
    FlowRow(horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs, androidx.compose.ui.Alignment.CenterHorizontally)) {
        PRESETS.forEach { seconds ->
            AppChip(clockText(seconds.toLong()), false, { onStart(seconds) }, leadingIcon = AppIcons.Rest)
        }
    }
}

private val PRESETS = listOf(30, 60, 90, 120, 180)
