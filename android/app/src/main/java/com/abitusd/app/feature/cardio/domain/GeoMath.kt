package com.abitusd.app.feature.cardio.domain

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * One GPS fix in the domain. Time is epoch milliseconds. [paused] is a manual pause and
 * [autoPaused] the automatic one; neither adds distance (see DistanceAccumulator).
 */
data class GeoPoint(
    val timeMs: Long,
    val lat: Double,
    val lon: Double,
    val altitudeM: Double? = null,
    val accuracyM: Float = 0f,
    val paused: Boolean = false,
    val autoPaused: Boolean = false,
)

/** Distances on the mean Earth sphere. Haversine stays within 0.5 % of Vincenty at running scale. */
object GeoMath {
    const val EARTH_RADIUS_M = 6_371_008.8

    fun distanceM(
        lat1: Double,
        lon1: Double,
        lat2: Double,
        lon2: Double,
    ): Double {
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a =
            sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2) * sin(dLon / 2)
        return 2 * EARTH_RADIUS_M * atan2(sqrt(a), sqrt(1 - a))
    }

    fun distanceM(
        a: GeoPoint,
        b: GeoPoint,
    ): Double = distanceM(a.lat, a.lon, b.lat, b.lon)

    /** Local planar projection in meters around a reference latitude (for simplification). */
    fun projectX(
        lon: Double,
        refLat: Double,
    ): Double = Math.toRadians(lon) * EARTH_RADIUS_M * cos(Math.toRadians(refLat))

    fun projectY(lat: Double): Double = Math.toRadians(lat) * EARTH_RADIUS_M
}
