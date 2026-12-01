package com.abitusd.app.feature.cardio.ui.summary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.chart.RouteTrace
import com.abitusd.app.core.designsystem.component.FormScreen
import com.abitusd.app.core.designsystem.component.SectionCard
import com.abitusd.app.core.designsystem.component.StatTile
import com.abitusd.app.core.designsystem.icon.CardioIcons
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.i18n.DistanceUnit
import com.abitusd.app.feature.cardio.ui.CardioFormat
import com.abitusd.app.feature.cardio.ui.CardioLabels

/** Summary of a cardio activity: totals, route, splits, best efforts and conditions. */
@Composable
fun CardioSummaryScreen(
    sessionId: String,
    onBack: () -> Unit,
    viewModel: CardioSummaryViewModel =
        hiltViewModel<CardioSummaryViewModel, CardioSummaryViewModel.Factory>(
            key = "cardio-$sessionId",
            creationCallback = { it.create(sessionId) },
        ),
) {
    val s by viewModel.state.collectAsStateWithLifecycle()
    val row = s.row
    val unit = s.settings.unit
    FormScreen(row?.title ?: stringResource(R.string.cardio_title), onBack = onBack) {
        if (row == null) return@FormScreen
        val t = row.track
        val unitLabel = stringResource(CardioLabels.unit(unit))
        val paceLabel = stringResource(CardioLabels.paceUnit(unit))
        Pairs(
            stringResource(R.string.cardio_distance) to "${CardioFormat.distance(t.distanceM, unit)} $unitLabel",
            stringResource(R.string.cardio_moving_time) to CardioFormat.duration(t.movingDurationS.toLong()),
        )
        Pairs(
            stringResource(R.string.cardio_pace_avg) to "${CardioFormat.pace(t.avgPaceSPerKm, unit)} $paceLabel",
            stringResource(R.string.cardio_avg_speed) to
                "${CardioFormat.speed(t.distanceM, t.movingDurationS.toDouble(), unit)} ${speedUnit(unit)}",
        )
        if (t.elevationGainM != null) {
            Pairs(
                stringResource(
                    R.string.cardio_gain,
                ) to stringResource(R.string.cardio_meters, t.elevationGainM.toInt()),
                stringResource(R.string.cardio_loss) to
                    stringResource(R.string.cardio_meters, (t.elevationLossM ?: 0.0).toInt()),
            )
        }
        Pairs(
            stringResource(R.string.cardio_total_time) to CardioFormat.duration(t.durationS.toLong()),
            stringResource(R.string.cardio_route_points) to t.pointsCount.toString(),
        )
        if (s.route.size > 1) {
            SectionCard(stringResource(R.string.cardio_route), icon = CardioIcons.Route) {
                RouteTrace(s.route, stringResource(R.string.cardio_route_description))
            }
        }
        SplitsCard(t.splits, unit)
        BestEffortsCard(t.bestEfforts)
        ConditionsCard(s.session, viewModel::saveConditions)
    }
}

@Composable
private fun speedUnit(unit: DistanceUnit) =
    stringResource(
        if (unit ==
            DistanceUnit.KM
        ) {
            R.string.cardio_speed_km
        } else {
            R.string.cardio_speed_mi
        },
    )

@Composable
private fun Pairs(
    first: Pair<String, String>,
    second: Pair<String, String>,
) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
        StatTile(first.first, first.second, Modifier.weight(1f))
        StatTile(second.first, second.second, Modifier.weight(1f))
    }
}
