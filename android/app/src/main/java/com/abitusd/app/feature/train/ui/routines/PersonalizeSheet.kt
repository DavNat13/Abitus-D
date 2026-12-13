package com.abitusd.app.feature.train.ui.routines

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.database.planning.RoutineExerciseEntity
import com.abitusd.app.core.designsystem.component.AppBottomSheet
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.AppTextField
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppTheme

/** Name, technique and notes of an exercise for this routine only. */
@Composable
internal fun PersonalizeSheet(
    item: RoutineExerciseEntity,
    catalogName: String,
    onEdit: Edit,
    onDismiss: () -> Unit,
) {
    AppBottomSheet(stringResource(R.string.personalize), onDismiss) {
        Text(
            stringResource(R.string.personalize_hint, catalogName),
            style = AppTheme.typography.caption,
            color = AppTheme.colors.textSecondary,
        )
        AppTextField(
            item.customName,
            { value -> onEdit { it.copy(customName = value.take(MAX_NAME)) } },
            stringResource(R.string.personalize_name),
        )
        AppTextField(
            item.technique,
            { value -> onEdit { it.copy(technique = value.take(MAX_TECHNIQUE)) } },
            stringResource(R.string.personalize_technique),
            singleLine = false,
        )
        AppTextField(
            item.notes,
            { value -> onEdit { it.copy(notes = value.take(MAX_ITEM_NOTES)) } },
            stringResource(R.string.personalize_notes),
            singleLine = false,
        )
        AppButton(stringResource(R.string.plan_done), onDismiss, icon = AppIcons.Check)
    }
}

private const val MAX_NAME = 80
private const val MAX_TECHNIQUE = 1000
private const val MAX_ITEM_NOTES = 500
