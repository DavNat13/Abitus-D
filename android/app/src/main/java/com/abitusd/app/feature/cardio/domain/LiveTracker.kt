package com.abitusd.app.feature.cardio.domain

/** What the live screen and the voice need after each accepted fix. */
data class LiveStats(
    val distanceM: Double,
    val movingS: Double,
    val paceSPerKm: Double?,
    val autoPaused: Boolean,
    val splitsDone: Int,
    /** Accumulated climb and current altitude in m; null without altitude. */
    val gainM: Double? = null,
    val altitudeM: Double? = null,
)

/**
 * Live state of one activity fed fix by fix: distance, moving time, pace smoothed over the
 * last [windowS] seconds of movement, and the automatic pause after [stopAfterS] seconds
 * below the stop speed. Pure; the service rebuilds it from stored points after process death.
 */
class LiveTracker(
    private val activity: CardioActivity,
    private val autoPause: Boolean,
    private val splitUnitM: Double,
    private val windowS: Double = 20.0,
    private val stopAfterS: Double = 5.0,
) {
    private val filter = PointFilter(activity.maxSpeedMps)
    private val acc = DistanceAccumulator(activity.stopSpeedMps)
    private var last: GeoPoint? = null
    private var slowSince: Long? = null
    private var autoPaused = false
    private val climb = ElevationMeter()
    private val window = ArrayDeque<Pair<Double, Double>>()

    /** Returns null when the fix is rejected by the filter. The point records the auto pause. */
    fun add(point: GeoPoint): Pair<GeoPoint, LiveStats>? {
        if (!filter.accept(point)) return null
        val previous = last
        last = point
        if (previous != null && !point.paused) detectStop(previous, point)
        val stored = point.copy(autoPaused = !point.paused && autoPaused)
        if (!stored.paused) climb.add(stored.altitudeM)
        val (meters, seconds) = acc.add(stored)
        if (seconds > 0 || meters > 0) {
            window.addLast(seconds to meters)
            var windowTime = window.sumOf { it.first }
            while (windowTime > windowS && window.size > 1) windowTime -= window.removeFirst().first
        }
        return stored to stats()
    }

    private fun detectStop(
        a: GeoPoint,
        b: GeoPoint,
    ) {
        val dt = (b.timeMs - a.timeMs) / MS_PER_S
        val slow = GeoMath.distanceM(a, b) / dt < activity.stopSpeedMps
        if (autoPause && slow) {
            val since = slowSince ?: a.timeMs.also { slowSince = it }
            if ((b.timeMs - since) / MS_PER_S >= stopAfterS) autoPaused = true
        } else {
            slowSince = null
            autoPaused = false
        }
    }

    fun stats(): LiveStats {
        val pace = TrackMetrics.paceSPerKm(window.sumOf { it.second }, window.sumOf { it.first })
        val altitude = climb.altitudeM
        return LiveStats(
            acc.distanceM,
            acc.movingS,
            pace,
            autoPaused,
            (acc.distanceM / splitUnitM).toInt(),
            gainM = altitude?.let { climb.gainM },
            altitudeM = altitude,
        )
    }

    private companion object {
        const val MS_PER_S = 1000.0
    }
}
