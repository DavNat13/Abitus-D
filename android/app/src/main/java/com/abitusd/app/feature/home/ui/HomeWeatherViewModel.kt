package com.abitusd.app.feature.home.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abitusd.app.feature.cardio.data.CardioPrefs
import com.abitusd.app.feature.cardio.data.CardioService
import com.abitusd.app.feature.home.data.HomeLocation
import com.abitusd.app.feature.home.data.HomePlace
import com.abitusd.app.feature.home.data.HomePlaceLookup
import com.abitusd.app.feature.home.data.SportWeather
import com.abitusd.app.feature.home.data.SportWeatherNow
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.time.LocalTime
import javax.inject.Inject

/** What the Home weather card shows. */
enum class WeatherPanel { Off, NeedsLocation, Loading, Ready, Unavailable }

data class HomeWeatherState(
    val panel: WeatherPanel = WeatherPanel.Loading,
    val now: SportWeatherNow? = null,
    val place: HomePlace? = null,
    val updatedAt: LocalTime? = null,
    val busy: Boolean = false,
)

/**
 * Feeds the Home card. It follows the weather switch of the cardio settings (off hides the card),
 * asks for location only through the card, reads Open-Meteo on each visit to Inicio, when the user
 * taps refresh, and every [REFRESH_MS] while the card is on screen.
 */
@HiltViewModel
class HomeWeatherViewModel
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
        private val prefs: CardioPrefs,
        private val location: HomeLocation,
        private val weather: SportWeather,
        private val places: HomePlaceLookup,
    ) : ViewModel() {
        private val mutable = MutableStateFlow(HomeWeatherState())
        val state: StateFlow<HomeWeatherState> = mutable.asStateFlow()
        private var ticker: Job? = null
        private var placeKey: Pair<Double, Double>? = null

        init {
            viewModelScope.launch {
                prefs.settings.map { it.weather }.distinctUntilChanged().collect { on ->
                    when {
                        !on -> stop(WeatherPanel.Off)

                        !CardioService.hasPermission(
                            context,
                        ) -> stop(WeatherPanel.NeedsLocation)

                        else -> refresh()
                    }
                }
            }
        }

        /** Called after the location dialog; a grant loads the weather at once. */
        fun onPermissionResult(granted: Boolean) {
            if (granted) refresh()
        }

        /** First load, the refresh button, or the periodic timer; keeps the readings on screen meanwhile. */
        fun refresh() {
            mutable.update { if (it.panel == WeatherPanel.Ready) it else it.copy(panel = WeatherPanel.Loading) }
            viewModelScope.launch { load() }
            ticker?.cancel()
            ticker =
                viewModelScope.launch {
                    while (true) {
                        delay(REFRESH_MS)
                        load()
                    }
                }
        }

        private fun stop(panel: WeatherPanel) {
            ticker?.cancel()
            ticker = null
            mutable.update { HomeWeatherState(panel) }
        }

        /** Reads the position and the forecast; the place name is looked up only when the point moves. */
        private suspend fun load() {
            mutable.update { it.copy(busy = true) }
            val pos = withTimeoutOrNull(LOCATION_TIMEOUT_MS) { location.position() }
            val now = pos?.let { (lat, lon) -> weather.now(lat, lon) }
            if (pos == null || now == null) {
                mutable.update { HomeWeatherState(WeatherPanel.Unavailable, place = it.place) }
                return
            }
            val rounded = pos.first.round() to pos.second.round()
            val place =
                if (placeKey == rounded) {
                    mutable.value.place
                } else {
                    placeKey = rounded
                    places.at(pos.first, pos.second)
                }
            mutable.value = HomeWeatherState(WeatherPanel.Ready, now, place, LocalTime.now().withNano(0))
        }

        private fun Double.round(): Double = kotlin.math.round(this * PLACE_STEP) / PLACE_STEP

        private companion object {
            const val REFRESH_MS = 15 * 60 * 1000L
            const val LOCATION_TIMEOUT_MS = 15_000L
            const val PLACE_STEP = 100.0
        }
    }
