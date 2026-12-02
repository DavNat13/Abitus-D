package com.abitusd.app.feature.cardio

import com.abitusd.app.feature.cardio.domain.CardioDay
import com.abitusd.app.feature.cardio.domain.CardioPeriods
import com.abitusd.app.feature.cardio.domain.Period
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class PeriodsTest {
    // Wednesday 2 December 2026.
    private val today = LocalDate.of(2026, 12, 2)

    private fun day(
        date: LocalDate,
        km: Double,
    ) = CardioDay(date, km * 1000, (km * 300).toInt(), 10.0)

    @Test
    fun weeklyTotalsIncludeEmptyWeeksOldestFirst() {
        val days = listOf(day(today, 5.0), day(today.minusDays(1), 3.0), day(today.minusWeeks(2), 10.0))
        val weeks = CardioPeriods.totals(days, Period.WEEK, today, 4)
        assertEquals(listOf(0.0, 10_000.0, 0.0, 8000.0), weeks.map { it.distanceM })
        assertEquals(LocalDate.of(2026, 11, 30), weeks.last().start)
        assertEquals(2, weeks.last().count)
    }

    @Test
    fun streakCountsConsecutiveActiveWeeks() {
        val days = listOf(day(today.minusWeeks(1), 5.0), day(today.minusWeeks(2), 5.0), day(today.minusWeeks(4), 5.0))
        // This week is still empty: the streak counts from last week.
        assertEquals(2, CardioPeriods.weekStreak(days, today))
        assertEquals(3, CardioPeriods.weekStreak(days + day(today, 2.0), today))
        assertEquals(0, CardioPeriods.weekStreak(emptyList(), today))
    }
}
