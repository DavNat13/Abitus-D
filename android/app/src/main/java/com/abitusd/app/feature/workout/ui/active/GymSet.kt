package com.abitusd.app.feature.workout.ui.active

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.database.session.SetEntity
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.AppButtonStyle
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.workout.domain.GymMode
import com.abitusd.app.feature.workout.domain.LoadType
import com.abitusd.app.feature.workout.domain.Measure

/** The set being done: only what gets changed between sets. */
// One optional control per measure of the exercise.
@Suppress("CyclomaticComplexMethod")
@Composable
internal fun GymSet(
    set: SetEntity,
    number: Int,
    block: ExerciseBlock,
    onChange: ((SetEntity) -> SetEntity) -> Unit,
    onFail: () -> Unit,
) {
    if (Measure.REPS in block.measures) {
        GymStepper(stringResource(R.string.gym_reps), set.reps?.toString() ?: "0") { step ->
            onChange { it.copy(reps = GymMode.reps(it.reps, step)) }
        }
    }
    // Assistance is a negative load: it is left to the full screen.
    if (Measure.LOAD in block.measures && block.loadType != LoadType.ASSISTED) {
        val added = set.loadKg == null && (set.addedLoadKg != null || block.loadType == LoadType.ADDED)
        val value = if (added) set.addedLoadKg else set.loadKg
        val label = stringResource(if (added) R.string.gym_added else R.string.gym_load)
        GymStepper(label, value?.let(::formatKg) ?: "0") { step ->
            onChange {
                if (added) {
                    it.copy(addedLoadKg = GymMode.load(it.addedLoadKg, step))
                } else {
                    it.copy(loadKg = GymMode.load(it.loadKg, step))
                }
            }
        }
    }
    if (Measure.DURATION in block.measures) {
        GymStepper(stringResource(R.string.gym_seconds), set.durationS?.toString() ?: "0") { step ->
            onChange { it.copy(durationS = GymMode.seconds(it.durationS, step)) }
        }
    }
    block.lastTime.getOrNull(number - 1)?.let { last ->
        val text = setValue(last)
        if (text.isNotBlank()) {
            Text(
                stringResource(R.string.gym_previous, text),
                style = AppTheme.typography.body,
                color = AppTheme.colors.textSecondary,
            )
        }
    }
    if (Measure.REPS in block.measures) {
        AppButton(stringResource(R.string.set_mark_failed), onFail, style = AppButtonStyle.Text)
    }
}
