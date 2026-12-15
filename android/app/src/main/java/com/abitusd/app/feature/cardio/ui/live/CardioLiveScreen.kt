package com.abitusd.app.feature.cardio.ui.live

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.InfoButton
import com.abitusd.app.core.designsystem.component.MenuAction
import com.abitusd.app.core.designsystem.component.OverflowMenu
import com.abitusd.app.core.designsystem.component.StatusBanner
import com.abitusd.app.core.designsystem.component.StatusKind
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.cardio.domain.CardioActivity
import com.abitusd.app.feature.cardio.domain.WorkoutTracker
import com.abitusd.app.feature.cardio.ui.CardioLabels
import com.abitusd.app.feature.cardio.ui.CardioMoreInfo
import com.abitusd.app.feature.cardio.ui.map.CardioMap
import com.abitusd.app.feature.cardio.ui.map.MapStyle
import com.abitusd.app.feature.cardio.ui.ready.CardioTopBar

/** Share of the screen the data may take; past it (large text) the data scrolls. */
private const val PANEL_SHARE = 0.55f

/** Live GPS activity: big map, the data below it, and pause and finish always in reach. */
@Composable
fun CardioLiveScreen(
    onBack: () -> Unit,
    onFinished: (String) -> Unit,
    viewModel: CardioLiveViewModel = hiltViewModel(),
) {
    val ui by viewModel.state.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val route by viewModel.route.collectAsStateWithLifecycle()
    var ask by remember { mutableStateOf<LiveQuestion?>(null) }
    val live = ui.live
    // Back leaves the activity recording; it asks so nobody thinks it stopped (19e, E2).
    val leave = { if (live != null) ask = LiveQuestion.LEAVE else onBack() }
    BackHandler(onBack = leave)
    val activity = live?.let { CardioActivity.of(it.active.activity) } ?: CardioActivity.RUN
    Column(Modifier.fillMaxSize().background(AppTheme.colors.background).safeDrawingPadding()) {
        CardioTopBar(stringResource(CardioLabels.name(activity)), leave) {
            InfoButton(CardioMoreInfo.live)
            if (live != null) {
                val discard = MenuAction(stringResource(R.string.cardio_discard), AppIcons.Delete, destructive = true) {
                    ask = LiveQuestion.DISCARD
                }
                OverflowMenu(stringResource(R.string.live_options), listOf(discard))
            }
        }
        if (live == null) {
            if (ui.restored) {
                Box(Modifier.padding(AppSpacing.screenMargin)) {
                    StatusBanner(stringResource(R.string.cardio_none_active), StatusKind.Warning)
                }
            }
            return@Column
        }
        val paused = live.active.pausedSinceMs != null
        BoxWithConstraints(Modifier.weight(1f)) {
            val panelMax = maxHeight * PANEL_SHARE
            Column(Modifier.fillMaxSize()) {
                Box(Modifier.weight(1f).padding(horizontal = AppSpacing.screenMargin)) {
                    val style = MapStyle.forActivity(activity, settings.activityMaps[activity.key], settings.mapStyle)
                    val rough by viewModel.rough.collectAsStateWithLifecycle()
                    // Until the first recorded point, the map is centred on where the runner is.
                    val shown = route.ifEmpty { listOfNotNull(rough?.let { it.lat to it.lon }) }
                    CardioMap(shown, style, { viewModel.pickMap(activity, it.key) }, activity = activity)
                    LiveStatus(paused, live.stats.autoPaused, Modifier.align(Alignment.TopStart))
                }
                Column(
                    Modifier
                        .heightIn(max = panelMax)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = AppSpacing.screenMargin, vertical = AppSpacing.sm),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                ) {
                    LivePanel(live, ui.elapsedS, activity, settings.unit)
                    WorkoutStepCard(live.workout, WorkoutTracker.decode(live.active.workout)?.steps?.size ?: 0)
                }
            }
        }
        LiveControls(paused, viewModel::togglePause) { ask = LiveQuestion.FINISH }
    }
    ask?.let { question ->
        LiveDialog(
            question,
            onConfirm = {
                ask = null
                when (question) {
                    LiveQuestion.FINISH -> viewModel.finish(onFinished)
                    LiveQuestion.LEAVE -> onBack()
                    LiveQuestion.DISCARD -> viewModel.discard(onBack)
                }
            },
            onDismiss = { ask = null },
        )
    }
}
