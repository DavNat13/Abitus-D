package com.abitusd.app.feature.progress.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneOffset

class GoalPlanTest {
    private val start = LocalDate.of(2026, 1, 1)
    private val due = start.plusWeeks(10)

    private fun point(
        day: LocalDate,
        value: Double,
    ) = SessionPoint(day.atTime(18, 0).toInstant(ZoneOffset.UTC).toEpochMilli(), value)

    private fun at(
        today: LocalDate,
        vararg points: SessionPoint,
    ) = GoalPlan.progress(80.0, 100.0, start, due, points.toList(), today, ZoneOffset.UTC)

    @Test
    fun theExpectedValueGrowsInAStraightLine() {
        val p = at(start.plusWeeks(5), point(start.plusWeeks(4), 90.0))
        assertEquals(90.0, p.expected, 0.001)
        assertEquals(GoalStatus.ON_TRACK, p.status)
        assertEquals(5, p.weeksLeft)
        assertEquals(2.0, p.perWeek, 0.001)
        assertEquals(0.5f, p.fraction, 0.001f)
    }

    @Test
    fun wellUnderTheLineIsBehind() {
        assertEquals(GoalStatus.BEHIND, at(start.plusWeeks(5), point(start.plusWeeks(4), 82.0)).status)
    }

    @Test
    fun reachingTheTargetOnceKeepsItAchieved() {
        val p = at(due.plusWeeks(3), point(start.plusWeeks(8), 101.0), point(due.plusWeeks(2), 90.0))
        assertEquals(GoalStatus.ACHIEVED, p.status)
        assertEquals(1f, p.fraction, 0.001f)
    }

    @Test
    fun marksFromBeforeTheGoalDoNotAchieveIt() {
        assertEquals(GoalStatus.ON_TRACK, at(start, point(start.minusWeeks(2), 120.0)).status)
    }

    @Test
    fun aMarkReachedAfterTheDateDoesNotCount() {
        assertEquals(GoalStatus.EXPIRED, at(due.plusWeeks(3), point(due.plusWeeks(2), 110.0)).status)
    }

    @Test
    fun afterTheDateItIsOver() {
        assertEquals(GoalStatus.EXPIRED, at(due.plusDays(1), point(due, 95.0)).status)
    }

    @Test
    fun withoutRecentSessionsTheLastMarkCounts() {
        assertEquals(88.0, at(start.plusWeeks(9), point(start.plusWeeks(1), 88.0)).current, 0.001)
    }

    @Test
    fun moreThanTwoPercentAWeekIsAHardPace() {
        assertTrue(GoalPlan.isHardPace(80.0, 100.0, 10))
        assertFalse(GoalPlan.isHardPace(80.0, 90.0, 12))
    }
}
