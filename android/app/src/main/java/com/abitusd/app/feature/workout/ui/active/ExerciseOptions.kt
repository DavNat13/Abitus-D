package com.abitusd.app.feature.workout.ui.active

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppBottomSheet
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.AppChip
import com.abitusd.app.core.designsystem.component.AppTextField
import com.abitusd.app.core.designsystem.component.LocalOpenClock
import com.abitusd.app.core.designsystem.component.NavRow
import com.abitusd.app.core.designsystem.component.Notice
import com.abitusd.app.core.designsystem.component.Notices
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.feature.clock.ui.ClockPending
import com.abitusd.app.feature.workout.data.SessionEditor
import com.abitusd.app.feature.workout.domain.Measures
import com.abitusd.app.feature.workout.domain.SessionGuards
import com.abitusd.app.feature.workout.ui.fields.MeasureChoice
import com.abitusd.app.feature.workout.ui.fields.MeasureSheet
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** What can be done with one exercise: a sheet with one row per action, so the card stays clean. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ExerciseOptions(
    block: ExerciseBlock,
    viewModel: ActiveSessionViewModel,
    onDismiss: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val editor = viewModel.editor
    val exercise = block.exercise
    var measuring by rememberSaveable { mutableStateOf(false) }
    var swapping by rememberSaveable { mutableStateOf(false) }
    var askSwap by rememberSaveable { mutableStateOf(false) }
    var removing by rememberSaveable { mutableStateOf(false) }
    var discomfort by rememberSaveable { mutableStateOf(false) }
    val warmupText = warmupMessages()
    val openClock = LocalOpenClock.current
    when {
        measuring -> {
            val choice = MeasureChoice(block.measures, block.loadType, exercise.loadCount, perSide = null)
            MeasureSheet(choice, { next ->
                val load = if (next.loadType == block.loadType) exercise.loadType else next.loadType.key
                scope.launch { editor.choose(exercise.id, Measures.encode(next.measures), load, next.loadCount) }
            }) { measuring = false }
        }

        swapping -> {
            AlternativesSheet(exercise.exerciseId, onPick = { id ->
                swapping = false
                scope.launch { viewModel.exercises.replace(exercise.id, id) }
                onDismiss()
            }, onDismiss = { swapping = false })
        }

        else -> {
            AppBottomSheet(block.name, onDismiss) {
                NavRow(stringResource(R.string.measures_title), { measuring = true })
                NavRow(stringResource(R.string.tools_warmup), {
                    scope.launch { Notices.show(Notice(warmupText(editor.addWarmups(exercise.id)))) }
                    onDismiss()
                })
                NavRow(stringResource(R.string.tools_swap), {
                    if (SessionGuards.swapNeedsConfirm(block.sets)) askSwap = true else swapping = true
                })
                openClock?.let { open ->
                    NavRow(stringResource(R.string.clock_for_exercise), {
                        ClockPending.label = block.name
                        onDismiss()
                        open()
                    })
                }
                NavRow(stringResource(R.string.tools_discomfort), { discomfort = !discomfort })
                if (discomfort) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                        ZONES.forEach { (zone, label) ->
                            val chosen = exercise.discomfort == zone
                            AppChip(stringResource(label), chosen, {
                                val next = if (chosen) "" else zone
                                scope.launch { editor.annotate(exercise.id, exercise.notes, next) }
                            })
                        }
                    }
                }
                ExerciseNotes(block, editor)
                NavRow(stringResource(R.string.exercise_remove_action), { removing = true })
                AppButton(stringResource(R.string.plan_done), onDismiss, icon = AppIcons.Check)
            }
        }
    }
    if (askSwap) SwapDialog(block.done, { swapping = true }) { askSwap = false }
    if (removing) {
        val sessionId = exercise.sessionId
        RemoveExerciseDialog(block, false, {
            scope.launch { viewModel.exercises.remove(sessionId, exercise.id) }
            onDismiss()
        }) { removing = false }
    }
}

/** Notes of the exercise in this session, saved a moment after typing stops. */
@Composable
private fun ExerciseNotes(
    block: ExerciseBlock,
    editor: SessionEditor,
) {
    val exercise = block.exercise
    var notes by rememberSaveable(exercise.id) { mutableStateOf(exercise.notes) }
    LaunchedEffect(notes) {
        if (notes == exercise.notes) return@LaunchedEffect
        delay(NOTES_DEBOUNCE_MS)
        editor.annotate(exercise.id, notes.trim(), exercise.discomfort)
    }
    AppTextField(
        value = notes,
        onValueChange = { notes = it.take(MAX_NOTES) },
        label = stringResource(R.string.card_exercise_notes),
        imeAction = ImeAction.Done,
    )
}

private const val NOTES_DEBOUNCE_MS = 600L
private const val MAX_NOTES = 500
