package com.abitusd.app.feature.workout.ui.active

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.database.session.SetEntity
import com.abitusd.app.core.designsystem.component.Notice
import com.abitusd.app.core.designsystem.component.Notices
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.workout.domain.LoadSuggestion
import com.abitusd.app.feature.workout.domain.Measures
import com.abitusd.app.feature.workout.domain.SessionGuards
import com.abitusd.app.feature.workout.domain.Suggestion
import com.abitusd.app.feature.workout.domain.UnusualSet
import kotlinx.coroutines.launch

/** Today's target in one line, then the sets; the first pending one is open. */
@Composable
internal fun ExerciseSets(
    block: ExerciseBlock,
    viewModel: ActiveSessionViewModel,
) {
    var editing by rememberSaveable(block.exercise.id) { mutableStateOf<String?>(null) }
    var chosen by rememberSaveable(block.exercise.id) { mutableStateOf<String?>(null) }
    var asking by rememberSaveable(block.exercise.id) { mutableStateOf<String?>(null) }
    var doubting by rememberSaveable(block.exercise.id) { mutableStateOf<String?>(null) }
    var ignored by rememberSaveable(block.exercise.id) { mutableStateOf<String?>(null) }
    val suggestion = LoadSuggestion.next(block.sets, block.target)
    val earlier = block.lastTime + block.sets
    val pending = block.sets.filter { it.completedAt == null }
    val open = pending.firstOrNull { it.id == chosen }?.id ?: pending.firstOrNull()?.id
    val colors = AppTheme.colors
    val last = block.lastTime.map { setValue(it) }.filter { it.isNotBlank() }
    if (last.isNotEmpty()) {
        val text = stringResource(R.string.workout_last_time, last.joinToString(", "))
        Text(text, style = AppTheme.typography.caption, color = colors.textSecondary)
    }
    if (block.technique.isNotBlank()) {
        val text = stringResource(R.string.card_technique, block.technique)
        Text(text, style = AppTheme.typography.caption, color = colors.textSecondary)
    }
    block.target?.let { target ->
        targetText(target)?.let { Text(it, style = AppTheme.typography.caption, color = colors.primary) }
        target.notes.takeIf { it.isNotEmpty() }?.let {
            Text(
                stringResource(R.string.card_routine_note, it),
                style = AppTheme.typography.caption,
                color = colors.textSecondary,
            )
        }
    }
    if (block.sets.isEmpty()) {
        Text(stringResource(R.string.card_no_sets), style = AppTheme.typography.body, color = colors.textSecondary)
    }
    block.sets.forEachIndexed { index, set ->
        val complete = { if (UnusualSet.check(set, earlier) == null) viewModel.confirm(set) else doubting = set.id }
        val actions = actionsFor(set, viewModel, complete, { chosen = set.id }, { editing = set.id })
        if (set.id == open) {
            ActiveSet(set, index + 1, block, actions)
            suggestion?.takeIf { it.setId == set.id && ignored != "${it.setId}:${it.kg}" }?.let {
                LoadSuggestionNote(it, { viewModel.edit(set, withLoad(it)) }) { ignored = "${it.setId}:${it.kg}" }
            }
        } else {
            SetRow(set, index + 1, actions)
        }
    }
    val undo = stringResource(R.string.notice_undo)
    val scope = rememberCoroutineScope()
    val index = block.sets.indexOfFirst { it.id == editing }
    if (index >= 0) {
        val set = block.sets[index]
        val exercise = block.exercise
        val removed = stringResource(R.string.set_removed, index + 1)
        SetEditorSheet(
            set = set,
            number = index + 1,
            block = block,
            actions =
                SetSheetActions(
                    onChange = { transform -> viewModel.edit(set, transform) },
                    onType = { viewModel.setType(set, it) },
                    onChoice = { next ->
                        val load = if (next.loadType == block.loadType) exercise.loadType else next.loadType.key
                        scope.launch { viewModel.editor.choose(exercise.id, Measures.encode(next.measures), load, next.loadCount) }
                    },
                    onSelectSet = { nextIdx -> block.sets.getOrNull(nextIdx)?.let { editing = it.id } },
                    onAddSet = { viewModel.addSet(block) },
                    onApplySets = { next ->
                        when {
                            next.size > block.sets.size -> viewModel.addSet(block)
                            next.size < block.sets.size -> {
                                if (SessionGuards.removeSetNeedsConfirm(set)) {
                                    asking = set.id
                                } else {
                                    viewModel.remove(set)
                                    Notices.show(Notice(removed, undo) { viewModel.restore(set) })
                                }
                            }
                            else -> block.sets.forEachIndexed { i, target ->
                                val p = next[i]
                                viewModel.edit(target) {
                                    it.copy(
                                        reps = p.repsMin, loadKg = p.loadKg, durationS = p.durationS,
                                        distanceM = p.distanceM, restS = p.restS, rpe = p.rpe,
                                        rir = p.rir, setType = p.type,
                                    )
                                }
                            }
                        }
                    },
                    onRemove = {
                        if (SessionGuards.removeSetNeedsConfirm(set)) {
                            asking = set.id
                        } else {
                            viewModel.remove(set)
                            Notices.show(Notice(removed, undo) { viewModel.restore(set) })
                        }
                    },
                    onFail = { note -> viewModel.fail(set, note) },
                    onDismiss = { editing = null },
                ),
        )
    }
    block.sets.firstOrNull { it.id == doubting }?.let { set ->
        UnusualSetDialog(set, earlier, { viewModel.confirm(set) }) { doubting = null }
    }
    val askIndex = block.sets.indexOfFirst { it.id == asking }
    if (askIndex >= 0) {
        RemoveSetDialog(askIndex + 1, { viewModel.remove(block.sets[askIndex]) }) { asking = null }
    }
}

internal fun withLoad(suggestion: Suggestion): (SetEntity) -> SetEntity =
    { if (suggestion.added) it.copy(addedLoadKg = suggestion.kg) else it.copy(loadKg = suggestion.kg) }

/** Pending sets open in place; done sets open the options sheet to be corrected. */
private fun actionsFor(
    set: SetEntity,
    viewModel: ActiveSessionViewModel,
    onComplete: () -> Unit,
    onChoose: () -> Unit,
    onOptions: () -> Unit,
) = SetActions(
    onChange = { transform -> viewModel.edit(set, transform) },
    onComplete = onComplete,
    onOptions = onOptions,
    onOpen = if (set.completedAt == null) onChoose else onOptions,
)
