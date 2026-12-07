package com.abitusd.app.feature.cardio.ui.summary

import android.content.Context
import android.location.Geocoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

/** City of a point through the device's geocoder; null when the service is missing or offline. */
object ShareCity {
    suspend fun nameAt(
        context: Context,
        lat: Double,
        lon: Double,
    ): String? =
        withContext(Dispatchers.IO) {
            if (!Geocoder.isPresent()) return@withContext null
            @Suppress("DEPRECATION")
            runCatching {
                Geocoder(context, Locale.getDefault())
                    .getFromLocation(lat, lon, 1)
                    ?.firstOrNull()
                    ?.let { a ->
                        listOfNotNull(a.locality ?: a.subAdminArea, a.adminArea).distinct().joinToString(", ")
                    }?.takeIf { it.isNotBlank() }
            }.getOrNull()
        }
}
