package com.abitusd.app.feature.cardio.ui.pool

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abitusd.app.feature.cardio.data.CardioPrefs
import com.abitusd.app.feature.cardio.data.PoolSaver
import com.abitusd.app.feature.cardio.data.PoolSession
import com.abitusd.app.feature.cardio.data.PoolState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PoolUi(
    val state: PoolState? = null,
    val now: Long = 0,
)

@HiltViewModel
class PoolViewModel
    @Inject
    constructor(
        private val session: PoolSession,
        private val saver: PoolSaver,
        private val prefs: CardioPrefs,
    ) : ViewModel() {
        val settings = prefs.settings
        private val ticks =
            flow {
                while (true) {
                    emit(System.currentTimeMillis())
                    delay(TICK_MS)
                }
            }
        val ui =
            combine(session.state, ticks) { s, now -> PoolUi(s, now) }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MS), PoolUi())

        fun start(
            poolM: Double,
            stroke: String,
            equipment: List<String>,
            yards: Boolean,
            set: com.abitusd.app.feature.cardio.domain.SwimSet?,
        ) {
            prefs.set(prefs.settings.value.copy(swimYards = yards))
            session.start(poolM, stroke, equipment, set)
        }

        fun lap() = session.lap()

        fun undo() = session.undo()

        fun toggleRest() = session.toggleRest()

        fun setStroke(stroke: String) = session.setStroke(stroke)

        fun discard() = session.clear()

        /** Saves and clears; [onSaved] gets the session id (nothing happens without lengths). */
        fun finish(onSaved: (String) -> Unit) {
            val s = session.state.value ?: return
            viewModelScope.launch {
                val id = saver.save(s)
                session.clear()
                id?.let(onSaved)
            }
        }

        private companion object {
            const val TICK_MS = 1000L
            const val STOP_MS = 5_000L
        }
    }
