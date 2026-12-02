package com.abitusd.app.feature.cardio.ui.pool

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.InfoPill
import com.abitusd.app.core.i18n.ShortDistanceUnit
import com.abitusd.app.core.i18n.UnitConversion
import com.abitusd.app.feature.cardio.data.PoolState
import com.abitusd.app.feature.cardio.domain.PoolSwim
import com.abitusd.app.feature.cardio.ui.CardioFormat
import com.abitusd.app.feature.cardio.ui.CardioHero
import com.abitusd.app.feature.cardio.ui.Metric

/** Distance in m or yd as the main figure; time, lengths and pace per 100 below (rest excluded). */
@Composable
fun PoolHero(
    s: PoolState,
    now: Long,
    yards: Boolean,
) {
    val totals = PoolSwim.totals(s.laps, s.poolM)
    val unit = if (yards) ShortDistanceUnit.YD else ShortDistanceUnit.M
    val distance = Math.round(UnitConversion.shortDistanceFromMeters(totals.distanceM, unit)).toString()
    val unitLabel = stringResource(if (yards) R.string.swim_unit_yd else R.string.swim_unit_m)
    val elapsed = ((now - s.startedMs) / MS).coerceAtLeast(0)
    val pace = totals.pacePer100M?.let { CardioFormat.duration(Math.round(PoolSwim.pacePer100(it, yards))) } ?: "-"
    CardioHero(
        Metric(stringResource(R.string.cardio_distance), distance, unitLabel),
        listOf(
            Metric(stringResource(R.string.cardio_time), CardioFormat.duration(elapsed)),
            Metric(stringResource(R.string.swim_lengths), totals.laps.toString()),
            Metric(
                stringResource(R.string.swim_pace),
                pace,
                stringResource(if (yards) R.string.swim_per_100yd else R.string.swim_per_100m),
            ),
        ),
    ) {
        if (s.restSinceMs != null) InfoPill(stringResource(R.string.swim_resting), emphasized = true)
        s.laps.lastOrNull()?.let {
            InfoPill(stringResource(R.string.swim_last_length, CardioFormat.duration(Math.round(it.s))))
        }
    }
}

/** Current repetition of the swim set, meters left and the countdown to the next start. */
@Composable
fun SetCard(
    s: PoolState,
    now: Long,
) {
    val set = s.set ?: return
    val st = PoolSwim.setStatus(set, PoolSwim.totals(s.laps, s.poolM).distanceM, now - s.startedMs)
    com.abitusd.app.core.designsystem.component.SectionCard(
        stringResource(R.string.swim_set),
        icon = com.abitusd.app.core.designsystem.icon.AppIcons.Timer,
    ) {
        if (st.done) {
            InfoPill(stringResource(R.string.cardio_workout_done), emphasized = true)
            return@SectionCard
        }
        com.abitusd.app.feature.cardio.ui.summary.Line(
            stringResource(R.string.workout_step_number),
            stringResource(R.string.workout_step_of, st.rep, set.reps),
        )
        com.abitusd.app.feature.cardio.ui.summary.Line(
            stringResource(R.string.workout_left),
            stringResource(R.string.cardio_meters, st.leftM.toInt()),
        )
        com.abitusd.app.feature.cardio.ui.summary.Line(
            stringResource(R.string.swim_next_start),
            CardioFormat.duration(st.nextStartS),
        )
    }
}

private const val MS = 1000L
