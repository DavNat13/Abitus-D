package com.abitusd.app.feature.train.ui.routines

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import com.abitusd.app.R
import com.abitusd.app.core.database.planning.GroupKind
import com.abitusd.app.core.database.planning.RoutineGroupEntity
import com.abitusd.app.core.designsystem.component.AppBottomSheet
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.AppChip
import com.abitusd.app.core.designsystem.component.AppTextField
import com.abitusd.app.core.designsystem.component.NavRow
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppSpacing

/** Where an exercise goes: an existing group, a new one or none. */
@Composable
internal fun GroupPickSheet(
    current: String,
    groups: List<RoutineGroupEntity>,
    codes: List<String>,
    onJoin: (String) -> Unit,
    onNew: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    AppBottomSheet(stringResource(R.string.group_menu), onDismiss) {
        codes.filter { it != current }.forEach { code ->
            val amrap = groups.firstOrNull { it.code == code }?.kind == GroupKind.AMRAP
            val name = if (amrap) R.string.group_amrap else R.string.group_superset
            NavRow(stringResource(name, code), { onJoin(code) })
        }
        NavRow(stringResource(R.string.group_new_superset), { onNew(GroupKind.SUPERSET) })
        NavRow(stringResource(R.string.group_new_amrap), { onNew(GroupKind.AMRAP) })
        if (current.isNotBlank()) NavRow(stringResource(R.string.group_none), { onJoin("") })
    }
}

/** Kind, rounds, time cap and rest of a group; every number is typed. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun GroupSettingsSheet(
    group: RoutineGroupEntity,
    onChange: (RoutineGroupEntity) -> Unit,
    onDismiss: () -> Unit,
) {
    AppBottomSheet(stringResource(R.string.group_settings), onDismiss) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
            listOf(GroupKind.SUPERSET to R.string.group_kind_superset, GroupKind.AMRAP to R.string.group_kind_amrap)
                .forEach { (kind, label) ->
                    AppChip(stringResource(label), group.kind == kind, {
                        val cap = group.timeCapS ?: DEFAULT_CAP_S.takeIf { kind == GroupKind.AMRAP }
                        onChange(group.copy(kind = kind, timeCapS = cap))
                    })
                }
        }
        val amrap = group.kind == GroupKind.AMRAP
        if (!amrap) {
            Number(R.string.group_rounds, group.rounds) { onChange(group.copy(rounds = it?.takeIf { v -> v in 1..100 })) }
        }
        if (amrap) {
            Number(R.string.group_time_cap, group.timeCapS?.div(MINUTE)) {
                onChange(group.copy(timeCapS = it?.takeIf { v -> v in 1..MAX_CAP_MIN }?.times(MINUTE)))
            }
        } else {
            Number(R.string.group_rest, group.restS) {
                onChange(group.copy(restS = it?.takeIf { v -> v in 0..MAX_REST }))
            }
        }
        AppButton(stringResource(R.string.plan_done), onDismiss, icon = AppIcons.Check)
    }
}

@Composable
private fun Number(
    label: Int,
    value: Int?,
    onValue: (Int?) -> Unit,
) {
    var text by remember(label) { mutableStateOf(value?.toString().orEmpty()) }
    AppTextField(
        value = text,
        onValueChange = { input ->
            text = input.filter(Char::isDigit).take(MAX_DIGITS)
            onValue(text.toIntOrNull())
        },
        label = stringResource(label),
        keyboardType = KeyboardType.Number,
    )
}

private const val MINUTE = 60
private const val DEFAULT_CAP_S = 600
private const val MAX_CAP_MIN = 240
private const val MAX_REST = 3600
private const val MAX_DIGITS = 4
