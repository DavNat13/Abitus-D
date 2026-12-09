package com.abitusd.app.feature.workout.ui.active

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.database.session.SetEntity
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.AppButtonStyle
import com.abitusd.app.core.designsystem.component.AppCard
import com.abitusd.app.core.designsystem.component.EmptyState
import com.abitusd.app.core.designsystem.component.Notice
import com.abitusd.app.core.designsystem.component.Notices
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.feature.workout.domain.SessionGuards

/**
 * One exercise of the session as a card: header with today's target, the set being worked open
 * with its tiles, the other sets in one line each, add set and the tools of the exercise.
 */
@Composable
fun ExercisePage(
    block: ExerciseBlock,
    position: Int,
    total: Int,
    viewModel: ActiveSessionViewModel,
    onPlates: () -> Unit,
) {
    var editing by rememberSaveable(block.exercise.id) { mutableStateOf<String?>(null) }
    var chosen by rememberSaveable(block.exercise.id) { mutableStateOf<String?>(null) }
    val pending = block.sets.filter { it.completedAt == null }
    val open = pending.firstOrNull { it.id == chosen }?.id ?: pending.firstOrNull()?.id
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = AppSpacing.md)
            .padding(top = AppSpacing.xxs, bottom = AppSpacing.fabClearance),
    ) {
        AppCard {
            Column(Modifier.padding(AppSpacing.md), verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                ExerciseHeader(block, position, total)
                if (block.sets.isEmpty()) {
                    EmptyState(AppIcons.Train, stringResource(R.string.card_no_sets))
                }
                block.sets.forEachIndexed { index, set ->
                    val actions = actionsFor(set, viewModel, { chosen = set.id }, { editing = set.id })
                    if (set.id == open) {
                        val previous = block.lastTime.getOrNull(index)
                        SetCard(set, index + 1, previous, block.bodyweight, block.target, actions)
                    } else {
                        SetCompact(set, index + 1, actions)
                    }
                }
                AppButton(stringResource(R.string.workout_add_set), {
                    viewModel.addSet(block)
                }, style = AppButtonStyle.Tonal, icon = AppIcons.Add)
                ExerciseTools(block, viewModel, onPlates)
            }
        }
    }
    var asking by rememberSaveable(block.exercise.id) { mutableStateOf<String?>(null) }
    val undo = stringResource(R.string.notice_undo)
    val index = block.sets.indexOfFirst { it.id == editing }
    if (index >= 0) {
        val set = block.sets[index]
        val removed = stringResource(R.string.set_removed, index + 1)
        SetEditorSheet(
            set = set,
            number = index + 1,
            bodyweight = block.bodyweight,
            target = block.target,
            actions =
                SetSheetActions(
                    onChange = { transform -> viewModel.edit(set, transform) },
                    onType = { viewModel.setType(set, it) },
                    onRemove = {
                        if (SessionGuards.removeSetNeedsConfirm(set)) {
                            asking = set.id
                        } else {
                            viewModel.remove(set)
                            Notices.show(Notice(removed, undo) { viewModel.restore(set) })
                        }
                    },
                    onDismiss = { editing = null },
                ),
        )
    }
    val askIndex = block.sets.indexOfFirst { it.id == asking }
    if (askIndex >= 0) {
        RemoveSetDialog(askIndex + 1, { viewModel.remove(block.sets[askIndex]) }) { asking = null }
    }
}

/** Pending sets open in place; done sets open the options sheet to be corrected. */
private fun actionsFor(
    set: SetEntity,
    viewModel: ActiveSessionViewModel,
    onChoose: () -> Unit,
    onOptions: () -> Unit,
) = SetActions(
    onChange = { transform -> viewModel.edit(set, transform) },
    onComplete = { viewModel.confirm(set) },
    onOptions = onOptions,
    onOpen = if (set.completedAt == null) onChoose else onOptions,
)
