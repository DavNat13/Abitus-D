package com.abitusd.app.feature.home.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.SectionCard
import com.abitusd.app.core.designsystem.component.StatTile
import com.abitusd.app.core.designsystem.icon.WeatherIcons
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.home.data.SportWeatherNow
import com.abitusd.app.feature.home.domain.airLevel
import com.abitusd.app.feature.home.domain.uvLevel

@Composable
internal fun WeatherReadings(now: SportWeatherNow) {
    SectionCard(stringResource(R.string.home_weather_title), icon = WeatherIcons.Temperature) {
        TemperatureRow(now)
        RainWindRow(now)
        UvAirRow(now)
        Text(
            stringResource(R.string.home_weather_credit),
            style = AppTheme.typography.caption,
            color = AppTheme.colors.textSecondary,
        )
    }
}

@Composable
private fun TemperatureRow(now: SportWeatherNow) {
    val none = stringResource(R.string.home_weather_no_value)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
        StatTile(
            stringResource(R.string.home_weather_temp),
            now.tempC?.let { stringResource(R.string.home_weather_celsius, whole(it)) } ?: none,
            Modifier.weight(1f),
            icon = WeatherIcons.Temperature,
        )
        StatTile(
            stringResource(R.string.home_weather_feels),
            now.feelsC?.let { stringResource(R.string.home_weather_celsius, whole(it)) } ?: none,
            Modifier.weight(1f),
        )
    }
}

@Composable
private fun RainWindRow(now: SportWeatherNow) {
    val none = stringResource(R.string.home_weather_no_value)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
        StatTile(
            stringResource(R.string.home_weather_rain),
            now.rainPct?.let { stringResource(R.string.home_weather_percent, it) } ?: none,
            Modifier.weight(1f),
            icon = WeatherIcons.Rain,
        )
        StatTile(
            stringResource(R.string.home_weather_wind),
            now.windMps?.let { stringResource(R.string.home_weather_mps, oneDecimal(it)) } ?: none,
            Modifier.weight(1f),
            change = now.gustsMps?.let { stringResource(R.string.home_weather_gusts, oneDecimal(it)) },
            icon = WeatherIcons.Wind,
        )
    }
}

@Composable
private fun UvAirRow(now: SportWeatherNow) {
    val none = stringResource(R.string.home_weather_no_value)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
        StatTile(
            stringResource(R.string.home_weather_uv),
            now.uv?.let { whole(it) } ?: none,
            Modifier.weight(1f),
            change = now.uv?.let { stringResource(uvLabel(uvLevel(it))) },
            icon = WeatherIcons.Uv,
        )
        StatTile(
            stringResource(R.string.home_weather_air),
            now.aqi?.toString() ?: none,
            Modifier.weight(1f),
            change = now.aqi?.let { stringResource(airLabel(airLevel(it))) },
            icon = WeatherIcons.AirQuality,
        )
    }
}
