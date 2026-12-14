package com.abitusd.app.feature.cardio.ui.live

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
import com.abitusd.app.core.designsystem.theme.AppShapes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.cardio.ui.Metric

/** Past this text scale a single column keeps every number whole. */
private const val ONE_COLUMN_SCALE = 1.6f

/**
 * Figures of the live activity on the brand gradient, in equal columns: the name of each one
 * first and its number below, so all of them line up and read at a glance.
 */
@Composable
internal fun MetricGrid(metrics: List<Metric>) {
    val c = AppTheme.colors
    val columns = if (LocalDensity.current.fontScale > ONE_COLUMN_SCALE) 1 else 2
    Column(
        Modifier
            .fillMaxWidth()
            .background(Brush.linearGradient(listOf(c.heroStart, c.heroEnd)), AppShapes.hero)
            .padding(horizontal = AppSpacing.lg, vertical = AppSpacing.md),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
    ) {
        metrics.chunked(columns).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppSpacing.md)) {
                row.forEach { Cell(it, Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun Cell(
    metric: Metric,
    modifier: Modifier,
) {
    val c = AppTheme.colors
    Column(
        modifier.clearAndSetSemantics { contentDescription = "${metric.label} ${metric.value} ${metric.unit}" },
    ) {
        Text(metric.label, style = AppTheme.typography.label, color = c.heroAccent)
        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(AppSpacing.xxs)) {
            Text(metric.value, style = AppTheme.typography.headline, color = c.onHero, maxLines = 1)
            if (metric.unit.isNotEmpty()) {
                Text(
                    metric.unit,
                    style = AppTheme.typography.label,
                    color = c.heroAccent,
                    modifier = Modifier.padding(bottom = AppSpacing.xxxs),
                )
            }
        }
    }
}
