package com.abitusd.app.feature.progress.domain

import com.abitusd.app.core.i18n.WeekStart
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

/** Streaks in weeks that met the weekly goal (phase 6b, Hábitos), with the data behind them. */
data class Streaks(
    val strict: Int,
    val tolerant: Int,
    val thisWeek: Int,
    val goal: Int,
)

/**
 * A week meets the goal with at least [goal] training days. The current week never breaks a
 * streak while it is still open. The tolerant streak also counts weeks that overlap a pause and
 * forgives one missed week inside the run.
 */
object Habits {
    private const val MAX_WEEKS = 520

    fun streaks(
        trainingDays: Set<LocalDate>,
        pauses: List<Period>,
        goal: Int,
        today: LocalDate,
    ): Streaks {
        val monday = WeekStart.of(today)
        val met = { week: LocalDate -> trainingDays.count { it >= week && it < week.plusWeeks(1) } >= goal }
        val paused = { week: LocalDate -> pauses.any { it.start < week.plusWeeks(1) && it.end > week } }
        val current = trainingDays.count { it >= monday && it < monday.plusWeeks(1) }
        val strict = (if (met(monday)) 1 else 0) + run(monday.minusWeeks(1), met, forgive = false)
        val tolerantMet = { week: LocalDate -> met(week) || paused(week) }
        val tolerant = (if (tolerantMet(monday)) 1 else 0) + run(monday.minusWeeks(1), tolerantMet, forgive = true)
        return Streaks(strict, tolerant, current, goal)
    }

    /** Consecutive weeks back from [from] that pass [ok]; with [forgive], one gap is skipped. */
    private fun run(
        from: LocalDate,
        ok: (LocalDate) -> Boolean,
        forgive: Boolean,
    ): Int {
        var count = 0
        var spare = forgive
        var week = from
        while (count < MAX_WEEKS) {
            when {
                ok(week) -> count += 1
                spare && ok(week.minusWeeks(1)) -> spare = false
                else -> return count
            }
            week = week.minusWeeks(1)
        }
        return count
    }
}
