package com.abitusd.app.feature.cardio.ui.summary

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.SectionCard
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.core.i18n.DistanceUnit
import com.abitusd.app.core.i18n.UnitConversion
import com.abitusd.app.feature.cardio.domain.CardioSummaries
import com.abitusd.app.feature.cardio.domain.IntensityAnalysis
import com.abitusd.app.feature.cardio.ui.CardioFormat
import com.abitusd.app.feature.cardio.ui.CardioLabels

private const val MIN_BAR = 0.15f

/**
 * Splits as a table with horizontal bars, like running apps (11g A7): split number (or the
 * distance of the last partial one), pace, a bar where longer is faster (the fastest in the cardio
 * accent and named for screen readers) and the elevation change of the split.
 */
@Composable
fun SplitsCard(
    json: String,
    unit: DistanceUnit,
    profileJson: String = "[]",
) {
    val km = CardioSummaries.decode(json)
    if (km.isEmpty()) return
    val profile = CardioSummaries.decodeProfile(profileJson)
    val unitM = if (unit == DistanceUnit.KM) CardioSummaries.KM else UnitConversion.METERS_PER_MILE
    val splits = CardioSummaries.splitsIn(km, unitM)
    val paces = splits.map { it.seconds * unitM / it.distanceM }
    val best = paces.min()
    val c = AppTheme.colors
    val unitLabel = stringResource(CardioLabels.unit(unit))
    val fastest = stringResource(R.string.cardio_fastest)
    SectionCard(stringResource(R.string.cardio_splits), icon = AppIcons.Lap) {
        BarTableHeader(
            unitLabel,
            stringResource(R.string.cardio_pace_label),
            stringResource(R.string.cardio_altitude_label),
        )
        var start = 0.0
        splits.forEachIndexed { i, split ->
            val full = split.distanceM >= unitM - 1
            val label = if (full) split.index.toString() else CardioFormat.distance(split.distanceM, unit)
            val pace = CardioFormat.duration(Math.round(paces[i]))
            val a = if (profile.size > 1) IntensityAnalysis.at(profile, start).a else null
            val b = if (profile.size > 1) IntensityAnalysis.at(profile, start + split.distanceM).a else null
            val climb =
                if (a != null &&
                    b != null
                ) {
                    stringResource(R.string.cardio_signed_meters, (b - a).toInt())
                } else {
                    ""
                }
            val isBest = paces[i] == best && splits.size > 1
            BarTableRow(
                label,
                pace,
                (best / paces[i]).toFloat().coerceAtLeast(MIN_BAR),
                if (isBest) c.cardio else c.primary,
                climb,
                stringResource(
                    R.string.cardio_stretch_description,
                    label,
                    unitLabel,
                    pace,
                    if (isBest) fastest else "",
                    climb,
                ),
            )
            start += split.distanceM
        }
    }
}
