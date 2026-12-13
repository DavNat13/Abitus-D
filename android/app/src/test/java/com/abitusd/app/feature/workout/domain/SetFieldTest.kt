package com.abitusd.app.feature.workout.domain

import com.abitusd.app.core.database.planning.RoutineExerciseEntity
import org.junit.Assert.assertEquals
import org.junit.Test

class SetFieldTest {
    private fun typed(
        field: SetField,
        text: String,
    ) = SetFieldText.write(PlannedSet(), field, text)

    @Test
    fun effortIsFreeFromOneToTen() {
        assertEquals(3.5, typed(SetField.RPE, "3,5").rpe!!, 0.0)
        assertEquals(10.0, typed(SetField.RPE, "14").rpe!!, 0.0)
        assertEquals(8, typed(SetField.RIR, "8").rir)
    }

    @Test
    fun friendlyUnitsAreStoredInSi() {
        assertEquals(0.6, typed(SetField.HEIGHT, "60").heightM!!, 1e-9)
        assertEquals("12", SetFieldText.read(typed(SetField.SPEED, "12"), SetField.SPEED))
        assertEquals(330, typed(SetField.PACE, "5:30").paceSPerKm)
        assertEquals(null, typed(SetField.PACE, "abc").paceSPerKm)
    }

    @Test
    fun editedSetsKeepTheCommonTargetsInStep() {
        val row = RoutineExerciseEntity(id = "r", routineId = "a", exerciseId = "e", position = 0, updatedAt = 0)
        val edited =
            SetPlan.apply(row, listOf(PlannedSet(type = "warmup", loadKg = 20.0), PlannedSet(loadKg = 60.0, restS = 90)))
        assertEquals(2, edited.targetSets)
        assertEquals(60.0, edited.targetLoadKg!!, 0.0)
        assertEquals(90, edited.restSeconds)
        assertEquals(listOf(20.0, 60.0), SetPlan.expand(edited).map { it.loadKg })
    }
}
