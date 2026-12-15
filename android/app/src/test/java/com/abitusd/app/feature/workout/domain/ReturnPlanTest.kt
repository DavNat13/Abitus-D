package com.abitusd.app.feature.workout.domain

import com.abitusd.app.core.database.planning.RoutineExerciseEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReturnPlanTest {
    private fun planned(kg: Double?) =
        RoutineExerciseEntity(
            id = "p",
            routineId = "r",
            exerciseId = "x",
            position = 0,
            targetLoadKg = kg,
            updatedAt = 0,
        )

    @Test
    fun theCutGrowsWithTheLengthOfThePause() {
        assertEquals(0, ReturnPlan.cut(null))
        assertEquals(0, ReturnPlan.cut(20))
        assertEquals(10, ReturnPlan.cut(21))
        assertEquals(10, ReturnPlan.cut(55))
        assertEquals(20, ReturnPlan.cut(56))
    }

    @Test
    fun targetLoadsAreLoweredInPlateSteps() {
        assertEquals(90.0, ReturnPlan.apply(listOf(planned(100.0)), 10).single().targetLoadKg)
        assertEquals(47.5, ReturnPlan.apply(listOf(planned(60.0)), 20).single().targetLoadKg)
    }

    @Test
    fun missingOrTinyLoadsAreLeftAsTheyAre() {
        assertNull(ReturnPlan.apply(listOf(planned(null)), 20).single().targetLoadKg)
        assertEquals(2.0, ReturnPlan.apply(listOf(planned(2.0)), 20).single().targetLoadKg)
        assertEquals(100.0, ReturnPlan.apply(listOf(planned(100.0)), 0).single().targetLoadKg)
    }
}
