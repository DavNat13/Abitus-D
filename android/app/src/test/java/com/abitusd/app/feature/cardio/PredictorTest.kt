package com.abitusd.app.feature.cardio

import com.abitusd.app.feature.cardio.domain.RacePredictor
import com.abitusd.app.feature.cardio.domain.RunRecord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PredictorTest {
    @Test
    fun riegelDoublesDistanceWithTheExponent() {
        // 20:00 for 5 km gives 20 * 2^1.06 = 41:41.9 for 10 km.
        assertEquals(2501.9, RacePredictor.riegel(5000.0, 1200.0, 10_000.0), 0.1)
    }

    @Test
    fun predictsFromTheLongestRecordOfAtLeast1500m() {
        val records =
            listOf(
                RunRecord(1000.0, 210.0, "a", 1),
                RunRecord(5000.0, 1200.0, "b", 2),
            )
        val p = RacePredictor.predict(records).toMap()
        assertEquals(1200.0, p.getValue(5000.0), 0.01)
        assertTrue(p.getValue(RacePredictor.MARATHON_M) > p.getValue(21_097.5) * 2)
        assertEquals(emptyList<Pair<Double, Double>>(), RacePredictor.predict(records.take(1)))
    }

    @Test
    fun cooperFormula() {
        // 2800 m in 12 minutes: (2800 - 504.9) / 44.73 = 51.3 ml/kg/min.
        assertEquals(51.31, RacePredictor.cooperVo2(2800.0)!!, 0.01)
        assertNull(RacePredictor.cooperVo2(400.0))
    }
}
