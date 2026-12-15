package com.abitusd.app.feature.workout.domain

import com.abitusd.app.core.database.planning.RoutineExerciseEntity
import org.junit.Assert.assertEquals
import org.junit.Test

class ReturnLightLoadTest {
    @Test
    fun aLightLoadIsNotCutFarMoreThanAnnounced() {
        val e = RoutineExerciseEntity(
            id = "a",
            routineId = "r",
            exerciseId = "x",
            position = 0,
            targetLoadKg = 4.0,
            updatedAt = 0,
        )
        assertEquals(3.5, ReturnPlan.apply(listOf(e), 10).single().targetLoadKg!!, 0.0)
    }
}
