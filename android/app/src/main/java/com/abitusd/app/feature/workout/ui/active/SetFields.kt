package com.abitusd.app.feature.workout.ui.active

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import com.abitusd.app.R
import com.abitusd.app.core.database.session.SetEntity
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.icon.SetIcons
import com.abitusd.app.core.designsystem.theme.AppShapes
import com.abitusd.app.core.designsystem.theme.AppSizes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.workout.domain.SetSteps

/**
 * Reps (or time) and load (or added load) of a set as two tiles with one-tap minus and plus.
 * Side by side; stacked when the text is very large so nothing is cut.
 */
@Composable
internal fun SetFields(
    set: SetEntity,
    bodyweight: Boolean,
    onChange: ((SetEntity) -> SetEntity) -> Unit,
) {
    val timed = set.reps == null && set.durationS != null
    val amount: @Composable (Modifier) -> Unit = { m ->
        if (timed) {
            val seconds = stringResource(R.string.card_seconds, set.durationS ?: 0)
            ValueTile(SetIcons.Duration, stringResource(R.string.card_time), seconds, {
                onChange { SetSteps.seconds(it, -SetSteps.SECONDS_STEP) }
            }, { onChange { SetSteps.seconds(it, SetSteps.SECONDS_STEP) } }, m)
        } else {
            ValueTile(SetIcons.Reps, stringResource(R.string.card_reps), (set.reps ?: 0).toString(), {
                onChange { SetSteps.reps(it, -1) }
            }, { onChange { SetSteps.reps(it, 1) } }, m)
        }
    }
    val load: @Composable (Modifier) -> Unit = { m ->
        val kg = if (bodyweight) set.addedLoadKg else set.loadKg
        val value =
            when {
                kg != null && bodyweight -> stringResource(R.string.card_added_kg, formatKg(kg))
                bodyweight -> stringResource(R.string.card_no_added)
                else -> stringResource(R.string.card_kg, formatKg(kg ?: 0.0))
            }
        val label = stringResource(if (bodyweight) R.string.card_added_load else R.string.card_load)
        ValueTile(if (bodyweight) SetIcons.AddedLoad else SetIcons.Load, label, value, {
            onChange { SetSteps.load(it, -SetSteps.LOAD_STEP, bodyweight) }
        }, { onChange { SetSteps.load(it, SetSteps.LOAD_STEP, bodyweight) } }, m)
    }
    if (largeText()) {
        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
            amount(Modifier.fillMaxWidth())
            load(Modifier.fillMaxWidth())
        }
    } else {
        Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
            amount(Modifier.weight(1f))
            load(Modifier.weight(1f))
        }
    }
}

/** A labeled value with a 48 dp minus and plus under it; the label names both buttons. */
@Composable
internal fun ValueTile(
    icon: Int,
    label: String,
    value: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    Column(
        modifier.background(colors.surface, AppShapes.field).padding(AppSpacing.xs),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.xxs),
    ) {
        Column(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.xxs),
            ) {
                Icon(painterResource(icon), null, tint = colors.primary, modifier = Modifier.size(AppSizes.iconTiny))
                Text(label, style = AppTheme.typography.label, color = colors.textSecondary)
            }
            Text(
                value,
                style = AppTheme.typography.titleLarge,
                color = colors.textPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
            StepButton(AppIcons.Remove, stringResource(R.string.card_decrease, label), onMinus, Modifier.weight(1f))
            StepButton(AppIcons.Add, stringResource(R.string.card_increase, label), onPlus, Modifier.weight(1f))
        }
    }
}

@Composable
internal fun StepButton(
    icon: Int,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FilledTonalIconButton(
        onClick = onClick,
        modifier = modifier.height(AppSizes.touchTarget),
        shape = AppShapes.button,
        colors =
            IconButtonDefaults.filledTonalIconButtonColors(
                containerColor = AppTheme.colors.primaryContainer,
                contentColor = AppTheme.colors.onPrimaryContainer,
            ),
    ) { Icon(painterResource(icon), description) }
}

/** True at very large text (150 % and up), where rows stack instead of sitting side by side. */
@Composable
internal fun largeText(): Boolean = LocalDensity.current.fontScale >= LARGE_TEXT

private const val LARGE_TEXT = 1.5f
