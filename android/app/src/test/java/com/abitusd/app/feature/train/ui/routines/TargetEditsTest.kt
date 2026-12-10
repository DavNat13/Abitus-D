package com.abitusd.app.feature.train.ui.routines

import com.abitusd.app.core.database.planning.RoutineExerciseEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TargetEditsTest {
    private val base =
        RoutineExerciseEntity(
            id = "a",
            routineId = "r",
            exerciseId = "e",
            position = 0,
            targetSets = 3,
            targetRir = 2,
            targetRpe = 8.0,
            targetLoadKg = 20.0,
            restSeconds = 90,
            updatedAt = 0,
        )

    @Test
    fun emptyTextMeansNotSet() {
        assertNull(TargetEdits.sets(base, "").targetSets)
        assertNull(TargetEdits.load(base, "").targetLoadKg)
        assertNull(TargetEdits.rpe(base, "").targetRpe)
        assertNull(TargetEdits.rir(base, "").targetRir)
        assertNull(TargetEdits.rest(base, "").restSeconds)
        assertNull(TargetEdits.repsSingle(base, "").targetRepsMin)
        assertNull(TargetEdits.repsSingle(base, "").targetRepsMax)
    }

    @Test
    fun valuesAreCoercedToLimits() {
        assertEquals(2000.0, TargetEdits.load(base, "9999").targetLoadKg)
        assertEquals(10.0, TargetEdits.rpe(base, "15").targetRpe)
        assertEquals(1.0, TargetEdits.rpe(base, "0.5").targetRpe)
        assertEquals(10, TargetEdits.rir(base, "40").targetRir)
        assertEquals(3600, TargetEdits.rest(base, "99999").restSeconds)
        assertEquals(8.5, TargetEdits.rpe(base, "8.5").targetRpe)
    }

    @Test
    fun singleRepsSetsBothBoundsToTheSameValue() {
        val edited = TargetEdits.repsSingle(base.copy(targetRepsMin = 6, targetRepsMax = 10), "8")
        assertEquals(8, edited.targetRepsMin)
        assertEquals(8, edited.targetRepsMax)
    }

    @Test
    fun repsAreCoercedToLimit() {
        assertEquals(TargetEdits.MAX_REPS, TargetEdits.repsSingle(base, "5000").targetRepsMin)
    }

    @Test
    fun groupIsMapped() {
        assertEquals("A", TargetEdits.group(base, "A").groupId)
    }
}
