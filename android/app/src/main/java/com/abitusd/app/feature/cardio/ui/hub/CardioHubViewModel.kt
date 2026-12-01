package com.abitusd.app.feature.cardio.ui.hub

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abitusd.app.core.database.AbitusDatabase
import com.abitusd.app.core.database.cardio.ActiveCardioEntity
import com.abitusd.app.core.database.cardio.CardioHistoryRow
import com.abitusd.app.feature.cardio.data.CardioPrefs
import com.abitusd.app.feature.cardio.data.CardioRecorder
import com.abitusd.app.feature.cardio.data.CardioSettings
import com.abitusd.app.feature.cardio.domain.CardioActivity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CardioHubState(
    val active: ActiveCardioEntity? = null,
    val settings: CardioSettings = CardioSettings(),
    val history: List<CardioHistoryRow> = emptyList(),
)

@HiltViewModel
class CardioHubViewModel
    @Inject
    constructor(
        database: AbitusDatabase,
        private val prefs: CardioPrefs,
        private val recorder: CardioRecorder,
    ) : ViewModel() {
        private val dao = database.cardioDao()
        val state =
            combine(dao.activeFlow(), prefs.settings, dao.history()) { a, s, h -> CardioHubState(a, s, h) }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MS), CardioHubState())

        private val failed = MutableStateFlow(false)

        /** True when the catalog on the device lacks the exercise of the activity. */
        val startFailed = failed.asStateFlow()

        fun setSettings(value: CardioSettings) = prefs.set(value)

        /** Starts the GPS activity; [onStarted] opens the live screen. */
        fun start(
            activity: CardioActivity,
            onStarted: () -> Unit,
        ) {
            viewModelScope.launch {
                val s = prefs.settings.value
                val ok = runCatching { recorder.start(activity, s.autoPause, s.batterySaver) }.isSuccess
                failed.value = !ok
                if (ok) onStarted()
            }
        }

        private companion object {
            const val STOP_MS = 5_000L
        }
    }
