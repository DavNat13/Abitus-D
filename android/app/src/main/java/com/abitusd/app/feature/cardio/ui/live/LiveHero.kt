package com.abitusd.app.feature.cardio.ui.live

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.InfoPill
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.i18n.DistanceUnit
import com.abitusd.app.feature.cardio.data.CardioLive
import com.abitusd.app.feature.cardio.domain.CardioActivity
import com.abitusd.app.feature.cardio.domain.TrackMetrics
import com.abitusd.app.feature.cardio.ui.CardioFormat
import com.abitusd.app.feature.cardio.ui.CardioHero
import com.abitusd.app.feature.cardio.ui.CardioLabels
import com.abitusd.app.feature.cardio.ui.Metric
import com.abitusd.app.feature.cardio.ui.speedUnit

/** Distance as the main figure; time and pace (or speed when riding) below it. */
@Composable
fun LiveHero(
    live: CardioLive,
    elapsedS: Long,
    activity: CardioActivity,
    unit: DistanceUnit,
    paused: Boolean,
) {
    val s = live.stats
    val pace = stringResource(CardioLabels.paceUnit(unit))
    val avg = TrackMetrics.paceSPerKm(s.distanceM, s.movingS)
    val time = Metric(stringResource(R.string.cardio_time), CardioFormat.duration(elapsedS))
    val rest =
        if (activity == CardioActivity.RIDE) {
            listOf(
                time,
                Metric(
                    stringResource(R.string.cardio_avg_speed),
                    CardioFormat.speed(s.distanceM, s.movingS, unit),
                    stringResource(speedUnit(unit)),
                ),
                Metric(stringResource(R.string.cardio_moving_time), CardioFormat.duration(s.movingS.toLong())),
            )
        } else {
            listOf(
                time,
                Metric(stringResource(R.string.cardio_pace_now), CardioFormat.pace(s.paceSPerKm, unit), pace),
                Metric(stringResource(R.string.cardio_pace_avg), CardioFormat.pace(avg, unit), pace),
            )
        }
    val main =
        Metric(
            stringResource(R.string.cardio_distance),
            CardioFormat.distance(s.distanceM, unit),
            stringResource(CardioLabels.unit(unit)),
        )
    CardioHero(main, rest) {
        if (paused || s.autoPaused) {
            Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                if (paused) InfoPill(stringResource(R.string.cardio_paused), emphasized = true)
                if (s.autoPaused) InfoPill(stringResource(R.string.cardio_auto_paused), emphasized = true)
            }
        }
    }
}
