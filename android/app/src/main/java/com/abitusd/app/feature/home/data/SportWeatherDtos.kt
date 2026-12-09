package com.abitusd.app.feature.home.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Forecast response (api.open-meteo.com/v1/forecast) with timezone=auto: times are local. */
@Serializable
internal data class ForecastResponse(
    val current: CurrentBlock? = null,
    val hourly: HourlyBlock? = null,
)

@Serializable
internal data class CurrentBlock(
    val time: String? = null,
    @SerialName("temperature_2m") val temperature: Double? = null,
    @SerialName("apparent_temperature") val feelsLike: Double? = null,
    @SerialName("wind_speed_10m") val wind: Double? = null,
    @SerialName("wind_gusts_10m") val gusts: Double? = null,
    @SerialName("weather_code") val code: Int? = null,
    @SerialName("relative_humidity_2m") val humidity: Double? = null,
    @SerialName("surface_pressure") val pressure: Double? = null,
    @SerialName("cloud_cover") val clouds: Double? = null,
)

@Serializable
internal data class HourlyBlock(
    val time: List<String> = emptyList(),
    @SerialName("precipitation_probability") val rain: List<Int?> = emptyList(),
    @SerialName("uv_index") val uv: List<Double?> = emptyList(),
)

/** Air quality response (air-quality-api.open-meteo.com/v1/air-quality). */
@Serializable
internal data class AirResponse(
    val current: AirBlock? = null,
)

@Serializable
internal data class AirBlock(
    @SerialName("european_aqi") val aqi: Int? = null,
)
