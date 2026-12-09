package com.abitusd.app.feature.cardio.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextOverflow
import com.abitusd.app.core.designsystem.theme.AppShapes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme

/** One number with its unit and label, e.g. 5:32 /km, Ritmo medio. */
data class Metric(
    val label: String,
    val value: String,
    val unit: String = "",
)

/**
 * Hero of a cardio screen on the brand gradient: the main figure in large tabular digits with
 * its unit in the warm accent, then up to three secondary figures in columns. Values and units
 * are separate so long units never wrap the number; each figure reads as one sentence.
 */
@Composable
fun CardioHero(
    main: Metric,
    secondary: List<Metric>,
    modifier: Modifier = Modifier,
    stackOnLargeText: Boolean = false,
    top: @Composable () -> Unit = {},
) {
    val c = AppTheme.colors
    // With large text the secondary figures go one per line so their labels are never cut.
    val stacked = stackOnLargeText && LocalDensity.current.fontScale > STACK_SCALE
    Column(
        modifier
            .fillMaxWidth()
            .background(Brush.linearGradient(listOf(c.heroStart, c.heroEnd)), AppShapes.hero)
            .padding(AppSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.md),
    ) {
        top()
        Column(Modifier.clearAndSetSemantics { contentDescription = "${main.label} ${main.value} ${main.unit}" }) {
            Text(main.label, style = AppTheme.typography.label, color = c.heroAccent)
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                Text(main.value, style = AppTheme.typography.displayNumeric, color = c.onHero)
                Text(
                    main.unit,
                    style = AppTheme.typography.titleMedium,
                    color = c.heroAccent,
                    modifier = Modifier.padding(bottom = AppSpacing.xs),
                )
            }
        }
        if (stacked) {
            secondary.forEach { SmallMetric(it, Modifier.fillMaxWidth()) }
        } else {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                secondary.forEach { SmallMetric(it, Modifier.weight(1f)) }
            }
        }
    }
}

private const val STACK_SCALE = 1.3f

@Composable
private fun SmallMetric(
    m: Metric,
    modifier: Modifier,
) {
    val c = AppTheme.colors
    Column(modifier.clearAndSetSemantics { contentDescription = "${m.label} ${m.value} ${m.unit}" }) {
        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(AppSpacing.xxxs)) {
            Text(m.value, style = AppTheme.typography.titleLarge, color = c.onHero, maxLines = 1)
            if (m.unit.isNotEmpty()) {
                Text(
                    m.unit,
                    style = AppTheme.typography.caption,
                    color = c.heroAccent,
                    maxLines = 1,
                )
            }
        }
        Text(
            m.label,
            style = AppTheme.typography.caption,
            color = c.onHero,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
