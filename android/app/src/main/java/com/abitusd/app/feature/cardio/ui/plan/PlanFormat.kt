package com.abitusd.app.feature.cardio.ui.plan

import android.content.Context
import com.abitusd.app.R
import com.abitusd.app.core.i18n.DistanceUnit
import com.abitusd.app.core.i18n.UnitConversion
import com.abitusd.app.feature.cardio.domain.plan.PlanSpec
import com.abitusd.app.feature.cardio.ui.CardioFormat
import com.abitusd.app.feature.cardio.ui.CardioLabels
import java.util.Locale
import kotlin.math.roundToInt

/** Approximate figures of a plan: one decimal of distance, rounded minutes and paces. */
object PlanFormat {
    private const val MINUTE = 60

    fun goal(
        context: Context,
        distance: Int,
    ): String =
        when (distance) {
            21 -> context.getString(R.string.plan_half)
            42 -> context.getString(R.string.plan_marathon)
            else -> context.getString(R.string.plan_km, distance)
        }

    fun goals(context: Context) = PlanSpec.DISTANCES.map { goal(context, it) }

    fun distance(
        context: Context,
        meters: Double,
        unit: DistanceUnit,
    ): String =
        context.getString(
            R.string.cardio_value_unit,
            String.format(Locale.getDefault(), "%.1f", UnitConversion.distanceFromMeters(meters, unit)),
            context.getString(CardioLabels.unit(unit)),
        )

    /** "35 min" or "2 h 05 min". */
    fun time(
        context: Context,
        seconds: Double,
    ): String {
        val minutes = (seconds / MINUTE).roundToInt()
        return if (minutes < MINUTE) {
            context.getString(R.string.plan_minutes, minutes)
        } else {
            context.getString(R.string.plan_hours, minutes / MINUTE, minutes % MINUTE)
        }
    }

    fun pace(
        context: Context,
        secondsPerKm: Int,
        unit: DistanceUnit,
    ): String {
        val value = secondsPerKm / UnitConversion.distanceFromMeters(1000.0, unit)
        return context.getString(
            R.string.cardio_value_unit,
            CardioFormat.duration(value.roundToInt().toLong()),
            context.getString(CardioLabels.paceUnit(unit)),
        )
    }
}
