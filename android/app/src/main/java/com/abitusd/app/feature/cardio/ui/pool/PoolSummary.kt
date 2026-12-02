package com.abitusd.app.feature.cardio.ui.pool

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.database.cardio.CardioTrackEntity
import com.abitusd.app.core.designsystem.component.InfoPill
import com.abitusd.app.core.designsystem.component.SectionCard
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.core.i18n.ShortDistanceUnit
import com.abitusd.app.core.i18n.UnitConversion
import com.abitusd.app.feature.cardio.domain.PoolSwim
import com.abitusd.app.feature.cardio.ui.CardioFormat
import com.abitusd.app.feature.cardio.ui.CardioHero
import com.abitusd.app.feature.cardio.ui.Metric
import com.abitusd.app.feature.cardio.ui.summary.BarTableHeader
import com.abitusd.app.feature.cardio.ui.summary.BarTableRow

private const val MIN_BAR = 0.15f

/** Summary of a pool swim: distance, swim time, lengths and pace per 100, then one row per length. */
@Composable
fun PoolSummary(
    t: CardioTrackEntity,
    yards: Boolean,
) {
    val laps = PoolSwim.decode(t.swimLaps)
    val pool = t.poolLengthM ?: return
    val totals = PoolSwim.totals(laps, pool)
    val unit = if (yards) ShortDistanceUnit.YD else ShortDistanceUnit.M
    val unitLabel = stringResource(if (yards) R.string.swim_unit_yd else R.string.swim_unit_m)
    val per100 = stringResource(if (yards) R.string.swim_per_100yd else R.string.swim_per_100m)
    CardioHero(
        Metric(
            stringResource(R.string.cardio_distance),
            Math.round(UnitConversion.shortDistanceFromMeters(totals.distanceM, unit)).toString(),
            unitLabel,
        ),
        listOf(
            Metric(stringResource(R.string.swim_swim_time), CardioFormat.duration(totals.swimS.toLong())),
            Metric(stringResource(R.string.swim_lengths), totals.laps.toString()),
            Metric(
                stringResource(R.string.swim_pace),
                totals.pacePer100M?.let { CardioFormat.duration(Math.round(PoolSwim.pacePer100(it, yards))) } ?: "-",
                per100,
            ),
        ),
    ) {
        InfoPill(
            stringResource(
                R.string.swim_pool_of,
                Math.round(UnitConversion.shortDistanceFromMeters(pool, unit)).toInt(),
                unitLabel,
            ),
        )
        t.equipment
            .split(',')
            .filter { it.isNotBlank() }
            .forEach { InfoPill(stringResource(equipmentLabel(it))) }
    }
    if (laps.isEmpty()) return
    val fastest = laps.minOf { it.s }
    SectionCard(stringResource(R.string.swim_lengths), icon = AppIcons.Lap) {
        BarTableHeader("#", stringResource(R.string.cardio_time), stringResource(R.string.swim_stroke))
        laps.forEachIndexed { i, lap ->
            val time = CardioFormat.duration(Math.round(lap.s))
            val stroke = stringResource(strokeShort(lap.k))
            BarTableRow(
                (i + 1).toString(),
                time,
                (fastest / lap.s).toFloat().coerceAtLeast(MIN_BAR),
                if (lap.s == fastest) AppTheme.colors.cardio else AppTheme.colors.primary,
                stroke,
                stringResource(R.string.swim_length_description, i + 1, time, stringResource(strokeLabel(lap.k))),
            )
        }
    }
}

private fun strokeShort(key: String): Int =
    when (key) {
        "backstroke" -> R.string.swim_backstroke_short
        "breaststroke" -> R.string.swim_breaststroke_short
        "butterfly" -> R.string.swim_butterfly_short
        "individual_medley" -> R.string.swim_medley_short
        else -> R.string.swim_freestyle_short
    }
