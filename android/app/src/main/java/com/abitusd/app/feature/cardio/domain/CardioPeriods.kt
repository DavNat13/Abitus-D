package com.abitusd.app.feature.cardio.domain

import com.abitusd.app.core.i18n.WeekStart
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

/** One finished cardio activity for the period summaries: date, m, s and m of climb. */
data class CardioDay(
    val date: LocalDate,
    val distanceM: Double,
    val movingS: Int,
    val gainM: Double,
)

enum class Period { WEEK, MONTH, YEAR }

/** Totals of one period (11g B2). [start] is the first day of the week, month or year. */
data class PeriodTotal(
    val start: LocalDate,
    val distanceM: Double,
    val movingS: Int,
    val gainM: Double,
    val count: Int,
)

/** Period summaries, the weekly goal and the streak of active weeks (11g B2, B5). */
object CardioPeriods {
    fun startOf(
        date: LocalDate,
        period: Period,
    ): LocalDate =
        when (period) {
            Period.WEEK -> WeekStart.of(date)
            Period.MONTH -> date.withDayOfMonth(1)
            Period.YEAR -> date.withDayOfYear(1)
        }

    private fun previous(
        start: LocalDate,
        period: Period,
    ): LocalDate =
        when (period) {
            Period.WEEK -> start.minusWeeks(1)
            Period.MONTH -> start.minusMonths(1)
            Period.YEAR -> start.minusYears(1)
        }

    /** The last [count] periods up to [today], oldest first, including empty ones. */
    fun totals(
        days: List<CardioDay>,
        period: Period,
        today: LocalDate,
        count: Int,
    ): List<PeriodTotal> {
        val byStart = days.groupBy { startOf(it.date, period) }
        val starts = generateSequence(startOf(today, period)) { previous(it, period) }.take(count).toList().reversed()
        return starts.map { s ->
            val list = byStart[s].orEmpty()
            PeriodTotal(s, list.sumOf { it.distanceM }, list.sumOf { it.movingS }, list.sumOf { it.gainM }, list.size)
        }
    }

    /** Consecutive weeks with at least one activity, counting this week only if it already has one. */
    fun weekStreak(
        days: List<CardioDay>,
        today: LocalDate,
    ): Int {
        val weeks = days.map { startOf(it.date, Period.WEEK) }.toSet()
        var week = startOf(today, Period.WEEK)
        if (week !in weeks) week = week.minusWeeks(1)
        var streak = 0
        while (week in weeks) {
            streak++
            week = week.minusWeeks(1)
        }
        return streak
    }

    /** Distance of each of the seven days of the week of [today], first day first (the week of the card). */
    fun weekDays(
        days: List<CardioDay>,
        today: LocalDate,
    ): List<Pair<LocalDate, Double>> {
        val start = startOf(today, Period.WEEK)
        val byDay = days.groupBy({ it.date }, { it.distanceM })
        return (0L until DAYS_PER_WEEK).map { start.plusDays(it) }.map { it to byDay[it].orEmpty().sum() }
    }

    private const val DAYS_PER_WEEK = 7L
}
