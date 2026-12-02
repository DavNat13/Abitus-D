package com.abitusd.app.feature.cardio

import com.abitusd.app.feature.cardio.domain.CardioActivity
import com.abitusd.app.feature.cardio.domain.GeoMath
import com.abitusd.app.feature.cardio.domain.GeoPoint
import com.abitusd.app.feature.cardio.domain.PointFilter
import com.abitusd.app.feature.cardio.domain.SplitsAndEfforts
import com.abitusd.app.feature.cardio.domain.TrackMetrics
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Straight routes north from (-33.45, -70.66): 1 degree of latitude is 111 195 m on the sphere. */
object Routes {
    const val LAT0 = -33.45
    const val LON0 = -70.66
    val M_PER_DEG = GeoMath.EARTH_RADIUS_M * Math.PI / 180

    /** One fix per second at the given speeds (m/s), one entry per second; 0 means stopped. */
    fun north(
        speeds: List<Double>,
        startMs: Long = 0,
    ): List<GeoPoint> {
        var lat = LAT0
        val out = mutableListOf(GeoPoint(startMs, lat, LON0, accuracyM = 5f))
        speeds.forEachIndexed { i, v ->
            lat += v / M_PER_DEG
            out += GeoPoint(startMs + (i + 1) * 1000L, lat, LON0, accuracyM = 5f)
        }
        return out
    }
}

class CardioDomainTest {
    @Test
    fun haversineMatchesTheSphere() {
        assertEquals(111.195, GeoMath.distanceM(0.0, 0.0, 0.001, 0.0), 0.001)
    }

    @Test
    fun filterDropsPoorAccuracyRepeatedTimeAndJumps() {
        val f = PointFilter(maxSpeedMps = 12.0)
        assertTrue(f.accept(GeoPoint(0, Routes.LAT0, Routes.LON0, accuracyM = 5f)))
        assertFalse(f.accept(GeoPoint(1000, Routes.LAT0, Routes.LON0, accuracyM = 40f)))
        assertFalse(f.accept(GeoPoint(0, Routes.LAT0, Routes.LON0, accuracyM = 5f)))
        assertFalse(f.accept(GeoPoint(1000, Routes.LAT0 + 500 / Routes.M_PER_DEG, Routes.LON0, accuracyM = 5f)))
        assertTrue(f.accept(GeoPoint(1000, Routes.LAT0 + 3 / Routes.M_PER_DEG, Routes.LON0, accuracyM = 5f)))
    }

    @Test
    fun threeKmAtFiveMinutesPerKm() {
        val points = Routes.north(List(900) { 1000.0 / 300 })
        val totals = TrackMetrics.totals(points, CardioActivity.RUN.stopSpeedMps)
        assertEquals(3000.0, totals.distanceM, 0.5)
        assertEquals(900, totals.movingS)
        val progress = TrackMetrics.progress(points, CardioActivity.RUN.stopSpeedMps)
        val splits = SplitsAndEfforts.splits(progress, 1000.0)
        assertEquals(3, splits.size)
        splits.forEach { assertEquals(300.0, it.seconds, 0.5) }
        assertEquals(300.0, TrackMetrics.paceSPerKm(totals.distanceM, totals.movingS.toDouble())!!, 0.1)
    }

    @Test
    fun stopsAndPausesDoNotCountAsMovingTime() {
        val speeds = List(300) { 3.0 } + List(60) { 0.0 } + List(300) { 3.0 }
        val points = Routes.north(speeds).mapIndexed { i, p -> if (i in 100..120) p.copy(paused = true) else p }
        val totals = TrackMetrics.totals(points, CardioActivity.RUN.stopSpeedMps)
        assertEquals(660, totals.durationS)
        assertEquals(579, totals.movingS)
        assertEquals(1737.0, totals.distanceM, 0.5)
    }

    @Test
    fun elevationIgnoresNoiseBelowThreshold() {
        val (gain, loss) = TrackMetrics.elevation(listOf(0.0, 1.0, 2.0, 5.0, 4.0, 10.0, 2.0))
        assertEquals(10.0, gain!!, 0.001)
        assertEquals(8.0, loss!!, 0.001)
        assertEquals(null to null, TrackMetrics.elevation(emptyList()))
    }

    @Test
    fun bestEffortFindsTheFastestKilometerInside() {
        val points = Routes.north(List(360) { 1000.0 / 360 } + List(240) { 1000.0 / 240 })
        val progress = TrackMetrics.progress(points, CardioActivity.RUN.stopSpeedMps)
        val efforts = SplitsAndEfforts.bestEfforts(progress)
        // 2 km covers 400 m, 1 km and 1 mile.
        assertEquals(listOf(400.0, 1000.0, 1609.344), efforts.map { it.distanceM })
        assertEquals(240.0, efforts[1].seconds, 0.5)
        assertEquals(96.0, efforts[0].seconds, 0.5)
    }
}
