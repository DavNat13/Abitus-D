package com.abitusd.app.feature.cardio.ui.summary

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abitusd.app.R
import com.abitusd.app.core.database.cardio.CardioTrackEntity
import com.abitusd.app.core.designsystem.component.FormScreen
import com.abitusd.app.core.designsystem.component.GroupDivider
import com.abitusd.app.core.designsystem.component.GroupList
import com.abitusd.app.core.designsystem.component.GroupRow
import com.abitusd.app.core.designsystem.component.InfoButton
import com.abitusd.app.core.designsystem.component.InfoPill
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.i18n.DistanceUnit
import com.abitusd.app.core.i18n.dayLabel
import com.abitusd.app.feature.cardio.data.PoolSaver
import com.abitusd.app.feature.cardio.ui.home.StartRequest
import com.abitusd.app.feature.cardio.domain.CardioSummaries
import com.abitusd.app.feature.cardio.domain.RunningRecords
import com.abitusd.app.feature.cardio.ui.CardioFormat
import com.abitusd.app.feature.cardio.ui.CardioHero
import com.abitusd.app.feature.cardio.ui.CardioLabels
import com.abitusd.app.feature.cardio.ui.CardioMoreInfo
import com.abitusd.app.feature.cardio.ui.Metric
import com.abitusd.app.feature.cardio.ui.map.MapStyle
import com.abitusd.app.feature.cardio.ui.pool.PoolSummary
import com.abitusd.app.feature.cardio.ui.speedUnit
import java.time.Instant
import java.time.ZoneId

/** Summary of a cardio activity: route on the map, main figures, charts, splits and conditions. */
@Composable
fun CardioSummaryScreen(
    sessionId: String,
    onBack: () -> Unit,
    onReady: (StartRequest) -> Unit = {},
    viewModel: CardioSummaryViewModel =
        hiltViewModel<CardioSummaryViewModel, CardioSummaryViewModel.Factory>(
            key = "cardio-$sessionId",
            creationCallback = { it.create(sessionId) },
        ),
) {
    val s by viewModel.state.collectAsStateWithLifecycle()
    val row = s.row
    val unit = s.settings.unit
    val date = row?.let { Instant.ofEpochMilli(it.startedAt).atZone(ZoneId.systemDefault()).toLocalDate() }
    FormScreen(
        row?.title ?: stringResource(R.string.cardio_title),
        subtitle =
            date?.let {
                dayLabel(it)
            },
        onBack = onBack,
        info = {
            InfoButton(CardioMoreInfo.summary)
        },
    ) {
        if (row == null) return@FormScreen
        val t = row.track
        BrickTabs(s.disciplines, s.selected, viewModel::select)
        if (s.route.size > 1) PaceMap(s.route, t.profile, MapStyle.general(s.settings.mapStyle))
        if (t.source == PoolSaver.SOURCE) PoolSummary(t, s.settings.swimYards) else Hero(t, unit)
        TestResultCard(s.session?.result, t)
        EffortCard(s.session, viewModel::saveEffort)
        Details(t)
        ExtraMetrics(t, unit, s.isRow)
        com.abitusd.app.feature.cardio.ui.health
            .HeartCard(row, s.session?.endedAt)
        ShoeSelector(t)
        IntensityChart(t.profile, unit)
        SplitsCard(t.splits, unit, t.profile)
        PaceElevationChart(t.profile, unit)
        BestEffortsCard(t.bestEfforts)
        SameRouteCard(sessionId)
        ConditionsCard(s.session, t.weather, viewModel::saveConditions)
        CardioShareActions(row, unit, date?.let { dayLabel(it) }.orEmpty(), hasRoute = s.route.size > 1)
        ShareVideoDetail(row, unit, date?.let { dayLabel(it) }.orEmpty())
        BrickButton(sessionId, s.disciplines, onReady)
    }
}

@Composable
private fun Hero(
    t: CardioTrackEntity,
    unit: DistanceUnit,
) {
    val moving = t.movingDurationS.toDouble()
    CardioHero(
        Metric(
            stringResource(R.string.cardio_distance),
            CardioFormat.distance(t.distanceM, unit),
            stringResource(CardioLabels.unit(unit)),
        ),
        listOf(
            Metric(stringResource(R.string.cardio_moving_time), CardioFormat.duration(t.movingDurationS.toLong())),
            Metric(
                stringResource(R.string.cardio_pace_avg),
                CardioFormat.pace(t.avgPaceSPerKm, unit),
                stringResource(CardioLabels.paceUnit(unit)),
            ),
            Metric(
                stringResource(R.string.cardio_avg_speed),
                CardioFormat.speed(t.distanceM, moving, unit),
                stringResource(speedUnit(unit)),
            ),
        ),
    ) {
        if (t.source == "manual") InfoPill(stringResource(R.string.cardio_manual_subtitle))
    }
}

@Composable
private fun Details(t: CardioTrackEntity) {
    GroupList {
        GroupRow(stringResource(R.string.cardio_total_time), icon = AppIcons.Timer, trailing = {
            Value(CardioFormat.duration(t.durationS.toLong()))
        })
        RunningRecords.consistencyPct(CardioSummaries.decode(t.splits))?.let {
            GroupDivider()
            GroupRow(
                stringResource(
                    R.string.cardio_consistency,
                ),
                supporting = stringResource(R.string.cardio_consistency_hint),
                icon = AppIcons.Lap,
                trailing = {
                    Value(stringResource(R.string.cardio_percent_value, it))
                },
            )
        }
        t.elevationGainM?.let {
            GroupDivider()
            GroupRow(stringResource(R.string.cardio_gain), icon = AppIcons.Progression, trailing = {
                Value(stringResource(R.string.cardio_meters, it.toInt()))
            })
            GroupDivider()
            GroupRow(stringResource(R.string.cardio_loss), icon = AppIcons.Regression, trailing = {
                Value(stringResource(R.string.cardio_meters, (t.elevationLossM ?: 0.0).toInt()))
            })
        }
    }
}
