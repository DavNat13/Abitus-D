package com.abitusd.app.feature.cardio.ui.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.AppButtonStyle
import com.abitusd.app.core.designsystem.component.StatusBanner
import com.abitusd.app.core.designsystem.component.StatusKind
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.feature.cardio.domain.CardioActivity
import com.abitusd.app.feature.cardio.ui.hub.CardioHubViewModel
import com.abitusd.app.feature.cardio.ui.hub.LocationExplainSheet
import com.abitusd.app.feature.cardio.ui.hub.LocationGate
import com.abitusd.app.feature.cardio.ui.hub.rememberLocationGate

/**
 * Starts a GPS activity behind the location permission, explained first (09c). With an activity
 * already running it opens that one instead; a refusal leaves [denied] set for the notice.
 */
@Stable
class CardioStarter(
    internal var gate: LocationGate,
    internal var launch: (CardioActivity, String, String) -> Unit,
    internal var running: () -> Boolean,
    internal var onLive: () -> Unit,
) {
    var denied by mutableStateOf<CardioActivity?>(null)
        private set
    var explain by mutableStateOf(false)
        private set
    private var pending: Triple<CardioActivity, String, String>? = null

    fun start(
        activity: CardioActivity,
        test: String = "",
        workout: String = "",
    ) {
        denied = null
        when {
            running() -> {
                onLive()
            }

            gate.hasPermission() -> {
                launch(activity, test, workout)
            }

            else -> {
                pending = Triple(activity, test, workout)
                explain = true
            }
        }
    }

    fun onPermission(granted: Boolean) {
        val asked = pending
        pending = null
        if (asked != null && granted) launch(asked.first, asked.second, asked.third) else denied = asked?.first
    }

    fun continueExplain() {
        explain = false
        gate.ask()
    }

    fun dismissExplain() {
        explain = false
        pending = null
    }
}

/** One starter per screen; it also shows the explanation sheet while needed. */
@Composable
fun rememberCardioStarter(
    viewModel: CardioHubViewModel,
    onLive: () -> Unit,
): CardioStarter {
    val s by viewModel.state.collectAsStateWithLifecycle()
    val holder = remember { arrayOfNulls<CardioStarter>(1) }
    val gate = rememberLocationGate { granted -> holder[0]?.onPermission(granted) }
    val launch: (CardioActivity, String, String) -> Unit = { a, t, w -> viewModel.start(a, onLive, t, w) }
    val starter = remember { CardioStarter(gate, launch, { false }, onLive) }
    holder[0] = starter
    starter.gate = gate
    starter.launch = launch
    starter.running = { s.active != null }
    starter.onLive = onLive
    if (starter.explain) LocationExplainSheet(starter::continueExplain, starter::dismissExplain)
    return starter
}

/** Notices of the starter: permission refused (with manual logging instead) and missing catalog. */
@Composable
fun StartNotices(
    starter: CardioStarter,
    failed: Boolean,
    onManual: (String) -> Unit,
) {
    starter.denied?.let { activity ->
        StatusBanner(stringResource(R.string.cardio_permission_denied), StatusKind.Warning)
        AppButton(stringResource(R.string.cardio_log_manually), {
            onManual(activity.key)
        }, style = AppButtonStyle.Tonal, icon = AppIcons.Edit)
    }
    if (failed) StatusBanner(stringResource(R.string.cardio_catalog_missing), StatusKind.Error)
}
