package com.abitusd.app.feature.home.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abitusd.app.core.database.AbitusDatabase
import com.abitusd.app.feature.cardio.data.CardioRecorder
import com.abitusd.app.feature.cardio.data.PoolSession
import com.abitusd.app.feature.cardio.domain.Ongoing
import com.abitusd.app.feature.workout.data.WorkoutRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/** The activity in progress for the persistent bar and for the return to Inicio after a long absence. */
@HiltViewModel
class OngoingViewModel
    @Inject
    constructor(
        database: AbitusDatabase,
        workouts: WorkoutRepository,
        private val recorder: CardioRecorder,
        private val pool: PoolSession,
    ) : ViewModel() {
        @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
        private val gym =
            workouts.active().flatMapLatest { active ->
                active?.let { a -> workouts.session(a.sessionId).map { it?.title.orEmpty() } } ?: flowOf(null)
            }

        val state =
            combine(database.cardioDao().activeFlow(), pool.state, gym) { gps, swim, title ->
                Ongoing.of(gps?.activity, swim?.laps?.size, title)
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MS), null)

        /** Read when the app comes back: a GPS activity or a pool swim is still running. */
        fun isLive(): Boolean =
            recorder.state.value != null ||
                pool.state.value != null ||
                state.value?.keepsPlace == true

        /** A pool swim is in progress: a GPS shortcut must not stack over it. */
        fun isPoolLive(): Boolean = pool.state.value != null

        private companion object {
            const val STOP_MS = 5_000L
        }
    }
