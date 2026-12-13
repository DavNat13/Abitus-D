package com.abitusd.app.feature.train.ui.routines

import com.abitusd.app.core.database.planning.RoutineExerciseEntity

/** An edit of one planned exercise, applied by the editor. */
internal typealias Edit = ((RoutineExerciseEntity) -> RoutineExerciseEntity) -> Unit

/** What the catalog says of an exercise, to propose its measures and kind of weight. */
data class ExerciseProfile(
    val metricType: String? = null,
    val equipment: List<String> = emptyList(),
    val usesBodyweight: Boolean = false,
)
