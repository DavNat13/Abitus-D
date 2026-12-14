package com.abitusd.app.feature.cardio.domain.plan

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.ChronoUnit

data class DatedSession(
    val date: LocalDate,
    val key: String,
)

/** Where the sessions of a plan fall on the calendar. */
object PlanCalendar {
    private val DEFAULT_DAYS =
        mapOf(
            2 to setOf(DayOfWeek.TUESDAY, DayOfWeek.SATURDAY),
            3 to setOf(DayOfWeek.TUESDAY, DayOfWeek.THURSDAY, DayOfWeek.SATURDAY),
            4 to setOf(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.THURSDAY, DayOfWeek.SATURDAY),
            5 to setOf(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY, DayOfWeek.SUNDAY),
        )

    fun defaultDays(count: Int): Set<DayOfWeek> = DEFAULT_DAYS.getValue(count.coerceIn(PlanSpec.DAYS))

    /**
     * Today, or later when the target date leaves room. A date closer than the plan needs does
     * not shorten it: the progression stays the same.
     */
    fun start(
        today: LocalDate,
        target: LocalDate?,
        weeks: Int,
    ): LocalDate {
        if (target == null) return today
        val spare = ChronoUnit.WEEKS.between(today, target) - weeks
        return if (spare > 0) today.plusWeeks(spare) else today
    }

    /** One date per session, on the chosen weekdays from [from]; the race moves to [race] if later. */
    fun dates(
        spec: PlanSpec,
        days: Set<DayOfWeek>,
        from: LocalDate,
        race: LocalDate? = null,
    ): List<DatedSession> {
        require(days.size == spec.days)
        val dates = generateSequence(from) { it.plusDays(1) }.filter { it.dayOfWeek in days }.iterator()
        val dated =
            RunningPlan.weeks(spec).flatMapIndexed { week, sessions ->
                sessions.indices.map { DatedSession(dates.next(), spec.key(week, it)) }
            }
        val end = dated.last().date
        if (race == null || race.isBefore(end)) return dated
        val shift = ChronoUnit.WEEKS.between(end, race)
        val moved = dated.map { it.copy(date = it.date.plusWeeks(shift)) }
        return moved.dropLast(1) + moved.last().copy(date = race)
    }
}
