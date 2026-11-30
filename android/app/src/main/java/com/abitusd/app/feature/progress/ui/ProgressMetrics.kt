package com.abitusd.app.feature.progress.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.database.progress.RangeTotals
import com.abitusd.app.core.designsystem.component.IconRow
import com.abitusd.app.core.designsystem.component.STACK_SCALE
import com.abitusd.app.core.designsystem.component.SectionCard
import com.abitusd.app.core.designsystem.component.StatTile
import com.abitusd.app.core.designsystem.component.Trend
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import kotlin.math.abs
import kotlin.math.roundToLong

@Composable
internal fun ProgressMetrics(
    now: RangeTotals?,
    before: RangeTotals?,
) {
    val metrics =
        listOf(
            MetricTile(
                R.string.progress_sessions,
                AppIcons.Calendar,
                now?.sessions?.toLong(),
                before?.sessions?.toLong(),
            ),
            MetricTile(R.string.progress_sets, AppIcons.Train, now?.sets?.toLong(), before?.sets?.toLong()),
            MetricTile(
                R.string.progress_volume,
                AppIcons.Weight,
                now?.volumeKg?.roundToLong(),
                before?.volumeKg?.roundToLong(),
            ),
            MetricTile(R.string.progress_minutes, AppIcons.Timer, now?.minutes, before?.minutes),
            MetricTile(R.string.progress_density, AppIcons.Timer, density(now), density(before)),
        )
    if (LocalDensity.current.fontScale > STACK_SCALE) {
        metrics.forEach { MetricCard(it) }
    } else {
        metrics.chunked(2).forEach { pair ->
            Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                pair.forEach { metric -> MetricCard(metric, Modifier.weight(1f).fillMaxHeight()) }
            }
        }
    }
}

/** Density: work volume per minute of session (phase 6b). */
private fun density(t: RangeTotals?): Long? =
    t?.takeIf { it.minutes > 0 }?.let { (it.volumeKg / it.minutes).roundToLong() }

private data class MetricTile(
    val label: Int,
    val icon: Int,
    val now: Long?,
    val before: Long?,
)

/** One StatTile per figure: the value and one short line against last week (redesign 19c). */
@Composable
private fun MetricCard(
    metric: MetricTile,
    modifier: Modifier = Modifier,
) {
    val now = metric.now ?: 0
    val before = metric.before ?: 0
    val delta = now - before
    val locale = LocalConfiguration.current.locales[0]
    val (change, trend) =
        when {
            before == 0L && now > 0 -> {
                stringResource(R.string.progress_first_week) to Trend.None
            }

            delta > 0 -> {
                stringResource(R.string.progress_delta_up, String.format(locale, "%,d", delta)) to Trend.Up
            }

            delta < 0 -> {
                stringResource(R.string.progress_delta_down, String.format(locale, "%,d", -delta)) to
                    Trend.Down
            }

            else -> {
                stringResource(R.string.progress_delta_same) to Trend.Flat
            }
        }
    StatTile(
        stringResource(metric.label),
        String.format(locale, "%,d", now),
        modifier = modifier,
        change = change,
        trend = trend,
        icon = metric.icon,
    )
}
