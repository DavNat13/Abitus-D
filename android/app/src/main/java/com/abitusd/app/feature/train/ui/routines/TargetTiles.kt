package com.abitusd.app.feature.train.ui.routines

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.database.planning.RoutineExerciseEntity
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.icon.SetIcons
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme

internal typealias Edit = ((RoutineExerciseEntity) -> RoutineExerciseEntity) -> Unit

@Composable
internal fun SetsTile(item: RoutineExerciseEntity, onEdit: Edit, modifier: Modifier) {
    val label = stringResource(R.string.routine_sets)
    TargetTile(AppIcons.Steps, label, modifier) {
        TargetInput(item.targetSets, label, { v -> onEdit { TargetEdits.sets(it, v) } })
    }
}

@Composable
internal fun RestTile(item: RoutineExerciseEntity, onEdit: Edit, modifier: Modifier) {
    val label = stringResource(R.string.routine_rest)
    TargetTile(AppIcons.Rest, label, modifier) {
        TargetInput(item.restSeconds, label, { v -> onEdit { TargetEdits.rest(it, v) } })
    }
}

@Composable
internal fun RirTile(item: RoutineExerciseEntity, onEdit: Edit, modifier: Modifier) {
    val label = stringResource(R.string.routine_rir)
    TargetTile(SetIcons.Rir, label, modifier) {
        TargetInput(item.targetRir, label, { v -> onEdit { TargetEdits.rir(it, v) } })
    }
}

@Composable
internal fun RepsTile(item: RoutineExerciseEntity, onEdit: Edit, modifier: Modifier) {
    TargetTile(SetIcons.Reps, stringResource(R.string.routine_reps), modifier) {
        Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.xxs), verticalAlignment = Alignment.CenterVertically) {
            TargetInput(item.targetRepsMin, stringResource(R.string.routine_reps_min), { v -> onEdit { TargetEdits.repsMin(it, v) } }, Modifier.weight(1f))
            Text("–", style = AppTheme.typography.titleLarge, color = AppTheme.colors.textSecondary)
            TargetInput(item.targetRepsMax, stringResource(R.string.routine_reps_max), { v -> onEdit { TargetEdits.repsMax(it, v) } }, Modifier.weight(1f))
        }
    }
}

@Composable
internal fun LoadTile(item: RoutineExerciseEntity, onEdit: Edit, modifier: Modifier) {
    val label = stringResource(R.string.routine_load, stringResource(R.string.unit_kg))
    TargetTile(SetIcons.Load, label, modifier) {
        TargetInput(item.targetLoadKg, label, { v -> onEdit { TargetEdits.load(it, v) } }, decimal = true)
    }
}

@Composable
internal fun RpeTile(item: RoutineExerciseEntity, onEdit: Edit, modifier: Modifier) {
    val label = stringResource(R.string.routine_rpe)
    TargetTile(SetIcons.Rpe, label, modifier) {
        TargetInput(item.targetRpe, label, { v -> onEdit { TargetEdits.rpe(it, v) } }, decimal = true)
    }
}

@Composable
internal fun GroupTile(item: RoutineExerciseEntity, onEdit: Edit, modifier: Modifier) {
    val label = stringResource(R.string.routine_group)
    TargetTile(AppIcons.Alternative, label, modifier) {
        TargetLetter(item.groupId, label, { v -> onEdit { TargetEdits.group(it, v) } })
    }
}
