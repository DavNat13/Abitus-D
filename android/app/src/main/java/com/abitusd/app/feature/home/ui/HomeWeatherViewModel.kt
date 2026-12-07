package com.abitusd.app.feature.home.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abitusd.app.feature.cardio.data.CardioPrefs
import com.abitusd.app.feature.cardio.data.CardioService
import com.abitusd.app.feature.home.data.HomeLocation
import com.abitusd.app.feature.home.data.SportWeather
import com.abitusd.app.feature.home.data.SportWeatherNow
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** What the Home weather card shows. */
enum class WeatherPanel { Off, NeedsLocation, Loading, Ready, Unavailable }

data class HomeWeatherState(
    val panel: WeatherPanel = WeatherPanel.Loading,
    val now: SportWeatherNow? = null,
)

/**
 * Feeds the Home card. It follows the weather switch of the cardio settings (off hides the card),
 * asks for location only through the card, and reads Open-Meteo once per visit to Inicio.
 */
@HiltViewModel
class HomeWeatherViewModel
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
        private val prefs: CardioPrefs,
        private val location: HomeLocation,
        private val weather: SportWeather,
    ) : ViewModel() {
        private val mutable = MutableStateFlow(HomeWeatherState())
        val state: StateFlow<HomeWeatherState> = mutable.asStateFlow()

        init {
            viewModelScope.launch {
                prefs.settings.map { it.weather }.distinctUntilChanged().collect { on ->
                    when {
                        !on -> mutable.update { HomeWeatherState(WeatherPanel.Off) }

                        !CardioService.hasPermission(
                            context,
                        ) -> mutable.update { HomeWeatherState(WeatherPanel.NeedsLocation) }

                        else -> refresh()
                    }
                }
            }
        }

        /** Called after the location dialog; a grant loads the weather at once. */
        fun onPermissionResult(granted: Boolean) {
            if (granted) refresh()
        }

        fun refresh() {
            viewModelScope.launch {
                mutable.update { HomeWeatherState(WeatherPanel.Loading) }
                val now = location.position()?.let { (lat, lon) -> weather.now(lat, lon) }
                mutable.value =
                    if (now == null) {
                        HomeWeatherState(WeatherPanel.Unavailable)
                    } else {
                        HomeWeatherState(WeatherPanel.Ready, now)
                    }
            }
        }
    }
