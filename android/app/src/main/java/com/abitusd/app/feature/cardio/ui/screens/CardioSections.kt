package com.abitusd.app.feature.cardio.ui.screens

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
import com.abitusd.app.core.designsystem.component.EmptyState
import com.abitusd.app.core.designsystem.component.InlineEmpty
import com.abitusd.app.core.designsystem.component.SectionCard
import com.abitusd.app.core.designsystem.component.StatTile
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.icon.CardioIcons
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.feature.cardio.domain.CardioActivity
import com.abitusd.app.feature.cardio.domain.WorkoutTracker
import com.abitusd.app.feature.cardio.ui.CardioFormat
import com.abitusd.app.feature.cardio.ui.CardioLabels
import com.abitusd.app.feature.cardio.ui.home.CardioActions
import com.abitusd.app.feature.cardio.ui.home.CardioScreen
import com.abitusd.app.feature.cardio.ui.home.StartNotices
import com.abitusd.app.feature.cardio.ui.home.rememberCardioStarter
import com.abitusd.app.feature.cardio.ui.hub.CardioHubState
import com.abitusd.app.feature.cardio.ui.hub.CardioHubViewModel
import com.abitusd.app.feature.cardio.ui.hub.FormCard
import com.abitusd.app.feature.cardio.ui.hub.HistoryItem
import com.abitusd.app.feature.cardio.ui.hub.PeriodsCard
import com.abitusd.app.feature.cardio.ui.hub.PeriodsViewModel
import com.abitusd.app.feature.cardio.ui.hub.PredictionCard
import com.abitusd.app.feature.cardio.ui.hub.RecordsCard
import com.abitusd.app.feature.cardio.ui.hub.TestsCard
import com.abitusd.app.feature.cardio.ui.hub.WeekCard
import com.abitusd.app.feature.cardio.ui.hub.WorkoutsCard

/** Esta semana: the week card with its goal and the distance of each day and the steps of the week. */
@Composable
internal fun WeekSection(
    actions: CardioActions,
    viewModel: PeriodsViewModel = hiltViewModel(),
) {
    val s by viewModel.state.collectAsStateWithLifecycle()
    val unit = s.settings.unit
    WeekCard(viewModel)
    SectionCard(stringResource(R.string.cardio_week_days), icon = AppIcons.Week) {
        if (s.week.count == 0) {
            InlineEmpty(
                AppIcons.Week,
                stringResource(R.string.cardio_week_empty),
                actionLabel = stringResource(R.string.cardio_log_manually),
            ) { actions.onScreen(CardioScreen.MANUAL) }
        }
        DayBars(s.weekDays, { CardioFormat.distance(it, unit) }, stringResource(CardioLabels.unit(unit)))
    }
    StepsCard()
}

/** Entrenamientos y pruebas: intervals, plans and field tests, each starting a guided GPS run. */
@Composable
internal fun TrainingSection(
    actions: CardioActions,
    viewModel: CardioHubViewModel,
) {
    val failed by viewModel.startFailed.collectAsStateWithLifecycle()
    val starter = rememberCardioStarter(viewModel, actions)
    StartNotices(starter, failed, actions.onManual)
    WorkoutsCard({ actions.onScreen(CardioScreen.PLAN) }) { starter.start(CardioActivity.RUN, "", WorkoutTracker.encode(it)) }
    TestsCard { starter.start(CardioActivity.RUN, it.key, "") }
}

/** Rendimiento: form and fatigue, progress by period, records and race predictions. */
@Composable
internal fun PerformanceSection(
    s: CardioHubState,
    actions: CardioActions,
) {
    FormCard()
    PeriodsCard()
    RecordsCard(s.records, actions.onOpen)
    PredictionCard(s.records, s.settings.unit, s.fiveK)
    if (s.history.isEmpty() && s.records.isEmpty()) {
        EmptyState(
            AppIcons.Progression,
            stringResource(R.string.cardio_performance_empty),
            actionLabel = stringResource(R.string.cardio_log_manually),
        ) { actions.onScreen(CardioScreen.MANUAL) }
    }
}

/** Historial: totals on top, then every activity, newest first. */
@Composable
internal fun HistorySection(
    s: CardioHubState,
    actions: CardioActions,
) {
    if (s.history.isEmpty()) {
        EmptyState(
            CardioIcons.Route,
            stringResource(R.string.cardio_history_empty),
            actionLabel = stringResource(R.string.cardio_log_manually),
        ) { actions.onScreen(CardioScreen.MANUAL) }
        return
    }
    val unit = s.settings.unit
    val distance = s.history.sumOf { it.track.distanceM }
    val time = s.history.sumOf { it.track.movingDurationS.toLong() }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
        StatTile(
            stringResource(R.string.cardio_activities),
            s.history.size.toString(),
            Modifier.weight(1f),
            icon = AppIcons.History,
        )
        StatTile(
            stringResource(R.string.cardio_distance),
            stringResource(
                R.string.cardio_value_unit,
                CardioFormat.distance(distance, unit),
                stringResource(CardioLabels.unit(unit)),
            ),
            Modifier.weight(1f),
            icon = AppIcons.Distance,
        )
    }
    StatTile(stringResource(R.string.cardio_total_time), CardioFormat.duration(time), icon = AppIcons.Timer)
    s.history.forEach { HistoryItem(it, unit) { actions.onOpen(it.sessionId) } }
}
