package com.abitusd.app.feature.train.ui.routines

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.abitusd.app.R
import com.abitusd.app.core.database.planning.RoutineExerciseEntity
import com.abitusd.app.core.designsystem.component.IconBadge
import com.abitusd.app.core.designsystem.icon.SetIcons
import com.abitusd.app.core.designsystem.theme.AppSizes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme

/** Editable targets of one planned exercise: a titled section with one row per target. */
@Composable
internal fun TargetsGrid(
    item: RoutineExerciseEntity,
    onEdit: Edit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconBadge(SetIcons.Target, size = AppSizes.headerBadge)
            Text(
                stringResource(R.string.routine_targets),
                style = AppTheme.typography.titleMedium,
                color = AppTheme.colors.textPrimary,
                modifier = Modifier.semantics { heading() },
            )
        }
        SetsRow(item, onEdit, divider = true)
        RepsRow(item, onEdit, divider = true)
        LoadRow(item, onEdit, divider = true)
        RirRow(item, onEdit, divider = true)
        RpeRow(item, onEdit, divider = true)
        RestRow(item, onEdit, divider = true)
        GroupRow(item, onEdit, divider = false)
    }
}
