package com.abitusd.app.feature.train.ui.routines

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abitusd.app.R
import com.abitusd.app.core.database.planning.RoutineEntity
import com.abitusd.app.core.database.planning.RoutineExerciseEntity
import com.abitusd.app.core.i18n.AppLocale
import com.abitusd.app.core.navigation.UnsavedWork
import com.abitusd.app.core.navigation.trackUnsaved
import com.abitusd.app.feature.library.domain.ExerciseNames
import com.abitusd.app.feature.train.data.CalendarRepository
import com.abitusd.app.feature.train.data.RoutineRepository
import com.abitusd.app.feature.train.data.VolumeCalculator
import com.abitusd.app.feature.train.domain.PlannedSets
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Edits a routine locally; saving writes Room first and requests a sync. */
@HiltViewModel(assistedFactory = RoutineEditorViewModel.Factory::class)
class RoutineEditorViewModel
    @AssistedInject
    constructor(
        @Assisted private val routineId: String?,
        private val repository: RoutineRepository,
        private val calendar: CalendarRepository,
        private val volumes: VolumeCalculator,
        private val exerciseNames: ExerciseNames,
        private val profiles: ExerciseProfiles,
    ) : ViewModel() {
        private val locale = AppLocale.current()
        internal val mutable = MutableStateFlow(RoutineEditorState())
        val state: StateFlow<RoutineEditorState> = mutable.asStateFlow()
        private val doneChannel = Channel<String?>(Channel.BUFFERED)
        val done = doneChannel.receiveAsFlow()
        private val ready = CompletableDeferred<Unit>()
        private val workKey = "routine-${System.identityHashCode(this)}"

        init {
            viewModelScope.launch {
                val names = exerciseNames.all()
                val routine = routineId?.let { repository.routine(it) }
                val items = routineId?.let { repository.exercisesOnce(it) }.orEmpty()
                val groups = routineId?.let { repository.groups(it) }.orEmpty()
                mutable.update { it.loaded(routine, items, names, groups) }
                refreshVolume()
                ready.complete(Unit)
            }
            viewModelScope.trackUnsaved(workKey, state.map { it.changed })
        }

        override fun onCleared() {
            UnsavedWork.set(workKey, false)
        }

        /** Re-applies a draft after the process was killed; a live editor with changes ignores it. */
        fun restore(json: String) {
            viewModelScope.launch {
                ready.await()
                val draft = RoutineDraft.decode(json) ?: return@launch
                if (state.value.changed) return@launch
                mutable.update { draft.applyTo(it) }
                refreshVolume()
            }
        }

        fun editRoutine(transform: (RoutineEntity) -> RoutineEntity) =
            mutable.update { it.copy(routine = transform(it.routine), error = null, changed = true) }

        fun editItem(
            id: String,
            transform: (RoutineExerciseEntity) -> RoutineExerciseEntity,
        ) = editItems { items -> items.map { if (it.id == id) transform(it) else it } }

        /** Any change to the list (edit, reorder, remove, undo); positions follow the list on save. */
        fun editItems(change: (List<RoutineExerciseEntity>) -> List<RoutineExerciseEntity>) {
            mutable.update { s -> s.copy(items = change(s.items), changed = true) }
            viewModelScope.launch { refreshVolume() }
        }

        fun setPicking(value: Boolean) = mutable.update { it.copy(picking = value) }

        fun addExercise(exerciseId: String) {
            viewModelScope.launch {
                ready.await()
                val names = exerciseNames.all()
                val item = RoutineRepository.newExercise(state.value.routine.id, exerciseId, null)
                mutable.update { it.copy(items = it.items + item, names = names, picking = false, changed = true) }
                refreshVolume()
            }
        }

        /** Undo of Archive, still valid after the editor closed: the repository outlives it. */
        fun undoArchive(): suspend () -> Unit {
            val (id, archived) = state.value.routine.let { it.id to it.archived }
            return { repository.setArchived(id, archived) }
        }

        fun save(train: Boolean = false) {
            val s = state.value
            if (s.routine.name.isBlank()) {
                mutable.update { it.copy(error = R.string.routine_name_required) }
                return
            }
            viewModelScope.launch {
                repository.save(s.routine.copy(name = s.routine.name.trim()), s.items, s.groups)
                doneChannel.send(s.routine.id.takeIf { train })
            }
        }

        /** Puts the saved routine on one date, without leaving the editor. */
        fun scheduleOn(date: java.time.LocalDate): kotlinx.coroutines.Job =
            viewModelScope.launch { calendar.schedule(state.value.routine.id, date) }

        /** Runs an action on the saved routine and closes the editor. */
        fun run(action: RoutineAction, copySuffix: String = "") {
            val id = state.value.routine.id
            viewModelScope.launch {
                repository.perform(action, id, state.value.routine.archived, copySuffix)
                doneChannel.send(null)
            }
        }

        private suspend fun refreshVolume() {
            val volume =
                volumes.rows(
                    state.value.items.map { PlannedSets(it.exerciseId, it.targetSets ?: 0) },
                    locale,
                )
            val catalog = profiles.of(state.value.items.map { it.exerciseId })
            mutable.update { it.copy(volume = volume, profiles = catalog) }
        }

        @AssistedFactory
        interface Factory {
            fun create(routineId: String?): RoutineEditorViewModel
        }
    }
