package com.abitusd.app.feature.train.ui.routines

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.SectionCard
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppShapes
import com.abitusd.app.core.designsystem.theme.AppSizes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.workout.domain.Measure
import com.abitusd.app.feature.workout.domain.PlannedSet
import com.abitusd.app.feature.workout.ui.fields.LoadOptions
import com.abitusd.app.feature.workout.ui.fields.MeasureChoice
import com.abitusd.app.feature.workout.ui.fields.SetValueFields

/** One card per group of measured data; only the groups the exercise measures show. */
@Composable
internal fun ValueCards(
    index: Int,
    set: PlannedSet,
    choice: MeasureChoice,
    onChoice: (MeasureChoice) -> Unit,
    change: ((PlannedSet) -> PlannedSet) -> Unit,
) {
    SetGroup.entries.forEach { group ->
        val measures = choice.measures intersect group.measures
        if (measures.isNotEmpty()) {
            SectionCard(stringResource(group.title), icon = group.icon) {
                // Keyed by set: after duplicating or moving, the fields show the set now on screen.
                key(index, measures) {
                    SetValueFields(set, measures, change, loadType = choice.loadType, tiles = true)
                }
                if (group == SetGroup.WORK) LoadOptions(choice, onChoice)
                if (group == SetGroup.EFFORT) EffortMeter(set)
            }
        }
    }
}

/** How hard the set is on a scale of ten, from RPE or else from the reps left. */
@Composable
private fun EffortMeter(set: PlannedSet) {
    val colors = AppTheme.colors
    val level = (set.rpe?.toInt() ?: set.rir?.let { STEPS - it })?.coerceIn(0, STEPS) ?: return
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppSpacing.xxxs)) {
        repeat(STEPS) {
            Box(
                Modifier
                    .weight(1f)
                    .height(6.dp)
                    .background(if (it < level) colors.primary else colors.primaryContainer, AppShapes.pill),
            )
        }
    }
    val word =
        stringResource(
            when {
                level <= LIGHT -> R.string.set_effort_light
                level <= MODERATE -> R.string.set_effort_moderate
                level <= HARD -> R.string.set_effort_hard
                else -> R.string.set_effort_max
            },
        )
    val left = set.rir?.let { pluralStringResource(R.plurals.set_effort_left, it, it) }
    Text(
        listOfNotNull(word, left).joinToString(": "),
        style = AppTheme.typography.caption,
        color = colors.textSecondary,
    )
}

private enum class SetGroup(
    val title: Int,
    val icon: Int,
    val measures: Set<Measure>,
) {
    WORK(
        R.string.set_sheet_work,
        R.drawable.ic_repeat,
        setOf(Measure.REPS, Measure.DURATION, Measure.DISTANCE, Measure.LOAD),
    ),
    EFFORT(R.string.set_sheet_effort, R.drawable.ic_speed, setOf(Measure.RPE, Measure.RIR)),
    OTHER(
        R.string.set_sheet_other,
        AppIcons.Notes,
        setOf(Measure.TEMPO, Measure.HEIGHT, Measure.CALORIES, Measure.SPEED, Measure.PACE, Measure.INCLINE),
    ),
}

private const val STEPS = 10
private const val LIGHT = 4
private const val MODERATE = 6
private const val HARD = 8
