package com.abitusd.app.feature.train.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abitusd.app.core.database.planning.ScheduledWorkoutEntity
import com.abitusd.app.feature.train.data.CalendarRepository
import com.abitusd.app.feature.train.data.ProgramRepository
import com.abitusd.app.feature.train.data.RoutineRepository
import com.abitusd.app.feature.workout.data.WorkoutRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject

/** Everything the Entrenar front page shows: the main card and the live figure of each card. */
data class TrainHomeState(
    val activeTitle: String? = null,
    val today: ScheduledWorkoutEntity? = null,
    val todayName: String = "",
    val next: LocalDate? = null,
    val week: TrainWeek = TrainWeek(),
    val lastSession: LocalDate? = null,
    val routines: Int = 0,
    val programs: Int = 0,
    val activeProgram: String? = null,
    val programWeek: ProgramWeek? = null,
) {
    val hero: TrainHero get() = TrainHomeFacts.hero(activeTitle, today)
}

/**
 * Reads the local base only (offline-first): the session running, the next two weeks of the
 * calendar, routines, programs and the finished sessions, the same lists the screens already use.
 */
@HiltViewModel
class TrainHomeViewModel
    @Inject
    constructor(
        workouts: WorkoutRepository,
        calendar: CalendarRepository,
        routines: RoutineRepository,
        programs: ProgramRepository,
    ) : ViewModel() {
        private val day = LocalDate.now()
        private val zone = ZoneId.systemDefault()

        val state =
            combine(
                activeSession(workouts),
                calendar.between(day, day.plusDays(AHEAD_DAYS)),
                routines.routines(),
                programs.programs(),
                workouts.history(),
            ) { active, rows, routineList, programList, history ->
                val today = TrainHomeFacts.todayPlanned(rows, day)
                val program = TrainHomeFacts.activeProgram(programList)
                TrainHomeState(
                    activeTitle = active?.title,
                    today = today,
                    todayName = routineList.firstOrNull { it.id == today?.routineId }?.name.orEmpty(),
                    next = TrainHomeFacts.nextPlanned(rows, day)?.let { LocalDate.parse(it.date) },
                    week = TrainHomeFacts.week(history, day, zone),
                    lastSession = TrainHomeFacts.lastSession(history, zone),
                    routines = TrainHomeFacts.routineCount(routineList),
                    programs = programList.size,
                    activeProgram = program?.name,
                    programWeek = program?.let { TrainHomeFacts.programWeek(it, day) },
                )
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MS), TrainHomeState())

        private companion object {
            const val STOP_MS = 5_000L
            const val AHEAD_DAYS = 14L
        }
    }

@OptIn(ExperimentalCoroutinesApi::class)
private fun activeSession(workouts: WorkoutRepository) =
    workouts.active().flatMapLatest { active -> active?.let { workouts.session(it.sessionId) } ?: flowOf(null) }
