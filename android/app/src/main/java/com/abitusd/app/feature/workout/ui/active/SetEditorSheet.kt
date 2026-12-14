package com.abitusd.app.feature.workout.ui.active

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import com.abitusd.app.R
import com.abitusd.app.core.database.session.SetEntity
import com.abitusd.app.core.database.session.SetType
import com.abitusd.app.core.designsystem.component.AppBottomSheet
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.AppButtonStyle
import com.abitusd.app.core.designsystem.component.AppDropdown
import com.abitusd.app.core.designsystem.component.AppTextField
import com.abitusd.app.core.designsystem.component.ChoiceOption
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.feature.workout.domain.Measure
import com.abitusd.app.feature.workout.domain.failed

/**
 * Options of one set: the same tiles as the card (to correct a done set), plus type, note and
 * removal. Reps, load and RPE or RIR of the set being worked never need this sheet.
 */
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
    AppBottomSheet(stringResource(R.string.workout_edit_set, number), close) {
        SessionSetFields(set, block, actions.onChange)
        val types = SetType.ALL.map { ChoiceOption(it, stringResource(typeLabel(it))) }
        AppDropdown(stringResource(R.string.workout_set_type), types, set.setType, { v -> v?.let(actions.onType) })
        AppTextField(
            value = note,
            onValueChange = { note = it.take(MAX_NOTE) },
            label = stringResource(R.string.card_set_note),
            imeAction = ImeAction.Done,
        )
        AppButton(stringResource(R.string.workout_done), close, icon = AppIcons.Check)
        if (Measure.REPS in block.measures && !set.failed) {
            AppButton(stringResource(R.string.set_mark_failed), {
                actions.onFail(note.trim().take(MAX_NOTE))
                actions.onDismiss()
            }, style = AppButtonStyle.Secondary, icon = AppIcons.Close)
        }
        AppButton(stringResource(R.string.workout_remove_set), {
            actions.onRemove()
            actions.onDismiss()
        }, style = AppButtonStyle.Destructive, icon = AppIcons.Delete)
    }
}

/** Callbacks of the options sheet. */
internal class SetSheetActions(
    val onChange: ((SetEntity) -> SetEntity) -> Unit,
    val onType: (String) -> Unit,
    val onRemove: () -> Unit,
    val onFail: (note: String) -> Unit,
    val onDismiss: () -> Unit,
)

private const val MAX_NOTE = 500
