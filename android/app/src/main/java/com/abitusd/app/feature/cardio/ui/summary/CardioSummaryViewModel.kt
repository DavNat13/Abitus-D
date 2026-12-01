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
        private val rowIds =
            kotlinx.coroutines.flow.flow {
                emit(
                    database
                        .libraryDao()
                        .idsBySlug(
                            listOf(CardioExercises.SLUGS.getValue(CardioActivity.ROW)),
                        ).map { it.id }
                        .toSet(),
                )
            }
        val state =
            combine(
                database.cardioDao().bySession(sessionId),
                sessions.sessionFlow(sessionId),
                prefs.settings,
                rowIds,
            ) { row, s, st, rows ->
                CardioSummaryState(
                    row,
                    s,
                    row
                        ?.track
                        ?.polyline
                        ?.let(PolylineCodec::decode)
                        .orEmpty(),
                    st,
                    row?.exerciseId in rows,
                )
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MS), CardioSummaryState())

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
