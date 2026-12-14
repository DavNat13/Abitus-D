package com.abitusd.app.feature.cardio.domain.plan

import com.abitusd.app.feature.cardio.domain.WorkoutTracker.Companion.WORK
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RunningPlanTest {
    private fun spec(
        distance: Int = 5,
        improve: Boolean = false,
        minutes: Int = 0,
        days: Int = 3,
        gentle: Boolean = false,
        pace: Int = 360,
    ) = PlanSpec(distance, improve, minutes, days, gentle, pace)

    private val all =
        PlanSpec.DISTANCES.flatMap { distance ->
            listOf(false, true).flatMap { improve ->
                listOf(0, 5, 20, 45, 90).flatMap { min ->
                    listOf(3, 5).flatMap { days ->
                        listOf(270, 450).map { spec(distance, improve, min, days, days == 3, it) }
                    }
                }
            }
        }

    private fun longKm(week: List<PlanSession>) =
        week
            .firstOrNull { it.type == SessionType.LONG }
            ?.steps
            ?.sumOf { it.distanceM ?: 0.0 }
            ?.div(1000)

    @Test
    fun `offers from one kilometre to the marathon`() {
        assertEquals(listOf(1, 2, 3, 5, 6, 7, 8, 10, 12, 15, 18, 21, 42), PlanSpec.DISTANCES)
        assertEquals(21_097.5, PlanSpec.meters(21), 0.0)
        assertEquals(42_195.0, PlanSpec.meters(42), 0.0)
        assertEquals(6_000.0, PlanSpec.meters(6), 0.0)
    }

    @Test
    fun `every week has one session per training day and ends racing the distance`() {
        all.forEach { s ->
            val weeks = RunningPlan.weeks(s)
            weeks.forEach { assertEquals("$s", s.days, it.size) }
            val race = weeks.last().last()
            assertEquals(SessionType.RACE, race.type)
            assertEquals(PlanSpec.meters(s.distance), race.steps.first { it.kind == WORK }.distanceM!!, 0.0)
        }
    }

    @Test
    fun `every session warms up and cools down`() {
        all.flatMap { RunningPlan.weeks(it).flatten() }.forEach {
            assertTrue(it.steps.first().durationS!! >= RunningPlan.EASE_S)
            assertEquals(RunningPlan.EASE_S, it.steps.last().durationS)
        }
    }

    @Test
    fun `the long run grows at most two kilometres over the best so far and never passes three hours`() {
        all.forEach { s ->
            var best: Double? = null
            val paces = PlanPaces(s.pace)
            RunningPlan.weeks(s).mapNotNull { longKm(it) }.forEach { km ->
                best?.let { assertTrue("$s $km after $it", km - it <= 2.0 + 0.01) }
                assertTrue("$s $km", km * paces.long <= 3 * 3600 + paces.long / 2)
                best = maxOf(best ?: km, km)
            }
        }
    }

    @Test
    fun `half and marathon reach a real long run and taper before the race`() {
        // At this pace the marathon long run stops at three hours, 27.5 km.
        listOf(21 to 18.0, 42 to 27.0).forEach { (distance, peak) ->
            val weeks = RunningPlan.weeks(spec(distance, minutes = 45, pace = 300))
            val longs = weeks.mapNotNull { longKm(it) }
            assertTrue(longs.max() >= peak)
            assertTrue(longs.last() <= longs.max() * 0.65)
        }
    }

    @Test
    fun `a slow beginner is not asked for half a year to run ten kilometres`() {
        val weeks = RunningPlan.weeks(spec(10, pace = 450))
        assertTrue(weeks.size <= 24)
        assertTrue(weeks.mapNotNull { longKm(it) }.max() * PlanPaces(450).long <= 90 * 60 + 300)
    }

    @Test
    fun `longer goals take more weeks`() {
        fun weeks(distance: Int) = RunningPlan.weeks(spec(distance, minutes = 30)).size
        assertTrue(weeks(5) >= 6)
        assertTrue(weeks(10) >= 8)
        assertTrue(weeks(21) >= 12)
        assertTrue(weeks(42) >= 16)
    }

    @Test
    fun `a beginner starts alternating and a short goal needs a short base`() {
        val first = RunningPlan.weeks(spec()).first().first()
        assertEquals(SessionType.RUN_WALK, first.type)
        assertEquals(60, first.steps.first { it.kind == WORK }.durationS)
        assertTrue(RunningPlan.weeks(spec(1)).size < RunningPlan.weeks(spec(5)).size)
    }

    @Test
    fun `quality sessions only when improving and never two in a week`() {
        all.forEach { s ->
            RunningPlan.weeks(s).forEach { week ->
                val hard = week.count { it.type == SessionType.INTERVALS || it.type == SessionType.TEMPO }
                assertTrue(hard <= if (s.improve) 1 else 0)
            }
        }
    }

    @Test
    fun `a key rebuilds exactly the same session`() {
        all.forEach { s ->
            val week = RunningPlan.weeks(s).lastIndex / 2
            val key = s.key(week, 1)
            assertTrue(key.length <= 48 && key.matches(Regex("p1\\.[0-9a-z.]{1,40}")))
            assertEquals(RunningPlan.weeks(s)[week][1].steps, RunningPlan.workout(key)!!.steps)
        }
    }

    @Test
    fun `unknown or out of range keys give nothing`() {
        listOf(
            "",
            "6x400",
            "p1.5.f.0.3.n.360.99.0",
            "p1.4.f.0.3.n.360.0.0",
            "p1.5.f.0.9.n.360.0.0",
            "p1.5.f.0.3.n.20.0.0",
            "p2.5.f.0.3.n.360.0.0",
            "p1.5.f.0.3.n.0.0",
        ).forEach { assertNull(it, RunningPlan.workout(it)) }
    }
}
