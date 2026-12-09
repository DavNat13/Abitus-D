package com.abitusd.app.feature.home.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abitusd.app.feature.cardio.data.CardioService
import com.abitusd.app.feature.home.data.HomeLocation
import com.abitusd.app.feature.home.data.HomePlace
import com.abitusd.app.feature.home.data.HomePlaceLookup
import com.abitusd.app.feature.home.data.SportWeather
import com.abitusd.app.feature.home.data.SportWeatherNow
import com.abitusd.app.feature.home.data.WeatherDetail
import com.abitusd.app.feature.home.data.WeatherForecastClient
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.time.LocalTime
import javax.inject.Inject
import kotlin.coroutines.coroutineContext

/** What the weather detail screen shows. */
enum class WeatherDetailPanel { Loading, NeedsLocation, Ready, Unavailable }

data class WeatherDetailState(
    val panel: WeatherDetailPanel = WeatherDetailPanel.Loading,
    val now: SportWeatherNow? = null,
    val detail: WeatherDetail? = null,
    val place: HomePlace? = null,
    val updatedAt: LocalTime? = null,
    val busy: Boolean = false,
)

/** Loads the current conditions and the outlook for the detail screen, refreshing every [REFRESH_MS] while open. */
@HiltViewModel
class WeatherDetailViewModel
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
        private val location: HomeLocation,
        private val weather: SportWeather,
        private val forecast: WeatherForecastClient,
        private val places: HomePlaceLookup,
    ) : ViewModel() {
        private val mutable = MutableStateFlow(WeatherDetailState())
        val state: StateFlow<WeatherDetailState> = mutable.asStateFlow()

        init {
            refresh()
            viewModelScope.launch {
                while (coroutineContext.isActive) {
                    delay(REFRESH_MS)
                    if (mutable.value.panel == WeatherDetailPanel.Ready) load()
                }
            }
        }

        /** Called after the location dialog; a grant loads the weather at once. */
        fun onPermissionResult(granted: Boolean) {
            if (granted) refresh()
        }

        /** Refresh button and first load; keeps the readings on screen while it reads again. */
        fun refresh() {
            mutable.update { if (it.panel == WeatherDetailPanel.Ready) it else it.copy(panel = WeatherDetailPanel.Loading) }
            viewModelScope.launch { load() }
        }

        private suspend fun load() {
            if (!CardioService.hasPermission(context)) {
                mutable.value = WeatherDetailState(WeatherDetailPanel.NeedsLocation)
                return
            }
            mutable.update { it.copy(busy = true) }
            val pos = withTimeoutOrNull(LOCATION_TIMEOUT_MS) { location.position() }
            if (pos == null) {
                mutable.value = WeatherDetailState(WeatherDetailPanel.Unavailable)
                return
            }
            val (lat, lon) = pos
            val now = weather.now(lat, lon)
            val detail = forecast.load(lat, lon)
            if (now == null || detail == null) {
                mutable.value = WeatherDetailState(WeatherDetailPanel.Unavailable)
                return
            }
            val place = places.at(lat, lon)
            mutable.value = WeatherDetailState(WeatherDetailPanel.Ready, now, detail, place, LocalTime.now().withNano(0))
        }

        private companion object {
            const val REFRESH_MS = 15 * 60 * 1000L
            const val LOCATION_TIMEOUT_MS = 15_000L
        }
    }
