package com.abitusd.app.feature.train.ui.routines

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import com.abitusd.app.core.designsystem.component.AppTextField
import com.abitusd.app.core.designsystem.component.DragHandle
import com.abitusd.app.core.designsystem.component.MenuAction
import com.abitusd.app.core.designsystem.component.MoveButtons
import com.abitusd.app.core.designsystem.component.OverflowMenu
import com.abitusd.app.core.designsystem.icon.AppIcons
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
) {
    val colors = AppTheme.colors
    val actions = listOf(MenuAction(stringResource(R.string.routine_remove), AppIcons.Delete, true, onRemove))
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
                val superset = item.groupId.isNotBlank()
                Box(
                    Modifier
                        .size(AppSizes.headerBadge)
                        .background(if (superset) colors.primary else colors.primaryContainer, AppShapes.pill),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        if (superset) item.groupId else (order.index + 1).toString(),
                        style = AppTheme.typography.label,
                        color = if (superset) colors.onPrimary else colors.onPrimaryContainer,
                    )
                }
                Column(Modifier.weight(1f)) {
                    Text(name, style = AppTheme.typography.titleMedium, color = colors.textPrimary)
                    if (superset) {
                        Text(
                            stringResource(R.string.routine_superset, item.groupId),
                            style = AppTheme.typography.caption,
                            color = colors.primary,
                        )
                    }
                    if (!expanded) {
                        Text(
                            targetsSummary(item, profile),
                            style = AppTheme.typography.caption,
                            color = colors.textSecondary,
                        )
                    }
                    MoveButtons(name, order.index, order.last, order.onMove)
                }
                OverflowMenu(stringResource(R.string.common_more_actions), actions)
            }
            if (expanded) {
                Column(Modifier.padding(horizontal = AppSpacing.sm)) {
                    PlannedSetList(item, profile, onEdit)
                    GroupField(item, onEdit)
                }
            }
        }
    }
}

/** Superset letter; grouping gets its own element in stage 3 (19h). */
@Composable
private fun GroupField(
    item: RoutineExerciseEntity,
    onEdit: Edit,
) {
    AppTextField(
        value = item.groupId,
        onValueChange = { input -> onEdit { it.copy(groupId = input.filter(Char::isLetter).take(1).uppercase()) } },
        label = stringResource(R.string.routine_group),
    )
}

/** Place of a card in a reorderable list; [onMove] gets -1 or 1. */
class ItemOrder(
    val index: Int,
    val last: Int,
    val handle: Modifier,
    val dragging: Boolean,
    val onMove: (Int) -> Unit,
)
