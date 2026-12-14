package com.abitusd.app.feature.train.ui.routines

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppBottomSheet
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.AppChip
import com.abitusd.app.core.designsystem.component.SectionHeader
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.workout.domain.Measure
import com.abitusd.app.feature.workout.domain.PlannedSet
import com.abitusd.app.core.database.session.SetType
import com.abitusd.app.feature.workout.ui.fields.Chips
import com.abitusd.app.feature.workout.ui.fields.LoadOptions
import com.abitusd.app.feature.workout.ui.fields.MeasureChip
import com.abitusd.app.feature.workout.ui.fields.MeasureChoice
import com.abitusd.app.feature.workout.ui.fields.SetValueFields
import com.abitusd.app.feature.workout.ui.active.typeLabel

/** Everything of one planned set in a single sheet, with nothing folded away (19j). */
@Composable
internal fun SetSheet(
    sets: List<PlannedSet>,
    index: Int,
    choice: MeasureChoice,
    onChoice: (MeasureChoice) -> Unit,
    onSets: (List<PlannedSet>) -> Unit,
    onIndex: (Int?) -> Unit,
) {
    val set = sets.getOrNull(index) ?: return
    val change: ((PlannedSet) -> PlannedSet) -> Unit = { f ->
        onSets(sets.mapIndexed { i, s -> if (i == index) f(s) else s })
    }
    val done: @Composable () -> Unit = {
        AppButton(stringResource(R.string.plan_done), { onIndex(null) }, icon = AppIcons.Check)
    }
    AppBottomSheet(stringResource(R.string.plan_set, index + 1), { onIndex(null) }, footer = done) {
        SetSelector(sets, index, onSets, onIndex)
        SetGroup.entries.forEach { group ->
            val measures = choice.measures intersect group.measures
            if (measures.isNotEmpty()) {
                SectionHeader(stringResource(group.title))
                // Keyed by set: after duplicating or moving, the fields show the set now on screen.
                key(index, measures) { SetValueFields(set, measures, change, loadType = choice.loadType) }
                if (group == SetGroup.LOAD) LoadOptions(choice, onChoice)
            }
        }
        RestSection(index, set.restS) { rest -> change { it.copy(restS = rest) } }
        SectionHeader(stringResource(R.string.set_sheet_type))
        Chips {
            SetType.ALL.forEach { type ->
                AppChip(stringResource(typeLabel(type)), set.type == type, { change { it.copy(type = type) } })
            }
        }
        SectionHeader(stringResource(R.string.measures_title))
        Chips { Measure.entries.forEach { MeasureChip(it, choice, onChoice) } }
        Text(
            stringResource(R.string.set_sheet_whole_exercise),
            style = AppTheme.typography.caption,
            color = AppTheme.colors.textSecondary,
        )
        if (Measure.LOAD !in choice.measures) LoadOptions(choice, onChoice)
        SetActions(sets, index, onSets, onIndex)
    }
}

private enum class SetGroup(
    val title: Int,
    val measures: Set<Measure>,
) {
    WORK(R.string.set_sheet_work, setOf(Measure.REPS, Measure.DURATION, Measure.DISTANCE)),
    LOAD(R.string.set_sheet_load, setOf(Measure.LOAD)),
    EFFORT(R.string.set_sheet_effort, setOf(Measure.RPE, Measure.RIR)),
    OTHER(
        R.string.set_sheet_other,
        setOf(Measure.TEMPO, Measure.HEIGHT, Measure.CALORIES, Measure.SPEED, Measure.PACE, Measure.INCLINE),
    ),
}
