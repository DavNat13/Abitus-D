package com.abitusd.app.feature.workout.domain

import com.abitusd.app.core.database.planning.RoutineExerciseEntity
import com.abitusd.app.core.database.session.SetEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Added load (lastre) of bodyweight exercises: copied as added load and counted as volume. */
class AddedLoadTest {
    private var counter = 0

    private fun planned(exerciseId: String) =
        RoutineExerciseEntity(
            id = "r-$exerciseId",
            routineId = "routine",
            exerciseId = exerciseId,
            position = if (exerciseId == "pullup") 0 else 1,
            targetSets = 1,
            targetRepsMax = 6,
            targetLoadKg = 30.0,
            updatedAt = 0,
        )

    @Test
    fun bodyweightTargetGoesToAddedLoad() {
        val factory = SessionFactory(setOf("pullup")) { "id${counter++}" }
        val plan = listOf(planned("pullup"), planned("row"))
        val sets = factory.fromRoutine("Tiron", "routine", null, plan, now = 0).sets
        val pullup = sets.first { it.exerciseId == "pullup" }
        assertNull(pullup.loadKg)
        assertEquals(30.0, pullup.addedLoadKg!!, 0.0)
        val row = sets.first { it.exerciseId == "row" }
        assertEquals(30.0, row.loadKg!!, 0.0)
        assertNull(row.addedLoadKg)
    }

    @Test
    fun volumeAndRecordsCountAddedLoad() {
        val done =
            SetEntity(
                id = "s",
                sessionExerciseId = "e",
                exerciseId = "pullup",
                performedAt = 0,
                setIndex = 0,
                reps = 5,
                addedLoadKg = 20.0,
                completedAt = 1,
                updatedAt = 0,
            )
        val summary = SessionStats.summary(0, 60_000, listOf(done), mapOf("pullup" to 1.0))
        assertEquals(100.0, summary.volumeKg, 0.0)
        assertEquals(20.0, summary.records.single().loadKg, 0.0)
    }
}
