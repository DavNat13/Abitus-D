package com.abitusd.app.feature.train.ui.routines

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.ActionRail
import com.abitusd.app.core.designsystem.component.AppChip
import com.abitusd.app.core.designsystem.component.AppTextField
import com.abitusd.app.core.designsystem.component.RailAction
import com.abitusd.app.core.designsystem.component.SectionHeader
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.feature.workout.domain.PlannedSet
import com.abitusd.app.feature.workout.domain.SetPlan
import com.abitusd.app.feature.workout.ui.fields.Chips

/** The sets of the exercise side by side, to jump between them without closing the sheet. */
@Composable
internal fun SetSelector(
    sets: List<PlannedSet>,
    index: Int,
    onSets: (List<PlannedSet>) -> Unit,
    onIndex: (Int?) -> Unit,
) {
    Row(
        Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
    ) {
        sets.indices.forEach { i -> AppChip((i + 1).toString(), i == index, { onIndex(i) }) }
        if (sets.size < SetPlan.MAX_SETS) {
            AppChip(stringResource(R.string.plan_add_set), false, {
                onSets(sets + sets.last())
                onIndex(sets.size)
            }, leadingIcon = AppIcons.Add)
        }
    }
}

@Composable
internal fun RestSection(
    index: Int,
    restS: Int?,
    onRest: (Int?) -> Unit,
) {
    var text by remember(index) { mutableStateOf(restS?.toString().orEmpty()) }
    SectionHeader(stringResource(R.string.set_sheet_rest))
    AppTextField(
        value = text,
        onValueChange = { input ->
            text = input.filter(Char::isDigit).take(MAX_REST_DIGITS)
            onRest(text.toIntOrNull()?.coerceAtMost(MAX_REST))
        },
        label = stringResource(R.string.field_rest),
        keyboardType = KeyboardType.Number,
    )
    Chips {
        REST_PRESETS.forEach { seconds ->
            AppChip(stringResource(R.string.set_sheet_seconds, seconds), restS == seconds, {
                text = seconds.toString()
                onRest(seconds)
            })
        }
    }
}

/** Every action of the set in view, in one row of circles. */
@Composable
internal fun SetActions(
    sets: List<PlannedSet>,
    index: Int,
    onSets: (List<PlannedSet>) -> Unit,
    onIndex: (Int?) -> Unit,
) {
    fun move(to: Int) {
        onSets(sets.toMutableList().apply { add(to, removeAt(index)) })
        onIndex(to)
    }
    val actions =
        listOfNotNull(
            RailAction(stringResource(R.string.set_sheet_duplicate), R.drawable.ic_content_copy, onClick = {
                onSets(sets.toMutableList().apply { add(index + 1, sets[index]) })
                onIndex(index + 1)
            }),
            RailAction(stringResource(R.string.set_sheet_copy_all), R.drawable.ic_check, onClick = {
                onSets(sets.map { sets[index] })
            }),
            RailAction(stringResource(R.string.set_sheet_up), R.drawable.ic_arrow_upward, onClick = {
                move(index - 1)
            }).takeIf { index > 0 },
            RailAction(stringResource(R.string.set_sheet_down), R.drawable.ic_arrow_downward, onClick = {
                move(index + 1)
            }).takeIf { index < sets.lastIndex },
            RailAction(stringResource(R.string.set_sheet_delete), R.drawable.ic_delete, onClick = {
                onIndex(null)
                onSets(sets.filterIndexed { i, _ -> i != index })
            }).takeIf { sets.size > 1 },
        )
    SectionHeader(stringResource(R.string.routine_actions))
    ActionRail(actions, fill = true)
}

private const val MAX_REST = 3600
private const val MAX_REST_DIGITS = 4
private val REST_PRESETS = listOf(30, 60, 90, 120, 180)
