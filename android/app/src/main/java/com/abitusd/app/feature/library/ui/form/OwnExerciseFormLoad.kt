package com.abitusd.app.feature.library.ui.form

import com.abitusd.app.feature.library.data.OwnExerciseRows

/** The form state filled with a saved own exercise. */
internal fun OwnExerciseFormState.loaded(rows: OwnExerciseRows): OwnExerciseFormState =
    copy(
        name = rows.text.name,
        notes = rows.text.summary,
        disciplineId = rows.exercise.disciplineId,
        metricType = rows.exercise.metricType,
        movementPattern = rows.exercise.movementPattern,
        difficulty = rows.exercise.difficulty,
        primary =
            rows.muscles
                .filter { it.role == "primary" }
                .map { it.muscleGroupId }
                .toSet(),
        secondary =
            rows.muscles
                .filter { it.role == "secondary" }
                .map { it.muscleGroupId }
                .toSet(),
        equipment = rows.equipment.map { it.equipmentId }.toSet(),
    )
