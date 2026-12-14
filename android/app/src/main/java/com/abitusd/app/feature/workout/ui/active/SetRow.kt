package com.abitusd.app.feature.workout.ui.active

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import com.abitusd.app.R
import com.abitusd.app.core.database.session.SetEntity
import com.abitusd.app.core.database.session.SetType
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppShapes
import com.abitusd.app.core.designsystem.theme.AppSizes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.workout.domain.failed

/** Callbacks of one set. */
internal class SetActions(
    val onChange: ((SetEntity) -> SetEntity) -> Unit,
    val onComplete: () -> Unit,
    val onOptions: () -> Unit,
    val onOpen: () -> Unit,
)

/** One set in one line: number, values and, while pending, a check to complete it as written. */
@Composable
internal fun SetRow(
    set: SetEntity,
    number: Int,
    actions: SetActions,
) {
    val colors = AppTheme.colors
    val done = set.completedAt != null
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = AppSizes.touchTarget)
            .clip(AppShapes.field)
            .background(
                when {
                    set.failed -> colors.warningContainer
                    done -> colors.successContainer
                    else -> colors.surfaceSoft
                },
            )
            .clickable(role = Role.Button, onClick = actions.onOpen)
            .padding(start = AppSpacing.sm),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(number.toString(), style = AppTheme.typography.label, color = colors.textSecondary)
        Column(Modifier.weight(1f)) {
            Text(
                if (set.failed) {
                    stringResource(R.string.set_failed)
                } else {
                    setSummary(set).ifBlank { stringResource(R.string.plan_set_empty) }
                },
                style = AppTheme.typography.body,
                color = colors.textPrimary,
            )
            setTags(set)?.let { Text(it, style = AppTheme.typography.caption, color = colors.textSecondary) }
        }
        if (done) {
            Box(Modifier.size(AppSizes.touchTarget), contentAlignment = Alignment.Center) {
                if (set.failed) {
                    Icon(painterResource(AppIcons.Close), stringResource(R.string.set_failed), tint = colors.warning)
                } else {
                    Icon(painterResource(AppIcons.Check), stringResource(R.string.card_done), tint = colors.successText)
                }
            }
        } else {
            IconButton(actions.onComplete, Modifier.size(AppSizes.touchTarget)) {
                Icon(
                    painterResource(AppIcons.Check),
                    stringResource(R.string.card_complete_set, number),
                    tint = colors.primary,
                )
            }
        }
    }
}

/** The set being worked: its fields and one button. */
@Composable
internal fun ActiveSet(
    set: SetEntity,
    number: Int,
    block: ExerciseBlock,
    actions: SetActions,
) {
    val colors = AppTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xxs)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    stringResource(R.string.card_set_title, number),
                    style = AppTheme.typography.titleMedium,
                    color = colors.textPrimary,
                )
                setTags(set)?.let { Text(it, style = AppTheme.typography.caption, color = colors.textSecondary) }
            }
            IconButton(actions.onOptions) {
                Icon(
                    painterResource(AppIcons.More),
                    stringResource(R.string.card_options, number),
                    tint = colors.textSecondary,
                )
            }
        }
        SessionSetFields(set, block, actions.onChange)
        AppButton(
            stringResource(R.string.card_complete),
            actions.onComplete,
            Modifier.fillMaxWidth(),
            icon = AppIcons.Check,
        )
    }
}

/** Type and side of a set, when they say something. */
@Composable
private fun setTags(set: SetEntity): String? {
    val side =
        when (set.side) {
            "left" -> stringResource(R.string.side_left)
            "right" -> stringResource(R.string.side_right)
            else -> null
        }
    val type = if (set.setType == SetType.NORMAL) null else stringResource(typeLabel(set.setType))
    return listOfNotNull(type, side, set.notes.ifBlank { null }).joinToString(", ").ifEmpty { null }
}
