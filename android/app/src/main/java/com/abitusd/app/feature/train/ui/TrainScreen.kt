package com.abitusd.app.feature.train.ui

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
import com.abitusd.app.core.designsystem.component.InfoButton
import com.abitusd.app.core.designsystem.component.QuickTile
import com.abitusd.app.core.designsystem.component.ScreenHeader
import com.abitusd.app.core.designsystem.component.SectionTitle
import com.abitusd.app.core.designsystem.component.TileGrid
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.train.ui.home.TrainAccess
import com.abitusd.app.feature.train.ui.home.TrainHero
import com.abitusd.app.feature.train.ui.home.TrainHeroCard
import com.abitusd.app.feature.train.ui.home.TrainHomeViewModel
import com.abitusd.app.feature.train.ui.home.TrainSection
import com.abitusd.app.feature.workout.ui.WorkoutInfo
import com.abitusd.app.feature.workout.ui.hub.MissedSessionCard

/**
 * Entrenar front page (redesign after Cardio, 19e): the main card (session running, today's or
 * this week), the missed-session notice, the quick start and one card per screen. The long lists
 * live in their own screens; as a tab it has no back arrow and the shell leaves room for the bar.
 */
@Composable
fun TrainScreen(
    onOpenRoutine: (String?) -> Unit,
    onSection: (TrainSection) -> Unit,
    workout: WorkoutActions,
    modifier: Modifier = Modifier,
    viewModel: TrainHomeViewModel = hiltViewModel(),
) {
    val s by viewModel.state.collectAsStateWithLifecycle()
    Column(
        modifier
            .fillMaxSize()
            .background(AppTheme.colors.background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState()),
    ) {
        ScreenHeader(stringResource(R.string.nav_train), subtitle = stringResource(R.string.train_tab_subtitle)) {
            InfoButton(R.string.info_screen_train, WorkoutInfo.train)
        }
        Column(
            Modifier.padding(start = AppSpacing.screenMargin, end = AppSpacing.screenMargin, bottom = AppSpacing.xl),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.md),
        ) {
            TrainHeroCard(s, workout) { onSection(TrainSection.CALENDAR) }
            // Only the week card has no button of its own: then the notice carries the main action.
            MissedSessionCard(primary = s.hero == TrainHero.WEEK)
            SectionTitle(stringResource(R.string.train_quick_start))
            TrainQuickStart({ workout.onStart(null, null) }, { onOpenRoutine(null) })
            SectionTitle(stringResource(R.string.train_explore))
            TrainAccess(s, onSection, workout.onHistory)
        }
    }
}

/** Free workout and a new routine, the two things done most from here, side by side. */
@Composable
private fun TrainQuickStart(
    onFree: () -> Unit,
    onNewRoutine: () -> Unit,
) {
    val items =
        listOf(
            Triple(AppIcons.Start, stringResource(R.string.workout_free), onFree),
            Triple(AppIcons.Add, stringResource(R.string.train_new_routine), onNewRoutine),
        )
    TileGrid(items) { (icon, title, onClick), modifier -> QuickTile(icon, title, onClick, modifier) }
}

/** Navigation callbacks of the workout flow, passed down from the shell. */
data class WorkoutActions(
    val onStart: (routineId: String?, scheduledId: String?) -> Unit,
    val onContinue: () -> Unit,
    val onHistory: () -> Unit,
    val onOpenSession: (String) -> Unit = {},
)
