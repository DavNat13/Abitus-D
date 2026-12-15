package com.abitusd.app.feature.cardio.ui.ready

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.StatusBanner
import com.abitusd.app.core.designsystem.component.StatusKind
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.cardio.domain.CardioActivity
import com.abitusd.app.feature.cardio.domain.GpsSignal
import com.abitusd.app.feature.cardio.domain.MapPosition
import com.abitusd.app.feature.cardio.ui.CardioLabels
import com.abitusd.app.feature.cardio.ui.home.StartRequest
import com.abitusd.app.feature.cardio.ui.map.CardioMap
import com.abitusd.app.feature.cardio.ui.map.MapStyle

/**
 * Ready screen of every GPS activity: the map with the position, the signal, what will be
 * recorded and the Start button. Time and recording only begin after the countdown.
 */
@Composable
fun CardioReadyScreen(
    request: StartRequest,
    onBack: () -> Unit,
    onStarted: () -> Unit,
    viewModel: ReadyViewModel = hiltViewModel(),
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val fix by viewModel.fix.collectAsStateWithLifecycle()
    val rough by viewModel.rough.collectAsStateWithLifecycle()
    val failed by viewModel.failed.collectAsStateWithLifecycle()
    var counting by rememberSaveable { mutableStateOf(false) }
    val activity = CardioActivity.of(request.activity)
    BackHandler { if (counting) counting = false else onBack() }
    Box(Modifier.fillMaxSize().background(AppTheme.colors.background)) {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            CardioTopBar(stringResource(CardioLabels.name(activity)), onBack)
            val style = MapStyle.forActivity(activity, settings.activityMaps[activity.key], settings.mapStyle)
            Box(Modifier.weight(1f).padding(horizontal = AppSpacing.screenMargin)) {
                CardioMap(
                    points = MapPosition.of(fix, rough)?.let { listOf(it.lat to it.lon) }.orEmpty(),
                    style = style,
                    onStyle = { viewModel.pickMap(activity, it.key) },
                )
                SignalPill(GpsSignal.of(fix?.accuracyM), Modifier.align(Alignment.TopStart))
            }
            Column(
                Modifier.padding(AppSpacing.screenMargin),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            ) {
                if (failed) StatusBanner(stringResource(R.string.cardio_catalog_missing), StatusKind.Error)
                if (!viewModel.allowed) {
                    StatusBanner(stringResource(R.string.cardio_permission_denied), StatusKind.Warning)
                }
                if (viewModel.allowed && GpsSignal.of(fix?.accuracyM) != GpsSignal.GOOD) {
                    StatusBanner(stringResource(R.string.ready_no_wait), StatusKind.Warning)
                }
                ReadySummary(request, settings.autoPause, LocalContext.current)
                AppButton(
                    stringResource(R.string.ready_start),
                    { if (settings.countdownS == 0) viewModel.start(request, onStarted) else counting = true },
                    icon = AppIcons.Start,
                    enabled = viewModel.allowed,
                )
            }
        }
        if (counting) {
            Countdown(
                settings.countdownS,
                onDone = {
                    counting = false
                    viewModel.start(request, onStarted)
                },
                onCancel = { counting = false },
            )
        }
    }
}
