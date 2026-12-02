package com.abitusd.app.feature.cardio.ui

import androidx.annotation.StringRes
import com.abitusd.app.R
import com.abitusd.app.core.i18n.DistanceUnit
import com.abitusd.app.core.i18n.UnitConversion
import com.abitusd.app.feature.cardio.domain.CardioActivity
import java.util.Locale

/** Labels and number formats of cardio; values arrive in m and s and are converted here only. */
object CardioLabels {
    @StringRes
    fun name(activity: CardioActivity): Int =
        when (activity) {
            CardioActivity.RUN -> R.string.cardio_run
            CardioActivity.WALK -> R.string.cardio_walk
            CardioActivity.HIKE -> R.string.cardio_hike
            CardioActivity.RIDE -> R.string.cardio_ride
            CardioActivity.ROW -> R.string.cardio_row
            CardioActivity.SWIM -> R.string.cardio_swim_open
            CardioActivity.FREE -> R.string.cardio_free
            CardioActivity.MATCH -> R.string.cardio_match
        }

    @StringRes
    fun unit(unit: DistanceUnit): Int =
        if (unit ==
            DistanceUnit.KM
        ) {
            R.string.cardio_unit_km
        } else {
            R.string.cardio_unit_mi
        }

    @StringRes
    fun paceUnit(unit: DistanceUnit): Int =
        if (unit ==
            DistanceUnit.KM
        ) {
            R.string.cardio_pace_km
        } else {
            R.string.cardio_pace_mi
        }
}

/** km/h or mph label. */
@StringRes
fun speedUnit(unit: DistanceUnit): Int =
    if (unit ==
        DistanceUnit.KM
    ) {
        R.string.cardio_speed_km
    } else {
        R.string.cardio_speed_mi
    }

object CardioFormat {
    const val KM_1 = 1000.0
    const val KM_5 = 5000.0
    const val KM_10 = 10_000.0
    private const val SECONDS_PER_MINUTE = 60
    private const val SECONDS_PER_HOUR = 3600

    /** Distance with two decimals in km or miles. */
    fun distance(
        meters: Double,
        unit: DistanceUnit,
    ): String = String.format(Locale.getDefault(), "%.2f", UnitConversion.distanceFromMeters(meters, unit))

    /** Duration as h:mm:ss or m:ss. */
    fun duration(seconds: Long): String {
        val h = seconds / SECONDS_PER_HOUR
        val m = seconds % SECONDS_PER_HOUR / SECONDS_PER_MINUTE
        val s = seconds % SECONDS_PER_MINUTE
        return if (h > 0) {
            String.format(Locale.ROOT, "%d:%02d:%02d", h, m, s)
        } else {
            String.format(Locale.ROOT, "%d:%02d", m, s)
        }
    }

    /** Pace as m:ss per km or per mile, or a dash when unknown. */
    fun pace(
        secondsPerKm: Double?,
        unit: DistanceUnit,
    ): String = secondsPerKm?.let { duration(Math.round(UnitConversion.paceFromSecondsPerKm(it, unit))) } ?: "-"

    /** Speed in km/h or mph for cycling. */
    fun speed(
        meters: Double,
        seconds: Double,
        unit: DistanceUnit,
    ): String {
        val perHour =
            if (seconds <=
                0
            ) {
                0.0
            } else {
                UnitConversion.distanceFromMeters(meters, unit) * SECONDS_PER_HOUR / seconds
            }
        return String.format(Locale.getDefault(), "%.1f", perHour)
    }
}
