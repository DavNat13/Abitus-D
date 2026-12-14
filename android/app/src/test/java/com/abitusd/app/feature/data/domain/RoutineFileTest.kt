package com.abitusd.app.feature.data.domain

import com.abitusd.app.core.database.planning.GroupKind
import com.abitusd.app.core.database.planning.RoutineEntity
import com.abitusd.app.core.database.planning.RoutineExerciseEntity
import com.abitusd.app.core.database.planning.RoutineGroupEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RoutineFileTest {
    private val squat = "33333333-3333-4333-8333-333333333333"
    private val own = "55555555-5555-4555-8555-555555555555"
    private val routine = RoutineEntity("r1", "Pierna A", "notas", updatedAt = 1)
    private val rows =
        listOf(
            RoutineExerciseEntity(
                "e1",
                "r1",
                squat,
                0,
                targetSets = 5,
                targetRepsMin = 5,
                targetLoadKg = 100.0,
                updatedAt = 1,
            ),
            RoutineExerciseEntity("e2", "r1", own, 1, targetSets = 3, targetRpe = 42.0, updatedAt = 1),
        )

    @Test
    fun roundTripGivesNewIdsAndDropsUnknownExercises() {
        val text = RoutineFile.encode(routine, rows, mapOf(squat to "Sentadilla"))
        val back = RoutineFile.decode(text, setOf(squat))!!
        assertEquals("Pierna A", back.routine.name)
        assertNotEquals("r1", back.routine.id)
        assertEquals(1, back.exercises.size)
        assertEquals(100.0, back.exercises.single().targetLoadKg!!, 0.0)
        assertEquals(back.routine.id, back.exercises.single().routineId)
        assertEquals(1, back.skipped)
    }

    @Test
    fun outOfRangeValuesAreDroppedAndForeignFilesRejected() {
        val back = RoutineFile.decode(RoutineFile.encode(routine, rows, emptyMap()), setOf(squat, own))!!
        assertNull(back.exercises[1].targetRpe)
        assertNull(RoutineFile.decode("{\"name\":\"x\",\"exercises\":[]}", emptySet()))
        assertNull(RoutineFile.decode("no json", emptySet()))
    }

    @Test
    fun `supersets and amrap travel with the routine and unknown kinds are dropped`() {
        val routine = RoutineEntity("r", "A", updatedAt = 0)
        val groups =
            listOf(
                RoutineGroupEntity("g1", "r", "A", GroupKind.AMRAP, rounds = 5, timeCapS = 600, updatedAt = 0),
                RoutineGroupEntity("g2", "r", "B", "other", updatedAt = 0),
            )
        val back = RoutineFile.decode(RoutineFile.encode(routine, emptyList(), emptyMap(), groups), emptySet())!!
        assertEquals(listOf("A"), back.groups.map { it.code })
        assertEquals(600, back.groups.single().timeCapS)
        assertEquals(back.routine.id, back.groups.single().routineId)
    }
}
