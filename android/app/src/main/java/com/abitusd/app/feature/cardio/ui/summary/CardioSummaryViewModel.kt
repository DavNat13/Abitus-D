package com.abitusd.app.feature.cardio.ui.summary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abitusd.app.core.database.AbitusDatabase
import com.abitusd.app.core.database.cardio.CardioHistoryRow
import com.abitusd.app.core.database.session.WorkoutSessionEntity
import com.abitusd.app.core.sync.SyncScheduler
import com.abitusd.app.feature.cardio.data.CardioExercises
import com.abitusd.app.feature.cardio.data.CardioPrefs
import com.abitusd.app.feature.cardio.data.CardioSettings
import com.abitusd.app.feature.cardio.domain.CardioActivity
import com.abitusd.app.feature.cardio.domain.PolylineCodec
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CardioSummaryState(
    val row: CardioHistoryRow? = null,
    val session: WorkoutSessionEntity? = null,
    val route: List<Pair<Double, Double>> = emptyList(),
    val settings: CardioSettings = CardioSettings(),
    val isRow: Boolean = false,
    /** Disciplines of the session's tracks; more than one is a brick. */
    val disciplines: List<CardioActivity> = emptyList(),
    val selected: Int = 0,
)

/** Conditions noted by hand (11f): temperature in Celsius, humidity in percent, altitude in m. */
data class Conditions(
    val temperatureC: Double?,
    val humidityPct: Int?,
    val altitudeM: Int?,
)

@HiltViewModel(assistedFactory = CardioSummaryViewModel.Factory::class)
class CardioSummaryViewModel
    @AssistedInject
    constructor(
        @Assisted private val sessionId: String,
        private val database: AbitusDatabase,
        private val sync: SyncScheduler,
        prefs: CardioPrefs,
    ) : ViewModel() {
        private val sessions = database.sessionDao()

        /** Activity of each catalog exercise behind a GPS or manual track. */
        private val activities =
            kotlinx.coroutines.flow.flow {
                val ids = database.libraryDao().idsBySlug(CardioExercises.SLUGS.values.toList())
                emit(
                    ids.associate { id ->
                        id.id to
                            CardioExercises.SLUGS.entries
                                .first { it.value == id.slug }
                                .key
                    },
                )
            }
        private val selected = kotlinx.coroutines.flow.MutableStateFlow(0)

        fun select(index: Int) {
            selected.value = index
        }

        val state =
            combine(
                database.cardioDao().bySession(sessionId),
                sessions.sessionFlow(sessionId),
                prefs.settings,
                activities,
                selected,
            ) {
                tracks,
                s,
                st,
                acts,
                sel,
                ->
                val row = tracks.getOrNull(sel.coerceIn(0, (tracks.size - 1).coerceAtLeast(0)))
                CardioSummaryState(
                    row = row,
                    session = s,
                    route =
                        row
                            ?.track
                            ?.polyline
                            ?.let(PolylineCodec::decode)
                            .orEmpty(),
                    settings = st,
                    isRow = acts[row?.exerciseId] == CardioActivity.ROW,
                    disciplines = tracks.map { acts[it.exerciseId] ?: CardioActivity.FREE },
                    selected = sel,
                )
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MS), CardioSummaryState())

        fun saveEffort(effort: Int) {
            viewModelScope.launch {
                val s = sessions.session(sessionId) ?: return@launch
                sessions.upsertSessions(
                    listOf(
                        s.copy(sessionRpe = effort.toDouble(), updatedAt = System.currentTimeMillis(), dirty = true),
                    ),
                )
                sync.requestSync()
            }
        }

        fun saveConditions(c: Conditions) {
            viewModelScope.launch {
                val s = sessions.session(sessionId) ?: return@launch
                val now = System.currentTimeMillis()
                sessions.upsertSessions(
                    listOf(
                        s.copy(
                            temperatureC = c.temperatureC?.coerceIn(MIN_C, MAX_C),
                            humidityPct = c.humidityPct?.coerceIn(0, MAX_PCT),
                            altitudeM = c.altitudeM?.coerceIn(MIN_ALT, MAX_ALT),
                            updatedAt = now,
                            dirty = true,
                        ),
                    ),
                )
                sync.requestSync()
            }
        }

        @AssistedFactory
        interface Factory {
            fun create(sessionId: String): CardioSummaryViewModel
        }

        private companion object {
            const val STOP_MS = 5_000L
            const val MIN_C = -50.0
            const val MAX_C = 60.0
            const val MAX_PCT = 100
            const val MIN_ALT = -500
            const val MAX_ALT = 9000
        }
    }
