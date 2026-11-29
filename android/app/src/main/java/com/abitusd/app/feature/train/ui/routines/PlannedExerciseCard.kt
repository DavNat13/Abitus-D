package com.abitusd.app.feature.train.ui.routines

import androidx.compose.foundation.background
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
import com.abitusd.app.core.designsystem.component.MenuAction
import com.abitusd.app.core.designsystem.component.NumberField
import com.abitusd.app.core.designsystem.component.OverflowMenu
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppShapes
import com.abitusd.app.core.designsystem.theme.AppSizes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme

/** One planned exercise: header with order or superset letter and actions, then its targets. */
@Composable
fun PlannedExerciseCard(
    item: RoutineExerciseEntity,
    name: String,
    position: Int,
    isFirst: Boolean,
    isLast: Boolean,
    onEdit: ((RoutineExerciseEntity) -> RoutineExerciseEntity) -> Unit,
    onMove: (Int) -> Unit,
    onRemove: () -> Unit,
) {
    val colors = AppTheme.colors
    val up = stringResource(R.string.routine_move_up)
    val down = stringResource(R.string.routine_move_down)
    val remove = stringResource(R.string.routine_remove)
    val actions =
        buildList {
            if (!isFirst) add(MenuAction(up, AppIcons.MoveUp) { onMove(-1) })
            if (!isLast) add(MenuAction(down, AppIcons.MoveDown) { onMove(1) })
            add(MenuAction(remove, AppIcons.Delete, destructive = true, onClick = onRemove))
        }
    // A new exercise without targets opens so they can be set right away (review, 19c).
    val noTargets =
        listOfNotNull(
            item.targetSets,
            item.targetRepsMin,
            item.targetRepsMax,
            item.targetLoadKg,
            item.restSeconds,
        ).isEmpty()
    var expanded by rememberSaveable(item.id) { mutableStateOf(noTargets) }
    val state = stringResource(if (expanded) R.string.state_expanded else R.string.state_collapsed)
    AppCard {
        Column(Modifier.padding(AppSpacing.md), verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
            Row(
                Modifier
                    .clickable(role = Role.Button, onClickLabel = stringResource(R.string.routine_toggle_targets)) {
                        expanded =
                            !expanded
                    }.semantics { stateDescription = state },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            ) {
                val superset = item.groupId.isNotBlank()
                Box(
                    Modifier
                        .size(AppSizes.headerBadge)
                        .background(if (superset) colors.primary else colors.primaryContainer, AppShapes.pill),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        if (superset) item.groupId else position.toString(),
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
                            targetsSummary(item),
                            style = AppTheme.typography.caption,
                            color = colors.textSecondary,
                        )
                    }
                }
                OverflowMenu(stringResource(R.string.common_more_actions), actions)
            }
            if (expanded) TargetsGrid(item, onEdit)
        }
    }
}
