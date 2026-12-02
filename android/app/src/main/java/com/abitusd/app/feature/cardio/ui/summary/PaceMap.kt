package com.abitusd.app.feature.cardio.ui.summary

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.AppButtonStyle
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.cardio.domain.Band
import com.abitusd.app.feature.cardio.domain.CardioSummaries
import com.abitusd.app.feature.cardio.domain.GeoMath
import com.abitusd.app.feature.cardio.domain.IntensityAnalysis
import com.abitusd.app.feature.cardio.ui.map.MapStyle
import com.abitusd.app.feature.cardio.ui.map.RouteMap
import kotlinx.coroutines.launch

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
    val replay = remember(route) { Animatable(1f) }
    val scope = rememberCoroutineScope()
    val marker = if (replay.isRunning) RouteReplay.at(route, replay.value.toDouble()) else null
    RouteMap(
        route,
        stringResource(R.string.cardio_route_description),
        follow = false,
        style = style,
        colors = colors,
        marker = marker,
    )
    AppButton(stringResource(R.string.cardio_replay), {
        scope.launch {
            replay.snapTo(0f)
            replay.animateTo(1f, tween(REPLAY_MS, easing = LinearEasing))
        }
    }, style = AppButtonStyle.Text, icon = AppIcons.Start)
    if (colors != null) {
        Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.md)) {
            Band.entries.forEach { LegendDot(bandColor(it, c), stringResource(bandLabel(it))) }
        }
    }
}

private const val REPLAY_MS = 8000

/** Point at a share of the route's length, for the replay (11g A6). */
object RouteReplay {
    fun at(
        route: List<Pair<Double, Double>>,
        share: Double,
    ): Pair<Double, Double>? {
        val legs = route.zipWithNext().map { (a, b) -> GeoMath.distanceM(a.first, a.second, b.first, b.second) }
        var left = legs.sum() * share.coerceIn(0.0, 1.0)
        var i = 0
        while (i < legs.size && left > legs[i]) {
            left -= legs[i]
            i++
        }
        return when {
            route.size < 2 || i >= legs.size -> {
                route.lastOrNull()
            }

            else -> {
                val f = if (legs[i] > 0) left / legs[i] else 0.0
                val (a, b) = route[i] to route[i + 1]
                a.first + (b.first - a.first) * f to a.second + (b.second - a.second) * f
            }
        }
    }
}
