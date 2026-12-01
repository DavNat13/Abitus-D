package com.abitusd.app.feature.train.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.InfoButton
import com.abitusd.app.core.designsystem.component.ScreenHeader
import com.abitusd.app.core.designsystem.component.SegmentedTabs
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.train.ui.calendar.CalendarTab
import com.abitusd.app.feature.train.ui.programs.ProgramsTab
import com.abitusd.app.feature.train.ui.routines.RoutinesTab
import com.abitusd.app.feature.workout.ui.WorkoutInfo
import com.abitusd.app.feature.workout.ui.hub.TodayWorkoutCard

private val tabs = listOf(R.string.train_tab_routines, R.string.train_tab_programs, R.string.train_tab_calendar)

/** Train section: routines, programs and the planning calendar. */
@Composable
fun TrainScreen(
    onOpenRoutine: (String?) -> Unit,
    onOpenProgram: (String?) -> Unit,
    workout: WorkoutActions,
    modifier: Modifier = Modifier,
) {
    var selected by rememberSaveable { mutableIntStateOf(0) }
    val colors = AppTheme.colors
    val top: @Composable () -> Unit = {
        TodayWorkoutCard(workout.onStart, workout.onContinue, workout.onHistory, workout.onCardio)
    }
    val tabRow: @Composable () -> Unit = {
        Box(Modifier.fillMaxWidth().background(colors.background).padding(vertical = AppSpacing.xs)) {
            SegmentedTabs(tabs.map { stringResource(it) }, selected, { selected = it })
        }
    }
    // One scroll for the whole screen (05d, Evolución 2026-11-29): the tabs stick to the top.
    val header: LazyListScope.() -> Unit = {
        item(key = "train-top") { top() }
        stickyHeader(key = "train-tabs") { tabRow() }
    }
    Column(modifier.fillMaxSize().background(colors.background).statusBarsPadding()) {
        ScreenHeader(stringResource(R.string.nav_train)) { InfoButton(R.string.info_screen_train, WorkoutInfo.train) }
        when (selected) {
            0 -> {
                RoutinesTab(onOpenRoutine, header)
            }

            1 -> {
                ProgramsTab(onOpenProgram, header)
            }

            else -> {
                CalendarTab(top = {
                    top()
                    tabRow()
                })
            }
        }
    }
}

/** Navigation callbacks of the workout flow, passed down from the shell. */
data class WorkoutActions(
    val onStart: (routineId: String?, scheduledId: String?) -> Unit,
    val onContinue: () -> Unit,
    val onHistory: () -> Unit,
    val onOpenSession: (String) -> Unit = {},
    val onCardio: () -> Unit = {},
)
