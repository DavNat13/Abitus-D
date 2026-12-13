package com.abitusd.app.feature.workout.ui.active

import androidx.compose.runtime.Composable
import com.abitusd.app.feature.workout.domain.SessionGuards

/** Which question of the session is open; one at a time, never chained (19e, E2). */
internal enum class Ask { NONE, LEAVE, FINISH, HISTORY }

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
