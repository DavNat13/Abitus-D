package com.abitusd.app.feature.workout.ui.active

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abitusd.app.BuildConfig
import com.abitusd.app.core.database.session.SetEntity
import com.abitusd.app.feature.workout.data.SessionEditor
import com.abitusd.app.feature.workout.data.SessionExerciseEditor
import com.abitusd.app.feature.workout.data.SessionGroups
import com.abitusd.app.feature.workout.data.SessionRest
import com.abitusd.app.feature.workout.data.WorkoutRepository
import com.abitusd.app.feature.workout.domain.SessionGuards
import com.abitusd.app.feature.workout.domain.SetChange
import com.abitusd.app.feature.workout.domain.UndoStack
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** The active session: one fast Room write per action, undo and redo, rest by exact alarm. */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ActiveSessionViewModel
    @Inject
    constructor(
        private val workouts: WorkoutRepository,
        val editor: SessionEditor,
        val exercises: SessionExerciseEditor,
        private val builder: SessionBlocks,
        val rest: SessionRest,
        val groups: SessionGroups,
    ) : ViewModel() {
        private val undo = UndoStack()
        private val history = MutableStateFlow(0)

        val state: StateFlow<ActiveSessionState> =
            workouts
                .active()
                .filterNotNull()
                .flatMapLatest { active ->
                    val id = active.sessionId
                    combine(workouts.session(id), workouts.exercises(id), workouts.sets(id), history) { s, e, sets, _ ->
                        SessionSnapshot(active, s, e, sets)
                    }
                }.mapLatest { snap ->
                    val blocks = builder.build(snap.session, snap.exercises, snap.sets)
                    ActiveSessionState(
                        loading = false,
                        session = snap.session,
                        blocks = blocks,
                        index = snap.active.index(blocks.size),
                        restEndsAt = snap.active.restEndsAt,
                        restTotalS = snap.active.restTotalS,
                        canUndo = undo.canUndo,
                        canRedo = undo.canRedo,
                    )
                }.flatMapLatest { s ->
                    val id = s.session?.id ?: return@flatMapLatest flowOf(s)
                    groups.observe(id).map { s.copy(groups = it) }
                }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MS), ActiveSessionState())

        fun select(index: Int) = launch { workouts.setPosition(index) }

        /** Confirms the set as it is and starts its rest; without its own rest, a default one (19e F). */
        fun confirm(
            set: SetEntity,
            before: SetEntity = set,
        ) = launch {
            val now = System.currentTimeMillis()
            val started = System.nanoTime()
            change(before, set.copy(completedAt = now, performedAt = now))
            if (BuildConfig.DEBUG) Log.d(PERF_TAG, "confirm_ms=" + (System.nanoTime() - started) / NANOS_PER_MS)
            val block = state.value.blocks.firstOrNull { it.exercise.id == set.sessionExerciseId }
            rest.start(state.value.restAfter(set, block), block?.name.orEmpty())
        }

        /** Tried and missed: done with zero reps, and rests like any other set. */
        fun fail(
            set: SetEntity,
            note: String,
        ) = confirm(set.copy(reps = 0, notes = note), set)

        fun adjustRest(seconds: Int) = launch { rest.adjust(seconds) }

        fun skipRest() = launch { rest.skip() }

        /** Field edits while typing are saved but not kept in the undo history. */
        fun edit(
            set: SetEntity,
            transform: (SetEntity) -> SetEntity,
        ) = launch { editor.update(set.id, transform) }

        fun setType(
            set: SetEntity,
            type: String,
        ) = launch { change(set, set.copy(setType = type)) }

        fun remove(set: SetEntity) = launch { change(set, set.copy(deletedAt = System.currentTimeMillis())) }

        fun removeExercise(
            sessionId: String,
            exerciseId: String,
        ) = launch { exercises.remove(sessionId, exerciseId) }

        /** Brings back a removed set from the notice's Undo; safe after the screen closed. */
        suspend fun restore(set: SetEntity) = editor.saveSet(set.copy(deletedAt = null))

        fun addSet(block: ExerciseBlock) = launch { editor.addSet(block.exercise.id, block.sets.lastOrNull()) }

        /** Throws away a session left without any set done, then [onDone] leaves the screen. */
        fun discard(onDone: () -> Unit) =
            launch {
                state.value.session?.let { workouts.discard(it) }
                onDone()
            }

        /** Undo or redo the last set change; both work offline (10f). */
        fun history(redo: Boolean) =
            launch {
                (if (redo) undo.redo() else undo.undo())?.let { editor.saveSet(it) }
                history.value++
            }

        private suspend fun change(
            before: SetEntity,
            after: SetEntity,
        ) {
            editor.saveSet(after)
            undo.record(SetChange(before, after))
            history.value++
        }

        private fun launch(block: suspend () -> Unit) {
            viewModelScope.launch { block() }
        }

        private companion object {
            const val STOP_MS = 5_000L
            const val PERF_TAG = "AbitusPerf"
            const val NANOS_PER_MS = 1_000_000L
        }
    }
