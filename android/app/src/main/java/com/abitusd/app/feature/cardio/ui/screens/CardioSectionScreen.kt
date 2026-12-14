package com.abitusd.app.feature.cardio.ui.screens

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.FormScreen
import com.abitusd.app.core.designsystem.component.InfoButton
import com.abitusd.app.core.designsystem.component.ScreenInfo
import com.abitusd.app.feature.cardio.domain.CardioActivity
import com.abitusd.app.feature.cardio.ui.CardioInfo
import com.abitusd.app.feature.cardio.ui.CardioScreensInfo
import com.abitusd.app.feature.cardio.ui.health.HealthCard
import com.abitusd.app.feature.cardio.ui.health.HeartSettings
import com.abitusd.app.feature.cardio.ui.home.CardioActions
import com.abitusd.app.feature.cardio.ui.home.CardioScreen
import com.abitusd.app.feature.cardio.ui.hub.ActivityList
import com.abitusd.app.feature.cardio.ui.hub.CardioHubViewModel
import com.abitusd.app.feature.cardio.ui.hub.CardioSettingsCard
import com.abitusd.app.feature.cardio.ui.hub.ShoesCard
import com.abitusd.app.feature.cardio.ui.plan.PlanSection

/** Title and subtitle of each screen opened from the cardio front page. */
@StringRes
internal fun CardioScreen.title(): Int =
    when (this) {
        CardioScreen.WEEK -> R.string.cardio_this_week
        CardioScreen.MANUAL -> R.string.cardio_manual
        CardioScreen.TRAINING -> R.string.cardio_tile_training
        CardioScreen.PERFORMANCE -> R.string.cardio_tile_performance
        CardioScreen.HEALTH -> R.string.cardio_tile_health
        CardioScreen.HISTORY -> R.string.cardio_tile_history
        CardioScreen.GEAR -> R.string.cardio_tile_gear
        CardioScreen.PLAN -> R.string.plan_entry
    }

@StringRes
internal fun CardioScreen.subtitle(): Int =
    when (this) {
        CardioScreen.WEEK -> R.string.cardio_week_subtitle
        CardioScreen.MANUAL -> R.string.cardio_manual_subtitle
        CardioScreen.TRAINING -> R.string.cardio_training_subtitle
        CardioScreen.PERFORMANCE -> R.string.cardio_performance_subtitle
        CardioScreen.HEALTH -> R.string.cardio_health_subtitle
        CardioScreen.HISTORY -> R.string.cardio_history_subtitle
        CardioScreen.GEAR -> R.string.cardio_gear_subtitle
        CardioScreen.PLAN -> R.string.plan_entry_hint
    }

/** Information sheet of each screen opened from the cardio front page. */
internal fun CardioScreen.info(): ScreenInfo =
    when (this) {
        CardioScreen.WEEK -> CardioInfo.week
        CardioScreen.MANUAL -> CardioInfo.manualList
        CardioScreen.TRAINING -> CardioScreensInfo.training
        CardioScreen.PERFORMANCE -> CardioScreensInfo.performance
        CardioScreen.HEALTH -> CardioScreensInfo.health
        CardioScreen.HISTORY -> CardioScreensInfo.history
        CardioScreen.GEAR -> CardioScreensInfo.gear
        CardioScreen.PLAN -> CardioScreensInfo.training
    }

/** One screen of the cardio tab (19e, task C), with its header and back arrow. */
@Composable
fun CardioSectionScreen(
    screen: CardioScreen,
    actions: CardioActions,
    onBack: () -> Unit,
    viewModel: CardioHubViewModel = hiltViewModel(),
) {
    val s by viewModel.state.collectAsStateWithLifecycle()
    FormScreen(
        stringResource(screen.title()),
        subtitle = stringResource(screen.subtitle()),
        onBack = onBack,
        info = { InfoButton(screen.info()) },
    ) {
        when (screen) {
            CardioScreen.WEEK -> {
                WeekSection(actions)
            }

            CardioScreen.MANUAL -> {
                ActivityList(CardioActivity.entries) { actions.onManual(it.key) }
            }

            CardioScreen.TRAINING -> {
                TrainingSection(actions, viewModel)
            }

            CardioScreen.PERFORMANCE -> {
                PerformanceSection(s, actions)
            }

            CardioScreen.HEALTH -> {
                HealthCard(showSteps = false)
            }

            CardioScreen.HISTORY -> {
                HistorySection(s, actions)
            }

            CardioScreen.PLAN -> {
                PlanSection(s.records, s.settings.unit, actions, viewModel)
            }

            CardioScreen.GEAR -> {
                ShoesCard()
                CardioSettingsCard(s.settings, viewModel::setSettings)
                HeartSettings(s.settings, viewModel::setSettings)
            }
        }
    }
}
