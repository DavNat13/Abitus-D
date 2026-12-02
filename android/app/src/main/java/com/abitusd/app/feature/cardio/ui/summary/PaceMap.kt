package com.abitusd.app.feature.cardio.ui.summary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.cardio.domain.Band
import com.abitusd.app.feature.cardio.domain.CardioSummaries
import com.abitusd.app.feature.cardio.domain.GeoMath
import com.abitusd.app.feature.cardio.domain.IntensityAnalysis
import com.abitusd.app.feature.cardio.ui.map.MapStyle
import com.abitusd.app.feature.cardio.ui.map.RouteMap

/**
 * Route painted by pace (11g A3): each segment takes the band of its stretch (faster, steady,
 * slower), placed by its distance along the route scaled to the profile; legend with words.
 */
@Composable
fun PaceMap(
    route: List<Pair<Double, Double>>,
    profileJson: String,
    style: MapStyle,
) {
    val c = AppTheme.colors
    val colors =
        remember(route, profileJson, c) {
            val stretches = IntensityAnalysis.stretches(CardioSummaries.decodeProfile(profileJson))
            if (stretches.size < 2) {
                null
            } else {
                val along =
                    route.zipWithNext().runningFold(0.0) { acc, (a, b) ->
                        acc +
                            GeoMath.distanceM(a.first, a.second, b.first, b.second)
                    }
                val scale = stretches.last().endM / along.last().coerceAtLeast(1.0)
                along.zipWithNext().map { (a, b) ->
                    val mid = (a + b) / 2 * scale
                    bandColor(stretches.firstOrNull { mid <= it.endM }?.band ?: Band.STEADY, c).toArgb()
                }
            }
        }
    RouteMap(route, stringResource(R.string.cardio_route_description), follow = false, style = style, colors = colors)
    if (colors != null) {
        Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.md)) {
            Band.entries.forEach { LegendDot(bandColor(it, c), stringResource(bandLabel(it))) }
        }
    }
}
