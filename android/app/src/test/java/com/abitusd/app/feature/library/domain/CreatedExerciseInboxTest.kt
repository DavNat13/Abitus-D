package com.abitusd.app.feature.library.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CreatedExerciseInboxTest {
    @Test
    fun offeredIdIsPendingUntilConsumed() {
        CreatedExerciseInbox.offer("ex-1")
        assertEquals("ex-1", CreatedExerciseInbox.pending.value)
        CreatedExerciseInbox.consume("ex-1")
        assertNull(CreatedExerciseInbox.pending.value)
    }

    @Test
    fun consumingAnOlderIdKeepsTheNewerOne() {
        CreatedExerciseInbox.offer("ex-1")
        CreatedExerciseInbox.offer("ex-2")
        CreatedExerciseInbox.consume("ex-1")
        assertEquals("ex-2", CreatedExerciseInbox.pending.value)
        CreatedExerciseInbox.consume("ex-2")
    }
}
