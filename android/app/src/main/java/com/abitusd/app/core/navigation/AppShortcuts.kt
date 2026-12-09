package com.abitusd.app.core.navigation

import android.content.Intent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Launcher shortcuts, the quick settings tile (11e) and the cardio notification: the target screen. */
object AppShortcuts {
    const val ACTION_CLOCK = "com.abitusd.app.OPEN_CLOCK"
    const val ACTION_STOPWATCH = "com.abitusd.app.START_STOPWATCH"

    /** From the notification of a GPS activity: opens the live screen directly. */
    const val ACTION_CARDIO_LIVE = "com.abitusd.app.OPEN_CARDIO_LIVE"
    private val actions = setOf(ACTION_CLOCK, ACTION_STOPWATCH, ACTION_CARDIO_LIVE)

    private val mutable = MutableStateFlow<String?>(null)
    val pending: StateFlow<String?> = mutable.asStateFlow()

    fun receive(intent: Intent?) {
        intent?.action?.takeIf { it in actions }?.let { mutable.value = it }
    }

    fun consume() {
        mutable.value = null
    }
}
