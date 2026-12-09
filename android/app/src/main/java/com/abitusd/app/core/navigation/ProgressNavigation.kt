package com.abitusd.app.core.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.abitusd.app.feature.progress.ui.home.ProgressTarget
import com.abitusd.app.feature.progress.ui.screens.ProgressActions
import com.abitusd.app.feature.progress.ui.screens.ProgressSectionScreen
import kotlinx.serialization.Serializable

/** A screen opened from the Progreso front page: summary, exercises, records, body, measures... */
@Serializable data class ProgressSectionRoute(
    val target: ProgressTarget,
) : NavKey

/** Screens of the Progreso tab over the main back stack. */
fun EntryProviderScope<NavKey>.progressEntries(
    stack: NavBackStack<NavKey>,
    back: () -> Unit,
    onTrain: () -> Unit,
) {
    entry<ProgressSectionRoute> { key ->
        ProgressSectionScreen(
            key.target,
            ProgressActions(
                onBack = back,
                onOpen = { stack.add(ProgressSectionRoute(it)) },
                onOpenSession = { stack.add(SessionSummaryRoute(it, finished = true)) },
                onOpenHistory = { stack.add(HistoryRoute) },
                onTrain = onTrain,
            ),
        )
    }
}
