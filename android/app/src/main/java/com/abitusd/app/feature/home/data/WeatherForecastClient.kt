package com.abitusd.app.feature.home.data

import com.abitusd.app.feature.home.domain.hourIndex
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Open-Meteo hourly and 7-day outlook for the weather detail screen (same free, keyless API as the
 * Home card). Returns null when offline or when the request fails.
 */
@Singleton
class WeatherForecastClient
    @Inject
    constructor(
        private val client: OkHttpClient,
    ) {
        private val json = Json { ignoreUnknownKeys = true }

        suspend fun load(
            lat: Double,
            lon: Double,
        ): WeatherDetail? =
            withContext(Dispatchers.IO) {
                val response = runCatching { fetch(url(lat, lon)) }.getOrNull() ?: return@withContext null
                val current = response.current
                val hourly = response.hourly
                val daily = response.daily
                val from = current?.time?.let { hourIndex(hourly?.time.orEmpty(), it) } ?: 0
                val hours =
                    hourly?.time.orEmpty().indices.drop(from).take(HOURS).map { i ->
                        ForecastHour(
                            time = hourly!!.time[i],
                            tempC = hourly.temperature.getOrNull(i),
                            rainPct = hourly.rain.getOrNull(i)?.coerceIn(0, 100),
                            windMps = hourly.wind.getOrNull(i),
                            code = hourly.code.getOrNull(i),
                        )
                    }
                val days =
                    daily?.time.orEmpty().indices.map { i ->
                        ForecastDay(
                            date = daily!!.time[i],
                            code = daily.code.getOrNull(i),
                            minC = daily.min.getOrNull(i),
                            maxC = daily.max.getOrNull(i),
                            rainPct = daily.rain.getOrNull(i)?.coerceIn(0, 100),
                            uv = daily.uv.getOrNull(i),
                            windMps = daily.wind.getOrNull(i),
                            sunrise = daily.sunrise.getOrNull(i),
                            sunset = daily.sunset.getOrNull(i),
                        )
                    }
                WeatherDetail(
                    code = current?.code,
                    isDay = current?.isDay?.let { it == 1 },
                    windDirDeg = current?.windDir,
                    precipMm = current?.precipitation,
                    hours = hours,
                    days = days,
                )
            }

        private fun fetch(url: String): DetailResponse =
            client.newCall(Request.Builder().url(url).build()).execute().use { response ->
                check(response.isSuccessful) { "forecast request failed" }
                json.decodeFromString<DetailResponse>(response.body.string())
            }

        private fun url(
            lat: Double,
            lon: Double,
        ) = String.format(
            Locale.ROOT,
            "$BASE?latitude=%.2f&longitude=%.2f&current=$CURRENT&hourly=$HOURLY&daily=$DAILY" +
                "&timezone=auto&forecast_days=$DAYS&wind_speed_unit=ms",
            lat,
            lon,
        )

        private companion object {
            const val BASE = "https://api.open-meteo.com/v1/forecast"
            const val CURRENT = "weather_code,is_day,wind_direction_10m,precipitation"
            const val HOURLY = "temperature_2m,precipitation_probability,weather_code,wind_speed_10m"
            const val DAILY =
                "weather_code,temperature_2m_max,temperature_2m_min,precipitation_probability_max," +
                    "uv_index_max,wind_speed_10m_max,sunrise,sunset"
            const val DAYS = 7
            const val HOURS = 24
        }
    }

@Serializable
internal data class DetailResponse(
    val current: DetailCurrent? = null,
    val hourly: DetailHourly? = null,
    val daily: DetailDaily? = null,
)

@Serializable
internal data class DetailCurrent(
    val time: String? = null,
    @SerialName("weather_code") val code: Int? = null,
    @SerialName("is_day") val isDay: Int? = null,
    @SerialName("wind_direction_10m") val windDir: Double? = null,
    val precipitation: Double? = null,
)

@Serializable
internal data class DetailHourly(
    val time: List<String> = emptyList(),
    @SerialName("temperature_2m") val temperature: List<Double?> = emptyList(),
    @SerialName("precipitation_probability") val rain: List<Int?> = emptyList(),
    @SerialName("weather_code") val code: List<Int?> = emptyList(),
    @SerialName("wind_speed_10m") val wind: List<Double?> = emptyList(),
)

@Serializable
internal data class DetailDaily(
    val time: List<String> = emptyList(),
    @SerialName("weather_code") val code: List<Int?> = emptyList(),
    @SerialName("temperature_2m_max") val max: List<Double?> = emptyList(),
    @SerialName("temperature_2m_min") val min: List<Double?> = emptyList(),
    @SerialName("precipitation_probability_max") val rain: List<Int?> = emptyList(),
    @SerialName("uv_index_max") val uv: List<Double?> = emptyList(),
    @SerialName("wind_speed_10m_max") val wind: List<Double?> = emptyList(),
    val sunrise: List<String?> = emptyList(),
    val sunset: List<String?> = emptyList(),
)
