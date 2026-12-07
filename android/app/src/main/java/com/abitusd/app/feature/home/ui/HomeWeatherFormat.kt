package com.abitusd.app.feature.home.ui

import androidx.annotation.StringRes
import com.abitusd.app.R
import com.abitusd.app.feature.home.domain.AirLevel
import com.abitusd.app.feature.home.domain.UvLevel
import java.util.Locale

@StringRes
fun uvLabel(level: UvLevel): Int =
    when (level) {
        UvLevel.Low -> R.string.home_weather_uv_low
        UvLevel.Moderate -> R.string.home_weather_uv_moderate
        UvLevel.High -> R.string.home_weather_uv_high
        UvLevel.VeryHigh -> R.string.home_weather_uv_very_high
        UvLevel.Extreme -> R.string.home_weather_uv_extreme
    }

@StringRes
fun airLabel(level: AirLevel): Int =
    when (level) {
        AirLevel.Good -> R.string.home_weather_air_good
        AirLevel.Fair -> R.string.home_weather_air_fair
        AirLevel.Moderate -> R.string.home_weather_air_moderate
        AirLevel.Poor -> R.string.home_weather_air_poor
        AirLevel.VeryPoor -> R.string.home_weather_air_very_poor
        AirLevel.ExtremelyPoor -> R.string.home_weather_air_extremely_poor
    }

/** Whole number in the device locale, e.g. "12". */
fun whole(value: Double): String = String.format(Locale.getDefault(), "%.0f", value)

/** One decimal in the device locale, e.g. "3,4" in Spanish. */
fun oneDecimal(value: Double): String = String.format(Locale.getDefault(), "%.1f", value)
