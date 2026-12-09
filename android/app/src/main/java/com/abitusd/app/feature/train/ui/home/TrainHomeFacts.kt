package com.abitusd.app.feature.train.ui.home

import com.abitusd.app.core.database.planning.ProgramEntity
import com.abitusd.app.core.database.planning.RoutineEntity
import com.abitusd.app.core.database.planning.ScheduledWorkoutEntity
import com.abitusd.app.core.database.session.WorkoutSessionEntity
import com.abitusd.app.core.i18n.WeekStart
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit

/** What the main card of Entrenar shows: the session running, today's planned one or the week. */
enum class TrainHero { ACTIVE, TODAY, WEEK }

/** Finished sessions of the current week and the time spent in them. */
data class TrainWeek(
    val sessions: Int = 0,
    val seconds: Long = 0,
)

/** Week of the active program, 1-based, and its length. */
data class ProgramWeek(
    val week: Int,
    val total: Int,
)

/** Choices and live figures of the Entrenar front page, kept apart so they can be tested. */
internal object TrainHomeFacts {
    private const val PLANNED = "planned"
    private const val DAYS_PER_WEEK = 7L
    private const val MS_PER_S = 1000L

    fun hero(
        activeTitle: String?,
        today: ScheduledWorkoutEntity?,
    ): TrainHero =
        when {
            activeTitle != null -> TrainHero.ACTIVE
            today != null -> TrainHero.TODAY
            else -> TrainHero.WEEK
        }

    /** The routine planned for [today] that is still to do. */
    fun todayPlanned(
        rows: List<ScheduledWorkoutEntity>,
        today: LocalDate,
    ): ScheduledWorkoutEntity? = rows.firstOrNull { it.isPending() && LocalDate.parse(it.date) == today }

    /** The first routine planned after [today]. */
    fun nextPlanned(
        rows: List<ScheduledWorkoutEntity>,
        today: LocalDate,
    ): ScheduledWorkoutEntity? =
        rows.filter { it.isPending() && LocalDate.parse(it.date).isAfter(today) }.minByOrNull { it.date }

    /** Sessions finished from the first day of this week (user setting) up to now. */
    fun week(
        sessions: List<WorkoutSessionEntity>,
        today: LocalDate,
        zone: ZoneId,
    ): TrainWeek {
        val start = WeekStart.of(today)
        val inWeek = sessions.filter { !dayOf(it.startedAt, zone).isBefore(start) }
        val seconds = inWeek.sumOf { s -> s.endedAt?.let { (it - s.startedAt).coerceAtLeast(0) / MS_PER_S } ?: 0L }
        return TrainWeek(inWeek.size, seconds)
    }

    /** Day of the latest finished session, or null without history. */
    fun lastSession(
        sessions: List<WorkoutSessionEntity>,
        zone: ZoneId,
    ): LocalDate? = sessions.maxByOrNull { it.startedAt }?.let { dayOf(it.startedAt, zone) }

    /** Routines in use; archived ones do not count. */
    fun routineCount(routines: List<RoutineEntity>): Int = routines.count { !it.archived }

    /** The active program that has a start date. */
    fun activeProgram(programs: List<ProgramEntity>): ProgramEntity? =
        programs.firstOrNull { it.isActive && it.startDate != null }

    /** Week of [program] that [today] falls in, kept between the first and the last one. */
    fun programWeek(
        program: ProgramEntity,
        today: LocalDate,
    ): ProgramWeek? {
        val start = program.startDate?.let(LocalDate::parse) ?: return null
        val total = program.weeksCount.coerceAtLeast(1)
        val week = ChronoUnit.DAYS.between(start, today) / DAYS_PER_WEEK + 1
        return ProgramWeek(week.coerceIn(1L, total.toLong()).toInt(), total)
    }

    private fun ScheduledWorkoutEntity.isPending() = status == PLANNED && routineId != null

    private fun dayOf(
        epochMs: Long,
        zone: ZoneId,
    ): LocalDate = Instant.ofEpochMilli(epochMs).atZone(zone).toLocalDate()
}
