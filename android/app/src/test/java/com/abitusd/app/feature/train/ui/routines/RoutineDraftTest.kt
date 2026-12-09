package com.abitusd.app.feature.train.ui.routines

import com.abitusd.app.feature.train.data.RoutineRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RoutineDraftTest {
    private val routine = RoutineRepository.newRoutine().copy(name = "Push A")
    private val items = listOf("x", "y", "z").map { RoutineRepository.newExercise(routine.id, it, null) }

    @Test
    fun draftSurvivesEncodingAndDecoding() {
        val draft = RoutineDraft(routine, items, picking = true)
        assertEquals(draft, RoutineDraft.decode(draft.encode()))
    }

    @Test
    fun brokenTextGivesNoDraft() {
        assertNull(RoutineDraft.decode("{not json"))
    }

    @Test
    fun movedSwapsNeighboursAndIgnoresOutOfRange() {
        val id = items[0].id
        assertEquals(listOf(items[1], items[0], items[2]), items.moved(id, 1))
        assertEquals(items, items.moved(id, -1))
        assertEquals(items, items.moved("missing", 1))
    }
}
