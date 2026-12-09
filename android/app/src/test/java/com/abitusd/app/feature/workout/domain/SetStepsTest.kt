package com.abitusd.app.feature.workout.domain

import com.abitusd.app.core.database.session.SetEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SetStepsTest {
    private val set =
        SetEntity(
            id = "s",
            sessionExerciseId = "e",
            exerciseId = "x",
            performedAt = 0,
            setIndex = 0,
            updatedAt = 0,
        )

    @Test
    fun addedLoadStepsOnLastreOnly() {
        val up = SetSteps.load(set.copy(addedLoadKg = 30.0), SetSteps.LOAD_STEP, added = true)
        assertEquals(32.5, up.addedLoadKg!!, 0.0)
        assertNull(up.loadKg)
        assertNull(SetSteps.load(set.copy(addedLoadKg = 2.5), -SetSteps.LOAD_STEP, added = true).addedLoadKg)
    }

    @Test
    fun loadAndRepsNeverGoBelowZero() {
        assertNull(SetSteps.load(set, -SetSteps.LOAD_STEP, added = false).loadKg)
        assertEquals(0, SetSteps.reps(set, -1).reps)
    }

    @Test
    fun rpeStartsAtTargetMovesByHalvesAndClears() {
        val start = SetSteps.rpe(set, up = true, start = 7.5)
        assertEquals(7.5, start.rpe!!, 0.0)
        assertEquals(8.0, SetSteps.rpe(start, up = true, start = 7.5).rpe!!, 0.0)
        assertEquals(10.0, SetSteps.rpe(set.copy(rpe = 10.0), up = true, start = 8.0).rpe!!, 0.0)
        assertNull(SetSteps.rpe(set.copy(rpe = 6.0), up = false, start = 8.0).rpe)
    }

    @Test
    fun rirStaysBetweenZeroAndFive() {
        assertEquals(2, SetSteps.rir(set, up = false, start = 2).rir)
        assertEquals(5, SetSteps.rir(set.copy(rir = 5), up = true, start = 2).rir)
        assertNull(SetSteps.rir(set.copy(rir = 0), up = false, start = 2).rir)
    }
}
