package com.abitusd.app.feature.cardio.domain

/** Totals of a filtered route. Distance in m, times in s. */
data class TrackTotals(
    val distanceM: Double,
    val durationS: Int,
    val movingS: Int,
    val gainM: Double?,
    val lossM: Double?,
)

/** Cumulative moving time and distance at each fix, the base for splits and best efforts. */
data class Progress(
    val distanceM: Double,
    val movingS: Double,
)

object TrackMetrics {
    /** Altitude changes below this are GPS noise (hysteresis). */
    const val ELEVATION_THRESHOLD_M = 3.0
    private const val MS_PER_S = 1000.0
    private const val MIN_PACE_DISTANCE_M = 10.0
    private const val METERS_PER_KM = 1000.0

    /** Cumulative distance and moving time at each fix, with the same rules as the live tracker. */
    fun progress(
        points: List<GeoPoint>,
        stopSpeedMps: Double,
    ): List<Progress> {
        val acc = DistanceAccumulator(stopSpeedMps)
        return points.map {
            acc.add(it)
            Progress(acc.distanceM, acc.movingS)
        }
    }

    fun totals(
        points: List<GeoPoint>,
        stopSpeedMps: Double,
    ): TrackTotals {
        val last = progress(points, stopSpeedMps).lastOrNull()
        val duration = if (points.size < 2) 0 else ((points.last().timeMs - points.first().timeMs) / MS_PER_S).toInt()
        val (gain, loss) = elevation(points.mapNotNull { it.altitudeM })
        return TrackTotals(last?.distanceM ?: 0.0, duration, last?.movingS?.toInt() ?: 0, gain, loss)
    }

    /** Gain and loss with a hysteresis threshold; null without altitude. */
    fun elevation(altitudes: List<Double>): Pair<Double?, Double?> {
        if (altitudes.isEmpty()) return null to null
        var gain = 0.0
        var loss = 0.0
        var anchor = altitudes.first()
        for (alt in altitudes) {
            val diff = alt - anchor
            if (diff >= ELEVATION_THRESHOLD_M) {
                gain += diff
                anchor = alt
            } else if (diff <= -ELEVATION_THRESHOLD_M) {
                loss -= diff
                anchor = alt
            }
        }
        return gain to loss
    }

    /** Seconds per km, or null when the distance is too short to mean anything. */
    fun paceSPerKm(
        distanceM: Double,
        seconds: Double,
    ): Double? = if (distanceM < MIN_PACE_DISTANCE_M || seconds <= 0) null else seconds * METERS_PER_KM / distanceM
}
