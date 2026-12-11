package com.abitusd.app.feature.cardio.ui.summary

import com.abitusd.app.feature.cardio.domain.GeoMath
import com.abitusd.app.feature.cardio.domain.ProfilePoint

private const val WINDOW_M = 200.0
private const val MIN_WINDOW_M = 50.0
private const val METERS_PER_KM = 1000.0

/** Figures for one moment of the activity: metres, moving seconds and recent pace (s/km, null when unknown). */
fun interface LiveFigures {
    fun at(
        meters: Double,
        movingS: Double,
        paceSPerKm: Double?,
    ): List<ShareFigure>
}

/** One moment on the route: metres covered, moving seconds and the pace over the last ~200 m. */
data class LiveSample(
    val meters: Double,
    val movingS: Double,
    val paceSPerKm: Double?,
)

/** Maps route points to distance and time through the activity profile, so the video can show live figures. */
class LiveTrack(
    route: List<Pair<Double, Double>>,
    private val profile: List<ProfilePoint>,
) {
    private val cumulative = DoubleArray(route.size)

    init {
        for (i in 1 until route.size) {
            val (lat1, lon1) = route[i - 1]
            val (lat2, lon2) = route[i]
            cumulative[i] = cumulative[i - 1] + GeoMath.distanceM(lat1, lon1, lat2, lon2)
        }
    }

    /** The sample at the first [count] route points; count 0 is the start. */
    fun at(count: Int): LiveSample {
        if (cumulative.isEmpty() || count <= 0) return LiveSample(0.0, 0.0, null)
        val m = cumulative[(count - 1).coerceAtMost(cumulative.lastIndex)]
        val s = timeAt(m)
        val from = (m - WINDOW_M).coerceAtLeast(0.0)
        val span = m - from
        val pace = if (span >= MIN_WINDOW_M) (s - timeAt(from)) * METERS_PER_KM / span else null
        return LiveSample(m, s, pace?.takeIf { it > 0 })
    }

    /** The sample at a fractional number of points: interpolated between the two points around it. */
    fun at(pos: Float): LiveSample {
        val i = kotlin.math.floor(pos).toInt()
        val t = (pos - i).toDouble()
        val a = at(i)
        val b = at(i + 1)
        val pa = a.paceSPerKm
        val pb = b.paceSPerKm
        val pace = if (pa != null && pb != null) pa + (pb - pa) * t else pa ?: pb
        return LiveSample(a.meters + (b.meters - a.meters) * t, a.movingS + (b.movingS - a.movingS) * t, pace)
    }

    /** Moving seconds at [m] metres, interpolated between the profile samples. */
    private fun timeAt(m: Double): Double {
        val i = profile.indexOfLast { it.m <= m }.coerceAtLeast(0)
        val a = profile.getOrNull(i) ?: return 0.0
        val b = profile.getOrNull(i + 1)
        val span = (b?.m ?: a.m) - a.m
        return if (b == null || span <= 0) a.s else a.s + (m - a.m) / span * (b.s - a.s)
    }
}
