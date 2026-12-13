package com.abitusd.app.feature.train.ui.routines

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.database.planning.RoutineExerciseEntity
import com.abitusd.app.feature.workout.domain.Measure
import com.abitusd.app.feature.workout.domain.Measures
import com.abitusd.app.feature.workout.domain.PlannedSet
import com.abitusd.app.feature.workout.domain.SetField
import com.abitusd.app.feature.workout.domain.SetFieldText
import com.abitusd.app.feature.workout.domain.SetPlan
import com.abitusd.app.feature.workout.ui.fields.fieldLabel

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

/** The values of one set, only of the chosen measures. */
@Composable
internal fun setLine(
    set: PlannedSet,
    measures: Set<Measure>,
): String {
    val parts = mutableListOf<String>()
    for (field in SetFieldText.fields(measures)) {
        val value = SetFieldText.read(set, field)
        if (value.isEmpty() || field == SetField.REPS_MAX) continue
        parts +=
            when (field) {
                SetField.REPS_MIN -> {
                    val top = SetFieldText.read(set, SetField.REPS_MAX)
                    stringResource(R.string.unit_reps, if (top.isEmpty()) value else "$value-$top")
                }
                SetField.DURATION -> stringResource(R.string.unit_s, value)
                SetField.DISTANCE -> stringResource(R.string.unit_m, value)
                SetField.LOAD -> stringResource(R.string.unit_kg_value, value)
                else -> "${stringResource(fieldLabel(field))} $value"
            }
    }
    return parts.joinToString(", ").ifEmpty { stringResource(R.string.plan_set_empty) }
}
