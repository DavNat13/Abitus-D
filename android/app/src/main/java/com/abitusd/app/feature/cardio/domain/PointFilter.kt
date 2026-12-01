package com.abitusd.app.feature.cardio.domain

/**
 * Drops fixes that would distort distance (09c): poor accuracy, repeated timestamps and jumps
 * faster than the activity allows. Stateful so the service can filter fix by fix.
 */
class PointFilter(
    private val maxSpeedMps: Double,
    private val maxAccuracyM: Float = MAX_ACCURACY_M,
) {
    private var last: GeoPoint? = null

    fun accept(point: GeoPoint): Boolean {
        val previous = last
        val ok =
            point.accuracyM <= maxAccuracyM &&
                (previous == null || plausible(previous, point))
        if (ok) last = point
        return ok
    }

    private fun plausible(
        a: GeoPoint,
        b: GeoPoint,
    ): Boolean {
        val dt = (b.timeMs - a.timeMs) / MS_PER_S
        return dt > 0 && GeoMath.distanceM(a, b) / dt <= maxSpeedMps
    }

    companion object {
        const val MAX_ACCURACY_M = 25f
        private const val MS_PER_S = 1000.0

        fun filter(
            points: List<GeoPoint>,
            maxSpeedMps: Double,
        ): List<GeoPoint> {
            val f = PointFilter(maxSpeedMps)
            return points.filter(f::accept)
        }
    }
}
