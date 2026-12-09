package com.abitusd.app.feature.workout.ui.active

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppBottomSheet
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.AppButtonStyle
import com.abitusd.app.core.designsystem.component.AppCard
import com.abitusd.app.core.designsystem.component.DragHandle
import com.abitusd.app.core.designsystem.component.MenuAction
import com.abitusd.app.core.designsystem.component.MoveButtons
import com.abitusd.app.core.designsystem.component.OverflowMenu
import com.abitusd.app.core.designsystem.component.ReorderableColumn
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppShapes
import com.abitusd.app.core.designsystem.theme.AppSizes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme

/** Callbacks of the exercise map; [onMove] gets the start and end positions. */
internal class MapActions(
    val onJump: (Int) -> Unit,
    val onMove: (Int, Int) -> Unit,
    val onRemove: (ExerciseBlock) -> Unit,
    val onAdd: () -> Unit,
    val onDismiss: () -> Unit,
)

/**
 * Every exercise of the session with its progress (10f): jump to it, reorder it by dragging the
 * handle or with the up and down buttons, remove it from the menu, or add another one.
 */
@Composable
internal fun SessionMapSheet(
    blocks: List<ExerciseBlock>,
    actions: MapActions,
) {
    AppBottomSheet(stringResource(R.string.workout_map), actions.onDismiss) {
        ReorderableColumn(blocks, { it.exercise.id }, actions.onMove) { block, index, handle, dragging ->
            MapItem(block, index, blocks.lastIndex, handle, dragging, actions)
        }
        AppButton(
            stringResource(R.string.workout_add_exercise),
            actions.onAdd,
            style = AppButtonStyle.Tonal,
            icon = AppIcons.Add,
        )
    }
}

@Composable
private fun MapItem(
    block: ExerciseBlock,
    index: Int,
    last: Int,
    handle: Modifier,
    dragging: Boolean,
    actions: MapActions,
) {
    val colors = AppTheme.colors
    val step: (Int) -> Unit = { delta -> actions.onMove(index, index + delta) }
    val lifted = if (dragging) Modifier.border(AppSizes.borderFocus, colors.primary, AppShapes.card) else Modifier
    AppCard(lifted, onClick = { actions.onJump(index) }) {
        Row(
            Modifier.padding(horizontal = AppSpacing.xxs, vertical = AppSpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DragHandle(block.name, index, last, step, handle)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(AppSpacing.xxxs)) {
                Text(block.name, style = AppTheme.typography.titleMedium, color = colors.textPrimary)
                val progress = stringResource(R.string.workout_sets_done, block.done, block.sets.size)
                Text(progress, style = AppTheme.typography.caption, color = colors.textSecondary)
                MoveButtons(block.name, index, last, step)
            }
            OverflowMenu(
                stringResource(R.string.common_more_actions),
                listOf(
                    MenuAction(stringResource(R.string.exercise_remove_action), AppIcons.Delete, destructive = true) {
                        actions.onRemove(block)
                    },
                ),
            )
        }
    }
}
