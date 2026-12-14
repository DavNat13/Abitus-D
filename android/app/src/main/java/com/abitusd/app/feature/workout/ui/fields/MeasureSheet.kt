package com.abitusd.app.feature.workout.ui.fields

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppBottomSheet
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.NavRow
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.feature.workout.domain.LoadType
import com.abitusd.app.feature.workout.domain.Measure

/** What an exercise measures. [perSide] is null where sides cannot be changed (a live session). */
data class MeasureChoice(
    val measures: Set<Measure>,
    val loadType: LoadType,
    val loadCount: Int?,
    val perSide: Boolean?,
)

/** Modal to choose what is measured, per side or not, and the kind of weight (19h). */
@Composable
fun MeasureSheet(
    choice: MeasureChoice,
    onChange: (MeasureChoice) -> Unit,
    onDismiss: () -> Unit,
) {
    val measures = choice.measures
    AppBottomSheet(stringResource(R.string.measures_title), onDismiss) {
        var more by rememberSaveable { mutableStateOf(measures.any { it !in MAIN }) }
        Chips { MAIN.forEach { MeasureChip(it, choice, onChange) } }
        NavRow(stringResource(R.string.measures_more), { more = !more })
        if (more) Chips { Measure.entries.filterNot { it in MAIN }.forEach { MeasureChip(it, choice, onChange) } }
        LoadOptions(choice, onChange)
        AppButton(stringResource(R.string.plan_done), onDismiss, icon = AppIcons.Check)
    }
}

private val MAIN =
    listOf(Measure.REPS, Measure.DURATION, Measure.DISTANCE, Measure.LOAD, Measure.RPE, Measure.RIR)
