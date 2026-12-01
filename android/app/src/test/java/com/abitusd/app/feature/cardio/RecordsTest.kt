package com.abitusd.app.feature.cardio

import com.abitusd.app.feature.cardio.domain.MetersSeconds
import com.abitusd.app.feature.cardio.domain.RunningRecords
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RecordsTest {
    @Test
    fun keepsTheFastestPerDistance() {
        val rows =
            listOf(
                Triple("a", 1L, """[{"m":1000.0,"s":300.0},{"m":5000.0,"s":1600.0}]"""),
                Triple("b", 2L, """[{"m":1000.0,"s":280.0}]"""),
            )
        val r = RunningRecords.records(rows)
        assertEquals(listOf(1000.0, 5000.0), r.map { it.distanceM })
        assertEquals("b", r.first().sessionId)
        assertEquals(1600.0, r.last().seconds, 0.0)
    }

    @Test
    fun consistencyIsTheVariationOfFullSplits() {
        val even = List(4) { MetersSeconds(1000.0, 300.0) }
        assertEquals(0.0, RunningRecords.consistencyPct(even)!!, 1e-9)
        val uneven = listOf(MetersSeconds(1000.0, 270.0), MetersSeconds(1000.0, 330.0), MetersSeconds(400.0, 100.0))
        assertEquals(10.0, RunningRecords.consistencyPct(uneven)!!, 1e-9)
        assertNull(RunningRecords.consistencyPct(listOf(MetersSeconds(1000.0, 300.0))))
    }
}
