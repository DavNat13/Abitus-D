package com.abitusd.app.feature.cardio.ui.plan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abitusd.app.core.database.athlete.AthleteProfileEntity
import com.abitusd.app.core.database.planning.ScheduledWorkoutEntity
import com.abitusd.app.feature.cardio.data.PlanRepository
import com.abitusd.app.feature.cardio.domain.plan.DatedSession
import com.abitusd.app.feature.onboarding.data.AthleteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PlanState(
    val loading: Boolean = true,
    val profile: AthleteProfileEntity? = null,
    /** Days of the plan, done and pending; empty when there is no pending day. */
    val days: List<ScheduledWorkoutEntity> = emptyList(),
)

@HiltViewModel
class PlanViewModel
    @Inject
    constructor(
        athletes: AthleteRepository,
        private val plan: PlanRepository,
    ) : ViewModel() {
        val state =
            combine(athletes.profile, plan.days) { profile, days ->
                PlanState(false, profile, days.takeIf { list -> list.any { it.status == "planned" } }.orEmpty())
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MS), PlanState())

        fun accept(sessions: List<DatedSession>) {
            viewModelScope.launch { plan.accept(sessions) }
        }

        fun cancel() {
            viewModelScope.launch { plan.cancel() }
        }

        private companion object {
            const val STOP_MS = 5_000L
        }
    }
