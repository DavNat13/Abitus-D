package com.abitusd.app.feature.workout.ui.summary

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.IconBadge
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.motion.AppMotion
import com.abitusd.app.core.designsystem.motion.rememberReduceMotion
import com.abitusd.app.core.designsystem.theme.AppShapes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme

/**
 * Sober record celebration (18b item 6): a soft success card that eases in once, no emojis and
 * no motion when the system reduces animations. Screen readers hear it as a polite update.
 */
@Composable
internal fun RecordCelebration(lines: List<String>) {
    val colors = AppTheme.colors
    val reduce = rememberReduceMotion()
    val progress = remember { Animatable(if (reduce) 1f else 0f) }
    LaunchedEffect(
        Unit,
    ) { if (!reduce) progress.animateTo(1f, tween(ENTER_MS, easing = AppMotion.EmphasizedDecelerate)) }
    Column(
        Modifier
            .fillMaxWidth()
            .graphicsLayer {
                alpha = progress.value
                val scale = START_SCALE + (1f - START_SCALE) * progress.value
                scaleX = scale
                scaleY = scale
            }.background(colors.successContainer, AppShapes.card)
            .padding(AppSpacing.md)
            .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
        verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            IconBadge(AppIcons.Progression, container = colors.success, tint = colors.onPrimary)
            Text(
                pluralStringResource(R.plurals.summary_new_records, lines.size, lines.size),
                style = AppTheme.typography.titleMedium,
                color = colors.textPrimary,
                modifier = Modifier.semantics { heading() },
            )
        }
        lines.forEach { Text(it, style = AppTheme.typography.body, color = colors.textPrimary) }
    }
}

/** Entrance of the card: within the 400 ms ceiling of 05c for anything but charts. */
private const val ENTER_MS = 400
private const val START_SCALE = 0.96f
