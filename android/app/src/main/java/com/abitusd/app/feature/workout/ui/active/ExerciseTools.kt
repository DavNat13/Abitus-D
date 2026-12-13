package com.abitusd.app.feature.workout.ui.active

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppChip
import com.abitusd.app.core.designsystem.component.AppDropdown
import com.abitusd.app.core.designsystem.component.AppTextField
import com.abitusd.app.core.designsystem.component.ChoiceOption
import com.abitusd.app.core.designsystem.component.IconBadge
import com.abitusd.app.core.designsystem.component.LocalOpenClock
import com.abitusd.app.core.designsystem.component.Notice
import com.abitusd.app.core.designsystem.component.Notices
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.icon.SetIcons
import com.abitusd.app.core.designsystem.theme.AppSizes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.clock.ui.ClockPending
import com.abitusd.app.feature.workout.data.SessionEditor
import com.abitusd.app.feature.workout.domain.Measures
import com.abitusd.app.feature.workout.domain.SessionGuards
import com.abitusd.app.feature.workout.ui.fields.MeasureChoice
import com.abitusd.app.feature.workout.ui.fields.MeasureSheet
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Tools inside the exercise card (10f): warm-up, swap, plates and clock as chips, discomfort and notes. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExerciseTools(
    block: ExerciseBlock,
    viewModel: ActiveSessionViewModel,
    onPlates: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val editor = viewModel.editor
    var measuring by rememberSaveable { mutableStateOf(false) }
    var swapping by rememberSaveable { mutableStateOf(false) }
    var askSwap by rememberSaveable { mutableStateOf(false) }
    val warmupText = warmupMessages()
    val exercise = block.exercise
    val colors = AppTheme.colors
    HorizontalDivider(color = colors.outline)
    Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm), verticalAlignment = Alignment.CenterVertically) {
        IconBadge(AppIcons.Tip, size = AppSizes.headerBadge)
        Text(
            stringResource(R.string.workout_tools),
            style = AppTheme.typography.titleMedium,
            color = colors.textPrimary,
            modifier = Modifier.semantics { heading() },
        )
    }
    val openClock = LocalOpenClock.current
    FlowRow(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.xxs),
    ) {
        AppChip(stringResource(R.string.measures_title), false, { measuring = true }, leadingIcon = SetIcons.Target)
        AppChip(stringResource(R.string.tools_warmup), false, {
            scope.launch { Notices.show(Notice(warmupText(editor.addWarmups(exercise.id)))) }
        }, leadingIcon = SetIcons.Warmup)
        AppChip(stringResource(R.string.tools_swap), false, {
            if (SessionGuards.swapNeedsConfirm(block.sets)) askSwap = true else swapping = true
        }, leadingIcon = AppIcons.Alternative)
        AppChip(stringResource(R.string.plate_calculator), false, onPlates, leadingIcon = AppIcons.Calculator)
        openClock?.let {
            AppChip(stringResource(R.string.clock_for_exercise), false, {
                ClockPending.label = block.name
                it()
            }, leadingIcon = AppIcons.Timer)
        }
    }
    val zones = ZONES.map { (key, label) -> ChoiceOption(key, stringResource(label)) }
    AppDropdown(
        stringResource(R.string.tools_discomfort),
        zones,
        exercise.discomfort.ifBlank { null },
        { zone -> scope.launch { editor.annotate(exercise.id, exercise.notes, zone.orEmpty()) } },
        noneLabel = stringResource(R.string.tools_no_discomfort),
    )
    ExerciseNotes(block, editor)
    if (measuring) {
        val choice = MeasureChoice(block.measures, block.loadType, exercise.loadCount, perSide = null)
        MeasureSheet(choice, { next ->
            val load = if (next.loadType == block.loadType) exercise.loadType else next.loadType.key
            scope.launch { editor.choose(exercise.id, Measures.encode(next.measures), load, next.loadCount) }
        }) { measuring = false }
    }
    if (swapping) {
        AlternativesSheet(exercise.exerciseId, onPick = { id ->
            swapping = false
            scope.launch { viewModel.exercises.replace(exercise.id, id) }
        }, onDismiss = { swapping = false })
    }
    if (askSwap) SwapDialog(block.done, { swapping = true }) { askSwap = false }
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
