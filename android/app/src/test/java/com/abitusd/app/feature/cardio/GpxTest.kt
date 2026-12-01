package com.abitusd.app.feature.cardio

import com.abitusd.app.feature.cardio.domain.GpxWriter
import com.abitusd.app.feature.cardio.domain.ProfilePoint
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GpxTest {
    private val profile = listOf(ProfilePoint(0.0, 0.0), ProfilePoint(100.0, 30.0), ProfilePoint(200.0, 70.0))

    @Test
    fun timesComeFromTheProfile() {
        assertEquals(15.0, GpxWriter.secondsAt(profile, 50.0), 1e-9)
        assertEquals(50.0, GpxWriter.secondsAt(profile, 150.0), 1e-9)
        assertEquals(70.0, GpxWriter.secondsAt(profile, 999.0), 1e-9)
    }

    @Test
    fun writesValidTrackWithEscapedName() {
        val route = listOf(-33.45 to -70.66, -33.449 to -70.66)
        val gpx = GpxWriter.write("Run <A&B>", 0, route, profile)
        assertTrue(gpx.startsWith("<?xml"))
        assertTrue(gpx.contains("<name>Run &lt;A&amp;B&gt;</name>"))
        assertEquals(2, Regex("<trkpt ").findAll(gpx).count())
        assertTrue(gpx.contains("<time>1970-01-01T00:00:00Z</time>"))
    }
}
