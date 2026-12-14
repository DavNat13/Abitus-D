package com.abitusd.app.feature.train.ui.routines

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.database.planning.RoutineEntity
import com.abitusd.app.core.designsystem.component.AppBottomSheet
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.AppTextField
import com.abitusd.app.core.designsystem.component.NavRow
import com.abitusd.app.core.designsystem.component.SectionCard
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppTheme

/** Name and size of the routine; folder and notes open in a sheet. */
@Composable
internal fun RoutineHeaderCard(
    routine: RoutineEntity,
    exercises: Int,
    sets: Int,
    onEdit: ((RoutineEntity) -> RoutineEntity) -> Unit,
) {
    var details by rememberSaveable { mutableStateOf(false) }
    SectionCard(stringResource(R.string.routine_details), icon = AppIcons.Notes) {
        AppTextField(routine.name, { v ->
            onEdit { it.copy(name = v.take(MAX_NAME)) }
        }, stringResource(R.string.routine_name))
        Text(
            pluralStringResource(R.plurals.routine_exercise_count, exercises, exercises) + " · " +
                pluralStringResource(R.plurals.volume_sets, sets, sets.toString()),
            style = AppTheme.typography.caption,
            color = AppTheme.colors.textSecondary,
        )
        NavRow(routine.folder.ifBlank { stringResource(R.string.routine_folder_notes) }, { details = true })
    }
    if (details) {
        AppBottomSheet(stringResource(R.string.routine_folder_notes), { details = false }) {
            AppTextField(routine.folder, { v ->
                onEdit { it.copy(folder = v.take(MAX_FOLDER)) }
            }, stringResource(R.string.routine_folder))
            AppTextField(routine.notes, { v ->
                onEdit { it.copy(notes = v.take(MAX_NOTES)) }
            }, stringResource(R.string.routine_notes), singleLine = false)
            AppButton(stringResource(R.string.plan_done), { details = false }, icon = AppIcons.Check)
        }
    }
}

private const val MAX_NAME = 80
private const val MAX_FOLDER = 60
private const val MAX_NOTES = 1000
