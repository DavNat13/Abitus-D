package com.abitusd.app.feature.cardio.domain

/** Effort of a stretch compared with the activity's own average pace. */
enum class Band { FASTER, STEADY, SLOWER }

/** One stretch of the activity: distance range in m, moving seconds, pace s/km, elevation change m. */
data class Stretch(
    val startM: Double,
    val endM: Double,
    val seconds: Double,
    val paceSPerKm: Double,
    val climbM: Double?,
    val band: Band,
)

/**
 * Intensity by stretches (11g A1, A4, A7), like the per-lap bars of running apps, built from the
 * 100 m profile: stretches of 200 m under 3 km, 500 m under 10 km and 1 km beyond. Each stretch is
 * compared with the average pace (3 % either way is "steady"), so no heart rate is needed.
 */
object IntensityAnalysis {
    private const val SHORT_M = 3000.0
    private const val MEDIUM_M = 10_000.0
    private const val STEADY_SHARE = 0.03
    private const val METERS_PER_KM = 1000.0
    val LENGTHS_M = listOf(200.0, 500.0, 1000.0)

    fun stretchLength(totalM: Double): Double =
        when {
            totalM < SHORT_M -> LENGTHS_M[0]
            totalM < MEDIUM_M -> LENGTHS_M[1]
            else -> LENGTHS_M[2]
        }

    fun stretches(
        profile: List<ProfilePoint>,
        lengthM: Double = stretchLength(profile.lastOrNull()?.m ?: 0.0),
    ): List<Stretch> {
        val total = profile.lastOrNull()?.m ?: return emptyList()
        val marks = generateSequence(0.0) { it + lengthM }.takeWhile { it < total }.toList() + total
        val raw =
            marks.zipWithNext().mapNotNull { (a, b) ->
                val s = at(profile, b).s - at(profile, a).s
                if (b - a < 1 || s <= 0) {
                    null
                } else {
                    val altA = at(profile, a).a
                    val altB = at(profile, b).a
                    Triple(a to b, s, if (altA != null && altB != null) altB - altA else null)
                }
            }
        val mean =
            raw.sumOf { it.second } * METERS_PER_KM / raw.sumOf { it.first.second - it.first.first }.coerceAtLeast(1.0)
        return raw.map { (range, s, climb) ->
            val pace = s * METERS_PER_KM / (range.second - range.first)
            val band =
                when {
                    pace < mean * (1 - STEADY_SHARE) -> Band.FASTER
                    pace > mean * (1 + STEADY_SHARE) -> Band.SLOWER
                    else -> Band.STEADY
                }
            Stretch(range.first, range.second, s, pace, climb, band)
        }
    }

    /** Share of moving time in each band, in 0..1. */
    fun timeShare(stretches: List<Stretch>): Map<Band, Double> {
        val total = stretches.sumOf { it.seconds }.takeIf { it > 0 } ?: return emptyMap()
        return Band.entries.associateWith { b -> stretches.filter { it.band == b }.sumOf { it.seconds } / total }
    }

    /** Profile value at a distance: time and altitude interpolated between samples. */
    fun at(
        profile: List<ProfilePoint>,
        m: Double,
    ): ProfilePoint {
        val i = profile.indexOfFirst { it.m >= m }
        if (i <= 0) return if (i == 0) profile[0] else profile.last()
        val a = profile[i - 1]
        val b = profile[i]
        val f = (m - a.m) / (b.m - a.m)
        val alt = if (a.a != null && b.a != null) a.a + (b.a - a.a) * f else null
        return ProfilePoint(m, a.s + (b.s - a.s) * f, alt)
    }
}
