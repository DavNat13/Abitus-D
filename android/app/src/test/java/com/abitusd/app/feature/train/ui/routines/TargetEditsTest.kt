package com.abitusd.app.feature.train.ui.routines

import com.abitusd.app.core.database.planning.RoutineExerciseEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TargetEditsTest {
    private val base =
        RoutineExerciseEntity(
            id = "a", routineId = "r", exerciseId = "e", position = 0, targetSets = 3, targetRir = 2,
            targetRpe = 8.0, targetLoadKg = 20.0, restSeconds = 90, updatedAt = 0,
        )

    @Test
    fun emptyTextMeansNotSet() {
        assertNull(TargetEdits.sets(base, "").targetSets)
        assertNull(TargetEdits.load(base, "").targetLoadKg)
        assertNull(TargetEdits.rpe(base, "").targetRpe)
        assertNull(TargetEdits.rir(base, "").targetRir)
        assertNull(TargetEdits.rest(base, "").restSeconds)
        assertNull(TargetEdits.repsMin(base, "").targetRepsMin)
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
    fun repsAndGroupAreMapped() {
        assertEquals(8, TargetEdits.repsMin(base, "8").targetRepsMin)
        assertEquals(12, TargetEdits.repsMax(base, "12").targetRepsMax)
        assertEquals("A", TargetEdits.group(base, "A").groupId)
    }

    @Test
    fun stepperStartsClearsAndClamps() {
        assertEquals(3, TargetEdits.step(null, 1, 3, 1, 99))
        assertNull(TargetEdits.step(null, -1, 3, 1, 99))
        assertNull(TargetEdits.step(1, -1, 3, 1, 99))
        assertEquals(10, TargetEdits.step(10, 1, 2, 0, 10))
        assertEquals(3600, TargetEdits.step(3590, 15, 60, 0, 3600))
        assertEquals(0, TargetEdits.step(15, -15, 60, 0, 3600))
    }
}
