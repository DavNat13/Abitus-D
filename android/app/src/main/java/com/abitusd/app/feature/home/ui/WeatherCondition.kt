package com.abitusd.app.feature.home.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.abitusd.app.R

/** Icon and label for one WMO weather code, drawn from the app's own icon set. */
data class WeatherCondition(
    @DrawableRes val icon: Int,
    @StringRes val label: Int,
)

/** Maps the Open-Meteo (WMO) weather code to a condition. Unknown codes fall back to cloudy. */
fun conditionOf(
    code: Int?,
    isDay: Boolean? = true,
): WeatherCondition =
    when (code) {
        0 -> if (isDay == false) clearNight else clear
        1, 2, 3 -> partly
        45, 48 -> fog
        51, 53, 55, 56, 57 -> drizzle
        61, 63, 65, 66, 67 -> rain
        71, 73, 75, 77, 85, 86 -> snow
        80, 81, 82 -> showers
        95, 96, 99 -> storm
        else -> cloudy
    }

private val clear = WeatherCondition(R.drawable.ic_wb_sunny, R.string.weather_cond_clear)
private val clearNight = WeatherCondition(R.drawable.ic_clear_night, R.string.weather_cond_clear)
private val partly = WeatherCondition(R.drawable.ic_partly_cloudy_day, R.string.weather_cond_partly)
private val cloudy = WeatherCondition(R.drawable.ic_cloud, R.string.weather_cond_cloudy)
private val fog = WeatherCondition(R.drawable.ic_foggy, R.string.weather_cond_fog)
private val drizzle = WeatherCondition(R.drawable.ic_water_drop, R.string.weather_cond_drizzle)
private val rain = WeatherCondition(R.drawable.ic_rainy, R.string.weather_cond_rain)
private val snow = WeatherCondition(R.drawable.ic_ac_unit, R.string.weather_cond_snow)
private val showers = WeatherCondition(R.drawable.ic_rainy, R.string.weather_cond_showers)
private val storm = WeatherCondition(R.drawable.ic_thunderstorm, R.string.weather_cond_storm)
