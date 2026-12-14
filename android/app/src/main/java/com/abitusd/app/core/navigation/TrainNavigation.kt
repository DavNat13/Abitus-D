package com.abitusd.app.core.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.abitusd.app.feature.train.ui.home.TrainSection
import com.abitusd.app.feature.train.ui.screens.TrainSectionScreen
import kotlinx.serialization.Serializable

/** A screen opened from the Entrenar front page: routines, programs, calendar or templates. */
@Serializable data class TrainSectionRoute(
    val section: TrainSection,
) : NavKey

/** Screens of the Entrenar tab over the main back stack; editors keep their own routes. */
fun EntryProviderScope<NavKey>.trainEntries(
    stack: NavBackStack<NavKey>,
    back: () -> Unit,
) {
    entry<TrainSectionRoute> { key ->
        TrainSectionScreen(
            key.section,
            onBack = back,
            onOpenRoutine = { stack.add(RoutineEditorRoute(it)) },
            onTrain = { stack.add(PreSessionRoute(it, null)) },
            onOpenProgram = { stack.add(ProgramEditorRoute(it)) },
            onSection = { stack.add(TrainSectionRoute(it)) },
            onAthlete = { stack.add(AthleteRoute) },
        )
    }
}
