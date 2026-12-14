package com.abitusd.app.feature.train.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate

class WeeklyPlanTest {
    private val monday = LocalDate.of(2026, 12, 14)
    private val mondays = WeeklyPlan.toggle(0, DayOfWeek.MONDAY)

    private fun plan(
        mask: Int,
        previous: Int,
        existing: List<com.abitusd.app.core.database.planning.ScheduledWorkoutEntity>,
    ) = WeeklyPlan.changes("r", mask, previous, existing, monday, 50L)

    @Test
    fun creates_eight_weeks_once() {
        val rows = plan(mondays, 0, emptyList())
        assertEquals(8, rows.size)
        assertEquals(monday.toString(), rows.first().date)
        assertTrue(plan(mondays, mondays, rows).isEmpty())
    }

    @Test
    fun removing_the_day_deletes_only_untouched_future_rows() {
        val rows = plan(mondays, 0, emptyList())
        val kept = listOf(rows[0].copy(status = "done"), rows[1].copy(rescheduledFrom = rows[1].date)) + rows.drop(2)
        val removed = plan(0, mondays, kept)
        assertEquals(6, removed.size)
        assertTrue(removed.all { it.deletedAt == 50L })
    }

    @Test
    fun a_deleted_day_returns_only_when_the_weekday_is_added_again() {
        val rows = plan(mondays, 0, emptyList()).map { it.copy(deletedAt = 10L) }
        assertTrue(plan(mondays, mondays, rows).isEmpty())
        assertEquals(8, plan(mondays, 0, rows).count { it.deletedAt == null })
    }
}
