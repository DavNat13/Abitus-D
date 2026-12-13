package com.abitusd.app.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.abitusd.app.feature.cardio.domain.Ongoing
import com.abitusd.app.feature.home.ui.MainShell
import com.abitusd.app.feature.home.ui.MainTab
import com.abitusd.app.feature.home.ui.WeatherDetailScreen
import com.abitusd.app.feature.legal.LegalDocumentScreen
import com.abitusd.app.feature.library.domain.CreatedExerciseInbox
import com.abitusd.app.feature.library.ui.detail.ExerciseDetailScreen
import com.abitusd.app.feature.library.ui.form.OwnExerciseFormScreen
import com.abitusd.app.feature.train.ui.WorkoutActions
import com.abitusd.app.feature.train.ui.programs.ProgramEditorScreen
import com.abitusd.app.feature.train.ui.routines.RoutineEditorScreen

@Composable
internal fun MainEntries(
    stack: NavBackStack<NavKey>,
    back: () -> Unit,
    tab: MutableState<MainTab>,
) {
    FlowDisplay(stack) {
        entry<MainRoute> {
            MainShell(
                selected = tab.value,
                onSelect = { tab.value = it },
                onOpenProfile = { stack.add(ProfileRoute) },
                onOpenClock = { stack.add(ClockRoute) },
                onOpenWeather = { stack.add(WeatherRoute) },
                onOpenExercise = { stack.add(ExerciseDetailRoute(it)) },
                onCreateExercise = { stack.add(OwnExerciseFormRoute()) },
                onOpenRoutine = { stack.add(RoutineEditorRoute(it)) },
                onTrainSection = { stack.add(TrainSectionRoute(it)) },
                onProgress = { stack.add(ProgressSectionRoute(it)) },
                workout =
                    WorkoutActions({ r, sch -> stack.add(PreSessionRoute(r, sch)) }, {
                        stack.add(ActiveSessionRoute)
                    }, { stack.add(HistoryRoute) }, { stack.add(SessionSummaryRoute(it, finished = true)) }),
                cardio = cardioActions(stack),
                onResume = { ongoing ->
                    stack.add(
                        when (ongoing) {
                            is Ongoing.Gps -> CardioLiveRoute
                            is Ongoing.Pool -> PoolSwimRoute
                            is Ongoing.Gym -> ActiveSessionRoute
                        },
                    )
                },
                onOpenSearch = { stack.add(SearchRoute) },
            )
        }
        entry<ExerciseDetailRoute> { key ->
            ExerciseDetailScreen(
                id = key.id,
                onBack = back,
                onOpenExercise = { stack.add(ExerciseDetailRoute(it)) },
                onEdit = { stack.add(OwnExerciseFormRoute(it)) },
            )
        }
        entry<OwnExerciseFormRoute> { key ->
            OwnExerciseFormScreen(
                editId = key.editId,
                onBack = back,
                onSaved = { id ->
                    stack.removeLastOrNull()
                    if (key.pick) {
                        CreatedExerciseInbox.offer(id)
                    } else if (key.editId == null) {
                        stack.add(ExerciseDetailRoute(id))
                    }
                },
                onOpenExisting = {
                    if (key.pick) {
                        stack.removeLastOrNull()
                        CreatedExerciseInbox.offer(it)
                    } else {
                        stack.add(ExerciseDetailRoute(it))
                    }
                },
                pickMode = key.pick,
            )
        }
        entry<RoutineEditorRoute> { key ->
            RoutineEditorScreen(key.id, onBack = back, onTrain = {
                stack.removeLastOrNull()
                stack.add(PreSessionRoute(it, null))
            }, onCreateExercise = {
                stack.add(OwnExerciseFormRoute(pick = true))
            })
        }
        entry<ProgramEditorRoute> { key ->
            ProgramEditorScreen(key.id, onBack = back, onOpenRoutine = { stack.add(RoutineEditorRoute(it)) })
        }
        trainEntries(stack, back)
        progressEntries(stack, back) {
            tab.value = MainTab.TRAIN
            while (stack.lastOrNull() !is MainRoute && stack.size > 1) stack.removeLastOrNull()
        }
        workoutEntries(stack, back)
        clockEntries(back)
        entry<WeatherRoute> { WeatherDetailScreen(onBack = back) }
        profileEntries(stack, back)
        entry<LegalRoute> { key -> LegalDocumentScreen(document = key.document, onBack = back) }
    }
}
