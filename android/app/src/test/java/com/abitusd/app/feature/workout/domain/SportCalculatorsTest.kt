package com.abitusd.app.feature.workout.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SportCalculatorsTest {
    @Test
    fun jumpHeightComesFromTheTimeInTheAir() {
        // h = 9.81 * 0.5^2 / 8 = 0.3066 m
        assertEquals(0.3066, SportCalculators.jumpHeightM(500)!!, 0.0005)
        assertNull(SportCalculators.jumpHeightM(0))
        assertNull(SportCalculators.jumpHeightM(2000))
    }

    @Test
    fun criticalSwimSpeedUsesTheTwoTrials() {
        // 200 m in 160 s and 400 m in 340 s: 200 m in 180 s, 90 s per 100 m.
        assertEquals(90.0, SportCalculators.swimPacePer100(160, 340)!!, 0.001)
        assertNull(SportCalculators.swimPacePer100(200, 300))
        assertNull(SportCalculators.swimPacePer100(null, 340))
    }
}
