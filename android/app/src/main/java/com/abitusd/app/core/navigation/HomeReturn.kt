package com.abitusd.app.core.navigation

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Counts the returns from a long absence (see [AWAY_MS]). The signed-in shell compares it with the
 * value it saw last and goes back to Inicio when it has changed. Rotation never signals.
 */
object HomeReturn {
    /** Away this long or more counts as leaving the app; shorter trips (share sheet, Health Connect) do not. */
    const val AWAY_MS = 60_000L

    private val mutable = MutableStateFlow(0)
    val epoch: StateFlow<Int> = mutable.asStateFlow()

    fun signal() {
        mutable.update { it + 1 }
    }

    /**
     * Only a real return clears the stack, and never over an editor with unsaved changes or a live
     * GPS activity or pool swim: the user goes back to what is still running.
     */
    fun shouldReset(
        returned: Boolean,
        unsaved: Boolean,
        live: Boolean,
    ): Boolean = returned && !unsaved && !live
}
