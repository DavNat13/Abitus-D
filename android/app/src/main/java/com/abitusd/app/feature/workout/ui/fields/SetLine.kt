package com.abitusd.app.feature.workout.ui.fields

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.feature.workout.domain.Measure
import com.abitusd.app.feature.workout.domain.PlannedSet
import com.abitusd.app.feature.workout.domain.SetField
import com.abitusd.app.feature.workout.domain.SetFieldText

/** The values of one set, only of the chosen measures. */
@Composable
fun setLine(
    set: PlannedSet,
    measures: Set<Measure>,
    assisted: Boolean = false,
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
                SetField.LOAD ->
                    stringResource(if (assisted) R.string.unit_kg_assisted else R.string.unit_kg_value, value)
                else -> "${stringResource(fieldLabel(field))} $value"
            }
    }
    return parts.joinToString(", ").ifEmpty { stringResource(R.string.plan_set_empty) }
}
