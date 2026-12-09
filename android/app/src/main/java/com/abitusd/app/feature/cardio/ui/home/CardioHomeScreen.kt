package com.abitusd.app.feature.cardio.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.HeroCard
import com.abitusd.app.core.designsystem.component.InfoButton
import com.abitusd.app.core.designsystem.component.ScreenHeader
import com.abitusd.app.core.designsystem.component.SectionTitle
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.cardio.domain.CardioActivity
import com.abitusd.app.feature.cardio.ui.CardioInfo
import com.abitusd.app.feature.cardio.ui.CardioLabels
import com.abitusd.app.feature.cardio.ui.hub.CardioHubViewModel

/**
 * Cardio tab (19e, task C): what is running, notices, the GPS quick start, this week as the main
 * card and the access cards to the other screens. As a tab it has no back arrow, and the shell
 * already leaves room for the bottom bar.
 */
@Composable
fun CardioHomeScreen(
    actions: CardioActions,
    modifier: Modifier = Modifier,
    viewModel: CardioHubViewModel = hiltViewModel(),
) {
    val s by viewModel.state.collectAsStateWithLifecycle()
    val failed by viewModel.startFailed.collectAsStateWithLifecycle()
    val starter = rememberCardioStarter(viewModel, actions.onLive)
    Column(
        modifier
            .fillMaxSize()
            .background(AppTheme.colors.background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState()),
    ) {
        ScreenHeader(stringResource(R.string.nav_cardio), subtitle = stringResource(R.string.cardio_tab_subtitle)) {
            InfoButton(R.string.info_screen_cardio, CardioInfo.hub)
        }
        Column(
            Modifier.padding(start = AppSpacing.screenMargin, end = AppSpacing.screenMargin, bottom = AppSpacing.xl),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.md),
        ) {
            s.active?.let {
                HeroCard(
                    stringResource(R.string.cardio_in_progress),
                    stringResource(CardioLabels.name(CardioActivity.of(it.activity))),
                    stringResource(R.string.workout_continue),
                    actions.onLive,
                )
            }
            s.pool?.let {
                HeroCard(
                    stringResource(R.string.cardio_pool_in_progress),
                    stringResource(R.string.cardio_pool_lengths, it.laps.size),
                    stringResource(R.string.workout_continue),
                    actions.onPool,
                )
            }
            StartNotices(starter, failed, actions.onManual)
            SectionTitle(stringResource(R.string.cardio_quick_start))
            QuickStart { starter.start(it) }
            WeekHero({ actions.onScreen(CardioScreen.WEEK) })
            SectionTitle(stringResource(R.string.cardio_explore))
            CardioAccess(s, actions)
        }
    }
}
