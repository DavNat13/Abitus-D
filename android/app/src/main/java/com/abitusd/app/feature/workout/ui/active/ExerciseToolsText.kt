package com.abitusd.app.feature.workout.ui.active

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.feature.workout.domain.WarmupOutcome

/** What pressing Warm-up did, said out loud: sets added, already there or a load is missing. */
@Composable
internal fun warmupMessages(): (WarmupOutcome) -> String {
    val res = LocalContext.current.resources
    val needsLoad = stringResource(R.string.warmup_needs_load)
    val exists = stringResource(R.string.warmup_exists)
    return { outcome ->
        when (outcome) {
            is WarmupOutcome.Add -> res.getQuantityString(R.plurals.warmup_added, outcome.plan.size, outcome.plan.size)
            WarmupOutcome.NeedsLoad -> needsLoad
            WarmupOutcome.AlreadyThere -> exists
        }
    }
}

/** Discomfort zones offered in the exercise tools. */
internal val ZONES =
    listOf(
        "neck" to R.string.zone_neck,
        "shoulder_left" to R.string.zone_shoulder_left,
        "shoulder_right" to R.string.zone_shoulder_right,
        "elbow" to R.string.zone_elbow,
        "wrist" to R.string.zone_wrist,
        "lower_back" to R.string.zone_lower_back,
        "hip" to R.string.zone_hip,
        "knee" to R.string.zone_knee,
        "ankle" to R.string.zone_ankle,
    )
