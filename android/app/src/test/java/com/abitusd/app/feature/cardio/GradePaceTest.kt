package com.abitusd.app.feature.cardio

import com.abitusd.app.feature.cardio.domain.GradePace
import com.abitusd.app.feature.cardio.domain.ProfilePoint
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GradePaceTest {
    @Test
    fun minettiCostOnFlatAndSlopes() {
        assertEquals(3.6, GradePace.cost(0.0), 1e-9)
        // 10 % uphill: 155.4e-5 - 30.4e-4 - 43.3e-3 + 46.3e-2 + 1.95 + 3.6 = 5.97 J/kg/m.
        assertEquals(5.97, GradePace.cost(0.1), 0.01)
        assertTrue(GradePace.cost(-0.1) < 3.6)
    }

    @Test
    fun uphillMakesTheAdjustedPaceFaster() {
        val flat = listOf(ProfilePoint(0.0, 0.0, 500.0), ProfilePoint(100.0, 36.0, 500.0))
        assertEquals(360.0, GradePace.paceSPerKm(flat)!!, 1e-9)
        val up = listOf(ProfilePoint(0.0, 0.0, 500.0), ProfilePoint(100.0, 36.0, 510.0))
        assertTrue(GradePace.paceSPerKm(up)!! < 360.0)
        assertNull(GradePace.paceSPerKm(listOf(ProfilePoint(0.0, 0.0), ProfilePoint(100.0, 36.0))))
    }

    @Test
    fun cadenceInStepsPerMinute() {
        assertEquals(170, GradePace.cadence(1700, 600))
        assertNull(GradePace.cadence(0, 600))
    }
}
