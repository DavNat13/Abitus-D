package com.abitusd.app.feature.cardio.ui.hub

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abitusd.app.core.database.AbitusDatabase
import com.abitusd.app.core.database.cardio.ActiveCardioEntity
import com.abitusd.app.core.database.cardio.CardioHistoryRow
import com.abitusd.app.feature.cardio.data.CardioExercises
import com.abitusd.app.feature.cardio.data.CardioPrefs
import com.abitusd.app.feature.cardio.data.CardioRecorder
import com.abitusd.app.feature.cardio.data.CardioSettings
import com.abitusd.app.feature.cardio.data.PoolSession
import com.abitusd.app.feature.cardio.data.PoolState
import com.abitusd.app.feature.cardio.domain.CardioActivity
import com.abitusd.app.feature.cardio.domain.PastRoute
import com.abitusd.app.feature.cardio.domain.RouteHistory
import com.abitusd.app.feature.cardio.domain.RunRecord
import com.abitusd.app.feature.cardio.domain.RunningRecords
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CardioHubState(
    val active: ActiveCardioEntity? = null,
    val settings: CardioSettings = CardioSettings(),
    val history: List<CardioHistoryRow> = emptyList(),
    val records: List<RunRecord> = emptyList(),
    /** Predicted 5 km time after each run that improved the records (11g B6). */
    val fiveK: List<Pair<Long, Double>> = emptyList(),
    /** Pool swim in progress, shown on the front page (19e). */
    val pool: PoolState? = null,
)

@HiltViewModel
class CardioHubViewModel
    @Inject
    constructor(
        private val database: AbitusDatabase,
        private val prefs: CardioPrefs,
        private val recorder: CardioRecorder,
        pool: PoolSession,
    ) : ViewModel() {
        private val dao = database.cardioDao()

        @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
        private val records =
            flow {
                emit(
                    database
                        .libraryDao()
                        .idsBySlug(
                            listOf(CardioExercises.SLUGS.getValue(CardioActivity.RUN)),
                        ).map { it.id },
                )
            }.flatMapLatest { ids -> dao.efforts(ids) }
                .map { rows ->
                    val records =
                        RunningRecords.records(
                            rows.map { Triple(it.sessionId, it.startedAt, it.bestEfforts) },
                        )
                    val runs = rows.map { PastRoute(it.sessionId, it.startedAt, 0.0, 0, null, null, it.bestEfforts) }
                    records to RouteHistory.fiveKOverTime(runs)
                }

        val state =
            combine(
                dao.activeFlow(),
                prefs.settings,
                dao.history(),
                records,
                pool.state,
            ) { a, s, h, r, p -> CardioHubState(a, s, h, r.first, r.second, p) }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MS), CardioHubState())

        private val failed = MutableStateFlow(false)

        /** True when the catalog on the device lacks the exercise of the activity. */
        val startFailed = failed.asStateFlow()

        fun setSettings(value: CardioSettings) = prefs.set(value)

        /** Starts the GPS activity; [onStarted] opens the live screen. */
        fun start(
            activity: CardioActivity,
            onStarted: () -> Unit,
            test: String = "",
            workout: String = "",
            brickOf: String? = null,
        ) {
            viewModelScope.launch {
                val s = prefs.settings.value
                val ok =
                    runCatching {
                        recorder.start(
                            activity,
                            s.autoPause && test.isEmpty() && workout.isEmpty(),
                            s.batterySaver,
                            test,
                            workout,
                            brickOf,
                        )
                    }.isSuccess
                failed.value = !ok
                if (ok) onStarted()
            }
        }

        private companion object {
            const val STOP_MS = 5_000L
        }
    }
