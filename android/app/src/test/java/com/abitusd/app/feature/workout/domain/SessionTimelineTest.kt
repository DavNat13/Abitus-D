package com.abitusd.app.feature.workout.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionTimelineTest {
    private val done = listOf("a" to 2_000L)

    @Test
    fun tellsTheSessionNewestFirst() {
        val events = SessionTimeline.of(1_000, done, listOf(2_000L to 3_000L), 5_000, resting = false)
        assertEquals(listOf(3_000L, 2_000L, 1_000L), events.map { it.at })
        assertTrue(events.first().restEnd)
    }

    @Test
    fun aRunningRestAndRestsOfOtherSessionsStayOut() {
        val rests = listOf(10L to 20L, 2_000L to 90_000L)
        val events = SessionTimeline.of(1_000, done, rests, 5_000, resting = true)
        assertEquals(listOf(2_000L, 1_000L), events.map { it.at })
    }

    @Test
    fun effortStopsAtTen() {
        assertTrue(SetFieldText.accepts(SetField.RIR, "10"))
        assertTrue(SetFieldText.accepts(SetField.RPE, "0"))
        assertFalse(SetFieldText.accepts(SetField.RIR, "33"))
        assertFalse(SetFieldText.accepts(SetField.RPE, "10,5"))
    }
}
