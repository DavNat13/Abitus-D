package com.abitusd.app.feature.workout.ui.active

import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch

/** The clock sheet of the running session and what each of its controls does. */
@Composable
internal fun SessionClock(
    s: ActiveSessionState,
    viewModel: ActiveSessionViewModel,
    amrap: String?,
    onAmrap: (String?) -> Unit,
    onClose: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    ClockSheet(
        s.session?.startedAt,
        s.restEndsAt,
        s.restTotalS,
        s.blocks,
        viewModel.rest.log::entries,
        s.groups.firstOrNull { it.id == amrap },
        ClockActions(
            onAdjust = { viewModel.adjustRest(it) },
            onPause = { scope.launch { viewModel.rest.togglePause() } },
            onRestart = { scope.launch { viewModel.rest.restart() } },
            onSkip = {
                onClose()
                onAmrap(null)
                viewModel.skipRest()
            },
            onStart = {
                onAmrap(null)
                scope.launch { viewModel.rest.start(it, "") }
            },
            onRound = { amrap?.let { id -> scope.launch { viewModel.groups.addRound(id) } } },
            onDismiss = onClose,
        ),
    )
}
