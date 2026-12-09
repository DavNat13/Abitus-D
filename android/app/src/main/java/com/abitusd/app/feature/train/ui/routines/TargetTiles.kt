package com.abitusd.app.feature.train.ui.routines

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.abitusd.app.R
import com.abitusd.app.core.database.planning.RoutineExerciseEntity
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.icon.SetIcons
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme

internal typealias Edit = ((RoutineExerciseEntity) -> RoutineExerciseEntity) -> Unit

@Composable
internal fun SetsRow(
    item: RoutineExerciseEntity,
    onEdit: Edit,
    divider: Boolean,
) {
    val label = stringResource(R.string.routine_sets)
    TargetRow(AppIcons.Steps, label, divider) {
        TargetInput(item.targetSets, label, { v -> onEdit { TargetEdits.sets(it, v) } }, Modifier.width(VALUE_WIDTH))
    }
}

@Composable
internal fun RepsRow(
    item: RoutineExerciseEntity,
    onEdit: Edit,
    divider: Boolean,
) {
    TargetRow(SetIcons.Reps, stringResource(R.string.routine_reps), divider) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.xxs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TargetInput(item.targetRepsMin, stringResource(R.string.routine_reps_min), { v ->
                onEdit {
                    TargetEdits.repsMin(it, v)
                }
            }, Modifier.width(REPS_WIDTH))
            Text("–", style = AppTheme.typography.body, color = AppTheme.colors.textSecondary)
            TargetInput(item.targetRepsMax, stringResource(R.string.routine_reps_max), { v ->
                onEdit {
                    TargetEdits.repsMax(it, v)
                }
            }, Modifier.width(REPS_WIDTH))
        }
    }
}

@Composable
internal fun LoadRow(
    item: RoutineExerciseEntity,
    onEdit: Edit,
    divider: Boolean,
) {
    val label = stringResource(R.string.routine_load, stringResource(R.string.unit_kg))
    TargetRow(SetIcons.Load, label, divider) {
        TargetInput(item.targetLoadKg, label, { v ->
            onEdit {
                TargetEdits.load(it, v)
            }
        }, Modifier.width(VALUE_WIDTH), decimal = true)
    }
}

@Composable
internal fun RirRow(
    item: RoutineExerciseEntity,
    onEdit: Edit,
    divider: Boolean,
) {
    val label = stringResource(R.string.routine_rir)
    TargetRow(SetIcons.Rir, label, divider) {
        TargetInput(item.targetRir, label, { v -> onEdit { TargetEdits.rir(it, v) } }, Modifier.width(VALUE_WIDTH))
    }
}

@Composable
internal fun RpeRow(
    item: RoutineExerciseEntity,
    onEdit: Edit,
    divider: Boolean,
) {
    val label = stringResource(R.string.routine_rpe)
    TargetRow(SetIcons.Rpe, label, divider) {
        TargetInput(item.targetRpe, label, { v ->
            onEdit {
                TargetEdits.rpe(it, v)
            }
        }, Modifier.width(VALUE_WIDTH), decimal = true)
    }
}

@Composable
internal fun RestRow(
    item: RoutineExerciseEntity,
    onEdit: Edit,
    divider: Boolean,
) {
    val label = stringResource(R.string.routine_rest)
    TargetRow(AppIcons.Rest, label, divider) {
        TargetInput(item.restSeconds, label, { v -> onEdit { TargetEdits.rest(it, v) } }, Modifier.width(VALUE_WIDTH))
    }
}

@Composable
internal fun GroupRow(
    item: RoutineExerciseEntity,
    onEdit: Edit,
    divider: Boolean,
) {
    val label = stringResource(R.string.routine_group)
    TargetRow(AppIcons.Alternative, label, divider) {
        TargetLetter(item.groupId, label, { v -> onEdit { TargetEdits.group(it, v) } }, Modifier.width(VALUE_WIDTH))
    }
}

private val VALUE_WIDTH = 88.dp
private val REPS_WIDTH = 64.dp
