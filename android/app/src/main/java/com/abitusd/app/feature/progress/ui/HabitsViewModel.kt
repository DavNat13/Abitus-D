package com.abitusd.app.feature.progress.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abitusd.app.core.database.AbitusDatabase
import com.abitusd.app.core.database.progress.TrainingPauseEntity
import com.abitusd.app.core.i18n.AppLocale
import com.abitusd.app.core.sync.SyncScheduler
import com.abitusd.app.feature.onboarding.data.AthleteRepository
import com.abitusd.app.feature.progress.data.AnalysisSettingsStore
import com.abitusd.app.feature.progress.domain.Habits
import com.abitusd.app.feature.progress.domain.Period
import com.abitusd.app.feature.progress.domain.Streaks
import com.abitusd.app.feature.train.data.VolumeCalculator
import com.abitusd.app.feature.train.domain.PlannedSets
import com.abitusd.app.feature.workout.data.WorkoutRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID
import javax.inject.Inject

/** One neglected muscle with its data: sets in the last 7 days and days per week trained. */
data class MuscleHabit(
    val name: String,
    val sets: Double,
    val perWeek: Double,
)

data class HabitsState(
    val streaks: Streaks? = null,
    val trainToday: List<MuscleHabit> = emptyList(),
    val minSets: Int = 10,
    val paused: Boolean = false,
)

/** Habits of Resumen (phase 6b): streaks, weekly goal, what to train today and frequency. */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HabitsViewModel
    @Inject
    constructor(
        workouts: WorkoutRepository,
        athletes: AthleteRepository,
        settings: AnalysisSettingsStore,
        private val database: AbitusDatabase,
        private val volume: VolumeCalculator,
        private val scheduler: SyncScheduler,
    ) : ViewModel() {
        private val zone = ZoneId.systemDefault()
        private val pauses = database.assessmentDao()
        private val neglect = NeglectedMuscles(database, volume, zone)

        val state: StateFlow<HabitsState> =
            combine(
                workouts.history(),
                athletes.profile,
                settings.settings,
                pauses.pauses(),
            ) { sessions, profile, s, p ->
                Input(sessions.map { it.startedAt }, profile?.daysPerWeek ?: DEFAULT_GOAL, s.minWeeklySets, p)
            }.mapLatest { input ->
                val today = LocalDate.now()
                val days = input.starts.map { Instant.ofEpochMilli(it).atZone(zone).toLocalDate() }.toSet()
                val periods =
                    input.pauses.map {
                        Period(
                            LocalDate.parse(it.startsOn),
                            LocalDate.parse(it.endsOn).plusDays(1),
                        )
                    }
                HabitsState(
                    Habits.streaks(days, periods, input.goal, today),
                    neglect.trainToday(today, input.minSets),
                    input.minSets,
                    periods.any { today >= it.start && today < it.end },
                )
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MS), HabitsState())

        /** Pauses training for [weeks] weeks from today; the tolerant streak skips those days. */
        fun pause(
            weeks: Int,
            reason: String,
        ) = viewModelScope.launch {
            val today = LocalDate.now()
            val row =
                TrainingPauseEntity(
                    UUID.randomUUID().toString(),
                    today.toString(),
                    today.plusWeeks(weeks.toLong()).minusDays(1).toString(),
                    reason.take(MAX_REASON),
                    System.currentTimeMillis(),
                    dirty = true,
                )
            pauses.upsertPauses(listOf(row))
            scheduler.requestSync()
        }

        private data class Input(
            val starts: List<Long>,
            val goal: Int,
            val minSets: Int,
            val pauses: List<TrainingPauseEntity>,
        )

        private companion object {
            const val DEFAULT_GOAL = 3
            const val WEEK = 7L
            const val FREQUENCY_DAYS = 28
            const val TOP = 3
            const val MAX_REASON = 80
            const val STOP_MS = 5_000L
        }
    }
