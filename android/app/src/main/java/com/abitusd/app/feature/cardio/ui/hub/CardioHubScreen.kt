package com.abitusd.app.feature.cardio.ui.hub

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abitusd.app.R
import com.abitusd.app.core.database.cardio.CardioHistoryRow
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.AppButtonStyle
import com.abitusd.app.core.designsystem.component.FormScreen
import com.abitusd.app.core.designsystem.component.GroupDivider
import com.abitusd.app.core.designsystem.component.GroupList
import com.abitusd.app.core.designsystem.component.GroupRow
import com.abitusd.app.core.designsystem.component.HeroCard
import com.abitusd.app.core.designsystem.component.InlineEmpty
import com.abitusd.app.core.designsystem.component.ListItemCard
import com.abitusd.app.core.designsystem.component.SectionTitle
import com.abitusd.app.core.designsystem.component.StatusBanner
import com.abitusd.app.core.designsystem.component.StatusKind
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.icon.CardioIcons
import com.abitusd.app.core.i18n.DistanceUnit
import com.abitusd.app.core.i18n.dayLabel
import com.abitusd.app.feature.cardio.domain.CardioActivity
import com.abitusd.app.feature.cardio.domain.WorkoutTracker
import com.abitusd.app.feature.cardio.ui.CardioFormat
import com.abitusd.app.feature.cardio.ui.CardioInfo
import com.abitusd.app.feature.cardio.ui.CardioLabels
import java.time.Instant
import java.time.ZoneId

private val GPS = listOf(CardioActivity.RUN, CardioActivity.WALK, CardioActivity.HIKE, CardioActivity.RIDE)
private val MANUAL = CardioActivity.entries

/** Cardio from Train (phase 7): start with GPS, log by hand, settings and history. */
@Composable
fun CardioHubScreen(
    onBack: () -> Unit,
    onLive: () -> Unit,
    onManual: (String) -> Unit,
    onOpen: (String) -> Unit,
    viewModel: CardioHubViewModel = hiltViewModel(),
) {
    val s by viewModel.state.collectAsStateWithLifecycle()
    val failed by viewModel.startFailed.collectAsStateWithLifecycle()
    var pending by remember { mutableStateOf<CardioActivity?>(null) }
    var denied by remember { mutableStateOf<CardioActivity?>(null) }
    var pendingTest by remember { mutableStateOf("") }
    var pendingWorkout by remember { mutableStateOf("") }
    val gate =
        rememberLocationGate { granted ->
            val activity = pending
            pending = null
            if (activity != null &&
                granted
            ) {
                viewModel.start(activity, onLive, pendingTest, pendingWorkout)
            } else {
                denied = activity
            }
        }
    var explain by remember { mutableStateOf(false) }
    val pick: (CardioActivity, String, String) -> Unit = { activity, test, workout ->
        denied = null
        if (s.active != null) {
            onLive()
        } else if (gate.hasPermission()) {
            viewModel.start(activity, onLive, test, workout)
        } else {
            pending = activity
            pendingTest = test
            pendingWorkout = workout
            explain = true
        }
    }
    FormScreen(
        stringResource(R.string.cardio_title),
        subtitle = stringResource(R.string.cardio_subtitle),
        onBack = onBack,
        info = {
            com.abitusd.app.core.designsystem.component
                .InfoButton(R.string.info_screen_cardio, CardioInfo.hub)
        },
    ) {
        s.active?.let {
            HeroCard(
                stringResource(R.string.cardio_in_progress),
                stringResource(CardioLabels.name(CardioActivity.of(it.activity))),
                stringResource(R.string.workout_continue),
                onLive,
            )
        }
        denied?.let { activity ->
            StatusBanner(stringResource(R.string.cardio_permission_denied), StatusKind.Warning)
            AppButton(stringResource(R.string.cardio_log_manually), {
                onManual(activity.key)
            }, style = AppButtonStyle.Tonal, icon = AppIcons.Edit)
        }
        if (failed) StatusBanner(stringResource(R.string.cardio_catalog_missing), StatusKind.Error)
        WeekCard()
        FormCard()
        PeriodsCard()
        RecordsCard(s.records, onOpen)
        PredictionCard(s.records, s.settings.unit, s.fiveK)
        SectionTitle(stringResource(R.string.cardio_with_gps))
        ActivityList(GPS) { pick(it, "", "") }
        WorkoutsCard { pick(CardioActivity.RUN, "", WorkoutTracker.encode(it)) }
        TestsCard { pick(CardioActivity.RUN, it.key, "") }
        Collapsible(stringResource(R.string.cardio_manual)) { ActivityList(MANUAL) { onManual(it.key) } }
        Collapsible(stringResource(R.string.cardio_gear_settings)) {
            ShoesCard()
            CardioSettingsCard(s.settings, viewModel::setSettings)
        }
        SectionTitle(stringResource(R.string.cardio_history))
        if (s.history.isEmpty()) InlineEmpty(CardioIcons.Route, stringResource(R.string.cardio_history_empty))
        s.history.forEach { HistoryItem(it, s.settings.unit) { onOpen(it.sessionId) } }
    }
    if (explain) {
        LocationExplainSheet(onContinue = {
            explain = false
            gate.ask()
        }, onDismiss = {
            explain = false
            pending = null
        })
    }
}

@Composable
private fun ActivityList(
    items: List<CardioActivity>,
    onPick: (CardioActivity) -> Unit,
) {
    GroupList {
        items.forEachIndexed { i, a ->
            if (i > 0) GroupDivider()
            GroupRow(stringResource(CardioLabels.name(a)), icon = CardioIcons.of(a.key), onClick = { onPick(a) })
        }
    }
}
