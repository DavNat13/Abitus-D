package com.abitusd.app.core.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.abitusd.app.feature.cardio.ui.hub.CardioHubScreen
import com.abitusd.app.feature.cardio.ui.live.CardioLiveScreen
import com.abitusd.app.feature.cardio.ui.manual.ManualCardioScreen
import com.abitusd.app.feature.cardio.ui.summary.CardioSummaryScreen
import kotlinx.serialization.Serializable

@Serializable data object CardioHubRoute : NavKey

@Serializable data object CardioLiveRoute : NavKey

@Serializable data object PoolSwimRoute : NavKey

@Serializable data class CardioSummaryRoute(
    val sessionId: String,
) : NavKey

@Serializable data class ManualCardioRoute(
    val activity: String,
) : NavKey

/** Cardio flow (phase 7): hub from Train, live GPS screen, summary and manual entry. */
fun EntryProviderScope<NavKey>.cardioEntries(
    stack: NavBackStack<NavKey>,
    back: () -> Unit,
) {
    entry<CardioHubRoute> {
        CardioHubScreen(
            onBack = back,
            onLive = { stack.add(CardioLiveRoute) },
            onManual = { stack.add(ManualCardioRoute(it)) },
            onPool = { stack.add(PoolSwimRoute) },
            onOpen = { stack.add(CardioSummaryRoute(it)) },
        )
    }
    entry<CardioLiveRoute> {
        CardioLiveScreen(onBack = back, onFinished = { id ->
            stack.removeAll { it is CardioLiveRoute }
            stack.add(CardioSummaryRoute(id))
        })
    }
    entry<CardioSummaryRoute> { key ->
        CardioSummaryScreen(key.sessionId, onBack = back, onLive = {
            stack.removeAll { it is CardioSummaryRoute }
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
