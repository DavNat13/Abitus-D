package com.abitusd.app.feature.home.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.icon.CardioIcons
import com.abitusd.app.core.designsystem.motion.rememberReduceMotion
import com.abitusd.app.core.designsystem.motion.tabMotion
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.cardio.domain.Ongoing
import com.abitusd.app.feature.cardio.ui.home.CardioActions
import com.abitusd.app.feature.cardio.ui.home.CardioHomeScreen
import com.abitusd.app.feature.library.ui.list.LibraryScreen
import com.abitusd.app.feature.progress.ui.ProgressScreen
import com.abitusd.app.feature.progress.ui.home.ProgressTarget
import com.abitusd.app.feature.train.ui.TrainScreen
import com.abitusd.app.feature.train.ui.WorkoutActions
import com.abitusd.app.feature.train.ui.home.TrainSection

enum class MainTab(
    @param:StringRes val label: Int,
    @param:DrawableRes val icon: Int,
    @param:StringRes val emptyText: Int,
) {
    HOME(R.string.nav_home, AppIcons.Home, R.string.home_empty),
    TRAIN(R.string.nav_train, AppIcons.Train, R.string.train_empty),
    CARDIO(R.string.nav_cardio, CardioIcons.Route, R.string.cardio_history_empty),
    PROGRESS(R.string.nav_progress, AppIcons.Progress, R.string.progress_empty),
    LIBRARY(R.string.nav_library, AppIcons.Library, R.string.library_empty),
}

/**
 * Bottom bar with five sections (05-UI-UX.md) and, above it, the persistent bar of the activity in
 * progress. Profile opens from the Home top bar.
 */
@Composable
fun MainShell(
    onOpenProfile: () -> Unit,
    onOpenClock: () -> Unit,
    onOpenWeather: () -> Unit,
    onOpenExercise: (String) -> Unit,
    onCreateExercise: () -> Unit,
    onOpenRoutine: (String?) -> Unit,
    onTrainSection: (TrainSection) -> Unit,
    onProgress: (ProgressTarget) -> Unit,
    workout: WorkoutActions,
    cardio: CardioActions,
    onResume: (Ongoing) -> Unit,
    onOpenSearch: () -> Unit = {},
    selected: MainTab = MainTab.HOME,
    onSelect: (MainTab) -> Unit = {},
    ongoingViewModel: OngoingViewModel = hiltViewModel(),
) {
    val ongoing by ongoingViewModel.state.collectAsStateWithLifecycle()
    val reduce = rememberReduceMotion()
    Scaffold(
        containerColor = AppTheme.colors.background,
        bottomBar = {
            Column {
                ongoing?.takeIf { ongoingBarVisible(it, selected) }?.let { OngoingBar(it) { onResume(it) } }
                MainNavBar(selected, onSelect)
            }
        },
    ) { padding ->
        AnimatedContent(
            targetState = selected,
            transitionSpec = { tabMotion(reduce) },
            label = "main-tab",
        ) { current ->
            val modifier = Modifier.padding(padding)
            when (current) {
                MainTab.HOME -> {
                    HomeScreen(
                        onOpenProfile,
                        onOpenClock,
                        onOpenWeather,
                        { onSelect(MainTab.TRAIN) },
                        { onSelect(MainTab.CARDIO) },
                        modifier,
                        onOpenSearch,
                    )
                }

                MainTab.TRAIN -> {
                    TrainScreen(onOpenRoutine, onTrainSection, workout, modifier)
                }

                MainTab.CARDIO -> {
                    CardioHomeScreen(cardio, modifier)
                }

                MainTab.PROGRESS -> {
                    ProgressScreen(onProgress, { onSelect(MainTab.TRAIN) }, modifier)
                }

                MainTab.LIBRARY -> {
                    LibraryScreen(onOpenExercise, onCreateExercise, modifier)
                }
            }
        }
    }
}
