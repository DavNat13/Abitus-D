package com.abitusd.app.feature.cardio

import com.abitusd.app.feature.cardio.domain.CardioWorkout
import com.abitusd.app.feature.cardio.domain.WorkoutStep
import com.abitusd.app.feature.cardio.domain.WorkoutTemplates
import com.abitusd.app.feature.cardio.domain.WorkoutTracker
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkoutTest {
    private val work = WorkoutTracker.WORK
    private val rest = WorkoutTracker.REST

    @Test
    fun distanceThenTimeStepsStartWhereThePreviousEnded() {
        val w = CardioWorkout("t", listOf(WorkoutStep(work, distanceM = 400.0), WorkoutStep(rest, durationS = 90)))
        val t = WorkoutTracker(w)
        assertEquals(400.0, t.update(0.0, 0.0).remaining, 0.0)
        // 400 m reached at 100 s: the rest runs from 100 to 190 s.
        val rest1 = t.update(100.0, 400.0)
        assertEquals(1, rest1.index)
        assertEquals(90.0, rest1.remaining, 0.0)
        assertEquals(10.0, t.update(180.0, 400.0).remaining, 0.0)
        assertTrue(t.update(190.0, 400.0).done)
    }

    @Test
    fun encodedWorkoutRoundTrips() {
        val w = WorkoutTemplates.presets.first()
        assertEquals(w, WorkoutTracker.decode(WorkoutTracker.encode(w)))
        assertEquals(null, WorkoutTracker.decode(""))
    }

    @Test
    fun plansProgressWeekByWeek() {
        val first = WorkoutTemplates.plan(WorkoutTemplates.FIVE_K, 1)
        val last = WorkoutTemplates.plan(WorkoutTemplates.FIVE_K, WorkoutTemplates.PLAN_WEEKS)
        val run = { w: CardioWorkout -> w.steps.filter { it.kind == work }.maxOf { it.durationS!! } }
        assertTrue(run(last) > run(first))
        val tenK = WorkoutTemplates.plan(WorkoutTemplates.TEN_K, WorkoutTemplates.PLAN_WEEKS)
        assertEquals(45 * 60, tenK.steps[1].durationS)
    }
}
