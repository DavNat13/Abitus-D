package com.abitusd.app.feature.cardio.ui.live

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.AppButtonStyle
import com.abitusd.app.core.designsystem.component.ButtonRow
import com.abitusd.app.core.designsystem.component.ConfirmDialog
import com.abitusd.app.core.designsystem.component.FormScreen
import com.abitusd.app.core.designsystem.component.InfoPill
import com.abitusd.app.core.designsystem.component.StatTile
import com.abitusd.app.core.designsystem.component.StatusBanner
import com.abitusd.app.core.designsystem.component.StatusKind
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.feature.cardio.domain.CardioActivity
import com.abitusd.app.feature.cardio.domain.TrackMetrics
import com.abitusd.app.feature.cardio.domain.WorkoutTracker
import com.abitusd.app.feature.cardio.ui.CardioFormat
import com.abitusd.app.feature.cardio.ui.CardioInfo
import com.abitusd.app.feature.cardio.ui.CardioLabels
import com.abitusd.app.feature.cardio.ui.map.MapStyle
import com.abitusd.app.feature.cardio.ui.map.RouteMap

/** Live metrics of the GPS activity (09c): distance, time, current and average pace. */
@Composable
fun CardioLiveScreen(
    onBack: () -> Unit,
    onFinished: (String) -> Unit,
    viewModel: CardioLiveViewModel = hiltViewModel(),
) {
    val ui by viewModel.state.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val route by viewModel.route.collectAsStateWithLifecycle()
    var confirmFinish by remember { mutableStateOf(false) }
    var confirmDiscard by remember { mutableStateOf(false) }
    var confirmLeave by remember { mutableStateOf(false) }
    val live = ui.live
    // Back leaves the activity recording; it asks so nobody thinks it stopped (19e, E2).
    val leave = { if (live != null) confirmLeave = true else onBack() }
    BackHandler(onBack = leave)
    val activity = live?.let { CardioActivity.of(it.active.activity) } ?: CardioActivity.RUN
    val unit = settings.unit
    FormScreen(
        stringResource(CardioLabels.name(activity)),
        onBack = leave,
        info = {
            com.abitusd.app.core.designsystem.component.InfoButton(
                R.string.info_screen_cardio_live,
                CardioInfo.live,
            )
        },
    ) {
        if (live == null) {
            if (ui.restored) StatusBanner(stringResource(R.string.cardio_none_active), StatusKind.Warning)
            return@FormScreen
        }
        val paused = live.active.pausedSinceMs != null
        if (live.fixes == 0) StatusBanner(stringResource(R.string.cardio_gps_waiting), StatusKind.Warning)
        if (route.isNotEmpty()) {
            RouteMap(
                route,
                stringResource(R.string.cardio_route_description),
                follow = true,
                style = MapStyle.of(settings.mapStyle),
            )
        }
        LiveHero(live, ui.elapsedS, activity, unit, paused)
        WorkoutStepCard(live.workout, WorkoutTracker.decode(live.active.workout)?.steps?.size ?: 0)
        ButtonRow(first = {
            AppButton(
                stringResource(if (paused) R.string.clock_resume else R.string.clock_pause),
                viewModel::togglePause,
                it,
                AppButtonStyle.Tonal,
                icon = if (paused) AppIcons.Start else AppIcons.Pause,
            )
        }, second = {
            AppButton(stringResource(R.string.cardio_finish), { confirmFinish = true }, it, icon = AppIcons.Finish)
        })
        AppButton(stringResource(R.string.cardio_discard), {
            confirmDiscard = true
        }, style = AppButtonStyle.Text, icon = AppIcons.Delete)
    }
    if (confirmFinish) {
        ConfirmDialog(
            stringResource(R.string.cardio_finish_title),
            stringResource(R.string.cardio_finish_message),
            stringResource(R.string.cardio_finish),
            stringResource(R.string.common_cancel),
            { viewModel.finish(onFinished) },
            { confirmFinish = false },
            destructive = false,
        )
    }
    if (confirmLeave) {
        ConfirmDialog(
            stringResource(R.string.cardio_leave_title),
            stringResource(R.string.cardio_leave_text),
            stringResource(R.string.leave_exit),
            stringResource(R.string.leave_stay),
            onBack,
            { confirmLeave = false },
            destructive = false,
        )
    }
    if (confirmDiscard) {
        ConfirmDialog(
            stringResource(R.string.cardio_discard_title),
            stringResource(R.string.cardio_discard_message),
            stringResource(R.string.cardio_discard),
            stringResource(R.string.common_cancel),
            { viewModel.discard(onBack) },
            { confirmDiscard = false },
        )
    }
}
