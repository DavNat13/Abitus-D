package com.abitusd.app.core.designsystem.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import com.abitusd.app.core.designsystem.motion.AppMotion
import com.abitusd.app.core.designsystem.motion.rememberReduceMotion
import com.abitusd.app.core.designsystem.theme.AppShapes
import com.abitusd.app.core.designsystem.theme.AppSizes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme

/**
 * Pill segmented control for the sub-sections of a screen. The selected segment is filled with
 * primaryContainer (05c, Evolución 2026-11-29). With enlarged text the segments keep their full
 * label and the row scrolls sideways instead of cutting words.
 */
@Composable
fun SegmentedTabs(
    labels: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    val large = LocalDensity.current.fontScale > STACK_SCALE
    val reduce = rememberReduceMotion()
    val row =
        modifier
            .fillMaxWidth()
            .background(colors.surfaceSoft, AppShapes.pill)
            .let { if (large) it.horizontalScroll(rememberScrollState()) else it }
            .padding(AppSpacing.xxs)
            .selectableGroup()
    Row(row, horizontalArrangement = Arrangement.spacedBy(AppSpacing.xxs)) {
        labels.forEachIndexed { index, label ->
            val isSelected = index == selected
            val background by animateColorAsState(
                if (isSelected) colors.primaryContainer else colors.surfaceSoft,
                tween(if (reduce) 0 else AppMotion.MICRO_MS),
                label = "segment",
            )
            Box(
                Modifier
                    .let { if (large) it else it.weight(1f) }
                    .heightIn(min = AppSizes.touchTarget)
                    .clip(AppShapes.pill)
                    .background(background, AppShapes.pill)
                    .selectable(isSelected, role = Role.Tab) { onSelect(index) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    label,
                    style = AppTheme.typography.label,
                    color = if (isSelected) colors.onPrimaryContainer else colors.textSecondary,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(horizontal = if (large) AppSpacing.md else AppSpacing.xxs),
                )
            }
        }
    }
}
