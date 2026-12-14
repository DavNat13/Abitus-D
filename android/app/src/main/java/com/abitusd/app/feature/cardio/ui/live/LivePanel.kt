package com.abitusd.app.feature.cardio.ui.live

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.i18n.DistanceUnit
import com.abitusd.app.feature.cardio.data.CardioLive
import com.abitusd.app.feature.cardio.domain.CardioActivity
import com.abitusd.app.feature.cardio.domain.TrackMetrics
import com.abitusd.app.feature.cardio.ui.CardioFormat
import com.abitusd.app.feature.cardio.ui.CardioLabels
import com.abitusd.app.feature.cardio.ui.Metric
import com.abitusd.app.feature.cardio.ui.speedUnit

private const val NO_VALUE = "--"

/** Data under the map: six figures: distance, time, pace (speed when riding), climb and altitude. */
@Composable
fun LivePanel(
    live: CardioLive,
    elapsedS: Long,
    activity: CardioActivity,
    unit: DistanceUnit,
) {
    val s = live.stats
    val pace = stringResource(CardioLabels.paceUnit(unit))
    val avg = TrackMetrics.paceSPerKm(s.distanceM, s.movingS)
    val time = Metric(stringResource(R.string.cardio_time), CardioFormat.duration(elapsedS))
    val speed =
        if (activity == CardioActivity.RIDE) {
            listOf(
                Metric(
                    stringResource(R.string.cardio_avg_speed),
                    CardioFormat.speed(s.distanceM, s.movingS, unit),
                    stringResource(speedUnit(unit)),
                ),
                Metric(stringResource(R.string.cardio_moving_time), CardioFormat.duration(s.movingS.toLong())),
            )
        } else {
            listOf(
                Metric(stringResource(R.string.cardio_pace_now), CardioFormat.pace(s.paceSPerKm, unit), pace),
                Metric(stringResource(R.string.cardio_pace_avg), CardioFormat.pace(avg, unit), pace),
            )
        }
    val meters = stringResource(R.string.unit_meters_short)
    val terrain =
        listOf(
            Metric(stringResource(R.string.live_gain), s.gainM?.let { "%.0f".format(it) } ?: NO_VALUE, meters),
            Metric(stringResource(R.string.live_altitude), s.altitudeM?.let { "%.0f".format(it) } ?: NO_VALUE, meters),
        )
    val distance =
        Metric(
            stringResource(R.string.cardio_distance),
            CardioFormat.distance(s.distanceM, unit),
            stringResource(CardioLabels.unit(unit)),
        )
    MetricGrid(listOf(distance, time) + speed + terrain)
}
