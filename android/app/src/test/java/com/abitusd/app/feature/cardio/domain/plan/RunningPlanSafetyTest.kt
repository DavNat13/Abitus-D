package com.abitusd.app.feature.cardio.domain.plan

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RunningPlanSafetyTest {
    private fun spec(
        distance: Int,
        pace: Int,
        minutes: Int = 0,
        improve: Boolean = false,
    ) = PlanSpec(distance, improve, minutes, 3, false, pace)

    @Test
    fun `long goals never repeat their longest run back to back`() {
        listOf(15, 18, 21, 42).forEach { distance ->
            listOf(270, 360, 450).forEach { pace ->
                listOf(0, 45, 180).forEach { minutes ->
                    val s = spec(distance, pace, minutes)
                    val longs =
                        RunningPlan.weeks(s).mapNotNull { week ->
                            week.firstOrNull { it.type == SessionType.LONG }?.steps?.sumOf { it.distanceM ?: 0.0 }
                        }
                    val top = longs.max()
                    assertTrue("$s $longs", longs.zipWithNext().none { (a, b) -> a == top && b == top })
                }
            }
        }
    }

    @Test
    fun `a marathon out of reach is not offered`() {
        assertEquals(PlanReach.TOO_SHORT, PlanReach.of(spec(42, 450)))
        assertEquals(PlanReach.SHORT, PlanReach.of(spec(42, 360)))
        assertEquals(PlanReach.OK, PlanReach.of(spec(42, 270)))
        assertEquals(PlanReach.OK, PlanReach.of(spec(10, 450)))
    }
}
