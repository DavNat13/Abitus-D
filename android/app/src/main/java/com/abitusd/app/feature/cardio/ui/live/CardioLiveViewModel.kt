package com.abitusd.app.feature.cardio.ui.live

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abitusd.app.core.database.cardio.ActiveCardioEntity
import com.abitusd.app.feature.cardio.data.CardioLive
import com.abitusd.app.feature.cardio.data.CardioPrefs
import com.abitusd.app.feature.cardio.data.CardioRecorder
import com.abitusd.app.feature.cardio.data.CardioService
import com.abitusd.app.feature.cardio.data.RoughLocation
import com.abitusd.app.feature.cardio.domain.CardioActivity
import com.abitusd.app.feature.cardio.domain.RouteSimplifier
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LiveUi(
    val live: CardioLive? = null,
    val elapsedS: Long = 0,
    val restored: Boolean = false,
)

/** Elapsed time without pauses, in seconds. */
fun ActiveCardioEntity.elapsedS(now: Long): Long {
    val openPause = pausedSinceMs?.let { now - it } ?: 0
    return ((now - startedAtMs - pausedMs - openPause) / MS_PER_S).coerceAtLeast(0)
}

private const val MS_PER_S = 1000

@HiltViewModel
class CardioLiveViewModel
    @Inject
    constructor(
        @param:ApplicationContext private val context: Context,
        private val recorder: CardioRecorder,
        private val prefs: CardioPrefs,
    ) : ViewModel() {
        private val ticks =
            flow {
                while (true) {
                    emit(System.currentTimeMillis())
                    delay(TICK_MS)
                }
            }
        private var restored = false
        val settings = prefs.settings
        val state =
            combine(recorder.state, ticks) { live, now ->
                LiveUi(live, live?.active?.elapsedS(now) ?: 0, restored)
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MS), LiveUi())

        /** Live route, simplified and refreshed every few seconds (no base map, 09c). */
        val route =
            flow {
                while (true) {
                    val points = RouteSimplifier.simplify(recorder.routeSnapshot())
                    emit(points.map { it.lat to it.lon })
                    delay(ROUTE_MS)
                }
            }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MS), emptyList())

        /** Only to centre the map while nothing has been recorded yet. */
        val rough =
            (if (CardioService.hasPermission(context)) RoughLocation.fixes(context) else emptyFlow())
                .catch { }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MS), null)

        init {
            // Resumes an activity left running when the process died; the service is idempotent.
            viewModelScope.launch {
                if (recorder.restore() != null) CardioService.start(context)
                restored = true
            }
        }

        fun pickMap(
            activity: CardioActivity,
            style: String,
        ) = prefs.set(prefs.settings.value.let { it.copy(activityMaps = it.activityMaps + (activity.key to style)) })

        fun togglePause() {
            viewModelScope.launch { recorder.togglePause() }
        }

        fun finish(onDone: (String) -> Unit) {
            viewModelScope.launch { recorder.finish()?.let(onDone) }
        }

        fun discard(onDone: () -> Unit) {
            viewModelScope.launch {
                recorder.discard()
                onDone()
            }
        }

        private companion object {
            const val TICK_MS = 1000L
            const val ROUTE_MS = 3000L
            const val STOP_MS = 5_000L
        }
    }
