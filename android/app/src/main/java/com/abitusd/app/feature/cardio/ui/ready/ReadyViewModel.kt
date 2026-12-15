package com.abitusd.app.feature.cardio.ui.ready

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abitusd.app.feature.cardio.data.CardioPrefs
import com.abitusd.app.feature.cardio.data.CardioRecorder
import com.abitusd.app.feature.cardio.data.CardioService
import com.abitusd.app.feature.cardio.data.LocationSource
import com.abitusd.app.feature.cardio.data.RoughLocation
import com.abitusd.app.feature.cardio.domain.CardioActivity
import com.abitusd.app.feature.cardio.domain.GeoPoint
import com.abitusd.app.feature.cardio.ui.home.StartRequest
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Before starting: shows where the runner is (read only while the screen is visible, stored
 * nowhere) and starts the recording when asked.
 */
@HiltViewModel
class ReadyViewModel
    @Inject
    constructor(
        @param:ApplicationContext private val context: Context,
        private val recorder: CardioRecorder,
        private val prefs: CardioPrefs,
    ) : ViewModel() {
        val settings = prefs.settings
        val allowed: Boolean get() = CardioService.hasPermission(context)

        val fix =
            position()
                .catch { }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(), null as GeoPoint?)

        /** Only for the map while the GPS is still searching. */
        val rough =
            (if (allowed) RoughLocation.fixes(context) else emptyFlow())
                .catch { }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(), null as GeoPoint?)

        private val mutableFailed = MutableStateFlow(false)
        val failed = mutableFailed.asStateFlow()

        private var starting = false

        fun pickMap(
            activity: CardioActivity,
            style: String,
        ) = prefs.set(prefs.settings.value.let { it.copy(activityMaps = it.activityMaps + (activity.key to style)) })

        fun start(
            request: StartRequest,
            onStarted: () -> Unit,
        ) {
            if (starting) return
            starting = true
            viewModelScope.launch {
                val s = prefs.settings.value
                val guided = request.test.isNotEmpty() || request.workout.isNotEmpty()
                val ok =
                    runCatching {
                        recorder.start(
                            CardioActivity.of(request.activity),
                            s.autoPause && !guided,
                            s.batterySaver,
                            request.test,
                            request.workout,
                            request.brickOf,
                        )
                    }.isSuccess
                starting = false
                mutableFailed.value = !ok
                if (ok) onStarted()
            }
        }

        private fun position(): Flow<GeoPoint> = if (allowed) LocationSource.fixes(context, false) else emptyFlow()
    }
