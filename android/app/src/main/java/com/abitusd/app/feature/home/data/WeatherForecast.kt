package com.abitusd.app.feature.home.data

/** One upcoming hour (local time, as Open-Meteo returns it: yyyy-MM-ddTHH:mm). */
data class ForecastHour(
    val time: String,
    val tempC: Double?,
    val rainPct: Int?,
    val windMps: Double?,
    val code: Int?,
)

/** One day of the 7-day outlook. */
data class ForecastDay(
    val date: String,
    val code: Int?,
    val minC: Double?,
    val maxC: Double?,
    val rainPct: Int?,
    val uv: Double?,
    val windMps: Double?,
    val sunrise: String?,
    val sunset: String?,
)

/** Current conditions that the card does not show, plus the hourly and daily outlook. */
data class WeatherDetail(
    val code: Int?,
    val isDay: Boolean?,
    val windDirDeg: Double?,
    val precipMm: Double?,
    val hours: List<ForecastHour>,
    val days: List<ForecastDay>,
)
