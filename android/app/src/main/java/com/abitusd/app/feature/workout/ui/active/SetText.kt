package com.abitusd.app.feature.workout.ui.active

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.database.session.SetEntity
import com.abitusd.app.core.database.session.SetType
import com.abitusd.app.feature.workout.domain.ExerciseTarget
import com.abitusd.app.feature.workout.domain.Measure
import com.abitusd.app.feature.workout.domain.SetValues
import com.abitusd.app.feature.workout.ui.fields.setLine
import com.abitusd.app.feature.workout.domain.TargetStrings
import com.abitusd.app.feature.workout.domain.TargetText

/** "80 kg x 8", "+30 kg x 8", "12 reps" or "45 s" depending on what the set holds. */
@Composable
fun setValue(set: SetEntity): String {
    val load = set.loadKg?.takeIf { it > 0.0 }
    val added = set.addedLoadKg?.takeIf { it > 0.0 }
    val reps = set.reps
    val seconds = set.durationS
    val extra =
        listOf(set.distanceM, set.heightM, set.calories, set.speedMps, set.paceSPerKm, set.inclinePct).any { it != null }
    val assisted = (set.addedLoadKg ?: 0.0) < 0.0
    if (extra || assisted || (load != null && reps == null)) {
        val values = SetValues.of(set)
        return setLine(values, SetValues.present(set) - Measure.RPE - Measure.RIR, assisted)
    }
    return when {
        load != null && reps != null -> stringResource(R.string.workout_set_value, formatKg(load), reps)
        added != null && reps != null -> stringResource(R.string.card_added_value, formatKg(added), reps)
        reps != null -> stringResource(R.string.workout_set_reps, reps)
        seconds != null -> stringResource(R.string.workout_set_time, seconds)
        else -> ""
    }
}

/** The value plus its effort: "80 kg x 8, RPE 8". */
@Composable
internal fun setSummary(set: SetEntity): String =
    listOfNotNull(
        setValue(set).takeIf { it.isNotBlank() },
        set.rpe?.let { stringResource(R.string.card_rpe_value, formatKg(it)) },
        set.rir?.let { stringResource(R.string.card_rir_value, it) },
    ).joinToString(", ")

/** "A levantar hoy: 30 kg en lastre x 8-12 reps, RPE 8", or null without a target. */
@Composable
internal fun targetText(target: ExerciseTarget): String? {
    val strings =
        TargetStrings(
            today = stringResource(R.string.target_today),
            load = stringResource(R.string.target_load),
            addedLoad = stringResource(R.string.target_added_load),
            reps = stringResource(R.string.target_reps),
            repsRange = stringResource(R.string.target_reps_range),
            seconds = stringResource(R.string.target_seconds),
            rpe = stringResource(R.string.target_rpe),
            rir = stringResource(R.string.target_rir),
            times = stringResource(R.string.target_times),
            separator = stringResource(R.string.target_separator),
        )
    return TargetText.format(target, strings, ::formatKg)
}

fun formatKg(value: Double): String =
    if (value % 1.0 == 0.0) {
        value.toLong().toString()
    } else {
        "%.2f".format(value).trimEnd('0').trimEnd('.', ',')
    }

fun typeLabel(type: String) =
    when (type) {
        SetType.WARMUP -> R.string.set_type_warmup
        SetType.DROP -> R.string.set_type_drop
        SetType.AMRAP -> R.string.set_type_amrap
        SetType.FAILURE -> R.string.set_type_failure
        SetType.REST_PAUSE -> R.string.set_type_rest_pause
        SetType.CLUSTER -> R.string.set_type_cluster
        SetType.NEGATIVE -> R.string.set_type_negative
        SetType.ISOMETRIC -> R.string.set_type_isometric
        else -> R.string.set_type_normal
    }
