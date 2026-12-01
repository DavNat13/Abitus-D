package com.abitusd.app.feature.cardio.domain

import kotlinx.serialization.Serializable
import kotlin.math.max

/** One sample of the activity profile: meters, moving seconds and altitude (m) when known. */
@Serializable
data class ProfilePoint(
    val m: Double,
    val s: Double,
    val a: Double? = null,
)

/**
 * Compact series kept after the raw fixes are deleted, for the pace and elevation charts:
 * one sample every 100 m, or fewer on long activities (at most [MAX_SAMPLES]).
 */
object ActivityProfile {
    const val MAX_SAMPLES = 200
    private const val STEP_M = 100.0
    private const val MIN_SEGMENT_M = 50.0
    private const val TENTHS = 10.0
    private const val METERS_PER_KM = 1000.0

    fun build(
        points: List<GeoPoint>,
        progress: List<Progress>,
    ): List<ProfilePoint> {
        val total = progress.lastOrNull()?.distanceM ?: 0.0
        if (total <= 0) return emptyList()
        val step = max(STEP_M, total / MAX_SAMPLES)
        val out = mutableListOf(ProfilePoint(0.0, 0.0, points.firstOrNull()?.altitudeM?.let(::round)))
        var next = step
        progress.forEachIndexed { i, p ->
            while (p.distanceM >= next) {
                out +=
                    ProfilePoint(
                        round(next),
                        round(SplitsAndEfforts.timeAt(progress, next)),
                        points[i].altitudeM?.let(::round),
                    )
                next += step
            }
        }
        if (total - out.last().m >
            1
        ) {
            out += ProfilePoint(round(total), round(progress.last().movingS), points.last().altitudeM?.let(::round))
        }
        return out
    }

    /** Pace in s/km between consecutive samples, placed at the end of each segment. */
    fun pace(profile: List<ProfilePoint>): List<Pair<Double, Double>> =
        profile.zipWithNext().mapNotNull { (a, b) ->
            val dm = b.m - a.m
            if (dm < MIN_SEGMENT_M || b.s <= a.s) null else b.m to (b.s - a.s) * METERS_PER_KM / dm
        }

    private fun round(v: Double) = Math.round(v * TENTHS) / TENTHS
}
