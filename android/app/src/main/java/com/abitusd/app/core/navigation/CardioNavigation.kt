package com.abitusd.app.core.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.abitusd.app.feature.cardio.ui.home.CardioActions
import com.abitusd.app.feature.cardio.ui.home.CardioScreen
import com.abitusd.app.feature.cardio.ui.home.StartRequest
import com.abitusd.app.feature.cardio.ui.ready.CardioReadyScreen
import com.abitusd.app.feature.cardio.ui.live.CardioLiveScreen
import com.abitusd.app.feature.cardio.ui.manual.ManualCardioScreen
import com.abitusd.app.feature.cardio.ui.screens.CardioSectionScreen
import com.abitusd.app.feature.cardio.ui.summary.CardioSummaryScreen
import kotlinx.serialization.Serializable

/** A screen opened from the cardio tab (19e): week, manual, workouts, performance, health, history, gear. */
@Serializable data class CardioScreenRoute(
    val screen: CardioScreen,
) : NavKey

@Serializable data object CardioLiveRoute : NavKey

/** Map, signal and summary before a GPS activity; recording starts from its button. */
@Serializable data class CardioReadyRoute(
    val request: StartRequest,
) : NavKey

@Serializable data object PoolSwimRoute : NavKey

@Serializable data class CardioSummaryRoute(
    val sessionId: String,
) : NavKey

@Serializable data class ManualCardioRoute(
    val activity: String,
) : NavKey

/** Callbacks of the cardio tab and its screens over the main back stack. */
fun cardioActions(stack: NavBackStack<NavKey>) =
    CardioActions(
        onLive = { stack.add(CardioLiveRoute) },
        onAthlete = { stack.add(AthleteRoute) },
        onReady = { stack.add(CardioReadyRoute(it)) },
        onPool = { stack.add(PoolSwimRoute) },
        onManual = { stack.add(ManualCardioRoute(it)) },
        onOpen = { stack.add(CardioSummaryRoute(it)) },
        onScreen = { stack.add(CardioScreenRoute(it)) },
    )

/** Cardio flow (phase 7, tab since 19e): its screens, live GPS, summary, pool and manual entry. */
fun EntryProviderScope<NavKey>.cardioEntries(
    stack: NavBackStack<NavKey>,
    back: () -> Unit,
) {
    entry<CardioScreenRoute> { key -> CardioSectionScreen(key.screen, cardioActions(stack), onBack = back) }
    entry<CardioLiveRoute> {
        CardioLiveScreen(onBack = back, onFinished = { id ->
            stack.removeAll { it is CardioLiveRoute }
            stack.add(CardioSummaryRoute(id))
        })
    }
    entry<CardioSummaryRoute> { key ->
        CardioSummaryScreen(key.sessionId, onBack = back, onReady = {
            stack.removeAll { it is CardioSummaryRoute }
            stack.add(CardioReadyRoute(it))
        })
    }
    entry<CardioReadyRoute> { key ->
        CardioReadyScreen(key.request, onBack = back, onStarted = {
            stack.removeAll { it is CardioReadyRoute }
            stack.add(CardioLiveRoute)
        })
    }
    entry<PoolSwimRoute> {
        com.abitusd.app.feature.cardio.ui.pool.PoolSwimScreen(onBack = back, onSaved = { id ->
            stack.removeAll { it is PoolSwimRoute }
            stack.add(CardioSummaryRoute(id))
        })
    }
    entry<ManualCardioRoute> { key ->
        ManualCardioScreen(key.activity, onBack = back, onSaved = { id, track ->
            stack.removeAll { it is ManualCardioRoute }
            stack.add(if (track) CardioSummaryRoute(id) else SessionSummaryRoute(id, finished = true))
        })
    }
}
