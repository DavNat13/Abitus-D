package com.abitusd.app.feature.cardio

import com.abitusd.app.feature.cardio.domain.Band
import com.abitusd.app.feature.cardio.domain.IntensityAnalysis
import com.abitusd.app.feature.cardio.domain.ProfilePoint
import org.junit.Assert.assertEquals
import org.junit.Test

class IntensityTest {
    // 1 km: 400 m at 6:00/km, 200 m at 4:00/km, 400 m at 5:00/km (mean 5:12); 1 m up per 100 m.
    private val profile =
        listOf(
            ProfilePoint(0.0, 0.0, 500.0),
            ProfilePoint(200.0, 72.0, 502.0),
            ProfilePoint(400.0, 144.0, 504.0),
            ProfilePoint(600.0, 192.0, 506.0),
            ProfilePoint(800.0, 252.0, 508.0),
            ProfilePoint(1000.0, 312.0, 510.0),
        )

    @Test
    fun stretchesCompareWithTheAveragePace() {
        val s = IntensityAnalysis.stretches(profile, 200.0)
        assertEquals(5, s.size)
        assertEquals(360.0, s[0].paceSPerKm, 1e-9)
        assertEquals(240.0, s[2].paceSPerKm, 1e-9)
        assertEquals(listOf(Band.SLOWER, Band.SLOWER, Band.FASTER, Band.FASTER, Band.FASTER), s.map { it.band })
        assertEquals(2.0, s[0].climbM!!, 1e-9)
    }

    @Test
    fun lengthDependsOnDistanceAndSharesAddUp() {
        assertEquals(200.0, IntensityAnalysis.stretchLength(2500.0), 0.0)
        assertEquals(500.0, IntensityAnalysis.stretchLength(8000.0), 0.0)
        assertEquals(1000.0, IntensityAnalysis.stretchLength(21_000.0), 0.0)
        val share = IntensityAnalysis.timeShare(IntensityAnalysis.stretches(profile, 200.0))
        assertEquals(1.0, share.values.sum(), 1e-9)
        assertEquals(144.0 / 312.0, share.getValue(Band.SLOWER), 1e-9)
    }
}
