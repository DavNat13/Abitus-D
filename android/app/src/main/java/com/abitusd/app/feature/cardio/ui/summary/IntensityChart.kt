package com.abitusd.app.feature.cardio.ui.summary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.SectionCard
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.core.i18n.DistanceUnit
import com.abitusd.app.feature.cardio.domain.Band
import com.abitusd.app.feature.cardio.domain.CardioSummaries
import com.abitusd.app.feature.cardio.domain.IntensityAnalysis
import com.abitusd.app.feature.cardio.ui.CardioFormat
import com.abitusd.app.feature.cardio.ui.CardioLabels

private const val MIN_BAR = 0.15f
private const val PERCENT = 100

/**
 * Intensity by stretches (11g A1, A4) as horizontal bars like the splits of running apps: one row
 * per stretch with its end distance, pace, a bar (longer is faster) colored by the band against the
 * activity's average, and its elevation change. The legend gives the share of time in each band.
 */
@Composable
fun IntensityChart(
    profileJson: String,
    unit: DistanceUnit,
) {
    val stretches = remember(profileJson) { IntensityAnalysis.stretches(CardioSummaries.decodeProfile(profileJson)) }
    if (stretches.size < 2) return
    val c = AppTheme.colors
    val fast = stretches.minOf { it.paceSPerKm }
    val unitLabel = stringResource(CardioLabels.unit(unit))
    SectionCard(stringResource(R.string.cardio_intensity), icon = AppIcons.Progression) {
        Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.md)) {
            val share = IntensityAnalysis.timeShare(stretches)
            Band.entries.forEach {
                val pct = Math.round((share[it] ?: 0.0) * PERCENT).toInt()
                LegendDot(
                    bandColor(it, c),
                    stringResource(R.string.cardio_band_share, stringResource(bandLabel(it)), pct),
                )
            }
        }
        BarTableHeader(
            unitLabel,
            stringResource(R.string.cardio_pace_label),
            stringResource(R.string.cardio_altitude_label),
        )
        stretches.forEach { s ->
            val pace = CardioFormat.pace(s.paceSPerKm, unit)
            val end = CardioFormat.distance(s.endM, unit)
            val climb = s.climbM?.let { stringResource(R.string.cardio_signed_meters, it.toInt()) } ?: ""
            BarTableRow(
                end,
                pace,
                (fast / s.paceSPerKm).toFloat().coerceAtLeast(MIN_BAR),
                bandColor(s.band, c),
                climb,
                stringResource(
                    R.string.cardio_stretch_description,
                    end,
                    unitLabel,
                    pace,
                    stringResource(bandLabel(s.band)),
                    climb,
                ),
            )
        }
    }
}
