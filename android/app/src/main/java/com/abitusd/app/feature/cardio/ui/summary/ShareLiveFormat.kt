package com.abitusd.app.feature.cardio.ui.summary

import android.content.Context
import com.abitusd.app.R
import com.abitusd.app.core.i18n.DistanceUnit
import com.abitusd.app.feature.cardio.ui.CardioFormat
import com.abitusd.app.feature.cardio.ui.CardioLabels
import kotlin.math.roundToLong

/** The figures for one moment of the activity, in the user's units: distance, pace (when known) and moving time. */
fun liveFigures(
    context: Context,
    unit: DistanceUnit,
): LiveFigures {
    val unitLabel = context.getString(CardioLabels.unit(unit))
    val paceUnit = context.getString(CardioLabels.paceUnit(unit))
    val distanceLabel = context.getString(R.string.cardio_distance)
    val paceLabel = context.getString(R.string.cardio_pace_label)
    val timeLabel = context.getString(R.string.share_label_duration)
    return LiveFigures { meters, movingS, perKm ->
        buildList {
            add(ShareFigure(distanceLabel, CardioFormat.distance(meters, unit), unitLabel))
            if (perKm != null) add(ShareFigure(paceLabel, CardioFormat.pace(perKm, unit), paceUnit))
            add(ShareFigure(timeLabel, CardioFormat.duration(movingS.roundToLong())))
        }
    }
}
