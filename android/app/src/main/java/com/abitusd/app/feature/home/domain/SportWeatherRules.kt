package com.abitusd.app.feature.home.domain

/** UV index bands of the WHO (0 to 11 and more). */
enum class UvLevel { Low, Moderate, High, VeryHigh, Extreme }

/** European Air Quality Index bands (EAQI, 0 to 100 and more). */
enum class AirLevel { Good, Fair, Moderate, Poor, VeryPoor, ExtremelyPoor }

@Suppress("MagicNumber")
fun uvLevel(index: Double): UvLevel =
    when {
        index < 3 -> UvLevel.Low
        index < 6 -> UvLevel.Moderate
        index < 8 -> UvLevel.High
        index < 11 -> UvLevel.VeryHigh
        else -> UvLevel.Extreme
    }

@Suppress("MagicNumber")
fun airLevel(aqi: Int): AirLevel =
    when {
        aqi <= 20 -> AirLevel.Good
        aqi <= 40 -> AirLevel.Fair
        aqi <= 60 -> AirLevel.Moderate
        aqi <= 80 -> AirLevel.Poor
        aqi <= 100 -> AirLevel.VeryPoor
        else -> AirLevel.ExtremelyPoor
    }

/**
 * Position of the hour of [currentTime] ("2026-12-07T14:15", local time) in the hourly list
 * ("2026-12-07T14:00", ...). Null when the hour is not in the list.
 */
fun hourIndex(
    hourlyTimes: List<String>,
    currentTime: String,
): Int? {
    val hour = currentTime.take(HOUR_PREFIX_LENGTH)
    return hourlyTimes.indexOfFirst { it.startsWith(hour) }.takeIf { it >= 0 }
}

private const val HOUR_PREFIX_LENGTH = 13
