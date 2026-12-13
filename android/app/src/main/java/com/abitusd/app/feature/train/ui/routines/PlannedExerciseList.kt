package com.abitusd.app.feature.train.ui.routines

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.Notice
import com.abitusd.app.core.designsystem.component.Notices
import com.abitusd.app.core.designsystem.component.ReorderMath
import com.abitusd.app.core.designsystem.component.ReorderableColumn

/**
 * Exercises of the routine being edited (19e, E2): reordered by dragging the handle or with the
 * up and down buttons; removing one is undone from the notice, since nothing is saved until Save.
 */
@Composable
internal fun PlannedExerciseList(
    state: RoutineEditorState,
    viewModel: RoutineEditorViewModel,
) {
    val undo = stringResource(R.string.notice_undo)
    val removedText = stringResource(R.string.editor_exercise_removed)
    // The undo writes into the editor's ViewModel, so the notice goes away with the editor.
    val last = remember { arrayOfNulls<Notice>(1) }
    DisposableEffect(Unit) { onDispose { last[0]?.let(Notices::dismiss) } }
    val move: (Int, Int) -> Unit = { from, to -> viewModel.editItems { ReorderMath.moved(it, from, to) } }
    ReorderableColumn(state.items, { it.id }, move) { item, index, handle, dragging ->
        val name = state.names[item.exerciseId].orEmpty()
        PlannedExerciseCard(
            item = item,
            name = name,
            profile = state.profiles[item.exerciseId] ?: ExerciseProfile(),
            order = ItemOrder(index, state.items.lastIndex, handle, dragging) { delta -> move(index, index + delta) },
            onEdit = { transform -> viewModel.editItem(item.id, transform) },
            onRemove = {
                viewModel.editItems { list -> list.filterNot { it.id == item.id } }
                val notice =
                    Notice(removedText.format(name), undo) {
                        viewModel.editItems { it.toMutableList().apply { add(index.coerceAtMost(size), item) } }
                    }
                last[0] = notice
                Notices.show(notice)
            },
        )
    }
}
