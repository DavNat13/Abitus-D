package com.abitusd.app.feature.cardio

import com.abitusd.app.feature.cardio.domain.CardioActivity
import com.abitusd.app.feature.cardio.domain.CardioSummaries
import com.abitusd.app.feature.cardio.domain.GeoMath
import com.abitusd.app.feature.cardio.domain.GeoPoint
import com.abitusd.app.feature.cardio.domain.LiveTracker
import com.abitusd.app.feature.cardio.domain.PolylineCodec
import com.abitusd.app.feature.cardio.domain.RouteSimplifier
import com.abitusd.app.feature.cardio.domain.TrackMetrics
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.sin

class CardioRouteTest {
    @Test
    fun polylineMatchesTheReferenceExample() {
        val points = listOf(38.5 to -120.2, 40.7 to -120.95, 43.252 to -126.453)
        assertEquals("_p~iF~ps|U_ulLnnqC_mqNvxq`@", PolylineCodec.encode(points))
        PolylineCodec.decode("_p~iF~ps|U_ulLnnqC_mqNvxq`@").zip(points).forEach { (a, b) ->
            assertEquals(b.first, a.first, 1e-9)
            assertEquals(b.second, a.second, 1e-9)
        }
    }

    @Test
    fun straightLineKeepsOnlyTheEnds() {
        assertEquals(2, RouteSimplifier.simplify(Routes.north(List(500) { 3.0 })).size)
    }

    @Test
    fun thirtyMinuteRouteIsSmallAndRebuildsWithinTolerance() {
        // A winding route: 1800 fixes, 3 m/s north with a 40 m sideways wave every 200 m.
        val raw =
            Routes.north(List(1800) { 3.0 }).mapIndexed { i, p ->
                p.copy(
                    lon =
                        p.lon + 40 * sin(i * 3.0 / 200 * 2 * Math.PI) / GeoMath.EARTH_RADIUS_M * 180 / Math.PI / 0.834,
                )
            }
        val summary = CardioSummaries.summarize(raw, CardioActivity.RUN)
        assertTrue("bytes ${summary.polyline.length}", summary.polyline.length < 4000)
        assertTrue(summary.pointsCount < raw.size / 4)
        val rebuilt = PolylineCodec.decode(summary.polyline)
        val refLat = raw.first().lat
        val xs = rebuilt.map { GeoMath.projectX(it.second, refLat) }
        val ys = rebuilt.map { GeoMath.projectY(it.first) }
        val worst =
            raw.maxOf { p ->
                val px = GeoMath.projectX(p.lon, refLat)
                val py = GeoMath.projectY(p.lat)
                (1 until xs.size).minOf {
                    RouteSimplifier.segmentDistance(
                        px,
                        py,
                        xs[it - 1],
                        ys[it - 1],
                        xs[it],
                        ys[it],
                    )
                }
            }
        // Tolerance plus the 1e-5 degree rounding of the polyline.
        assertTrue("worst $worst", worst <= RouteSimplifier.DEFAULT_TOLERANCE_M + 1.5)
    }

    @Test
    fun milesAreDerivedFromKmSplitsWithoutChangingData() {
        val summary = CardioSummaries.summarize(Routes.north(List(600) { 1000.0 / 300 }), CardioActivity.RUN)
        val km = CardioSummaries.decode(summary.splitsJson)
        assertEquals(2, km.size)
        val miles = CardioSummaries.splitsIn(km, 1609.344)
        assertEquals(482.8, miles.first().seconds, 0.2)
        assertEquals(
            summary.splitsJson,
            CardioSummaries
                .summarize(
                    Routes.north(
                        List(600) {
                            1000.0 / 300
                        },
                    ),
                    CardioActivity.RUN,
                ).splitsJson,
        )
    }

    @Test
    fun liveTrackerPausesWhenStoppedAndResumes() {
        val tracker = LiveTracker(CardioActivity.RUN, autoPause = true, splitUnitM = 1000.0)
        val points = Routes.north(List(60) { 3.0 } + List(10) { 0.0 } + List(30) { 3.0 })
        val results = points.map { tracker.add(it)!! }
        val stopped = results[69].second
        assertTrue(stopped.autoPaused)
        assertTrue(results[69].first.autoPaused)
        assertEquals(180.0, stopped.distanceM, 0.5)
        val end = results.last().second
        assertFalse(end.autoPaused)
        assertEquals(270.0, end.distanceM, 0.5)
        assertEquals(333.3, end.paceSPerKm!!, 0.5)
        val stored = results.map { it.first }
        assertEquals(end.distanceM, TrackMetrics.totals(stored, CardioActivity.RUN.stopSpeedMps).distanceM, 0.5)
    }

    @Test
    fun rejectedFixReturnsNull() {
        val tracker = LiveTracker(CardioActivity.RUN, autoPause = false, splitUnitM = 1000.0)
        tracker.add(GeoPoint(0, Routes.LAT0, Routes.LON0, accuracyM = 5f))
        assertEquals(null, tracker.add(GeoPoint(1000, Routes.LAT0, Routes.LON0, accuracyM = 60f)))
    }
}
