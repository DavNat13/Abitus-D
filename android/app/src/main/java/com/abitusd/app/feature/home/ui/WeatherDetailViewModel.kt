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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject

/** What the weather detail screen shows. */
enum class WeatherDetailPanel { Loading, NeedsLocation, Ready, Unavailable }

data class WeatherDetailState(
    val panel: WeatherDetailPanel = WeatherDetailPanel.Loading,
    val now: SportWeatherNow? = null,
    val detail: WeatherDetail? = null,
    val place: HomePlace? = null,
)

/** Loads the current conditions and the outlook for the detail screen, once per visit. */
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
            load()
        }

        /** Called after the location dialog; a grant loads the weather at once. */
        fun onPermissionResult(granted: Boolean) {
            if (granted) load()
        }

        fun load() {
            viewModelScope.launch {
                if (!CardioService.hasPermission(context)) {
                    mutable.value = WeatherDetailState(WeatherDetailPanel.NeedsLocation)
                    return@launch
                }
                mutable.update { it.copy(panel = WeatherDetailPanel.Loading) }
                val pos = withTimeoutOrNull(LOCATION_TIMEOUT_MS) { location.position() }
                if (pos == null) {
                    mutable.value = WeatherDetailState(WeatherDetailPanel.Unavailable)
                    return@launch
                }
                val (lat, lon) = pos
                val now = weather.now(lat, lon)
                val detail = forecast.load(lat, lon)
                if (now == null || detail == null) {
                    mutable.value = WeatherDetailState(WeatherDetailPanel.Unavailable)
                    return@launch
                }
                val place = places.at(lat, lon)
                mutable.value = WeatherDetailState(WeatherDetailPanel.Ready, now, detail, place)
            }
        }

        private companion object {
            const val LOCATION_TIMEOUT_MS = 15_000L
        }
    }
