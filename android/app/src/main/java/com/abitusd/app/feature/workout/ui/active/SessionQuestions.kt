package com.abitusd.app.feature.workout.ui.active

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.abitusd.app.feature.workout.domain.SessionGuards
import kotlinx.coroutines.launch

/** Which question of the session is open; one at a time, never chained (19e, E2). */
internal enum class Ask { NONE, LEAVE, FINISH, HISTORY, MAP }

/** Leave, finish and undo questions of the session; [close] clears the open one. */
@Composable
internal fun SessionQuestions(
    ask: Ask,
    s: ActiveSessionState,
    viewModel: ActiveSessionViewModel,
    close: () -> Unit,
    onBack: () -> Unit,
    onFinish: () -> Unit,
) {
    val sets = s.blocks.flatMap { it.sets }
    when (ask) {
        Ask.LEAVE -> {
            LeaveSessionDialog(SessionGuards.canOfferDiscard(sets), onBack, { viewModel.discard(onBack) }, close)
        }

        Ask.FINISH -> {
            val elapsed = elapsed(s.session?.startedAt, System.currentTimeMillis())
            FinishSessionDialog(SessionGuards.finishCheck(sets), elapsed, onFinish, close)
        }

        Ask.HISTORY -> {
            HistorySheet(s.canUndo, s.canRedo, viewModel::history, close)
        }

        else -> {
            Unit
        }
    }
}

/**
 * The exercise map when [open], and the removal question it leads to. Writes run in this
 * composable's scope, which outlives the sheet.
 */
@Composable
internal fun ExerciseMap(
    open: Boolean,
    s: ActiveSessionState,
    viewModel: ActiveSessionViewModel,
    close: () -> Unit,
    onAdd: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var removing by rememberSaveable { mutableStateOf<String?>(null) }
    val sessionId = s.session?.id ?: return
    if (open) {
        val actions =
            MapActions(
                onJump = {
                    viewModel.select(it)
                    close()
                },
                onMove = { from, to -> scope.launch { viewModel.exercises.move(sessionId, from, to) } },
                onRemove = {
                    close()
                    removing = it.exercise.id
                },
                onAdd = onAdd,
                onDismiss = close,
            )
        SessionMapSheet(s.blocks, actions)
    }
    s.blocks.firstOrNull { it.exercise.id == removing }?.let { block ->
        val remove = { scope.launch { viewModel.exercises.remove(sessionId, block.exercise.id) } }
        RemoveExerciseDialog(block, s.blocks.size == 1, { remove() }) { removing = null }
    }
}
