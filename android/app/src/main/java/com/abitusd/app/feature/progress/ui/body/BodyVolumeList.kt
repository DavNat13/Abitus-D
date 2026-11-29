package com.abitusd.app.feature.progress.ui.body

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.SectionCard
import com.abitusd.app.core.designsystem.component.VolumeBars
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppColors
import com.abitusd.app.core.designsystem.theme.AppShapes
import com.abitusd.app.core.designsystem.theme.AppSizes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme

/**
 * Trained muscles with their weekly sets against the target range, fewest first so the
 * neglected ones lead; muscles with no sets close the card in one block. Rows are tappable and
 * also cover muscles the drawing cannot show.
 */
@Composable
internal fun BodyVolumeList(
    state: BodyState,
    onSelect: (String) -> Unit,
) {
    val colors = AppTheme.colors
    val (untrained, trained) = state.byKey.entries.partition { it.value.perWeek <= 0.0 }
    SectionCard(stringResource(R.string.body_list), icon = AppIcons.Steps) {
        if (trained.isEmpty()) {
            Text(stringResource(R.string.body_empty), style = AppTheme.typography.body)
            return@SectionCard
        }
        Text(
            stringResource(R.string.body_list_order),
            style = AppTheme.typography.caption,
            color = colors.textSecondary,
        )
        trained.sortedBy { it.value.perWeek }.forEach { (key, muscle) ->
            val level = status(muscle.perWeek, state.minSets, state.maxSets)
            val bound = if (level == LOW) state.minSets else state.maxSets
            Column(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = AppSizes.touchTarget)
                    .clickable(role = Role.Button, onClickLabel = stringResource(R.string.body_open_detail)) {
                        onSelect(key)
                    }.padding(vertical = AppSpacing.xs),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
            ) {
                VolumeBars(
                    listOf(muscle.name to muscle.perWeek),
                    targets = listOf(state.minSets..state.maxSets),
                    barColors = listOf(statusColor(level, colors)),
                )
                StatusPill(
                    stringResource(STATUS_LABELS.first { it.first == level }.second, bound),
                    statusColor(level, colors),
                    colors,
                )
            }
        }
        if (untrained.isNotEmpty()) {
            Column(
                Modifier.padding(vertical = AppSpacing.xs),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
            ) {
                StatusPill(stringResource(R.string.body_untrained_count, untrained.size), colors.outlineStrong, colors)
                Text(
                    untrained.map { it.value.name }.sorted().joinToString(", "),
                    style = AppTheme.typography.body,
                    color = colors.textSecondary,
                )
            }
        }
    }
}

/** Status in words with a dot of the map color, so color is never the only signal. */
@Composable
private fun StatusPill(
    text: String,
    dot: Color,
    colors: AppColors,
) {
    Row(
        Modifier
            .background(
                colors.surfaceSoft,
                AppShapes.pill,
            ).padding(horizontal = AppSpacing.sm, vertical = AppSpacing.xxs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
    ) {
        Box(Modifier.size(AppSpacing.xs).background(dot, CircleShape))
        Text(text, style = AppTheme.typography.label, color = colors.textPrimary)
    }
}
