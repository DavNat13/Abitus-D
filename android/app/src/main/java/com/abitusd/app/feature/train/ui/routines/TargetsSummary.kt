package com.abitusd.app.feature.train.ui.routines

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.database.planning.RoutineExerciseEntity

/** One line for a folded exercise: "3 sets, 6-10 reps, 80 kg, 150 s rest" (redesign 19c). */
@Composable
internal fun targetsSummary(item: RoutineExerciseEntity): String {
    val reps =
        listOfNotNull(item.targetRepsMin, item.targetRepsMax).distinct().joinToString("-").takeIf { it.isNotEmpty() }
    val parts =
        listOfNotNull(
            item.targetSets?.let { pluralStringResource(R.plurals.volume_sets, it, it.toString()) },
            reps?.let { stringResource(R.string.routine_sum_reps, it) },
            item.targetLoadKg?.let { stringResource(R.string.routine_sum_load, formatLoad(it)) },
            item.restSeconds?.let { stringResource(R.string.routine_sum_rest, it) },
        )
    return parts.joinToString(", ").ifEmpty { stringResource(R.string.routine_sum_empty) }
}

private fun formatLoad(kg: Double): String = if (kg % 1.0 == 0.0) kg.toLong().toString() else kg.toString()
