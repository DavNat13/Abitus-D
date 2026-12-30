package com.abitusd.app.feature.workout.ui.active

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import com.abitusd.app.R
import com.abitusd.app.core.database.session.SetEntity
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.AppButtonStyle
import com.abitusd.app.core.designsystem.component.AppTextField
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppShapes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.train.ui.routines.MeasuresCard
import com.abitusd.app.feature.train.ui.routines.RestCard
import com.abitusd.app.feature.train.ui.routines.SetActions
import com.abitusd.app.feature.train.ui.routines.SetSheetHero
import com.abitusd.app.feature.train.ui.routines.SetTypeCard
import com.abitusd.app.feature.train.ui.routines.ValueCards
import com.abitusd.app.feature.workout.domain.Measure
import com.abitusd.app.feature.workout.domain.Measures
import com.abitusd.app.feature.workout.domain.PlannedSet
import com.abitusd.app.feature.workout.domain.failed
import com.abitusd.app.feature.workout.ui.fields.MeasureChoice

/**
 * Active-workout set editor reusing the exact same hero, cards, and sticky bottom bar as
 * routine creation ([com.abitusd.app.feature.train.ui.routines.SetSheet]).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SetEditorSheet(
    set: SetEntity,
    number: Int,
    block: ExerciseBlock,
    actions: SetSheetActions,
) {
    var note by rememberSaveable(set.id) { mutableStateOf(set.notes) }
    val close = {
        if (note.trim() != set.notes) actions.onChange { it.copy(notes = note.trim().take(MAX_NOTE)) }
        actions.onDismiss()
    }
    val planned = block.sets.map { it.toPlanned() }
    val index = (number - 1).coerceIn(0, (planned.size - 1).coerceAtLeast(0))
    val current = planned.getOrElse(index) { set.toPlanned() }
    val choice = MeasureChoice(block.measures, block.loadType, block.exercise.loadCount, perSide = null)
    val colors = AppTheme.colors
    ModalBottomSheet(
        onDismissRequest = close,
        modifier = Modifier.statusBarsPadding(),
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = AppShapes.sheet,
        containerColor = colors.background,
        contentColor = colors.textPrimary,
        scrimColor = colors.ink.copy(alpha = SCRIM_ALPHA),
        dragHandle = null,
    ) {
        SetSheetHero(
            block.name,
            planned,
            index,
            onSets = { next -> if (next.size > planned.size) actions.onAddSet() },
            onIndex = { if (it == null) close() else actions.onSelectSet(it) },
        )
        Column(
            Modifier
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState())
                .padding(AppSpacing.md),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            ValueCards(index, current, choice, onChoice = actions.onChoice) { transform ->
                val updated = transform(current)
                actions.onChange { it.applyPlanned(updated) }
            }
            RestCard(index, set.restS) { rest -> actions.onChange { it.copy(restS = rest) } }
            SetTypeCard(set.setType) { type -> actions.onType(type) }
            MeasuresCard(choice, actions.onChoice)
            SetActions(
                sets = planned,
                index = index,
                onSets = actions.onApplySets,
                onIndex = { if (it == null) close() else actions.onSelectSet(it) },
            )
            AppTextField(
                value = note,
                onValueChange = { note = it.take(MAX_NOTE) },
                label = stringResource(R.string.card_set_note),
                imeAction = ImeAction.Done,
            )
            if (Measure.REPS in block.measures && !set.failed) {
                AppButton(stringResource(R.string.set_mark_failed), {
                    actions.onFail(note.trim().take(MAX_NOTE))
                    actions.onDismiss()
                }, style = AppButtonStyle.Secondary, icon = AppIcons.Close)
            }
        }
        Box(
            Modifier
                .fillMaxWidth()
                .background(colors.surface)
                .padding(horizontal = AppSpacing.screenMargin, vertical = AppSpacing.sm)
                .navigationBarsPadding(),
        ) {
            AppButton(stringResource(R.string.plan_done), close, icon = AppIcons.Check)
        }
    }
}

private fun SetEntity.toPlanned() =
    PlannedSet(
        type = setType,
        repsMin = reps,
        loadKg = loadKg,
        durationS = durationS,
        distanceM = distanceM,
        rpe = rpe,
        rir = rir,
        restS = restS,
    )

private fun SetEntity.applyPlanned(p: PlannedSet) =
    copy(
        reps = p.repsMin,
        loadKg = p.loadKg,
        durationS = p.durationS,
        distanceM = p.distanceM,
        restS = p.restS,
        rpe = p.rpe,
        rir = p.rir,
        setType = p.type,
    )

/** Callbacks of the options sheet. */
internal class SetSheetActions(
    val onChange: ((SetEntity) -> SetEntity) -> Unit,
    val onType: (String) -> Unit,
    val onChoice: (MeasureChoice) -> Unit,
    val onSelectSet: (Int) -> Unit,
    val onAddSet: () -> Unit,
    val onApplySets: (List<PlannedSet>) -> Unit,
    val onRemove: () -> Unit,
    val onFail: (note: String) -> Unit,
    val onDismiss: () -> Unit,
)

private const val SCRIM_ALPHA = 0.4f
private const val MAX_NOTE = 500
