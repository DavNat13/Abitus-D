package com.abitusd.app.feature.cardio.ui.summary

import android.content.Context
import com.abitusd.app.R
import com.abitusd.app.core.i18n.DistanceUnit
import com.abitusd.app.feature.cardio.ui.CardioFormat
import com.abitusd.app.feature.cardio.ui.CardioLabels
import kotlin.math.roundToLong

private const val SECONDS_PER_MIN = 60L
private const val SECONDS_PER_HOUR = 3600L

/** Duration for the share figures: "21 min 29 s", with hours when needed. */
fun durationText(
    context: Context,
    seconds: Long,
): String =
    if (seconds >= SECONDS_PER_HOUR) {
        context.getString(
            R.string.share_duration_hour,
            seconds / SECONDS_PER_HOUR,
            seconds % SECONDS_PER_HOUR / SECONDS_PER_MIN,
            seconds % SECONDS_PER_MIN,
        )
    } else {
        context.getString(R.string.share_duration_min, seconds / SECONDS_PER_MIN, seconds % SECONDS_PER_MIN)
    }

/** The three figures for a moment of the activity, in the user's units. */
fun liveFigures(
    context: Context,
    unit: DistanceUnit,
): LiveFigures {
    val unitLabel = context.getString(CardioLabels.unit(unit))
    val distanceLabel = context.getString(R.string.cardio_distance)
    val paceLabel = context.getString(R.string.cardio_pace_label)
    val timeLabel = context.getString(R.string.share_label_duration)
    return LiveFigures { meters, movingS, perKm ->
        listOf(
            distanceLabel to "${CardioFormat.distance(meters, unit)} $unitLabel",
            paceLabel to context.getString(R.string.share_pace_value, CardioFormat.pace(perKm, unit), unitLabel),
            timeLabel to durationText(context, movingS.roundToLong()),
        )
    }
}
