package com.abitusd.app.feature.cardio.ui.summary

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.chart.LineChart
import com.abitusd.app.core.designsystem.component.InfoPill
import com.abitusd.app.core.designsystem.component.SectionCard
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppShapes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.core.i18n.DistanceUnit
import com.abitusd.app.core.i18n.UnitConversion
import com.abitusd.app.feature.cardio.domain.ActivityProfile
import com.abitusd.app.feature.cardio.domain.CardioSummaries
import com.abitusd.app.feature.cardio.domain.IntensityAnalysis
import com.abitusd.app.feature.cardio.ui.CardioFormat
import com.abitusd.app.feature.cardio.ui.CardioLabels

private const val BAR_HEIGHT = 14
private const val MIN_BAR = 0.25f

/**
 * Pace along the distance. Pace is plotted negated so faster is higher, as running apps do;
 * the label always shows the real pace of the tapped point.
 */
@Composable
fun PaceChart(
    profileJson: String,
    unit: DistanceUnit,
) {
    val pace = ActivityProfile.pace(CardioSummaries.decodeProfile(profileJson))
    if (pace.size < 2) return
    val paceUnit = stringResource(CardioLabels.paceUnit(unit))
    SectionCard(stringResource(R.string.cardio_chart_pace), icon = AppIcons.Timer) {
        LineChart(
            pace.map { it.first.toLong() to -it.second },
            { "${CardioFormat.pace(-it, unit)} $paceUnit" },
            stringResource(R.string.cardio_chart_pace_description),
            color = AppTheme.colors.cardio,
        )
    }
}

/** Altitude along the distance, in meters. */
@Composable
fun ElevationChart(profileJson: String) {
    val alt = CardioSummaries.decodeProfile(profileJson).mapNotNull { p -> p.a?.let { p.m.toLong() to it } }
    if (alt.size < 2 || alt.maxOf { it.second } - alt.minOf { it.second } < 1) return
    SectionCard(stringResource(R.string.cardio_chart_elevation), icon = AppIcons.Progression) {
        LineChart(alt, {
            "${it.toInt()} m"
        }, stringResource(R.string.cardio_chart_elevation_description), color = AppTheme.colors.success)
    }
}

/** Splits as bars: longer is faster; the fastest is marked with a word, not only with color. */
@Composable
fun SplitsCard(
    json: String,
    unit: DistanceUnit,
    profileJson: String = "[]",
) {
    val km = CardioSummaries.decode(json)
    val profile = CardioSummaries.decodeProfile(profileJson)
    if (km.isEmpty()) return
    val unitM = if (unit == DistanceUnit.KM) CardioSummaries.KM else UnitConversion.METERS_PER_MILE
    val splits = CardioSummaries.splitsIn(km, unitM)
    val paces = splits.map { it.seconds * unitM / it.distanceM }
    val best = paces.min()
    val worst = paces.max()
    val paceUnit = stringResource(CardioLabels.paceUnit(unit))
    val fastest = stringResource(R.string.cardio_fastest)
    val c = AppTheme.colors
    SectionCard(stringResource(R.string.cardio_splits), icon = AppIcons.Lap) {
        splits.forEachIndexed { i, split ->
            val pace = paces[i]
            val share = if (worst == best) 1f else MIN_BAR + (1 - MIN_BAR) * ((worst - pace) / (worst - best)).toFloat()
            val isBest = pace == best && splits.size > 1
            val text = "${CardioFormat.duration(Math.round(pace))} $paceUnit"
            Row(
                Modifier.fillMaxWidth().clearAndSetSemantics {
                    contentDescription =
                        "${split.index}: $text${if (isBest) ", $fastest" else ""}"
                },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            ) {
                Text(
                    "${split.index}",
                    style = AppTheme.typography.label,
                    color = c.textSecondary,
                    modifier = Modifier.width(AppSpacing.xl),
                )
                Box(Modifier.weight(1f)) {
                    Box(
                        Modifier
                            .fillMaxWidth(share)
                            .height(BAR_HEIGHT.dp)
                            .background(if (isBest) c.cardio else c.primary, AppShapes.pill),
                    )
                }
                Text(text, style = AppTheme.typography.label, color = c.textPrimary)
            }
            SplitDetail(split, splits, profile)
            if (isBest) InfoPill(fastest, emphasized = true)
        }
    }
}

/** Time and elevation change of one split under its bar (11g A7). */
@Composable
private fun SplitDetail(
    split: com.abitusd.app.feature.cardio.domain.Split,
    all: List<com.abitusd.app.feature.cardio.domain.Split>,
    profile: List<com.abitusd.app.feature.cardio.domain.ProfilePoint>,
) {
    val start = all.takeWhile { it.index < split.index }.sumOf { it.distanceM }
    val end = start + split.distanceM
    val a = if (profile.size > 1) IntensityAnalysis.at(profile, start).a else null
    val b = if (profile.size > 1) IntensityAnalysis.at(profile, end).a else null
    val climb = if (a != null && b != null) (b - a).toInt() else null
    val time = CardioFormat.duration(Math.round(split.seconds))
    val text = climb?.let { stringResource(R.string.cardio_split_detail, time, it) } ?: time
    Text(text, style = AppTheme.typography.caption, color = AppTheme.colors.textSecondary)
}
