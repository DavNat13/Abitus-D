package com.abitusd.app.feature.home.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.icon.WeatherIcons
import com.abitusd.app.feature.home.data.SportWeatherNow
import com.abitusd.app.feature.home.domain.airLevel
import com.abitusd.app.feature.home.domain.uvLevel

/** One training reading of the Home weather card: title, value, optional detail and icon. */
internal data class ReadingRow(
    val title: String,
    val value: String,
    val supporting: String?,
    val icon: Int,
)

/** Readings in the order a runner checks them: rain, wind, humidity, UV, air, pressure, clouds. */
@Composable
internal fun readingRows(
    now: SportWeatherNow,
    none: String,
): List<ReadingRow> =
    listOf(
        ReadingRow(
            stringResource(R.string.home_weather_rain),
            now.rainPct?.let { stringResource(R.string.home_weather_percent, it) } ?: none,
            null,
            WeatherIcons.Rain,
        ),
        ReadingRow(
            stringResource(R.string.home_weather_wind),
            now.windMps?.let { stringResource(R.string.home_weather_mps, oneDecimal(it)) } ?: none,
            now.gustsMps?.let { stringResource(R.string.home_weather_gusts, oneDecimal(it)) },
            WeatherIcons.Wind,
        ),
        ReadingRow(
            stringResource(R.string.home_weather_humidity),
            now.humidityPct?.let { stringResource(R.string.home_weather_percent, it) } ?: none,
            null,
            WeatherIcons.Humidity,
        ),
        ReadingRow(
            stringResource(R.string.home_weather_uv),
            now.uv?.let { whole(it) } ?: none,
            now.uv?.let { stringResource(uvLabel(uvLevel(it))) },
            WeatherIcons.Uv,
        ),
        ReadingRow(
            stringResource(R.string.home_weather_air),
            now.aqi?.toString() ?: none,
            now.aqi?.let { stringResource(airLabel(airLevel(it))) },
            WeatherIcons.AirQuality,
        ),
        ReadingRow(
            stringResource(R.string.home_weather_pressure),
            now.pressureHpa?.let { stringResource(R.string.home_weather_hpa, whole(it)) } ?: none,
            null,
            WeatherIcons.Pressure,
        ),
        ReadingRow(
            stringResource(R.string.home_weather_clouds),
            now.cloudPct?.let { stringResource(R.string.home_weather_percent, it) } ?: none,
            null,
            WeatherIcons.Clouds,
        ),
    )
