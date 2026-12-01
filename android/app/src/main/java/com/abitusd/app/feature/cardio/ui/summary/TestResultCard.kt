package com.abitusd.app.feature.cardio.ui.summary

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.database.cardio.CardioTrackEntity
import com.abitusd.app.core.designsystem.component.SectionCard
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.feature.cardio.domain.FieldTest
import com.abitusd.app.feature.cardio.domain.RacePredictor
import com.abitusd.app.feature.cardio.ui.CardioFormat

/** Result of a field test: Cooper distance and estimated VO2max (Cooper 1968), or the 5 km time. */
@Composable
fun TestResultCard(
    result: String?,
    t: CardioTrackEntity,
) {
    val test = FieldTest.ofResult(result) ?: return
    SectionCard(stringResource(test.label), icon = AppIcons.Timer) {
        when (test) {
            FieldTest.COOPER -> {
                Line(
                    stringResource(R.string.cardio_distance),
                    stringResource(R.string.cardio_meters, t.distanceM.toInt()),
                )
                RacePredictor.cooperVo2(t.distanceM)?.let {
                    Line(stringResource(R.string.cardio_vo2max), stringResource(R.string.cardio_vo2_value, it))
                }
                Line(stringResource(R.string.cardio_source), stringResource(R.string.cardio_cooper_source))
            }

            FieldTest.FIVE_K -> {
                Line(stringResource(R.string.cardio_time), CardioFormat.duration(t.movingDurationS.toLong()))
            }
        }
    }
}
