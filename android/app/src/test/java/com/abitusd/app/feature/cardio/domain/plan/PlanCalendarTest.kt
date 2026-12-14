package com.abitusd.app.feature.cardio.domain.plan

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate

class PlanCalendarTest {
    private val spec = PlanSpec(5, improve = false, continuousMin = 0, days = 3, gentle = false, pace = 360)

    @Test
    fun `sessions fall on the chosen weekdays in order`() {
        val days = setOf(DayOfWeek.TUESDAY, DayOfWeek.THURSDAY, DayOfWeek.SATURDAY)
        val dated = PlanCalendar.dates(spec, days, LocalDate.of(2026, 12, 16))
        assertEquals(RunningPlan.weeks(spec).size * 3, dated.size)
        assertEquals(LocalDate.of(2026, 12, 17), dated.first().date)
        assertTrue(dated.all { it.date.dayOfWeek in days })
        assertEquals(spec.key(0, 0), dated.first().key)
    }

    @Test
    fun `a far target date delays the start and a near one is not compressed`() {
        val today = LocalDate.of(2026, 12, 14)
        val weeks = RunningPlan.weeks(spec).size
        assertEquals(today.plusWeeks(2), PlanCalendar.start(today, today.plusWeeks(weeks + 2L), weeks))
        assertEquals(today, PlanCalendar.start(today, today.plusWeeks(1), weeks))
        assertEquals(today, PlanCalendar.start(today, null, weeks))
    }

    @Test
    fun `the race falls on the target date when there is room`() {
        val today = LocalDate.of(2026, 12, 14)
        val days = PlanCalendar.defaultDays(3)
        val weeks = RunningPlan.weeks(spec).size
        val target = today.plusWeeks(weeks + 3L).plusDays(6)
        val dated = PlanCalendar.dates(spec, days, PlanCalendar.start(today, target, weeks), target)
        assertEquals(target, dated.last().date)
        assertTrue(dated.zipWithNext().all { (a, b) -> a.date.isBefore(b.date) })
    }
}
