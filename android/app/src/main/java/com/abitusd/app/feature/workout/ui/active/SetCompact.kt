package com.abitusd.app.feature.workout.ui.active

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import com.abitusd.app.R
import com.abitusd.app.core.database.session.SetEntity
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.icon.SetIcons
import com.abitusd.app.core.designsystem.theme.AppShapes
import com.abitusd.app.core.designsystem.theme.AppSizes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme

/**
 * A set that is not being worked, in one line. Done: green card with border, check badge and
 * the word "Hecha" (not only color); tap to correct it. Pending: tap to open it, or complete it
 * as planned with the check button.
 */
@Composable
internal fun SetCompact(
    set: SetEntity,
    number: Int,
    actions: SetActions,
) {
    val colors = AppTheme.colors
    val done = set.completedAt != null
    val stacked = largeText()
    val summary = setSummary(set)
    val spoken =
        stringResource(if (done) R.string.card_done_set else R.string.card_pending_set, number, summary)
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = AppSizes.listItemMin)
            .clip(AppShapes.card)
            .background(if (done) colors.successContainer else colors.surfaceSoft)
            .then(if (done) Modifier.border(AppSizes.borderThin, colors.success, AppShapes.card) else Modifier)
            .clickable(role = Role.Button, onClick = actions.onOpen)
            .padding(horizontal = AppSpacing.sm, vertical = AppSpacing.xs),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SetNumber(number, done)
        Column(Modifier.weight(1f).clearAndSetSemantics { contentDescription = spoken }) {
            Text(
                stringResource(R.string.card_set_title, number),
                style = AppTheme.typography.label,
                color = if (done) colors.successText else colors.textSecondary,
            )
            Text(summary, style = AppTheme.typography.titleMedium, color = colors.textPrimary)
            SetTypeLine(set)
            if (done && stacked) DoneTag()
        }
        if (done) {
            if (!stacked) DoneTag()
        } else {
            OutlinedIconButton(
                onClick = actions.onComplete,
                modifier = Modifier.size(AppSizes.touchTarget),
                border = BorderStroke(AppSizes.borderButton, colors.primary),
            ) {
                Icon(
                    painterResource(AppIcons.Check),
                    stringResource(R.string.card_complete_set, number),
                    tint = colors.primary,
                )
            }
        }
    }
}

/** "Hecha" with a check: the done state is read, not only seen as green. */
@Composable
private fun DoneTag() {
    val colors = AppTheme.colors
    Row(
        Modifier
            .background(colors.success, AppShapes.pill)
            .padding(horizontal = AppSpacing.xs, vertical = AppSpacing.xxs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xxs),
    ) {
        Icon(painterResource(SetIcons.Done), null, Modifier.size(AppSizes.iconTiny), tint = colors.onPrimary)
        Text(stringResource(R.string.card_done), style = AppTheme.typography.label, color = colors.onPrimary)
    }
}

/** Set number as a round badge; a check when the set is done. */
@Composable
internal fun SetNumber(
    number: Int,
    done: Boolean,
) {
    val colors = AppTheme.colors
    Box(
        Modifier
            .size(AppSizes.badge)
            .background(if (done) colors.success else colors.primaryContainer, AppShapes.pill),
        contentAlignment = Alignment.Center,
    ) {
        if (done) {
            Icon(painterResource(AppIcons.Check), null, Modifier.size(AppSizes.iconSmall), tint = colors.onPrimary)
        } else {
            Text(number.toString(), style = AppTheme.typography.titleMedium, color = colors.onPrimaryContainer)
        }
    }
}
