package com.abitusd.app.feature.cardio

import com.abitusd.app.feature.cardio.domain.PoolSwim
import com.abitusd.app.feature.cardio.domain.SwimLap
import org.junit.Assert.assertEquals
import org.junit.Test

class PoolSwimTest {
    private val laps =
        listOf(
            SwimLap(30.0, "freestyle"),
            SwimLap(32.0, "freestyle"),
            SwimLap(38.0, "breaststroke"),
            SwimLap(30.0, "freestyle"),
        )

    @Test
    fun distanceAndPacePer100() {
        val t = PoolSwim.totals(laps, 25.0)
        assertEquals(4, t.laps)
        assertEquals(100.0, t.distanceM, 0.0)
        assertEquals(130.0, t.pacePer100M!!, 1e-9)
        // 100 yd = 91.44 m: the same pace takes 118.9 s per 100 yd.
        assertEquals(118.87, PoolSwim.pacePer100(130.0, perYards = true), 0.01)
    }

    @Test
    fun yardPoolAndMainStroke() {
        assertEquals(91.44, PoolSwim.totals(laps, PoolSwim.YARD_POOL_M).distanceM, 1e-9)
        assertEquals("freestyle", PoolSwim.mainStroke(laps))
        assertEquals(laps, PoolSwim.decode(PoolSwim.encode(laps)))
        assertEquals(null, PoolSwim.totals(emptyList(), 25.0).pacePer100M)
    }
}
