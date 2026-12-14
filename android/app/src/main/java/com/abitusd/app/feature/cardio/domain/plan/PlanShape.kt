package com.abitusd.app.feature.cardio.domain.plan

import kotlin.math.floor
import kotlin.math.min

/** How far and how long a plan goes for each goal. Own criteria, PENDIENTE de revisión humana. */
internal object PlanShape {
    /** Goal code to the longest run of the plan in km: finishing, improving. */
    private val PEAK =
        mapOf(
            1 to (3.0 to 4.0),
            2 to (4.0 to 5.0),
            3 to (5.0 to 6.0),
            5 to (7.0 to 9.0),
            6 to (8.0 to 10.0),
            7 to (9.0 to 11.0),
            8 to (10.0 to 12.0),
            10 to (11.0 to 14.0),
            12 to (13.0 to 16.0),
            15 to (16.0 to 19.0),
            18 to (18.0 to 21.0),
            21 to (19.0 to 22.0),
            42 to (32.0 to 32.0),
        )

    /** Longest run in km, in half kilometres, never longer on the feet than the goal calls for. */
    fun peak(
        spec: PlanSpec,
        longPace: Int,
    ): Double {
        val table = PEAK.getValue(spec.distance)
        val km = if (spec.improve) table.second else table.first
        return floor(min(km, maxSeconds(spec.distance) / longPace) * 2) / 2
    }

    /** Ninety minutes up to 10 km, then growing to three hours for the marathon. */
    fun maxSeconds(distance: Int): Double =
        when {
            distance <= 10 -> 90 * 60.0
            distance <= 18 -> 135 * 60.0
            distance <= 21 -> 150 * 60.0
            else -> 180 * 60.0
        }

    fun minWeeks(distance: Int) =
        when {
            distance <= 3 -> 4
            distance <= 8 -> 6
            distance <= 12 -> 8
            distance <= 18 -> 10
            distance <= 21 -> 12
            else -> 16
        }

    /** Long run of each week between the peak and the race week, as a share of the peak. */
    fun taper(distance: Int): List<Double> =
        when {
            distance <= 10 -> emptyList()
            distance <= 21 -> listOf(0.6)
            else -> listOf(0.65, 0.5)
        }
}
