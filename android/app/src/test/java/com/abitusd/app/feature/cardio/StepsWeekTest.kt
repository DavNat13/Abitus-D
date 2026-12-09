package com.abitusd.app.feature.cardio

import com.abitusd.app.feature.cardio.domain.HealthAccess
import com.abitusd.app.feature.cardio.domain.StepsLogic
import com.abitusd.app.feature.cardio.domain.StepsState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.util.Locale

class StepsWeekTest {
    private val wednesday = LocalDate.of(2026, 12, 9)
    private val monday = LocalDate.of(2026, 12, 7)

    @Test
    fun weekRunsMondayToSundayWithFutureDaysEmpty() {
        val week = StepsLogic.week(mapOf(monday to 4000L, wednesday to 2500L), wednesday)
        assertEquals(7, week.days.size)
        assertEquals(monday, week.days.first().date)
        assertEquals(LocalDate.of(2026, 12, 13), week.days.last().date)
        assertEquals(0L, week.days[1].steps)
        assertNull(week.days[3].steps)
        assertEquals(2500L, week.today)
        assertEquals(6500L, week.total)
    }

    @Test
    fun daysOutsideTheWeekAreIgnored() {
        val week = StepsLogic.week(mapOf(monday.minusDays(1) to 9000L, monday to 100L), wednesday)
        assertEquals(100L, week.total)
    }

    @Test
    fun statesFollowAvailabilityPermissionAndData() {
        val counts = mapOf(monday to 10L)
        assertEquals(StepsState.Unavailable, StepsLogic.state(HealthAccess.UNAVAILABLE, false, null, wednesday))
        assertEquals(StepsState.InstallNeeded, StepsLogic.state(HealthAccess.INSTALL, false, null, wednesday))
        assertEquals(StepsState.NeedsPermission, StepsLogic.state(HealthAccess.AVAILABLE, false, null, wednesday))
        assertEquals(StepsState.NoData, StepsLogic.state(HealthAccess.AVAILABLE, true, null, wednesday))
        assertEquals(StepsState.NoData, StepsLogic.state(HealthAccess.AVAILABLE, true, emptyMap(), wednesday))
        assertTrue(StepsLogic.state(HealthAccess.AVAILABLE, true, counts, wednesday) is StepsState.Data)
    }

    @Test
    fun stepsNeedOnlyTheirOwnPermission() {
        val steps = setOf("steps")
        assertTrue(StepsLogic.hasAccess(setOf("steps", "sleep"), steps))
        assertTrue(StepsLogic.hasAccess(steps, steps))
        assertEquals(false, StepsLogic.hasAccess(setOf("sleep"), steps))
        assertEquals(false, StepsLogic.hasAccess(steps, emptySet()))
    }

    @Test
    fun sdkStatusMapsToAccess() {
        assertEquals(HealthAccess.AVAILABLE, HealthAccess.of(3))
        assertEquals(HealthAccess.INSTALL, HealthAccess.of(2))
        assertEquals(HealthAccess.UNAVAILABLE, HealthAccess.of(1))
    }

    @Test
    fun compactFiguresForBars() {
        assertEquals("950", StepsLogic.compact(950, Locale.US))
        assertEquals("8.4k", StepsLogic.compact(8430, Locale.US))
    }
}
