package com.abitusd.app.feature.cardio

import com.abitusd.app.feature.cardio.domain.HeartZones
import com.abitusd.app.feature.cardio.domain.HrSample
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HeartZonesTest {
    @Test
    fun tanakaFormula() {
        // 208 - 0.7 x 40 = 180.
        assertEquals(180, HeartZones.tanaka(40))
        assertEquals(194, HeartZones.tanaka(20))
    }

    @Test
    fun zonesByPercentOfMaximum() {
        assertNull(HeartZones.zoneOf(80, 200))
        assertEquals(0, HeartZones.zoneOf(100, 200))
        assertEquals(2, HeartZones.zoneOf(150, 200))
        assertEquals(4, HeartZones.zoneOf(195, 200))
    }

    @Test
    fun summaryCountsTimeUntilTheNextSampleWithAGapCap() {
        val samples = listOf(HrSample(0, 150), HrSample(10_000, 170), HrSample(20_000, 190), HrSample(200_000, 120))
        val s = HeartZones.summarize(samples, 200)!!
        assertEquals(158, s.avg)
        assertEquals(190, s.max)
        // 10 s in zone 3 (150), 10 s in zone 4 (170), 30 s capped in zone 5 (190).
        assertEquals(listOf(0, 0, 10, 10, 30), s.zoneSeconds)
    }
}
