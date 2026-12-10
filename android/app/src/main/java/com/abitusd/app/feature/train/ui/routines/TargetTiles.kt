package com.abitusd.app.feature.train.ui.routines

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.abitusd.app.R
import com.abitusd.app.core.database.planning.RoutineExerciseEntity
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.icon.RoutineIcons
import com.abitusd.app.core.designsystem.icon.SetIcons

internal typealias Edit = ((RoutineExerciseEntity) -> RoutineExerciseEntity) -> Unit

/** One row per target. Every value field has the same width, so the right edges line up. */
@Composable
internal fun SetsRow(
    item: RoutineExerciseEntity,
    onEdit: Edit,
) {
    val label = stringResource(R.string.routine_sets)
    TargetRow(AppIcons.Steps, label) {
        TargetInput(
            item.targetSets,
            label,
            { v -> onEdit { TargetEdits.sets(it, v) } },
            Modifier.width(VALUE_WIDTH),
        )
    }
}

@Composable
internal fun RepsRow(
    item: RoutineExerciseEntity,
    onEdit: Edit,
) {
    val label = stringResource(R.string.routine_reps)
    TargetRow(SetIcons.Reps, label) {
        TargetInput(
            item.targetRepsMin,
            label,
            { v -> onEdit { TargetEdits.repsSingle(it, v) } },
            Modifier.width(VALUE_WIDTH),
        )
    }
}

@Composable
internal fun LoadRow(
    item: RoutineExerciseEntity,
    onEdit: Edit,
) {
    val label = stringResource(R.string.routine_load, stringResource(R.string.unit_kg))
    TargetRow(SetIcons.Load, label) {
        TargetInput(
            item.targetLoadKg,
            label,
            { v -> onEdit { TargetEdits.load(it, v) } },
            Modifier.width(VALUE_WIDTH),
            decimal = true,
        )
    }
}

@Composable
internal fun RirRow(
    item: RoutineExerciseEntity,
    onEdit: Edit,
) {
    val label = stringResource(R.string.routine_rir)
    TargetRow(RoutineIcons.Rir, label) {
        TargetInput(
            item.targetRir,
            label,
            { v -> onEdit { TargetEdits.rir(it, v) } },
            Modifier.width(VALUE_WIDTH),
        )
    }
}

@Composable
internal fun RpeRow(
    item: RoutineExerciseEntity,
    onEdit: Edit,
) {
    val label = stringResource(R.string.routine_rpe)
    TargetRow(RoutineIcons.Rpe, label) {
        TargetInput(
            item.targetRpe,
            label,
            { v -> onEdit { TargetEdits.rpe(it, v) } },
            Modifier.width(VALUE_WIDTH),
            decimal = true,
        )
    }
}

@Composable
internal fun RestRow(
    item: RoutineExerciseEntity,
    onEdit: Edit,
) {
    val label = stringResource(R.string.routine_rest)
    TargetRow(RoutineIcons.Rest, label) {
        TargetInput(
            item.restSeconds,
            label,
            { v -> onEdit { TargetEdits.rest(it, v) } },
            Modifier.width(VALUE_WIDTH),
        )
    }
}

@Composable
internal fun GroupRow(
    item: RoutineExerciseEntity,
    onEdit: Edit,
) {
    val label = stringResource(R.string.routine_group)
    TargetRow(RoutineIcons.Group, label) {
        TargetLetter(item.groupId, label, { v -> onEdit { TargetEdits.group(it, v) } }, Modifier.width(VALUE_WIDTH))
    }
}

private val VALUE_WIDTH = 96.dp
