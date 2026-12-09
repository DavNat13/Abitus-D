package com.abitusd.app.feature.home.data

import android.content.Context
import android.location.Address
import android.location.Geocoder
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

/** Where the weather is read: commune (comuna), city and region, when the device knows them. */
data class HomePlace(
    val comuna: String?,
    val ciudad: String?,
    val region: String?,
) {
    /** "Comuna, Ciudad, Región" without repeated or empty parts; null when nothing is known. */
    fun label(): String? =
        listOfNotNull(comuna, ciudad, region)
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .joinToString(", ")
            .takeIf { it.isNotEmpty() }
}

/**
 * Reverse geocoding with the device service (free, no key). Returns null when the service is
 * missing, offline or has no address for the point; the weather still shows without a name.
 */
@Singleton
class HomePlaceLookup
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
        private val client: OkHttpClient,
    ) {
        /** Device geocoder first; OpenStreetMap when the device has none or returns nothing. */
        suspend fun at(
            lat: Double,
            lon: Double,
        ): HomePlace? =
            withContext(Dispatchers.IO) {
                deviceName(lat, lon)
                    ?: runCatching { NominatimPlace.fetch(client, lat, lon, Locale.getDefault().language) }.getOrNull()
            }

        private fun deviceName(
            lat: Double,
            lon: Double,
        ): HomePlace? {
            if (!Geocoder.isPresent()) return null
            @Suppress("DEPRECATION")
            return runCatching {
                Geocoder(context, Locale.getDefault()).getFromLocation(lat, lon, 1)?.firstOrNull()?.toPlace()
            }.getOrNull()
        }

        private fun Address.toPlace(): HomePlace? =
            HomePlace(
                comuna = subLocality ?: subAdminArea,
                ciudad = locality ?: subAdminArea,
                region = adminArea,
            ).takeIf { it.label() != null }
    }
