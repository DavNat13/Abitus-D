package com.abitusd.app.feature.cardio.domain

import kotlin.math.pow

/**
 * Grade adjusted pace (11c): the flat pace with the same energy cost, from the energy cost of
 * running on slopes of Minetti, A. E. et al. (2002), Energy cost of walking and running at extreme
 * uphill and downhill slopes, J Appl Physiol 93(3), 1039-1046:
 * C(i) = 155.4 i^5 - 30.4 i^4 - 43.3 i^3 + 46.3 i^2 + 19.5 i + 3.6 (J/kg/m), i = rise / run,
 * fitted between -0.45 and +0.45. Computed on the 100 m profile samples, which carry altitude.
 */
object GradePace {
    private const val FLAT_COST = 3.6
    private const val MAX_GRADE = 0.45
    private const val METERS_PER_KM = 1000.0
    private val COEFFICIENTS = doubleArrayOf(155.4, -30.4, -43.3, 46.3, 19.5, FLAT_COST)

    fun cost(grade: Double): Double {
        val i = grade.coerceIn(-MAX_GRADE, MAX_GRADE)
        return COEFFICIENTS.foldIndexed(0.0) { k, acc, c -> acc + c * i.pow(COEFFICIENTS.size - 1 - k) }
    }

    /** Grade adjusted pace in s/km, or null without altitude in the profile. */
    fun paceSPerKm(profile: List<ProfilePoint>): Double? {
        var seconds = 0.0
        var flatMeters = 0.0
        profile.zipWithNext().forEach { (a, b) ->
            val dm = b.m - a.m
            val altA = a.a
            val altB = b.a
            if (dm > 0 && altA != null && altB != null) {
                seconds += b.s - a.s
                flatMeters += dm * cost((altB - altA) / dm) / FLAT_COST
            }
        }
        return if (flatMeters <= 0) null else seconds * METERS_PER_KM / flatMeters
    }

    /** Steps per minute of moving time. */
    fun cadence(
        steps: Int,
        movingS: Int,
    ): Int? =
        if (steps <= 0 ||
            movingS <= 0
        ) {
            null
        } else {
            Math.round(steps * SECONDS_PER_MINUTE / movingS.toDouble()).toInt()
        }

    private const val SECONDS_PER_MINUTE = 60.0
}
