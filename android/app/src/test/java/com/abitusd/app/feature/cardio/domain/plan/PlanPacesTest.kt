package com.abitusd.app.feature.cardio.domain.plan

import com.abitusd.app.feature.cardio.domain.RacePredictor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PlanPacesTest {
    private val paces = PlanPaces(300)

    @Test
    fun `easy is slower than tempo and intervals are fastest`() {
        assertTrue(paces.long > paces.easy && paces.easy > paces.tempo && paces.tempo > paces.interval)
        assertEquals(384, paces.easy)
    }

    @Test
    fun `a mark of another distance gives the five kilometre pace`() {
        val tenK = RacePredictor.riegel(5000.0, 1500.0, 10_000.0)
        assertEquals(300, PlanPaces.fiveKPace(10_000.0, tenK))
    }

    @Test
    fun `the marathon is predicted more cautiously than riegel`() {
        val plain = RacePredictor.riegel(5000.0, 1500.0, RacePredictor.MARATHON_M)
        assertTrue(paces.raceSeconds(RacePredictor.MARATHON_M) > plain)
        assertEquals(1500.0, paces.raceSeconds(5000.0), 0.5)
    }

    @Test
    fun `a session has distance and time`() {
        val spec = PlanSpec(10, improve = false, continuousMin = 45, days = 3, gentle = false, pace = 300)
        val long = RunningPlan.weeks(spec).first().last()
        val total = PlanMetrics.of(long, paces)
        val run = long.steps.mapNotNull { it.distanceM }.sum()
        assertEquals(run + 600.0 * 1000 / PlanPaces.WALK, total.distanceM, 1.0)
        assertEquals(600 + run / 1000 * paces.long, total.seconds, 1.0)
    }
}
