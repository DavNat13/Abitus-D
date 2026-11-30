package com.abitusd.app.feature.workout.ui.history

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abitusd.app.core.database.session.WorkoutHistoryDao
import com.abitusd.app.core.database.session.WorkoutSessionEntity
import com.abitusd.app.core.i18n.SearchText
import com.abitusd.app.feature.progress.domain.Activity
import com.abitusd.app.feature.progress.domain.TimePattern
import com.abitusd.app.feature.workout.data.WorkoutRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject

data class ActivityState(
    val query: String = "",
    val tag: String? = null,
    val tags: List<String> = emptyList(),
    val sessions: List<Pair<WorkoutSessionEntity, Int>> = emptyList(),
    val perDay: Map<LocalDate, Int> = emptyMap(),
    val pattern: TimePattern? = null,
)

/** Activity (phase 6b): search, tag filter, annual calendar and when you train. All local. */
@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
@HiltViewModel
class ActivityViewModel
    @Inject
    constructor(
        workouts: WorkoutRepository,
        private val dao: WorkoutHistoryDao,
    ) : ViewModel() {
        private val zone = ZoneId.systemDefault()
        private val query = MutableStateFlow("")
        private val tag = MutableStateFlow<String?>(null)

        val state: StateFlow<ActivityState> =
            combine(workouts.history(), dao.setCounts(), query.debounce(TYPE_MS), tag) { sessions, counts, q, t ->
                Input(sessions, counts.associate { it.sessionId to it.sets }, q, t)
            }.mapLatest { input ->
                val ids = matches(input.query)
                val list =
                    input.sessions
                        .filter { ids == null || it.id in ids }
                        .filter { input.tag == null || input.tag in Activity.tags(it.tags) }
                        .map { it to (input.counts[it.id] ?: 0) }
                val starts = input.sessions.map { it.startedAt }
                ActivityState(
                    input.query,
                    input.tag,
                    input.sessions
                        .flatMap { Activity.tags(it.tags) }
                        .distinct()
                        .sorted(),
                    list,
                    Activity.perDay(starts, zone),
                    Activity.pattern(starts, zone),
                )
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MS), ActivityState())

        /** Ids matching the text, or null for no search; the time goes to logcat (criterion 300 ms). */
        private suspend fun matches(text: String): Set<String>? {
            val q = SearchText.normalize(text)
            if (q.isEmpty()) return null
            val started = System.nanoTime()
            val ids = dao.search("%$q%").toSet()
            Log.i(TAG, "search results=${ids.size} ms=${(System.nanoTime() - started) / NANOS_PER_MS}")
            return ids
        }

        fun setQuery(text: String) {
            query.value = text.take(MAX_QUERY)
        }

        fun setTag(value: String?) {
            tag.value = value
        }

        private data class Input(
            val sessions: List<WorkoutSessionEntity>,
            val counts: Map<String, Int>,
            val query: String,
            val tag: String?,
        )

        private companion object {
            const val TAG = "AbitusProgress"
            const val TYPE_MS = 200L
            const val NANOS_PER_MS = 1_000_000L
            const val MAX_QUERY = 60
            const val STOP_MS = 5_000L
        }
    }
