package com.abitusd.app.feature.cardio

import com.abitusd.app.feature.cardio.domain.FitnessModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class FitnessTest {
    private val d0 = LocalDate.of(2026, 1, 1)

    @Test
    fun steadyLoadConvergesAndRestBuildsForm() {
        val load = (0L until 120L).associate { d0.plusDays(it) to 300.0 }
        val s = FitnessModel.series(load, d0, d0.plusDays(119))
        assertEquals(300.0, s.last().fatigue, 1.0)
        assertTrue(s.last().fitness > 270)
        // Ten rest days: fatigue drops faster than fitness, so form turns positive.
        val rest = FitnessModel.series(load, d0, d0.plusDays(129))
        assertTrue(rest.last().form > 0)
        assertEquals(130, rest.size)
    }

    @Test
    fun oneDayStepMatchesTheExponentialWeight() {
        val s = FitnessModel.series(mapOf(d0 to 100.0), d0, d0)
        assertEquals(100 * (1 - kotlin.math.exp(-1 / 7.0)), s[0].fatigue, 1e-9)
    }
}
