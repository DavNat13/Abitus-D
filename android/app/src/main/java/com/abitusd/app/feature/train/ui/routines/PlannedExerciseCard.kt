package com.abitusd.app.feature.train.ui.routines

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import com.abitusd.app.R
import com.abitusd.app.core.database.planning.RoutineExerciseEntity
import com.abitusd.app.core.designsystem.component.AppCard
import com.abitusd.app.core.designsystem.component.DragHandle
import com.abitusd.app.core.designsystem.component.MenuAction
import com.abitusd.app.core.designsystem.component.OverflowMenu
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.icon.RoutineIcons
import com.abitusd.app.core.designsystem.theme.AppShapes
import com.abitusd.app.core.designsystem.theme.AppSizes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme

/**
 * One planned exercise: drag handle, order or superset letter, name with move up and down
 * buttons, the remove action, then its targets. [handle] carries the drag gesture.
 */
@Composable
fun PlannedExerciseCard(
    item: RoutineExerciseEntity,
    name: String,
    profile: ExerciseProfile,
    order: ItemOrder,
    onEdit: ((RoutineExerciseEntity) -> RoutineExerciseEntity) -> Unit,
    onRemove: () -> Unit,
    onGroup: () -> Unit,
    onPersonalize: () -> Unit,
) {
    val colors = AppTheme.colors
    val up = MenuAction(stringResource(R.string.routine_move_up), AppIcons.MoveUp) { order.onMove(-1) }
    val down = MenuAction(stringResource(R.string.routine_move_down), AppIcons.MoveDown) { order.onMove(1) }
    val actions =
        listOfNotNull(
            up.takeIf { order.index > 0 },
            down.takeIf { order.index < order.last },
            MenuAction(stringResource(R.string.personalize), AppIcons.Edit, onClick = onPersonalize),
            MenuAction(stringResource(R.string.group_menu), RoutineIcons.Group, onClick = onGroup),
            MenuAction(stringResource(R.string.routine_remove), AppIcons.Delete, true, onRemove),
        )
    // A new exercise opens so its sets can be set right away (review, 19c).
    val fresh = item.targetRepsMin == null && item.targetDurationS == null && item.setPlan.isEmpty()
    var expanded by rememberSaveable(item.id) { mutableStateOf(fresh) }
    val state = stringResource(if (expanded) R.string.state_expanded else R.string.state_collapsed)
    val lifted = if (order.dragging) Modifier.border(AppSizes.borderFocus, colors.primary, AppShapes.card) else Modifier
    AppCard(lifted) {
        Column(
            Modifier.padding(start = AppSpacing.xxs, end = AppSpacing.xxs, top = AppSpacing.sm, bottom = AppSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            Row(
                Modifier
                    .clickable(role = Role.Button, onClickLabel = stringResource(R.string.routine_toggle_targets)) {
                        expanded =
                            !expanded
                    }.semantics { stateDescription = state },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
            ) {
                DragHandle(name, order.index, order.last, order.onMove, order.handle)
                Column(Modifier.weight(1f).padding(vertical = AppSpacing.xxs)) {
                    Text(name, style = AppTheme.typography.titleMedium, color = colors.textPrimary)
                    Text(
                        targetsSummary(item, profile),
                        style = AppTheme.typography.caption,
                        color = colors.textSecondary,
                    )
                }
                OverflowMenu(stringResource(R.string.common_more_actions), actions)
            }
            if (expanded) {
                Column(Modifier.padding(horizontal = AppSpacing.sm)) {
                    PlannedSetList(item, name, profile, onEdit)
                }
            }
        }
    }
}

/** Place of a card in a reorderable list; [onMove] gets -1 or 1. */
class ItemOrder(
    val index: Int,
    val last: Int,
    val handle: Modifier,
    val dragging: Boolean,
    val onMove: (Int) -> Unit,
)
