package com.abitusd.app.feature.cardio.ui.summary

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.abitusd.app.feature.cardio.domain.ActivityProfile
import com.abitusd.app.feature.cardio.domain.CardioSummaries
import com.abitusd.app.feature.cardio.ui.CardioFormat
import com.abitusd.app.feature.cardio.ui.CardioLabels

private const val HEIGHT = 170
private const val LINE = 3
private const val DOT = 5
private const val AREA_ALPHA = 0.22f
private const val AREA_SCALE = 0.6

/**
 * Pace over the elevation profile in one chart (11g A2): elevation as an area, pace as a line
 * (drawn so faster is higher). Tapping shows pace and altitude at that distance.
 */
@Composable
fun PaceElevationChart(
    profileJson: String,
    unit: DistanceUnit,
) {
    val profile = remember(profileJson) { CardioSummaries.decodeProfile(profileJson) }
    val pace = remember(profile) { ActivityProfile.pace(profile) }
    if (pace.size < 2) return
    val c = AppTheme.colors
    val total = profile.last().m
    var picked by remember(pace) { mutableIntStateOf(pace.lastIndex) }
    val alts = profile.mapNotNull { p -> p.a?.let { p.m to it } }
    val fast = pace.minOf { it.second }
    val slow = pace.maxOf { it.second }.coerceAtLeast(fast + 1)
    val description = stringResource(R.string.cardio_chart_pace_description)
    SectionCard(stringResource(R.string.cardio_chart_pace_elevation), icon = AppIcons.Timer) {
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(HEIGHT.dp)
                .semantics { contentDescription = description }
                .pointerInput(pace) {
                    detectTapGestures { o ->
                        val m = o.x / size.width * total
                        picked = pace.indices.minBy { kotlin.math.abs(pace[it].first - m) }
                    }
                },
        ) {
            if (alts.size > 1) {
                val lo = alts.minOf { it.second }
                val span = (alts.maxOf { it.second } - lo).coerceAtLeast(1.0)
                val area = Path().apply { moveTo(0f, size.height) }
                alts.forEach { (m, a) ->
                    area.lineTo(
                        (m / total * size.width).toFloat(),
                        (
                            size.height *
                                (1 - (a - lo) / span * AREA_SCALE)
                        ).toFloat(),
                    )
                }
                area.lineTo(size.width, size.height)
                area.close()
                drawPath(area, c.success.copy(alpha = AREA_ALPHA))
            }
            val at = { i: Int ->
                Offset(
                    (pace[i].first / total * size.width).toFloat(),
                    (
                        size.height *
                            (0.1 + 0.8 * (pace[i].second - fast) / (slow - fast))
                    ).toFloat(),
                )
            }
            val line =
                Path().apply {
                    pace.indices.forEach {
                        if (it ==
                            0
                        ) {
                            moveTo(at(it).x, at(it).y)
                        } else {
                            lineTo(at(it).x, at(it).y)
                        }
                    }
                }
            drawPath(line, c.cardio, style = Stroke(LINE.dp.toPx()))
            drawCircle(c.cardio, DOT.dp.toPx(), at(picked))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.md)) {
            LegendDot(c.cardio, stringResource(R.string.cardio_pace_label))
            if (alts.size > 1) LegendDot(c.success, stringResource(R.string.cardio_altitude_label))
        }
        val m = pace[picked].first
        Line(
            stringResource(
                R.string.cardio_value_unit,
                CardioFormat.distance(m, unit),
                stringResource(CardioLabels.unit(unit)),
            ),
            stringResource(
                R.string.cardio_value_unit,
                CardioFormat.pace(pace[picked].second, unit),
                stringResource(CardioLabels.paceUnit(unit)),
            ),
        )
    }
}
