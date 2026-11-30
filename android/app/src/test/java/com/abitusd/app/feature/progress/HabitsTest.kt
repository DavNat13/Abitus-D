package com.abitusd.app.feature.progress

import com.abitusd.app.feature.progress.domain.Habits
import com.abitusd.app.feature.progress.domain.Period
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class HabitsTest {
    private val today = LocalDate.of(2026, 11, 30) // Monday, week just started

    /** Two training days (Mon, Wed) in the week starting [monday]. */
    private fun week(monday: String) = LocalDate.parse(monday).let { setOf(it, it.plusDays(2)) }

    @Test
    fun strictCountsFullWeeksAndKeepsTheOpenWeek() {
        val days = week("2026-11-23") + week("2026-11-16") + week("2026-11-09") + week("2026-10-26")
        val s = Habits.streaks(days, emptyList(), 2, today)
        // Current week has 0 days but is still open; 3 weeks in a row before it; a gap on 2 Nov.
        assertEquals(3, s.strict)
        assertEquals(0, s.thisWeek)
        // Tolerant forgives the gap of 2 Nov and keeps 26 Oct: 4.
        assertEquals(4, s.tolerant)
    }

    @Test
    fun pausesCountOnlyForTheTolerantStreak() {
        val days = week("2026-11-23") + week("2026-11-09")
        val pause = Period(LocalDate.parse("2026-11-16"), LocalDate.parse("2026-11-20"))
        val s = Habits.streaks(days, listOf(pause), 2, today)
        assertEquals(1, s.strict)
        assertEquals(3, s.tolerant)
    }

    @Test
    fun theCurrentWeekCountsWhenTheGoalIsMet() {
        val s = Habits.streaks(week("2026-11-30") + week("2026-11-23"), emptyList(), 2, today)
        assertEquals(2, s.strict)
        assertEquals(2, s.thisWeek)
    }
}
