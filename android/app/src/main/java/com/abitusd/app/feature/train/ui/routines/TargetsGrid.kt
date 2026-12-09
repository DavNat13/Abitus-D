package com.abitusd.app.feature.train.ui.routines

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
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

private const val ONE_COLUMN_SCALE = 1.3f

/** Editable targets of one planned exercise: a titled section with tiles in two columns. */
@Composable
internal fun TargetsGrid(
    item: RoutineExerciseEntity,
    onEdit: ((RoutineExerciseEntity) -> RoutineExerciseEntity) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
        Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm), verticalAlignment = Alignment.CenterVertically) {
            IconBadge(SetIcons.Target, size = AppSizes.headerBadge)
            Text(
                stringResource(R.string.routine_targets),
                style = AppTheme.typography.titleMedium,
                color = AppTheme.colors.textPrimary,
                modifier = Modifier.semantics { heading() },
            )
        }
        TargetPair(
            { SetsTile(item, onEdit, it) },
            { RestTile(item, onEdit, it) },
        )
        TargetPair(
            { RepsTile(item, onEdit, it) },
            { RirTile(item, onEdit, it) },
        )
        TargetPair(
            { LoadTile(item, onEdit, it) },
            { RpeTile(item, onEdit, it) },
        )
        TargetPair({ GroupTile(item, onEdit, it) }, null)
    }
}

/** Two tiles per row; one per row when text is enlarged so no label is cut. */
@Composable
private fun TargetPair(
    first: @Composable (Modifier) -> Unit,
    second: (@Composable (Modifier) -> Unit)?,
) {
    if (LocalDensity.current.fontScale > ONE_COLUMN_SCALE) {
        first(Modifier.fillMaxWidth())
        second?.invoke(Modifier.fillMaxWidth())
    } else {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
            first(Modifier.weight(1f))
            if (second != null) second(Modifier.weight(1f)) else Spacer(Modifier.weight(1f))
        }
    }
}
