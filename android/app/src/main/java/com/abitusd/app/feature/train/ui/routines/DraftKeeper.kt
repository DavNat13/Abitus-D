package com.abitusd.app.feature.train.ui.routines

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.abitusd.app.feature.library.domain.CreatedExerciseInbox
import kotlinx.coroutines.flow.filterNotNull

/**
 * Keeps the editor draft in saved state (so it survives the process being killed) and adds the
 * exercise created from the picker once the form hands its id back.
 */
@Composable
internal fun DraftKeeper(
    viewModel: RoutineEditorViewModel,
    state: RoutineEditorState,
) {
    var draft by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(viewModel) { draft?.let(viewModel::restore) }
    LaunchedEffect(state.routine, state.items, state.picking, state.changed) {
        if (state.changed) draft = RoutineDraft.of(state).encode()
    }
    LaunchedEffect(viewModel) {
        CreatedExerciseInbox.pending.filterNotNull().collect {
            viewModel.addExercise(it)
            CreatedExerciseInbox.consume(it)
        }
    }
}
