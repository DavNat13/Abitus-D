package com.abitusd.app.feature.cardio.data

import com.abitusd.app.core.database.AbitusDatabase
import com.abitusd.app.core.sync.SyncScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.roundToInt

@Serializable
private data class Current(
    @SerialName("temperature_2m") val temperature: Double? = null,
    @SerialName("relative_humidity_2m") val humidity: Double? = null,
    @SerialName("weather_code") val code: Int? = null,
    @SerialName("wind_speed_10m") val wind: Double? = null,
)

@Serializable
private data class Forecast(
    val elevation: Double? = null,
    val current: Current? = null,
)

/**
 * Weather at the start of a GPS activity from Open-Meteo (free non-commercial API, no key,
 * data CC BY 4.0). One request per activity with the position rounded to 0.01 degrees (about
 * 1 km); Open-Meteo may keep coordinates in its server logs up to 90 days (legal/). Offline or
 * on error nothing happens and the fields stay editable by hand.
 */
@Singleton
class CardioWeather
    @Inject
    constructor(
        private val client: OkHttpClient,
        private val database: AbitusDatabase,
        private val prefs: CardioPrefs,
        private val sync: SyncScheduler,
    ) {
        private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        private val json = Json { ignoreUnknownKeys = true }

        fun fetchOnce(
            sessionId: String,
            lat: Double,
            lon: Double,
        ) {
            if (!prefs.settings.value.weather) return
            scope.launch {
                val forecast = runCatching { request(lat, lon) }.getOrNull() ?: return@launch
                val now = forecast.current ?: return@launch
                val dao = database.sessionDao()
                val session = dao.session(sessionId) ?: return@launch
                if (session.temperatureC != null) return@launch
                dao.upsertSessions(
                    listOf(
                        session.copy(
                            temperatureC = now.temperature?.coerceIn(MIN_C, MAX_C),
                            humidityPct = now.humidity?.roundToInt()?.coerceIn(0, MAX_PCT),
                            altitudeM = forecast.elevation?.roundToInt()?.coerceIn(MIN_ALT, MAX_ALT),
                            windMps = now.wind?.coerceIn(0.0, MAX_WIND),
                            weatherCode = now.code?.takeIf { it in 0..MAX_CODE },
                            updatedAt = System.currentTimeMillis(),
                            dirty = true,
                        ),
                    ),
                )
                sync.requestSync()
            }
        }

        private fun request(
            lat: Double,
            lon: Double,
        ): Forecast? {
            val url =
                String.format(
                    Locale.ROOT,
                    "$ENDPOINT?latitude=%.2f&longitude=%.2f&current=$FIELDS&wind_speed_unit=ms",
                    lat,
                    lon,
                )
            client.newCall(Request.Builder().url(url).build()).execute().use { response ->
                if (!response.isSuccessful) return null
                return json.decodeFromString<Forecast>(response.body.string())
            }
        }

        private companion object {
            const val ENDPOINT = "https://api.open-meteo.com/v1/forecast"
            const val FIELDS = "temperature_2m,relative_humidity_2m,weather_code,wind_speed_10m"
            const val MIN_C = -50.0
            const val MAX_C = 60.0
            const val MAX_PCT = 100
            const val MIN_ALT = -500
            const val MAX_ALT = 9000
            const val MAX_WIND = 100.0
            const val MAX_CODE = 99
        }
    }
