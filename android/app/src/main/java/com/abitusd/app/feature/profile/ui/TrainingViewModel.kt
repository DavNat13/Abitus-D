package com.abitusd.app.feature.profile.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abitusd.app.core.database.AbitusDatabase
import com.abitusd.app.core.database.progress.TrainedExercise
import com.abitusd.app.core.i18n.AppLocale
import com.abitusd.app.feature.onboarding.data.AthleteRepository
import com.abitusd.app.feature.progress.data.AnalysisSettingsStore
import com.abitusd.app.feature.progress.data.ProgressRepository
import com.abitusd.app.feature.progress.domain.ExerciseProgress
import com.abitusd.app.feature.progress.domain.Metric
import com.abitusd.app.feature.progress.domain.OneRmFormula
import com.abitusd.app.feature.progress.domain.TrainingAge
import com.abitusd.app.feature.progress.domain.TrainingAgeCalc
import com.abitusd.app.feature.workout.data.WorkoutRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import java.time.ZoneId
import javax.inject.Inject

/** One highlighted record: the exercise and its best estimated one-rep max. */
data class RecordHighlight(
    val name: String,
    val bestE1rm: Double,
)

/** Best reps or best time of one bodyweight exercise (18b item 7). */
data class BodyweightRecord(
    val name: String,
    val maxReps: Int?,
    val maxDurationS: Int?,
)

/** Bodyweight records of one discipline, such as calisthenics. */
data class DisciplineRecords(
    val discipline: String,
    val records: List<BodyweightRecord>,
)

data class TrainingState(
    val age: TrainingAge? = null,
    val records: List<RecordHighlight> = emptyList(),
    val bodyweight: List<DisciplineRecords> = emptyList(),
)

/** Training age, level and the top records for Profile (phase 6, 18b item 4); all local. */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class TrainingViewModel
    @Inject
    constructor(
        workouts: WorkoutRepository,
        athletes: AthleteRepository,
        private val progress: ProgressRepository,
        settings: AnalysisSettingsStore,
        database: AbitusDatabase,
    ) : ViewModel() {
        private val library = database.libraryDao()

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
                    bodyweightRecords(
                        trained.filter { ExerciseProgress.metricOf(it.metricType) != Metric.E1RM },
                        s.formula,
                        names,
                    ),
                )
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MS), TrainingState())

        /** Max reps or time of each bodyweight exercise, grouped by its discipline. */
        private suspend fun bodyweightRecords(
            exercises: List<TrainedExercise>,
            formula: OneRmFormula,
            names: Map<String, String>,
        ): List<DisciplineRecords> {
            val disciplines = library.disciplines(AppLocale.current()).first().associate { it.id to it.name }
            return exercises
                .mapNotNull { e ->
                    val r = progress.records(e, formula)
                    if (r.maxReps == null && r.maxDurationS == null) return@mapNotNull null
                    val discipline =
                        library
                            .exercise(
                                e.exerciseId,
                            ).first()
                            ?.disciplineId
                            ?.let(disciplines::get)
                            .orEmpty()
                    discipline to BodyweightRecord(names[e.exerciseId].orEmpty(), r.maxReps, r.maxDurationS)
                }.groupBy({ it.first }, { it.second })
                .map { (discipline, list) -> DisciplineRecords(discipline, list.sortedBy { it.name }) }
                .sortedBy { it.discipline }
        }

        private companion object {
            const val TOP = 3
            const val STOP_MS = 5_000L
        }
    }
