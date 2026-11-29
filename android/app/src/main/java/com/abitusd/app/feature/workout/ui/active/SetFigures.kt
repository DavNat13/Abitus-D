package com.abitusd.app.feature.workout.ui.active

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import com.abitusd.app.R
import com.abitusd.app.core.database.session.SetEntity
import com.abitusd.app.core.database.session.SetType
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppShapes
import com.abitusd.app.core.designsystem.theme.AppSizes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme

/** Load and reps as large figures with small units ("80 kg x 8 reps"), read as one value. */
@Composable
internal fun SetFigures(set: SetEntity) {
    val colors = AppTheme.colors
    val load = set.loadKg?.takeIf { it > 0.0 }
    val reps = set.reps ?: 0
    val spoken =
        load?.let { stringResource(R.string.workout_set_value, formatKg(it), reps) }
            ?: stringResource(R.string.workout_set_reps, reps)
    Row(
        Modifier.clearAndSetSemantics { contentDescription = spoken },
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xxs),
    ) {
        load?.let {
            Text(formatKg(it), style = AppTheme.typography.titleLarge, color = colors.textPrimary)
            Text(stringResource(R.string.unit_kg), style = AppTheme.typography.caption, color = colors.textSecondary)
            Text(TIMES, style = AppTheme.typography.body, color = colors.textSecondary)
        }
        Text(reps.toString(), style = AppTheme.typography.titleLarge, color = colors.textPrimary)
        Text(
            stringResource(R.string.workout_reps_unit),
            style = AppTheme.typography.caption,
            color = colors.textSecondary,
        )
    }
}

private const val TIMES = "×"
