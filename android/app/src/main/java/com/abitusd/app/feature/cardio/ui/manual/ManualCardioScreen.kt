package com.abitusd.app.feature.cardio.ui.manual

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.AppTextField
import com.abitusd.app.core.designsystem.component.FormScreen
import com.abitusd.app.core.designsystem.component.NumberField
import com.abitusd.app.core.designsystem.component.StatusBanner
import com.abitusd.app.core.designsystem.component.StatusKind
import com.abitusd.app.core.designsystem.component.Stepper
import com.abitusd.app.core.designsystem.component.rememberLeaveGuard
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.feature.cardio.domain.CardioActivity
import com.abitusd.app.feature.cardio.ui.CardioInfo
import com.abitusd.app.feature.cardio.ui.CardioLabels

private const val MIN_EFFORT = 1
private const val MAX_EFFORT = 10

/** Logs an activity by hand: free activity, match, walk, ride or rowing (phase 7). */
@Composable
fun ManualCardioScreen(
    activityKey: String,
    onBack: () -> Unit,
    onSaved: (String, Boolean) -> Unit,
    viewModel: ManualCardioViewModel = hiltViewModel(),
) {
    val f by viewModel.form.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val activity = CardioActivity.of(activityKey)
    val name = stringResource(CardioLabels.name(activity))
    val leave = rememberLeaveGuard(f.changed, onBack)
    FormScreen(
        name,
        subtitle = stringResource(R.string.cardio_manual_subtitle),
        onBack = leave,
        info = {
            com.abitusd.app.core.designsystem.component.InfoButton(
                R.string.info_screen_cardio_manual,
                CardioInfo.manual,
            )
        },
    ) {
        if (f.error) StatusBanner(stringResource(R.string.cardio_manual_error), StatusKind.Error)
        if (f.catalogMissing) StatusBanner(stringResource(R.string.cardio_catalog_missing), StatusKind.Error)
        AppTextField(f.title, { v ->
            viewModel.edit {
                it.copy(title = v)
            }
        }, stringResource(R.string.cardio_manual_name), supportingText = name)
        NumberField(f.minutes, stringResource(R.string.cardio_manual_minutes), { v ->
            viewModel.edit { it.copy(minutes = v.replace(',', '.').toDoubleOrNull()) }
        }, decimal = true)
        if (viewModel.hasDistance(activity)) {
            NumberField(
                f.distance,
                stringResource(
                    R.string.cardio_manual_distance,
                    stringResource(CardioLabels.unit(settings.unit)),
                ),
                { v ->
                    viewModel.edit { it.copy(distance = v.replace(',', '.').toDoubleOrNull()) }
                },
                decimal = true,
            )
        }
        Stepper(
            stringResource(R.string.cardio_manual_effort),
            f.effort.toString(),
            stringResource(R.string.cardio_manual_less),
            stringResource(R.string.cardio_manual_more),
            { viewModel.edit { it.copy(effort = (it.effort - 1).coerceAtLeast(MIN_EFFORT)) } },
            { viewModel.edit { it.copy(effort = (it.effort + 1).coerceAtMost(MAX_EFFORT)) } },
        )
        if (activity == CardioActivity.MATCH) {
            AppTextField(
                f.result,
                { v -> viewModel.edit { it.copy(result = v) } },
                stringResource(R.string.cardio_manual_result),
            )
        }
        AppTextField(
            f.notes,
            { v -> viewModel.edit { it.copy(notes = v) } },
            stringResource(R.string.cardio_manual_notes),
            imeAction = ImeAction.Done,
        )
        AppButton(stringResource(R.string.cardio_manual_save), {
            viewModel.save(activity, name, onSaved)
        }, icon = AppIcons.Check)
    }
}
