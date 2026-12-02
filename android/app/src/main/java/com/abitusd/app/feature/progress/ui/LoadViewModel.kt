package com.abitusd.app.feature.progress.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abitusd.app.core.database.AbitusDatabase
import com.abitusd.app.core.i18n.WeekStart
import com.abitusd.app.feature.progress.data.activeBlockPeriods
import com.abitusd.app.feature.progress.domain.Adherence
import com.abitusd.app.feature.progress.domain.Compliance
import com.abitusd.app.feature.progress.domain.Load
import com.abitusd.app.feature.progress.domain.LoadSession
import com.abitusd.app.feature.progress.domain.PlannedDay
import com.abitusd.app.feature.progress.domain.WeekLoad
import com.abitusd.app.feature.train.data.BlockRepository
import com.abitusd.app.feature.train.data.ProgramRepository
import com.abitusd.app.feature.workout.data.WorkoutRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters
import javax.inject.Inject

data class LoadState(
    val week: WeekLoad? = null,
    val previous: WeekLoad? = null,
    val planWeek: Adherence = Adherence(0, 0),
    val planBlock: Adherence? = null,
    val blockNumber: Int = 0,
)

/** Internal load (sRPE, monotony, strain) and plan adherence for Resumen (phase 6b). */
@HiltViewModel
class LoadViewModel
    @Inject
    constructor(
        workouts: WorkoutRepository,
        database: AbitusDatabase,
        programs: ProgramRepository,
        blocks: BlockRepository,
    ) : ViewModel() {
        private val zone = ZoneId.systemDefault()
        private val today = LocalDate.now()
        private val monday = WeekStart.of(today)
        private val scheduled =
            database.planningDao().scheduledBetween(today.minusYears(1).toString(), today.toString())

        val state: StateFlow<LoadState> =
            combine(workouts.history(), scheduled, activeBlockPeriods(programs, blocks)) { sessions, plan, periods ->
                val load = sessions.map { LoadSession(it.startedAt, it.endedAt, it.sessionRpe) }
                val days = plan.map { PlannedDay(LocalDate.parse(it.date), it.status == STATUS_DONE) }
                val index = periods.indexOfFirst { !today.isBefore(it.start) && today.isBefore(it.end) }
                val block = periods.getOrNull(index)
                LoadState(
                    Load.week(load, monday, zone),
                    Load.week(load, monday.minusWeeks(1), zone),
                    Compliance.between(days, monday, monday.plusDays(LAST_DAY), today),
                    block?.let { Compliance.between(days, it.start, it.end.minusDays(1), today) },
                    index + 1,
                )
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MS), LoadState())

        private companion object {
            const val STATUS_DONE = "done"
            const val LAST_DAY = 6L
            const val STOP_MS = 5_000L
        }
    }
