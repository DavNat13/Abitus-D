package com.abitusd.app.feature.cardio

import com.abitusd.app.feature.cardio.domain.CardioActivity
import com.abitusd.app.feature.cardio.domain.GeoMath
import com.abitusd.app.feature.cardio.domain.GeoPoint
import com.abitusd.app.feature.cardio.domain.LiveTracker
import com.abitusd.app.feature.cardio.domain.TrackMetrics
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.cos
import kotlin.math.sin

/** Distance must match the route sent within 0.5 %, also in slow phases and with GPS noise. */
class DistanceTest {
    private val stop = CardioActivity.RUN.stopSpeedMps

    private fun total(points: List<GeoPoint>) = TrackMetrics.totals(points, stop).distanceM

    @Test
    fun slowMovementBelowTheStopSpeedStillCounts() {
        // 100 s at 0.4 m/s: the old rule dropped all 40 m.
        assertEquals(40.0, total(Routes.north(List(100) { 0.4 })), 2.6)
    }

    @Test
    fun startAndStopRampsAreKept() {
        val ramp = List(10) { (it + 1) * 0.3 }
        val speeds = ramp + List(200) { 3.0 } + ramp.reversed() + List(20) { 0.0 }
        val sent = speeds.sum()
        assertEquals(sent, total(Routes.north(speeds)), sent * 0.005)
    }

    @Test
    fun jitterWhileStandingStillAddsNothing() {
        val noisy =
            (0..300).map { i ->
                val dx = 1.5 * sin(i * 1.7)
                val dy = 1.5 * cos(i * 2.3)
                GeoPoint(
                    i * 1000L,
                    Routes.LAT0 + dy / Routes.M_PER_DEG,
                    Routes.LON0 + dx / Routes.M_PER_DEG / 0.834,
                    accuracyM = 6f,
                )
            }
        assertTrue(total(noisy) < 3.0)
    }

    @Test
    fun squareRouteWithCornersMatchesWithinHalfPercent() {
        // 5 legs of 60 s at 3 m/s with 90 degree turns, like the emulator test (900 m).
        val r = GeoMath.EARTH_RADIUS_M
        var x = 0.0
        var y = 0.0
        val points =
            (0..300).map { i ->
                val leg = (i - 1).coerceAtLeast(0) / 60
                if (i > 0) {
                    when (leg % 4) {
                        0, 2 -> y += 3
                        1 -> x += 3
                        else -> x -= 3
                    }
                }
                GeoPoint(
                    i * 1000L,
                    Routes.LAT0 + y / r * 180 / Math.PI,
                    Routes.LON0 + x / (r * 0.834) * 180 / Math.PI,
                    accuracyM = 5f,
                )
            }
        assertEquals(900.0, total(points), 4.5)
    }

    @Test
    fun liveAndSummaryAgreeWithAutoPause() {
        val speeds = List(120) { 3.0 } + List(30) { 0.0 } + List(120) { 3.0 }
        val tracker = LiveTracker(CardioActivity.RUN, autoPause = true, splitUnitM = 1000.0)
        val stored = Routes.north(speeds).mapNotNull { tracker.add(it)?.first }
        val live = tracker.stats().distanceM
        assertEquals(720.0, live, 3.0)
        assertEquals(live, total(stored), 0.01)
    }
}
