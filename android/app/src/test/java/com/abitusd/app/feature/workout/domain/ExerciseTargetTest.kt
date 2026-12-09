package com.abitusd.app.feature.workout.domain

import com.abitusd.app.core.database.planning.RoutineExerciseEntity
import com.abitusd.app.core.database.session.SessionExerciseEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExerciseTargetTest {
    private fun planned(
        exerciseId: String,
        position: Int,
        load: Double? = null,
        min: Int? = null,
        max: Int? = null,
    ) = RoutineExerciseEntity(
        id = "r$position",
        routineId = "routine",
        exerciseId = exerciseId,
        position = position,
        targetLoadKg = load,
        targetRepsMin = min,
        targetRepsMax = max,
        updatedAt = 0,
    )

    private fun row(
        id: String,
        exerciseId: String,
        position: Int,
    ) = SessionExerciseEntity(id = id, sessionId = "s", exerciseId = exerciseId, position = position, updatedAt = 0)

    @Test
    fun bodyweightLoadIsAddedLoad() {
        val target = ExerciseTarget.of(planned("pullup", 0, load = 30.0), bodyweight = true)!!
        assertEquals(30.0, target.loadKg!!, 0.0)
        assertTrue(target.addedLoad)
    }

    @Test
    fun nothingPlannedGivesNoTarget() {
        assertNull(ExerciseTarget.of(planned("row", 0), bodyweight = false))
        assertNull(ExerciseTarget.of(planned("row", 0, load = 0.0), bodyweight = true))
    }

    @Test
    fun singleRepBoundFillsBothEnds() {
        val target = ExerciseTarget.of(planned("row", 0, max = 10), bodyweight = false)!!
        assertEquals(10, target.repsLow)
        assertEquals(10, target.repsHigh)
    }

    private fun created(
        plan: List<RoutineExerciseEntity>,
        session: String = "s",
    ) = plan.map { row(TargetMatcher.rowId(session, it.id), it.exerciseId, it.position) }

    @Test
    fun repeatedExerciseKeepsItsOwnTargetAfterReorderAndRemoval() {
        val plan = listOf(planned("bench", 0, load = 80.0), planned("row", 1), planned("bench", 2, load = 60.0))
        val rows = created(plan)
        val reordered = listOf(rows[2], rows[0], rows[1]).mapIndexed { i, r -> r.copy(position = i) }
        val matched = TargetMatcher.match(reordered, plan)
        assertEquals(80.0, matched.getValue(rows[0].id).targetLoadKg!!, 0.0)
        assertEquals(60.0, matched.getValue(rows[2].id).targetLoadKg!!, 0.0)
        val removed = TargetMatcher.match(listOf(rows[2]), plan)
        assertEquals(60.0, removed.getValue(rows[2].id).targetLoadKg!!, 0.0)
    }

    @Test
    fun swappedAddedAndLegacyRowsGetNothing() {
        val plan = listOf(planned("bench", 0, load = 80.0), planned("row", 1, load = 50.0))
        val rows = created(plan)
        val swapped = rows[0].copy(exerciseId = "row")
        val added = row("x", "bench", 2)
        val matched = TargetMatcher.match(listOf(swapped, rows[1], added), plan)
        assertEquals(setOf(rows[1].id), matched.keys)
        assertTrue(TargetMatcher.match(listOf(row("a", "bench", 0)), plan).isEmpty())
    }
}
