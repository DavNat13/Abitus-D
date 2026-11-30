package com.abitusd.app.feature.progress

import com.abitusd.app.feature.progress.domain.BlockSpecRange
import com.abitusd.app.feature.progress.domain.Period
import com.abitusd.app.feature.progress.domain.PeriodUnit
import com.abitusd.app.feature.progress.domain.Periods
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class PeriodsTest {
    private val today = LocalDate.of(2026, 11, 30) // a Monday

    @Test
    fun weeksStartOnMonday() {
        assertEquals(
            Period(LocalDate.of(2026, 11, 30), LocalDate.of(2026, 12, 7)),
            Periods.of(PeriodUnit.WEEK, today, 0),
        )
        assertEquals(
            Period(LocalDate.of(2026, 11, 23), LocalDate.of(2026, 11, 30)),
            Periods.of(PeriodUnit.WEEK, today, 1),
        )
        // A Sunday belongs to the week of the previous Monday.
        assertEquals(LocalDate.of(2026, 11, 23), Periods.of(PeriodUnit.WEEK, LocalDate.of(2026, 11, 29), 0).start)
    }

    @Test
    fun monthsCrossYears() {
        assertEquals(
            Period(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 12, 1)),
            Periods.of(PeriodUnit.MONTH, today, 0),
        )
        assertEquals(
            Period(LocalDate.of(2025, 12, 1), LocalDate.of(2026, 1, 1)),
            Periods.of(PeriodUnit.MONTH, today, 11),
        )
    }

    @Test
    fun blocksFollowEachOther() {
        val start = LocalDate.of(2026, 11, 2)
        val ranges = Periods.blocks(start, listOf(BlockSpecRange(3), BlockSpecRange(1)))
        assertEquals(Period(start, LocalDate.of(2026, 11, 23)), ranges[0])
        assertEquals(Period(LocalDate.of(2026, 11, 23), LocalDate.of(2026, 11, 30)), ranges[1])
    }

    @Test
    fun percentChange() {
        assertEquals(25.0, Periods.percent(80.0, 100.0)!!, 1e-9)
        assertEquals(-50.0, Periods.percent(10.0, 5.0)!!, 1e-9)
        assertNull(Periods.percent(0.0, 5.0))
    }
}
