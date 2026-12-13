package com.abitusd.app.feature.train.ui.routines

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.Notice
import com.abitusd.app.core.designsystem.component.Notices
import com.abitusd.app.core.designsystem.component.ReorderMath
import com.abitusd.app.core.designsystem.component.ReorderableColumn
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.feature.workout.ui.fields.GroupHeader

/**
 * Exercises of the routine being edited (19e, E2): reordered by dragging the handle or with the
 * up and down buttons; removing one is undone from the notice, since nothing is saved until Save.
 */
@Composable
internal fun PlannedExerciseList(
    state: RoutineEditorState,
    viewModel: RoutineEditorViewModel,
) {
    var grouping by rememberSaveable { mutableStateOf<String?>(null) }
    var editing by rememberSaveable { mutableStateOf<String?>(null) }
    var personalizing by rememberSaveable { mutableStateOf<String?>(null) }
    val undo = stringResource(R.string.notice_undo)
    val removedText = stringResource(R.string.editor_exercise_removed)
    // The undo writes into the editor's ViewModel, so the notice goes away with the editor.
    val last = remember { arrayOfNulls<Notice>(1) }
    DisposableEffect(Unit) { onDispose { last[0]?.let(Notices::dismiss) } }
    val move: (Int, Int) -> Unit = { from, to -> viewModel.editItems { ReorderMath.moved(it, from, to) } }
    ReorderableColumn(state.items, { it.id }, move) { item, index, handle, dragging ->
        val catalog = state.names[item.exerciseId].orEmpty()
        val name = item.customName.ifBlank { catalog }
        val first = item.groupId.isNotBlank() && state.items.getOrNull(index - 1)?.groupId != item.groupId
        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
        if (first) {
            val group = state.group(item.groupId)
            GroupHeader(group.kind, group.code, group.rounds, group.timeCapS, group.restS, { editing = group.code })
        }
        val indent = if (item.groupId.isBlank()) 0.dp else AppSpacing.xs
        Box(Modifier.padding(start = indent)) {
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
            onGroup = { grouping = item.id },
            onPersonalize = { personalizing = item.id },
        )
        }
        }
    }
    state.items.firstOrNull { it.id == grouping }?.let { item ->
        GroupPickSheet(
            current = item.groupId,
            groups = state.groups,
            codes = state.items.map { it.groupId }.filter { it.isNotBlank() }.distinct(),
            onJoin = {
                viewModel.join(item.id, it)
                grouping = null
            },
            onNew = {
                editing = viewModel.newGroup(item.id, it)
                grouping = null
            },
            onDismiss = { grouping = null },
        )
    }
    editing?.let { code -> GroupSettingsSheet(state.group(code), viewModel::editGroup) { editing = null } }
    state.items.firstOrNull { it.id == personalizing }?.let { item ->
        val edit: Edit = { transform -> viewModel.editItem(item.id, transform) }
        PersonalizeSheet(item, state.names[item.exerciseId].orEmpty(), edit) { personalizing = null }
    }
}
