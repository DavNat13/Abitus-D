package com.abitusd.app.feature.train

import com.abitusd.app.core.database.planning.ProgramEntity
import com.abitusd.app.core.database.planning.RoutineEntity
import com.abitusd.app.core.database.planning.ScheduledWorkoutEntity
import com.abitusd.app.core.database.session.WorkoutSessionEntity
import com.abitusd.app.core.i18n.WeekStart
import com.abitusd.app.feature.train.ui.home.ProgramWeek
import com.abitusd.app.feature.train.ui.home.TrainHero
import com.abitusd.app.feature.train.ui.home.TrainHomeFacts
import com.abitusd.app.feature.train.ui.home.TrainHomeState
import com.abitusd.app.feature.train.ui.home.TrainWeek
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneOffset

/** Logic of the Entrenar front page: which main card shows and the live figure of each card. */
class TrainHomeTest {
    // Wednesday 9 December 2026.
    private val today = LocalDate.of(2026, 12, 9)
    private val zone = ZoneOffset.UTC

    private fun row(
        date: LocalDate,
        status: String = "planned",
        routine: String? = "r1",
    ) = ScheduledWorkoutEntity(
        id = "$date-$status",
        date = date.toString(),
        routineId = routine,
        status = status,
        updatedAt = 0,
    )

    private fun session(
        day: LocalDate,
        minutes: Long,
    ): WorkoutSessionEntity {
        val start = day.atTime(18, 0).toInstant(zone).toEpochMilli()
        val end = start + minutes * MS_PER_MIN
        return WorkoutSessionEntity(id = day.toString(), title = "s", startedAt = start, endedAt = end, updatedAt = 0)
    }

    @Test
    fun heroPrefersTheRunningSessionThenTodayThenTheWeek() {
        val planned = row(today)
        assertEquals(TrainHero.ACTIVE, TrainHomeFacts.hero("Upper", planned))
        assertEquals(TrainHero.TODAY, TrainHomeFacts.hero(null, planned))
        assertEquals(TrainHero.WEEK, TrainHomeFacts.hero(null, null))
        assertEquals(TrainHero.WEEK, TrainHomeState().hero)
    }

    @Test
    fun todayAndNextSkipDoneSkippedAndRestRows() {
        val rows =
            listOf(
                row(today, status = "done"),
                row(today.plusDays(1), routine = null),
                row(today.plusDays(3)),
                row(today.plusDays(2), status = "skipped"),
                row(today.plusDays(5)),
            )
        assertNull(TrainHomeFacts.todayPlanned(rows, today))
        assertEquals(today.plusDays(3).toString(), TrainHomeFacts.nextPlanned(rows, today)?.date)
        assertEquals(today.toString(), TrainHomeFacts.todayPlanned(listOf(row(today)), today)?.date)
    }

    @Test
    fun weekCountsSessionsFromTheConfiguredFirstDay() {
        WeekStart.first = DayOfWeek.MONDAY
        val sessions = listOf(session(today, 60), session(today.minusDays(2), 30), session(today.minusDays(3), 45))
        // Monday 7 December starts the week: Sunday the 6th is left out.
        assertEquals(TrainWeek(2, 5400), TrainHomeFacts.week(sessions, today, zone))
        WeekStart.first = DayOfWeek.SUNDAY
        assertEquals(TrainWeek(3, 8100), TrainHomeFacts.week(sessions, today, zone))
        WeekStart.first = DayOfWeek.MONDAY
        assertEquals(TrainWeek(), TrainHomeFacts.week(emptyList(), today, zone))
    }

    @Test
    fun lastSessionIsTheLatestDay() {
        val sessions = listOf(session(today.minusDays(4), 30), session(today.minusDays(1), 30))
        assertEquals(today.minusDays(1), TrainHomeFacts.lastSession(sessions, zone))
        assertNull(TrainHomeFacts.lastSession(emptyList(), zone))
    }

    @Test
    fun routineCountLeavesArchivedOut() {
        val routines =
            listOf(
                RoutineEntity(id = "a", name = "A", updatedAt = 0),
                RoutineEntity(id = "b", name = "B", archived = true, updatedAt = 0),
            )
        assertEquals(1, TrainHomeFacts.routineCount(routines))
    }

    @Test
    fun programWeekStaysInsideTheProgram() {
        fun program(start: LocalDate?) =
            ProgramEntity(
                id = "p",
                name = "P",
                startDate = start?.toString(),
                weeksCount = 8,
                isActive = true,
                updatedAt = 0,
            )
        assertEquals(ProgramWeek(3, 8), TrainHomeFacts.programWeek(program(today.minusDays(15)), today))
        assertEquals(ProgramWeek(1, 8), TrainHomeFacts.programWeek(program(today), today))
        assertEquals(ProgramWeek(1, 8), TrainHomeFacts.programWeek(program(today.plusDays(3)), today))
        assertEquals(ProgramWeek(8, 8), TrainHomeFacts.programWeek(program(today.minusDays(200)), today))
        assertNull(TrainHomeFacts.programWeek(program(null), today))
        assertNull(TrainHomeFacts.activeProgram(listOf(program(null))))
    }

    private companion object {
        const val MS_PER_MIN = 60_000L
    }
}
