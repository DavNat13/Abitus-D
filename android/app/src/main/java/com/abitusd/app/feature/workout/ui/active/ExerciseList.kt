package com.abitusd.app.feature.workout.ui.active

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.abitusd.app.core.database.planning.SessionGroupEntity
import com.abitusd.app.core.designsystem.component.ReorderableColumn
import com.abitusd.app.core.designsystem.theme.AppSpacing
import kotlinx.coroutines.launch

/** Every exercise of the session, one card under the other, reordered by dragging. */
@Composable
internal fun ExerciseList(
    s: ActiveSessionState,
    viewModel: ActiveSessionViewModel,
    open: String?,
    onOpen: (String) -> Unit,
    onStartAmrap: (SessionGroupEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    val sessionId = s.session?.id ?: return
    val move: (Int, Int) -> Unit = { from, to -> scope.launch { viewModel.exercises.move(sessionId, from, to) } }
    Column(
        modifier.verticalScroll(rememberScrollState()).padding(AppSpacing.md),
    ) {
        ReorderableColumn(s.blocks, { it.exercise.id }, move) { block, index, handle, dragging ->
            val place =
                CardPlace(index, s.blocks.lastIndex, handle, dragging) { delta -> move(index, index + delta) }
            val id = block.exercise.id
            val code = block.exercise.groupId
            val first = code.isNotBlank() && s.blocks.getOrNull(index - 1)?.exercise?.groupId != code
            Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                if (first) SessionGroupHeader(s, code, { scope.launch { viewModel.groups.addRound(it) } }, onStartAmrap)
                Box(Modifier.padding(start = if (code.isBlank()) 0.dp else AppSpacing.xs)) {
                    ExerciseCard(block, place, id == open, { onOpen(if (id == open) "" else id) }, viewModel)
                }
            }
        }
    }
}
