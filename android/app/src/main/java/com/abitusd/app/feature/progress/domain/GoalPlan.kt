package com.abitusd.app.feature.progress.domain

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit

enum class GoalStatus { ON_TRACK, BEHIND, ACHIEVED, EXPIRED }

data class GoalProgress(
    val status: GoalStatus,
    val current: Double,
    /** Where a straight line from the start to the target would be today. */
    val expected: Double,
    val weeksLeft: Int,
    val perWeek: Double,
    val fraction: Float,
)

/**
 * A dated goal against the sessions already done. The straight route and the two margins are own
 * criteria, not a training prescription: the screen only reports.
 */
object GoalPlan {
    private const val RECENT_DAYS = 28L
    private const val TOLERANCE = 0.02
    private const val HARD_WEEKLY = 0.02
    private const val DAYS = 7

    fun progress(
        start: Double,
        target: Double,
        startedOn: LocalDate,
        dueOn: LocalDate,
        points: List<SessionPoint>,
        today: LocalDate,
        zone: ZoneId = ZoneId.systemDefault(),
    ): GoalProgress {
        val dated = points.map { Instant.ofEpochMilli(it.at).atZone(zone).toLocalDate() to it.value }
        val achieved = dated.any { it.first in startedOn..dueOn && it.second >= target }
        val recent = dated.filter { it.first >= today.minusDays(RECENT_DAYS) }.maxOfOrNull { it.second }
        val current = recent ?: dated.maxByOrNull { it.first }?.second ?: start
        val total = ChronoUnit.DAYS.between(startedOn, dueOn).coerceAtLeast(1)
        val gone = ChronoUnit.DAYS.between(startedOn, today).coerceIn(0, total)
        val expected = start + (target - start) * gone / total
        val left = ChronoUnit.DAYS.between(today, dueOn).coerceAtLeast(0)
        val weeks = ((left + DAYS - 1) / DAYS).toInt()
        val status =
            when {
                achieved -> GoalStatus.ACHIEVED
                today > dueOn -> GoalStatus.EXPIRED
                current < expected - target * TOLERANCE -> GoalStatus.BEHIND
                else -> GoalStatus.ON_TRACK
            }
        val span = (target - start).takeIf { it > 0 } ?: 1.0
        val fraction = if (achieved) 1f else ((current - start) / span).toFloat().coerceIn(0f, 1f)
        val perWeek = (target - current).coerceAtLeast(0.0) / weeks.coerceAtLeast(1)
        return GoalProgress(status, current, expected, weeks, perWeek, fraction)
    }

    /** A rise of more than 2 % of the starting mark every week is rarely kept up. */
    fun isHardPace(
        start: Double,
        target: Double,
        weeks: Int,
    ): Boolean = start > 0 && weeks > 0 && (target - start) / start / weeks > HARD_WEEKLY
}
