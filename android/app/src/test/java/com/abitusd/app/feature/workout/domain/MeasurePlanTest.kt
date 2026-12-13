package com.abitusd.app.feature.workout.domain

import com.abitusd.app.core.database.planning.RoutineExerciseEntity
import org.junit.Assert.assertEquals
import org.junit.Test

class MeasurePlanTest {
    private val row =
        RoutineExerciseEntity(
            id = "r",
            routineId = "a",
            exerciseId = "e",
            position = 0,
            targetSets = 2,
            targetRepsMin = 5,
            targetRepsMax = 5,
            targetLoadKg = 100.0,
            updatedAt = 0,
        )

    @Test
    fun timedExerciseProposesTimeNotReps() {
        assertEquals(setOf(Measure.DURATION, Measure.RPE), Measures.of("", "duration"))
    }

    @Test
    fun storedChoiceWinsAndUnknownKeysAreIgnored() {
        assertEquals(setOf(Measure.DURATION, Measure.LOAD), Measures.of("load,duration,xx", "weight_reps"))
        assertEquals("duration,load", Measures.encode(setOf(Measure.LOAD, Measure.DURATION)))
    }

    @Test
    fun loadTypeComesFromEquipmentUnlessChosen() {
        assertEquals(LoadType.DUMBBELL, LoadType.of("", listOf("bench", "dumbbell"), false))
        assertEquals(LoadType.ADDED, LoadType.of("", listOf("pull_up_bar"), true))
        assertEquals(LoadType.ASSISTED, LoadType.of("assisted", listOf("barbell"), false))
    }

    @Test
    fun unreadablePlanFallsBackToCommonTargets() {
        val sets = SetPlan.expand(row.copy(setPlan = "{broken"))
        assertEquals(listOf(100.0, 100.0), sets.map { it.loadKg })
    }

    @Test
    fun timedExerciseStartsWithTimeAndNoReps() {
        val timed = row.copy(targetDurationS = 30)
        val sets =
            SessionFactory(
                metricTypes = mapOf("e" to "duration"),
            ).fromRoutine("t", null, null, listOf(timed), 0).sets
        assertEquals(listOf(null, null), sets.map { it.reps })
        assertEquals(listOf(30, 30), sets.map { it.durationS })
    }

    @Test
    fun sidesAndAssistanceReachTheSets() {
        val assisted = row.copy(loadType = "assisted", perSide = true, targetSets = 1)
        val sets = SessionFactory().fromRoutine("t", null, null, listOf(assisted), 0).sets
        assertEquals(listOf("left", "right"), sets.map { it.side })
        assertEquals(listOf(-100.0, -100.0), sets.map { it.addedLoadKg })
    }

    @Test
    fun pyramidKeepsItsShapeWhenLoadProgresses() {
        val plan =
            SetPlan.encode(
                listOf(
                    PlannedSet(repsMin = 5, repsMax = 5, loadKg = 100.0),
                    PlannedSet(repsMin = 3, repsMax = 3, loadKg = 110.0),
                ),
            )
        val sets = SetPlan.expand(row.copy(setPlan = plan, targetLoadKg = 102.5))
        assertEquals(listOf(102.5, 112.75), sets.map { it.loadKg })
        assertEquals(listOf(5, 3), sets.map { it.repsMax })
    }
}
