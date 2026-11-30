package com.abitusd.app.feature.progress

import com.abitusd.app.feature.progress.domain.Assessments
import com.abitusd.app.feature.progress.domain.Compliance
import com.abitusd.app.feature.progress.domain.Load
import com.abitusd.app.feature.progress.domain.LoadSession
import com.abitusd.app.feature.progress.domain.PlannedDay
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneOffset

class LoadTest {
    private val zone = ZoneOffset.UTC
    private val monday = LocalDate.parse("2026-11-23")

    private fun session(
        day: Long,
        minutes: Long,
        rpe: Double?,
    ): LoadSession {
        val start = LocalDateTime.of(monday.plusDays(day), java.time.LocalTime.of(18, 0)).toInstant(zone).toEpochMilli()
        return LoadSession(start, start + minutes * 60_000, rpe)
    }

    @Test
    fun srpeIsRpeTimesMinutes() {
        assertEquals(420, Load.srpe(session(0, 60, 7.0)))
        assertNull(Load.srpe(session(0, 60, null)))
    }

    @Test
    fun weekLoadMonotonyAndStrain() {
        // Three sessions of 420 and four rest days: mean 180, SD 207.8, monotony 0.866.
        val w =
            Load.week(
                listOf(session(0, 60, 7.0), session(2, 60, 7.0), session(4, 60, 7.0), session(9, 60, 9.0)),
                monday,
                zone,
            )
        assertEquals(1260, w.load)
        assertEquals(0.866, w.monotony!!, 0.001)
        assertEquals(1091, w.strain)
        assertEquals(3, w.rated)
    }

    @Test
    fun complianceLeavesFutureOut() {
        val days =
            listOf(
                PlannedDay(monday, true),
                PlannedDay(monday.plusDays(2), false),
                PlannedDay(monday.plusDays(5), false),
            )
        val a = Compliance.between(days, monday, monday.plusDays(6), monday.plusDays(3))
        assertEquals(2, a.planned)
        assertEquals(50, a.percent)
    }

    @Test
    fun assessmentsCompareAndDue() {
        val d = Assessments.compare(mapOf("weight" to 80.0, "e1rm:x" to 100.0), mapOf("weight" to 82.0))
        assertEquals(-2.0, d.first { it.key == "weight" }.change!!, 0.0)
        assertNull(d.first { it.key == "e1rm:x" }.change)
        assertTrue(Assessments.isDue(null, monday))
        assertFalse(Assessments.isDue(monday, monday.plusWeeks(3)))
        assertEquals(monday.plusWeeks(6), Assessments.nextDue(monday, monday))
    }
}
