package com.abitusd.app.feature.train.ui.routines

import com.abitusd.app.core.database.planning.RoutineExerciseEntity

/** Pure mapping from field text to the targets of a planned exercise. */
internal object TargetEdits {
    const val MAX_LOAD = 2000.0
    const val MAX_RIR = 10
    const val MIN_RPE = 1.0
    const val MAX_RPE = 10.0
    const val MAX_REST = 3600
    const val MAX_SETS = 99

    fun sets(
        item: RoutineExerciseEntity,
        text: String,
    ) = item.copy(targetSets = text.toIntOrNull()?.coerceAtMost(MAX_SETS))

    fun repsMin(
        item: RoutineExerciseEntity,
        text: String,
    ) = item.copy(targetRepsMin = text.toIntOrNull())

    fun repsMax(
        item: RoutineExerciseEntity,
        text: String,
    ) = item.copy(targetRepsMax = text.toIntOrNull())

    fun load(
        item: RoutineExerciseEntity,
        text: String,
    ) = item.copy(targetLoadKg = text.toDoubleOrNull()?.coerceAtMost(MAX_LOAD))

    fun rpe(
        item: RoutineExerciseEntity,
        text: String,
    ) = item.copy(targetRpe = text.toDoubleOrNull()?.coerceIn(MIN_RPE, MAX_RPE))

    fun rir(
        item: RoutineExerciseEntity,
        text: String,
    ) = item.copy(targetRir = text.toIntOrNull()?.coerceAtMost(MAX_RIR))

    fun rest(
        item: RoutineExerciseEntity,
        text: String,
    ) = item.copy(restSeconds = text.toIntOrNull()?.coerceAtMost(MAX_REST))

    fun group(
        item: RoutineExerciseEntity,
        text: String,
    ) = item.copy(groupId = text)
}
