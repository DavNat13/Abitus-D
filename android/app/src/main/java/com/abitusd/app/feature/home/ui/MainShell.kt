package com.abitusd.app.feature.home.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.motion.rememberReduceMotion
import com.abitusd.app.core.designsystem.motion.tabMotion
import com.abitusd.app.core.designsystem.theme.AppElevation
import com.abitusd.app.core.designsystem.theme.AppSizes
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.core.designsystem.theme.appShadow
import com.abitusd.app.feature.library.ui.list.LibraryScreen
import com.abitusd.app.feature.train.ui.TrainScreen
import com.abitusd.app.feature.train.ui.WorkoutActions

enum class MainTab(
    @param:StringRes val label: Int,
    @param:DrawableRes val icon: Int,
    @param:StringRes val emptyText: Int,
) {
    HOME(R.string.nav_home, AppIcons.Home, R.string.home_empty),
    TRAIN(R.string.nav_train, AppIcons.Train, R.string.train_empty),
    PROGRESS(R.string.nav_progress, AppIcons.Progress, R.string.progress_empty),
    LIBRARY(R.string.nav_library, AppIcons.Library, R.string.library_empty),
}

/** Bottom bar with four sections (05-UI-UX.md). Profile opens from the Home top bar. */
@Composable
fun MainShell(
    onOpenProfile: () -> Unit,
    onOpenClock: () -> Unit,
    onOpenExercise: (String) -> Unit,
    onCreateExercise: () -> Unit,
    onOpenRoutine: (String?) -> Unit,
    onOpenProgram: (String?) -> Unit,
    workout: WorkoutActions,
    onOpenSearch: () -> Unit = {},
) {
    val colors = AppTheme.colors
    // Bar labels grow up to 1.3x so the four names always fit whole, even at 200 % text (05e).
    val fontScale = LocalDensity.current.fontScale
    val navLabel =
        AppTheme.typography.labelSmall.let {
            it.copy(fontSize = it.fontSize * (minOf(fontScale, NAV_MAX_SCALE) / fontScale))
        }
    var selected by rememberSaveable { mutableStateOf(MainTab.HOME) }
    val reduce = rememberReduceMotion()
    Scaffold(
        containerColor = colors.background,
        bottomBar = {
            NavigationBar(
                containerColor = colors.surface,
                tonalElevation = AppSizes.none,
                modifier = Modifier.appShadow(AppElevation.Nav, RectangleShape),
            ) {
                MainTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = tab == selected,
                        onClick = { selected = tab },
                        icon = { Icon(painterResource(tab.icon), contentDescription = null) },
                        label = {
                            Text(
                                stringResource(tab.label),
                                style = navLabel,
                                maxLines = 1,
                                softWrap = false,
                            )
                        },
                        colors =
                            NavigationBarItemDefaults.colors(
                                selectedIconColor = colors.primary,
                                selectedTextColor = colors.primary,
                                indicatorColor = colors.primaryContainer,
                                unselectedIconColor = colors.textSecondary,
                                unselectedTextColor = colors.textSecondary,
                            ),
                    )
                }
            }
        },
    ) { padding ->
        AnimatedContent(
            targetState = selected,
            transitionSpec = { tabMotion(reduce) },
            label = "main-tab",
        ) { current ->
            if (current == MainTab.LIBRARY) {
                LibraryScreen(onOpenExercise, onCreateExercise, Modifier.padding(padding))
            } else if (current == MainTab.HOME) {
                HomeScreen(
                    onOpenProfile,
                    onOpenClock,
                    { selected = MainTab.TRAIN },
                    Modifier.padding(padding),
                    onOpenSearch,
                )
            } else if (current == MainTab.PROGRESS) {
                com.abitusd.app.feature.progress.ui
                    .ProgressScreen(workout.onOpenSession, workout.onHistory, Modifier.padding(padding))
            } else if (current == MainTab.TRAIN) {
                TrainScreen(onOpenRoutine, onOpenProgram, workout, Modifier.padding(padding))
            } else {
                SectionPlaceholder(
                    tab = current,
                    onOpenProfile = null,
                    modifier = Modifier.padding(padding),
                )
            }
        }
    }
}

private const val NAV_MAX_SCALE = 1.3f
