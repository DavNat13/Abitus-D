package com.abitusd.app.feature.progress.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abitusd.app.core.database.AbitusDatabase
import com.abitusd.app.feature.progress.data.ProgressRepository
import com.abitusd.app.feature.progress.domain.ExerciseProgress
import com.abitusd.app.feature.progress.domain.Metric
import com.abitusd.app.feature.progress.domain.SkillState
import com.abitusd.app.feature.progress.domain.SkillStep
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class Skill(
    val exerciseId: String,
    val name: String,
    val metric: Metric,
    val state: SkillState,
    val easier: List<String>,
    val harder: List<String>,
)

/** Trained bodyweight exercises that have a next step in the catalog. */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class SkillsViewModel
    @Inject
    constructor(
        database: AbitusDatabase,
        repository: ProgressRepository,
    ) : ViewModel() {
        private val sets = database.progressDao()
        private val relations = database.periodizationDao()

        /** Null while loading; empty when no trained exercise has a progression. */
        val state =
            repository.trained
                .mapLatest { trained ->
                    val names = repository.nameMap()
                    val own = trained.filter { it.metricType != WEIGHTED }
                    val links = relations.stepRelations(own.map { it.exerciseId }).groupBy { it.exerciseId }
                    own.mapNotNull { t ->
                        val mine = links[t.exerciseId].orEmpty()
                        fun named(type: String) = mine.filter { it.type == type }.mapNotNull { names[it.relatedId] }
                        val harder = named("progression")
                        if (harder.isEmpty()) return@mapNotNull null
                        val metric = ExerciseProgress.metricOf(t.metricType).let {
                            if (it == Metric.E1RM) Metric.REPS else it
                        }
                        Skill(
                            t.exerciseId,
                            names[t.exerciseId].orEmpty(),
                            metric,
                            SkillStep.of(sets.workSets(t.exerciseId), metric),
                            named("regression"),
                            harder,
                        )
                    }.sortedByDescending { it.state.ready }
                }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MS), null)

        private companion object {
            const val WEIGHTED = "weight_reps"
            const val STOP_MS = 5_000L
        }
    }
