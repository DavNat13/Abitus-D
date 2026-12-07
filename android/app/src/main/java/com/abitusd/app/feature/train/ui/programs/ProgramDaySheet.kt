package com.abitusd.app.feature.train.ui.programs

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.database.planning.RoutineEntity
import com.abitusd.app.core.designsystem.component.AppBottomSheet
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.AppButtonStyle
import com.abitusd.app.core.designsystem.component.AppTextField
import com.abitusd.app.core.designsystem.component.GroupDivider
import com.abitusd.app.core.designsystem.component.GroupList
import com.abitusd.app.core.designsystem.component.GroupRow
import com.abitusd.app.core.designsystem.component.SectionTitle
import com.abitusd.app.core.designsystem.icon.AppIcons

/**
 * What one day of the program holds (author's request, 2026-11-29): write a name such as
 * "Upper 1" or "Push A" to create that day's routine, or pick rest, active rest or a saved one.
 */
@Composable
internal fun ProgramDaySheet(
    week: Int,
    day: Int,
    routines: List<RoutineEntity>,
    currentRoutineId: String?,
    onPick: (DayChoice) -> Unit,
    onCreate: (String) -> Unit,
    onEditRoutine: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    val close = { choice: DayChoice ->
        onPick(choice)
        onDismiss()
    }
    val title = stringResource(R.string.program_week, week + 1) + " - " + stringResource(R.string.program_day, day + 1)
    AppBottomSheet(title, onDismiss) {
        SectionTitle(stringResource(R.string.program_day_new_title))
        AppTextField(name, {
            name = it
        }, stringResource(R.string.program_day_name), supportingText = stringResource(R.string.program_day_name_hint))
        AppButton(
            stringResource(R.string.program_day_create),
            {
                onCreate(name)
                onDismiss()
            },
            enabled = name.isNotBlank(),
            icon = AppIcons.Add,
        )
        if (currentRoutineId != null) {
            AppButton(
                stringResource(R.string.program_day_edit_exercises),
                {
                    onEditRoutine(currentRoutineId)
                    onDismiss()
                },
                style = AppButtonStyle.Secondary,
                icon = AppIcons.Edit,
            )
        }
        SectionTitle(stringResource(R.string.program_day_other))
        GroupList {
            GroupRow(stringResource(R.string.program_rest), icon = AppIcons.Rest, onClick = { close(DayChoice.Rest) })
            GroupDivider()
            GroupRow(stringResource(R.string.program_active_rest_day), icon = AppIcons.ActiveRest, onClick = {
                close(DayChoice.ActiveRest)
            })
            GroupDivider()
            GroupRow(
                stringResource(R.string.program_unassigned),
                icon = AppIcons.Close,
                onClick = { close(DayChoice.Unassigned) },
            )
        }
        if (routines.isNotEmpty()) {
            SectionTitle(stringResource(R.string.program_day_saved))
            GroupList {
                routines.forEachIndexed { index, r ->
                    if (index > 0) GroupDivider()
                    GroupRow(r.name, icon = AppIcons.Train, onClick = { close(DayChoice.Train(r.id)) })
                }
            }
        }
    }
}
