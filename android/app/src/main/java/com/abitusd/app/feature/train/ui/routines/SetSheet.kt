package com.abitusd.app.feature.train.ui.routines

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import com.abitusd.app.R
import com.abitusd.app.core.database.session.SetType
import com.abitusd.app.core.designsystem.component.AppBottomSheet
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.AppButtonStyle
import com.abitusd.app.core.designsystem.component.AppChip
import com.abitusd.app.core.designsystem.component.AppTextField
import com.abitusd.app.core.designsystem.component.NavRow
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.feature.workout.domain.LoadType
import com.abitusd.app.feature.workout.domain.Measure
import com.abitusd.app.feature.workout.domain.PlannedSet
import com.abitusd.app.feature.workout.ui.active.typeLabel
import com.abitusd.app.feature.workout.ui.fields.SetValueFields

/** Modal with everything of one planned set: values, type, rest and its actions. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SetSheet(
    sets: List<PlannedSet>,
    index: Int,
    measures: Set<Measure>,
    loadType: LoadType,
    onSets: (List<PlannedSet>) -> Unit,
    onIndex: (Int?) -> Unit,
) {
    val set = sets.getOrNull(index) ?: return
    val change: ((PlannedSet) -> PlannedSet) -> Unit = { f ->
        onSets(sets.mapIndexed { i, s -> if (i == index) f(s) else s })
    }
    AppBottomSheet(stringResource(R.string.plan_set, index + 1), { onIndex(null) }) {
        // Keyed by set: after duplicating or moving, the fields show the set now on screen.
        key(index) { SetValueFields(set, measures, change, loadType = loadType) }
        var rest by remember(index) { mutableStateOf(set.restS?.toString().orEmpty()) }
        AppTextField(
            value = rest,
            onValueChange = { input ->
                rest = input.filter(Char::isDigit).take(MAX_REST_DIGITS)
                change { it.copy(restS = rest.toIntOrNull()?.coerceAtMost(MAX_REST)) }
            },
            label = stringResource(R.string.field_rest),
            keyboardType = KeyboardType.Number,
        )
        var types by rememberSaveable { mutableStateOf(false) }
        var more by rememberSaveable { mutableStateOf(false) }
        NavRow(stringResource(R.string.plan_type_row, stringResource(typeLabel(set.type))), { types = !types })
        if (types) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                SetType.ALL.forEach { type ->
                    AppChip(stringResource(typeLabel(type)), set.type == type, {
                        types = false
                        change { it.copy(type = type) }
                    })
                }
            }
        }
        NavRow(stringResource(R.string.common_more_actions), { more = !more })
        if (more) SetActionsRow(sets, index, onSets, onIndex)
        AppButton(stringResource(R.string.plan_done), { onIndex(null) }, icon = AppIcons.Check)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SetActionsRow(
    sets: List<PlannedSet>,
    index: Int,
    onSets: (List<PlannedSet>) -> Unit,
    onIndex: (Int?) -> Unit,
) {
    fun move(to: Int) {
        onSets(sets.toMutableList().apply { add(to, removeAt(index)) })
        onIndex(to)
    }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
        AppChip(stringResource(R.string.plan_duplicate_set), false, {
            onSets(sets.toMutableList().apply { add(index + 1, sets[index]) })
            onIndex(index + 1)
        }, leadingIcon = AppIcons.Duplicate)
        AppChip(stringResource(R.string.plan_apply_all), false, {
            onSets(sets.map { sets[index] })
        }, leadingIcon = AppIcons.Check)
        if (index > 0) AppChip(stringResource(R.string.plan_set_up), false, { move(index - 1) })
        if (index < sets.lastIndex) AppChip(stringResource(R.string.plan_set_down), false, { move(index + 1) })
    }
    if (sets.size > 1) {
        AppButton(stringResource(R.string.plan_remove_set), {
            onIndex(null)
            onSets(sets.filterIndexed { i, _ -> i != index })
        }, style = AppButtonStyle.Destructive, icon = AppIcons.Delete)
    }
}

private const val MAX_REST = 3600
private const val MAX_REST_DIGITS = 4
