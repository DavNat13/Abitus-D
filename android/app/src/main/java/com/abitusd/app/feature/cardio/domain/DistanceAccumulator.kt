package com.abitusd.app.feature.cardio.domain

/**
 * Distance and moving time of a route, fix by fix, shared by the live tracker and the summary so
 * both always agree. Distance is measured from an anchor: once the runner is farther from it than
 * the GPS noise (75 % of the accuracy, between 2.5 and 8 m) the path walked since the anchor is
 * added, capped at 1.5 times the straight line so jitter cannot inflate it and corners are kept.
 * Slow real movement (starting, stopping, climbing) counts; standing still adds nothing.
 * Manual pause moves the anchor without counting; automatic pause keeps it, so on resuming the
 * distance continues from where the runner stopped.
 */
class DistanceAccumulator(
    private val stopSpeedMps: Double,
) {
    private var anchor: GeoPoint? = null
    private var last: GeoPoint? = null
    private var path = 0.0

    private var confirmed = 0.0
    private var pending = 0.0

    /** Confirmed distance plus the bounded stretch walked since the anchor, so it moves with time. */
    val distanceM: Double get() = confirmed + pending
    var movingS = 0.0
        private set

    /** Adds one fix; returns the meters and moving seconds it added. */
    fun add(p: GeoPoint): Pair<Double, Double> {
        val prev = last
        val a = anchor
        last = p
        return when {
            prev == null || a == null || p.paused -> {
                anchor = p
                path = 0.0
                confirmed += pending
                pending = 0.0
                0.0 to 0.0
            }

            p.autoPaused -> {
                0.0 to 0.0
            }

            else -> {
                move(prev, a, p)
            }
        }
    }

    private fun move(
        prev: GeoPoint,
        a: GeoPoint,
        p: GeoPoint,
    ): Pair<Double, Double> {
        val dt = (p.timeMs - prev.timeMs) / MS_PER_S
        val seconds = if (dt > 0 && GeoMath.distanceM(prev, p) / dt >= stopSpeedMps) dt else 0.0
        path += GeoMath.distanceM(prev, p)
        val chord = GeoMath.distanceM(a, p)
        val before = distanceM
        val counted = minOf(path, chord * PATH_CAP)
        if (chord >= threshold(p)) {
            confirmed += counted
            pending = 0.0
            anchor = p
            path = 0.0
        } else {
            // Below the noise only the straight line counts: jitter does not add up.
            pending = chord
        }
        movingS += seconds
        return distanceM - before to seconds
    }

    private fun threshold(p: GeoPoint) = (p.accuracyM * NOISE_SHARE).toDouble().coerceIn(MIN_STEP_M, MAX_STEP_M)

    private companion object {
        const val MS_PER_S = 1000.0
        const val NOISE_SHARE = 0.75f
        const val PATH_CAP = 1.5
        const val MIN_STEP_M = 2.5
        const val MAX_STEP_M = 8.0
    }
}
