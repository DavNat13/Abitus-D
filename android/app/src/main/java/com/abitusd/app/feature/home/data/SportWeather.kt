package com.abitusd.app.feature.home.data

import com.abitusd.app.feature.home.domain.hourIndex
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.roundToInt

/** Conditions for training right now (SI units; UV and air quality may be missing). */
data class SportWeatherNow(
    val tempC: Double?,
    val feelsC: Double?,
    val rainPct: Int?,
    val windMps: Double?,
    val gustsMps: Double?,
    val uv: Double?,
    val aqi: Int?,
    val humidityPct: Int? = null,
    val pressureHpa: Double? = null,
    val cloudPct: Int? = null,
    val observedAt: String? = null,
)

/**
 * Open-Meteo for the Home card (free non-commercial API, no key, CC BY 4.0). The position is
 * rounded to 0.01 degrees, as in CardioWeather. Returns null offline or when the forecast fails;
 * the air quality request is optional.
 */
@Singleton
class SportWeather
    @Inject
    constructor(
        private val client: OkHttpClient,
    ) {
        private val json = Json { ignoreUnknownKeys = true }

        suspend fun now(
            lat: Double,
            lon: Double,
        ): SportWeatherNow? =
            withContext(Dispatchers.IO) {
                val forecast = runCatching { get<ForecastResponse>(forecastUrl(lat, lon)) }.getOrNull()
                val current = forecast?.current ?: return@withContext null
                val hourly = forecast.hourly
                val hour = current.time?.let { hourIndex(hourly?.time.orEmpty(), it) }
                val aqi = runCatching { get<AirResponse>(airUrl(lat, lon)) }.getOrNull()?.current?.aqi
                SportWeatherNow(
                    tempC = current.temperature?.coerceIn(MIN_C, MAX_C),
                    feelsC = current.feelsLike?.coerceIn(MIN_C, MAX_C),
                    rainPct = hour?.let { hourly?.rain?.getOrNull(it) }?.coerceIn(0, MAX_PCT),
                    windMps = current.wind?.coerceIn(0.0, MAX_WIND),
                    gustsMps = current.gusts?.coerceIn(0.0, MAX_WIND),
                    uv = hour?.let { hourly?.uv?.getOrNull(it) }?.coerceIn(0.0, MAX_UV),
                    aqi = aqi?.coerceIn(0, MAX_AQI),
                    humidityPct = current.humidity?.toInt()?.coerceIn(0, MAX_PCT),
                    pressureHpa = current.pressure?.coerceIn(MIN_HPA, MAX_HPA),
                    cloudPct = current.clouds?.toInt()?.coerceIn(0, MAX_PCT),
                    observedAt = current.time,
                )
            }

        private inline fun <reified T> get(url: String): T =
            client.newCall(Request.Builder().url(url).build()).execute().use { response ->
                check(response.isSuccessful) { "weather request failed" }
                json.decodeFromString<T>(response.body.string())
            }

        private fun forecastUrl(
            lat: Double,
            lon: Double,
        ) = String.format(
            Locale.ROOT,
            "$FORECAST?latitude=%.2f&longitude=%.2f&current=$CURRENT_FIELDS&hourly=$HOURLY_FIELDS" +
                "&timezone=auto&forecast_days=1&wind_speed_unit=ms",
            lat,
            lon,
        )

        private fun airUrl(
            lat: Double,
            lon: Double,
        ) = String.format(Locale.ROOT, "$AIR?latitude=%.2f&longitude=%.2f&current=european_aqi&timezone=auto", lat, lon)

        private companion object {
            const val FORECAST = "https://api.open-meteo.com/v1/forecast"
            const val AIR = "https://air-quality-api.open-meteo.com/v1/air-quality"
            const val CURRENT_FIELDS =
                "temperature_2m,apparent_temperature,wind_speed_10m,wind_gusts_10m,weather_code," +
                    "relative_humidity_2m,surface_pressure,cloud_cover"
            const val MIN_HPA = 800.0
            const val MAX_HPA = 1100.0
            const val HOURLY_FIELDS = "precipitation_probability,uv_index"
            const val MIN_C = -50.0
            const val MAX_C = 60.0
            const val MAX_PCT = 100
            const val MAX_WIND = 100.0
            const val MAX_UV = 20.0
            const val MAX_AQI = 500
        }
    }
