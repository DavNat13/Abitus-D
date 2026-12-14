package com.abitusd.app.feature.workout.ui.active

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.AppButtonStyle
import com.abitusd.app.core.designsystem.component.AppCard
import com.abitusd.app.core.designsystem.component.DragHandle
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppShapes
import com.abitusd.app.core.designsystem.theme.AppSizes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme

/** Where the card sits in the reorderable list. */
internal class CardPlace(
    val index: Int,
    val last: Int,
    val handle: Modifier,
    val dragging: Boolean,
    val onMove: (Int) -> Unit,
)

/**
 * One exercise: folded it is a line with its progress; open it shows today's target, the set
 * being worked with its fields and the other sets in one line each.
 */
@Composable
internal fun ExerciseCard(
    block: ExerciseBlock,
    place: CardPlace,
    expanded: Boolean,
    onToggle: () -> Unit,
    viewModel: ActiveSessionViewModel,
) {
    val colors = AppTheme.colors
    val lifted = if (place.dragging) Modifier.border(AppSizes.borderFocus, colors.primary, AppShapes.card) else Modifier
    var options by rememberSaveable(block.exercise.id) { mutableStateOf(false) }
    AppCard(lifted) {
        Column(Modifier.padding(AppSpacing.xs), verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
            Row(
                Modifier.clickable(role = Role.Button, onClick = onToggle),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
            ) {
                DragHandle(block.name, place.index, place.last, place.onMove, place.handle)
                Column(Modifier.weight(1f).padding(vertical = AppSpacing.xxs)) {
                    Text(block.name, style = AppTheme.typography.titleMedium, color = colors.textPrimary)
                    Text(
                        stringResource(R.string.workout_sets_done, block.done, block.sets.size),
                        style = AppTheme.typography.caption,
                        color = if (block.finished) colors.successText else colors.textSecondary,
                    )
                }
                Icon(
                    painterResource(AppIcons.ExpandMore),
                    stringResource(if (expanded) R.string.state_expanded else R.string.state_collapsed),
                    tint = colors.textSecondary,
                    modifier = Modifier.padding(end = AppSpacing.xs).rotate(if (expanded) HALF_TURN else 0f),
                )
            }
            if (expanded) {
                Column(
                    Modifier.padding(horizontal = AppSpacing.xs),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                ) {
                    ExerciseSets(block, viewModel)
                    // With large text the two buttons go one under the other instead of cutting words.
                    FlowRow(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        AppButton(
                            stringResource(R.string.workout_add_set),
                            { viewModel.addSet(block) },
                            style = AppButtonStyle.Text,
                            icon = AppIcons.Add,
                        )
                        AppButton(
                            stringResource(R.string.tools_options),
                            { options = true },
                            style = AppButtonStyle.Text,
                            icon = AppIcons.More,
                        )
                    }
                }
            }
        }
    }
    if (options) ExerciseOptions(block, viewModel) { options = false }
}

private const val HALF_TURN = 180f
