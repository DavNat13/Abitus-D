package com.abitusd.app.feature.train.ui.routines

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.database.planning.RoutineExerciseEntity
import com.abitusd.app.feature.workout.domain.Measure
import com.abitusd.app.feature.workout.domain.Measures
import com.abitusd.app.feature.workout.domain.SetPlan
import com.abitusd.app.feature.workout.ui.fields.setLine

/** One line for a folded exercise: "3 series, 30 s, 24 kg". */
@Composable
internal fun targetsSummary(
    item: RoutineExerciseEntity,
    profile: ExerciseProfile,
): String {
    val sets = SetPlan.expand(item)
    val count = pluralStringResource(R.plurals.volume_sets, sets.size, sets.size.toString())
    val first = SetPlan.summary(sets) ?: return count
    return "$count, " + setLine(first, Measures.of(item.measures, profile.metricType))
}
