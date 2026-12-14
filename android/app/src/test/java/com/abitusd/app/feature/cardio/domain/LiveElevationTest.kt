package com.abitusd.app.feature.cardio.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Elevation and altitude of the live screen, with the same noise threshold as the summary. */
class LiveElevationTest {
    private fun tracker() = LiveTracker(CardioActivity.RUN, autoPause = false, splitUnitM = 1000.0)

    private fun fix(
        i: Int,
        altitude: Double?,
    ) = GeoPoint(timeMs = i * 1000L, lat = -33.0 + i * 0.00002, lon = -70.0, altitudeM = altitude, accuracyM = 3f)

    @Test
    fun addsOnlyClimbsAboveTheNoise() {
        val t = tracker()
        val altitudes = listOf(500.0, 501.0, 504.0, 503.0, 500.0, 506.0)

        val stats = altitudes.mapIndexed { i, a -> t.add(fix(i, a))!!.second }.last()

        // +4 m, then -4 m (a descent), then +6 m.
        assertEquals(10.0, stats.gainM!!, 0.001)
        assertEquals(506.0, stats.altitudeM!!, 0.001)
    }

    @Test
    fun isUnknownWithoutAltitude() {
        val stats = tracker().add(fix(0, null))!!.second

        assertNull(stats.gainM)
        assertNull(stats.altitudeM)
    }
}
