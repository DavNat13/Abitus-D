package com.abitusd.app.feature.cardio.ui.summary

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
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

private const val HEIGHT = 180
private const val GAP = 2
private const val MIN_BAR = 0.2f
private const val ALT_ALPHA = 0.18f
private const val ALT_SCALE = 0.5
private const val PERCENT = 100

/**
 * Intensity by stretches (11g A1): one bar per stretch, taller is faster, colored and named by the
 * band against the activity's average (data palette for color blindness), elevation drawn behind.
 * Tapping a bar shows that stretch below.
 */
@Composable
fun IntensityChart(
    profileJson: String,
    unit: DistanceUnit,
) {
    val profile = remember(profileJson) { CardioSummaries.decodeProfile(profileJson) }
    val stretches = remember(profile) { IntensityAnalysis.stretches(profile) }
    if (stretches.size < 2) return
    val c = AppTheme.colors
    var picked by remember(stretches) { mutableIntStateOf(stretches.indices.maxBy { -stretches[it].paceSPerKm }) }
    val total = stretches.last().endM
    val fast = stretches.minOf { it.paceSPerKm }
    val slow = stretches.maxOf { it.paceSPerKm }
    val alts = profile.mapNotNull { p -> p.a?.let { p.m to it } }
    val description = stringResource(R.string.cardio_intensity_description)
    SectionCard(stringResource(R.string.cardio_intensity), icon = AppIcons.Progression) {
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(HEIGHT.dp)
                .semantics { contentDescription = description }
                .pointerInput(stretches) {
                    detectTapGestures { o ->
                        val m = o.x / size.width * total
                        picked = stretches.indexOfFirst { m <= it.endM }.coerceAtLeast(0)
                    }
                },
        ) {
            if (alts.size > 1) {
                val lo = alts.minOf { it.second }
                val span = (alts.maxOf { it.second } - lo).coerceAtLeast(1.0)
                val path = Path().apply { moveTo(0f, size.height) }
                alts.forEach { (m, a) ->
                    path.lineTo(
                        (m / total * size.width).toFloat(),
                        (
                            size.height *
                                (1 - (a - lo) / span * ALT_SCALE)
                        ).toFloat(),
                    )
                }
                path.lineTo(size.width, size.height)
                path.close()
                drawPath(path, c.success.copy(alpha = ALT_ALPHA))
            }
            stretches.forEachIndexed { i, s ->
                val share =
                    if (slow ==
                        fast
                    ) {
                        1f
                    } else {
                        MIN_BAR + (1 - MIN_BAR) * ((slow - s.paceSPerKm) / (slow - fast)).toFloat()
                    }
                val x = (s.startM / total * size.width).toFloat()
                val w = ((s.endM - s.startM) / total * size.width).toFloat() - GAP.dp.toPx()
                val h = size.height * share
                val color = bandColor(s.band, c).copy(alpha = if (i == picked) 1f else 0.75f)
                drawRoundRect(color, Offset(x, size.height - h), Size(w, h), CornerRadius(GAP.dp.toPx()))
            }
        }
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
        val s = stretches[picked]
        val paceUnit = stringResource(CardioLabels.paceUnit(unit))
        val range =
            stringResource(
                R.string.cardio_stretch_range,
                CardioFormat.distance(s.startM, unit),
                CardioFormat.distance(s.endM, unit),
                stringResource(CardioLabels.unit(unit)),
            )
        Line(stringResource(R.string.cardio_stretch), range)
        Line(
            stringResource(bandLabel(s.band)),
            stringResource(R.string.cardio_value_unit, CardioFormat.pace(s.paceSPerKm, unit), paceUnit),
        )
        s.climbM?.let {
            Line(
                stringResource(R.string.cardio_climb),
                stringResource(R.string.cardio_meters, it.toInt()),
            )
        }
    }
}
