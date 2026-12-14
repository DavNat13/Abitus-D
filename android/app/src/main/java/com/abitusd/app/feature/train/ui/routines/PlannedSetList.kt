package com.abitusd.app.feature.train.ui.routines

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import com.abitusd.app.R
import com.abitusd.app.core.database.planning.RoutineExerciseEntity
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.AppButtonStyle
import com.abitusd.app.core.designsystem.component.NavRow
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppShapes
import com.abitusd.app.core.designsystem.theme.AppSizes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.workout.domain.LoadType
import com.abitusd.app.feature.workout.domain.Measures
import com.abitusd.app.feature.workout.domain.PlannedSet
import com.abitusd.app.feature.workout.domain.SetPlan
import com.abitusd.app.feature.workout.ui.fields.MeasureChoice
import com.abitusd.app.feature.workout.ui.fields.MeasureSheet
import com.abitusd.app.feature.workout.ui.fields.measureLabel
import com.abitusd.app.feature.workout.ui.fields.setLine

/** The sets of a planned exercise, one line each; tapping one opens its modal. */
@Composable
internal fun PlannedSetList(
    item: RoutineExerciseEntity,
    name: String,
    profile: ExerciseProfile,
    onEdit: Edit,
) {
    val sets = SetPlan.expand(item)
    val measures = Measures.of(item.measures, profile.metricType)
    val save: (List<PlannedSet>) -> Unit = { next -> onEdit { SetPlan.apply(it, next) } }
    var open by rememberSaveable(item.id) { mutableStateOf<Int?>(null) }
    var choosing by rememberSaveable(item.id) { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xxs)) {
        val names = measures.map { stringResource(measureLabel(it)) }.joinToString(", ")
        NavRow(stringResource(R.string.measures_row, names), { choosing = true })
        sets.forEachIndexed { index, set ->
            SetLine(index, set, measures) { open = index }
        }
        AppButton(stringResource(R.string.plan_add_set), {
            save(sets + (sets.lastOrNull() ?: PlannedSet()))
        }, style = AppButtonStyle.Text, icon = AppIcons.Add)
    }
    val load = LoadType.of(item.loadType, profile.equipment, profile.usesBodyweight)
    val choice = MeasureChoice(measures, load, item.loadCount, item.perSide)
    val choose: (MeasureChoice) -> Unit = { next ->
        onEdit {
            it.copy(
                measures = Measures.encode(next.measures),
                // The proposal stays unsaved until the athlete picks another kind of weight.
                loadType = if (next.loadType == load) it.loadType else next.loadType.key,
                loadCount = next.loadCount,
                perSide = next.perSide == true,
            )
        }
    }
    open?.let { SetSheet(name, sets, it, choice, choose, save) { next -> open = next } }
    if (choosing) MeasureSheet(choice, choose) { choosing = false }
}

@Composable
private fun SetLine(
    index: Int,
    set: PlannedSet,
    measures: Set<com.abitusd.app.feature.workout.domain.Measure>,
    onClick: () -> Unit,
) {
    val colors = AppTheme.colors
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = AppSizes.touchTarget)
            .clip(AppShapes.field)
            .background(colors.surfaceSoft)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = AppSpacing.sm, vertical = AppSpacing.xxs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
    ) {
        Text(stringResource(R.string.plan_set, index + 1), style = AppTheme.typography.label, color = colors.primary)
        Text(setLine(set, measures), style = AppTheme.typography.body, color = colors.textPrimary)
    }
}
