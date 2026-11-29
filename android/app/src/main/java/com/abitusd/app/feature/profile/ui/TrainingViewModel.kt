package com.abitusd.app.feature.profile.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abitusd.app.feature.onboarding.data.AthleteRepository
import com.abitusd.app.feature.progress.data.AnalysisSettingsStore
import com.abitusd.app.feature.progress.data.ProgressRepository
import com.abitusd.app.feature.progress.domain.ExerciseProgress
import com.abitusd.app.feature.progress.domain.Metric
import com.abitusd.app.feature.progress.domain.TrainingAge
import com.abitusd.app.feature.progress.domain.TrainingAgeCalc
import com.abitusd.app.feature.workout.data.WorkoutRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import java.time.ZoneId
import javax.inject.Inject

/** One highlighted record: the exercise and its best estimated one-rep max. */
data class RecordHighlight(
    val name: String,
    val bestE1rm: Double,
)

data class TrainingState(
    val age: TrainingAge? = null,
    val records: List<RecordHighlight> = emptyList(),
)

/** Training age, level and the top records for Profile (phase 6, 18b item 4); all local. */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class TrainingViewModel
    @Inject
    constructor(
        workouts: WorkoutRepository,
        athletes: AthleteRepository,
        progress: ProgressRepository,
        settings: AnalysisSettingsStore,
    ) : ViewModel() {
        val state: StateFlow<TrainingState> =
            combine(
                workouts.history(),
                athletes.profile,
                progress.trained,
                settings.settings,
            ) { sessions, profile, trained, s ->
                Triple(sessions.map { it.startedAt }, profile?.trainingYears, trained to s)
            }.mapLatest { (starts, years, rest) ->
                val (trained, s) = rest
                val names = progress.nameMap()
                val records =
                    trained
                        .filter { ExerciseProgress.metricOf(it.metricType) == Metric.E1RM }
                        .mapNotNull { e ->
                            progress
                                .records(
                                    e,
                                    s.formula,
                                ).bestE1rm
                                ?.let { RecordHighlight(names[e.exerciseId].orEmpty(), it) }
                        }.sortedByDescending { it.bestE1rm }
                        .take(TOP)
                TrainingState(
                    TrainingAgeCalc.of(starts, years, System.currentTimeMillis(), ZoneId.systemDefault()),
                    records,
                )
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MS), TrainingState())

        private companion object {
            const val TOP = 3
            const val STOP_MS = 5_000L
        }
    }
