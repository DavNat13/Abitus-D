package com.abitusd.app.feature.workout.ui.active

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import com.abitusd.app.R
import com.abitusd.app.core.database.session.SetEntity
import com.abitusd.app.core.designsystem.component.AppChip
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.icon.SetIcons
import com.abitusd.app.core.designsystem.theme.AppShapes
import com.abitusd.app.core.designsystem.theme.AppSizes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.workout.domain.ExerciseTarget
import com.abitusd.app.feature.workout.domain.SetSteps

/**
 * RPE or RIR of a set: two chips pick the scale (the coach uses one or the other; the target's
 * scale comes first) and a compact minus and plus moves it. Wraps when the text is large.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SetEffort(
    set: SetEntity,
    target: ExerciseTarget?,
    onChange: ((SetEntity) -> SetEntity) -> Unit,
) {
    val colors = AppTheme.colors
    val prefersRir = set.rpe == null && (set.rir != null || (target?.rir != null && target.rpe == null))
    var rir by rememberSaveable(set.id) { mutableStateOf(prefersRir) }
    val label = stringResource(if (rir) R.string.card_rir else R.string.card_rpe)
    val current = if (rir) set.rir?.toString() else set.rpe?.let { formatKg(it) }
    val value = current ?: stringResource(R.string.card_effort_empty)
    val spoken = stringResource(R.string.card_effort_value, label, current ?: stringResource(R.string.card_not_set))
    FlowRow(
        Modifier.fillMaxWidth().background(colors.surface, AppShapes.field).padding(AppSpacing.xs),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
    ) {
        Row(
            Modifier.heightIn(min = AppSizes.touchTarget),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        ) {
            Icon(
                painterResource(if (rir) SetIcons.Rir else SetIcons.Rpe),
                null,
                tint = colors.primary,
                modifier = Modifier.size(AppSizes.iconSmall),
            )
            AppChip(stringResource(R.string.card_rpe), !rir, { rir = false })
            AppChip(stringResource(R.string.card_rir), rir, { rir = true })
        }
        Row(
            Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        ) {
            val step = { up: Boolean ->
                onChange {
                    if (rir) {
                        SetSteps.rir(it, up, target?.rir ?: SetSteps.DEFAULT_RIR)
                    } else {
                        SetSteps.rpe(it, up, target?.rpe ?: SetSteps.DEFAULT_RPE)
                    }
                }
            }
            StepButton(
                AppIcons.Remove,
                stringResource(R.string.card_decrease, label),
                { step(false) },
                Modifier.weight(1f),
            )
            Text(
                value,
                style = AppTheme.typography.titleMedium,
                color = colors.textPrimary,
                textAlign = TextAlign.Center,
                modifier =
                    Modifier.weight(1f).semantics {
                        contentDescription = spoken
                        liveRegion = LiveRegionMode.Polite
                    },
            )
            StepButton(
                AppIcons.Add,
                stringResource(R.string.card_increase, label),
                { step(true) },
                Modifier.weight(1f),
            )
        }
    }
}
