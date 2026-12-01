package com.abitusd.app.feature.cardio.ui.live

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
import com.abitusd.app.feature.cardio.ui.CardioFormat
import com.abitusd.app.feature.cardio.ui.CardioLabels

/** Live metrics of the GPS activity (09c): distance, time, current and average pace. */
@Composable
fun CardioLiveScreen(
    onBack: () -> Unit,
    onFinished: (String) -> Unit,
    viewModel: CardioLiveViewModel = hiltViewModel(),
) {
    val ui by viewModel.state.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    var confirmFinish by remember { mutableStateOf(false) }
    var confirmDiscard by remember { mutableStateOf(false) }
    val live = ui.live
    val activity = live?.let { CardioActivity.of(it.active.activity) } ?: CardioActivity.RUN
    val unit = settings.unit
    FormScreen(stringResource(CardioLabels.name(activity)), onBack = onBack) {
        if (live == null) {
            if (ui.restored) StatusBanner(stringResource(R.string.cardio_none_active), StatusKind.Warning)
            return@FormScreen
        }
        val paused = live.active.pausedSinceMs != null
        if (live.fixes == 0) StatusBanner(stringResource(R.string.cardio_gps_waiting), StatusKind.Warning)
        if (paused) InfoPill(stringResource(R.string.cardio_paused), emphasized = true)
        if (live.stats.autoPaused) InfoPill(stringResource(R.string.cardio_auto_paused), emphasized = true)
        val unitLabel = stringResource(CardioLabels.unit(unit))
        val paceLabel = stringResource(CardioLabels.paceUnit(unit))
        Tiles(
            {
                StatTile(
                    stringResource(R.string.cardio_distance),
                    "${CardioFormat.distance(live.stats.distanceM, unit)} $unitLabel",
                    it,
                )
            },
            { StatTile(stringResource(R.string.cardio_time), CardioFormat.duration(ui.elapsedS), it) },
        )
        val avg = TrackMetrics.paceSPerKm(live.stats.distanceM, live.stats.movingS)
        if (activity == CardioActivity.RIDE) {
            val speedLabel =
                stringResource(
                    if (unit ==
                        com.abitusd.app.core.i18n.DistanceUnit.KM
                    ) {
                        R.string.cardio_speed_km
                    } else {
                        R.string.cardio_speed_mi
                    },
                )
            Tiles({
                StatTile(
                    stringResource(R.string.cardio_avg_speed),
                    "${CardioFormat.speed(live.stats.distanceM, live.stats.movingS, unit)} $speedLabel",
                    it,
                )
            }, {
                StatTile(
                    stringResource(R.string.cardio_moving_time),
                    CardioFormat.duration(live.stats.movingS.toLong()),
                    it,
                )
            })
        } else {
            Tiles(
                {
                    StatTile(
                        stringResource(R.string.cardio_pace_now),
                        "${CardioFormat.pace(live.stats.paceSPerKm, unit)} $paceLabel",
                        it,
                    )
                },
                {
                    StatTile(
                        stringResource(R.string.cardio_pace_avg),
                        "${CardioFormat.pace(avg, unit)} $paceLabel",
                        it,
                    )
                },
            )
        }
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
