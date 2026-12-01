package com.abitusd.app.feature.cardio.ui.summary

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.AppButtonStyle
import com.abitusd.app.core.designsystem.component.SegmentedTabs
import com.abitusd.app.core.designsystem.icon.CardioIcons
import com.abitusd.app.feature.cardio.domain.CardioActivity
import com.abitusd.app.feature.cardio.ui.CardioLabels
import com.abitusd.app.feature.cardio.ui.hub.CardioHubViewModel

/** Tabs per discipline when the session is a brick (11c), shown above the summary. */
@Composable
fun BrickTabs(
    disciplines: List<CardioActivity>,
    selected: Int,
    onSelect: (Int) -> Unit,
) {
    if (disciplines.size < 2) return
    SegmentedTabs(disciplines.map { stringResource(CardioLabels.name(it)) }, selected, onSelect)
}

/**
 * Brick: right after a ride, run in the same session (or ride after a run). Starts the other GPS
 * activity and opens the live screen; the summary then shows both disciplines.
 */
@Composable
fun BrickButton(
    sessionId: String,
    disciplines: List<CardioActivity>,
    onLive: () -> Unit,
    hub: CardioHubViewModel = hiltViewModel(),
) {
    val last = disciplines.lastOrNull() ?: return
    val next =
        when (last) {
            CardioActivity.RIDE -> CardioActivity.RUN
            CardioActivity.RUN -> CardioActivity.RIDE
            else -> return
        }
    AppButton(
        stringResource(R.string.cardio_brick, stringResource(CardioLabels.name(next))),
        { hub.start(next, onLive, brickOf = sessionId) },
        style = AppButtonStyle.Tonal,
        icon = CardioIcons.of(next.key),
    )
}
