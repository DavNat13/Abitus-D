package com.abitusd.app.feature.workout.ui.active

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.abitusd.app.R
import com.abitusd.app.core.database.session.SetEntity
import com.abitusd.app.core.database.session.SetType
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.icon.SetIcons
import com.abitusd.app.core.designsystem.theme.AppShapes
import com.abitusd.app.core.designsystem.theme.AppSizes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme

/**
 * The set being worked: number badge, reps and load tiles, RPE or RIR, the previous time and a
 * full-width "Completar serie" at thumb height. Type, note and removal live in the options sheet.
 */
@Composable
internal fun SetCard(
    set: SetEntity,
    number: Int,
    previous: SetEntity?,
    block: ExerciseBlock,
    actions: SetActions,
) {
    val colors = AppTheme.colors
    Column(
        Modifier
            .fillMaxWidth()
            .background(colors.surfaceSoft, AppShapes.card)
            .padding(AppSpacing.sm),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            SetNumber(number, done = false)
            Column(Modifier.weight(1f)) {
                Text(
                    stringResource(R.string.card_set_title, number),
                    style = AppTheme.typography.titleMedium,
                    color = colors.textPrimary,
                    modifier = Modifier.semantics { heading() },
                )
                SetTypeLine(set)
            }
            IconButton(actions.onOptions, Modifier.size(AppSizes.touchTarget)) {
                Icon(
                    painterResource(AppIcons.More),
                    stringResource(R.string.card_options, number),
                    tint = colors.textSecondary,
                )
            }
        }
        SessionSetFields(set, block, actions.onChange)
        SetExtras(set, previous)
        AppButton(
            stringResource(R.string.card_complete),
            actions.onComplete,
            Modifier.fillMaxWidth(),
            icon = AppIcons.Check,
        )
    }
}

/** Callbacks of one set card, so the cards stay small. */
internal class SetActions(
    val onChange: ((SetEntity) -> SetEntity) -> Unit,
    val onComplete: () -> Unit,
    val onOptions: () -> Unit,
    val onOpen: () -> Unit,
)

/** Type of a non-normal set, with its icon. */
@Composable
internal fun SetTypeLine(set: SetEntity) {
    val side =
        when (set.side) {
            "left" -> R.string.side_left
            "right" -> R.string.side_right
            else -> null
        }
    side?.let { IconText(SetIcons.SetType, stringResource(it)) }
    if (set.setType == SetType.NORMAL) return
    IconText(SetIcons.SetType, stringResource(typeLabel(set.setType)))
}

/** "Anterior: ..." as secondary data and the set note, each with its icon. */
@Composable
private fun SetExtras(
    set: SetEntity,
    previous: SetEntity?,
) {
    val before = previous?.let { setValue(it) }?.takeIf { it.isNotBlank() }
    before?.let { IconText(AppIcons.History, stringResource(R.string.workout_previous_value, it)) }
    set.notes.takeIf { it.isNotBlank() }?.let { IconText(AppIcons.Notes, it) }
}

@Composable
internal fun IconText(
    icon: Int,
    text: String,
) {
    val colors = AppTheme.colors
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(AppSpacing.xxs)) {
        Icon(painterResource(icon), null, tint = colors.textSecondary, modifier = Modifier.size(AppSizes.iconTiny))
        Text(text, style = AppTheme.typography.caption, color = colors.textSecondary)
    }
}
