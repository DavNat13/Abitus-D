package com.abitusd.app.feature.cardio.data

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Looper
import com.abitusd.app.feature.cardio.domain.GeoPoint
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailability
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

/**
 * GPS fixes as a flow (09c). The raw GPS provider comes first, like running apps: the fused
 * provider smooths positions (it cut corners by 3 to 4 m and lost 2.7 % of the distance in the
 * emulator test of 2026-12-01). FusedLocationProvider is the fallback when GPS is off, and
 * LocationManager when Google Play services are missing. Battery saver asks every 5 s.
 * Coordinates never go to logs.
 */
object LocationSource {
    private const val INTERVAL_MS = 1000L
    private const val SAVER_INTERVAL_MS = 5000L

    fun intervalMs(saver: Boolean) = if (saver) SAVER_INTERVAL_MS else INTERVAL_MS

    /** Callers check the location permission before collecting. */
    @SuppressLint("MissingPermission")
    fun fixes(
        context: Context,
        saver: Boolean,
    ): Flow<GeoPoint> =
        callbackFlow {
            val interval = intervalMs(saver)
            val manager = context.getSystemService(LocationManager::class.java)
            val gps = manager.isProviderEnabled(LocationManager.GPS_PROVIDER)
            val hasPlay =
                GoogleApiAvailability.getInstance().isGooglePlayServicesAvailable(context) == ConnectionResult.SUCCESS
            if (!gps && hasPlay) {
                val client = LocationServices.getFusedLocationProviderClient(context)
                val callback =
                    object : LocationCallback() {
                        override fun onLocationResult(result: LocationResult) {
                            result.locations.forEach { trySend(it.toPoint()) }
                        }
                    }
                val request =
                    LocationRequest
                        .Builder(Priority.PRIORITY_HIGH_ACCURACY, interval)
                        .setMinUpdateIntervalMillis(interval)
                        .setWaitForAccurateLocation(false)
                        .build()
                client.requestLocationUpdates(request, callback, Looper.getMainLooper())
                awaitClose { client.removeLocationUpdates(callback) }
            } else {
                val listener = LocationListener { trySend(it.toPoint()) }
                manager.requestLocationUpdates(
                    LocationManager.GPS_PROVIDER,
                    interval,
                    0f,
                    listener,
                    Looper.getMainLooper(),
                )
                awaitClose { manager.removeUpdates(listener) }
            }
        }

    private fun Location.toPoint() =
        GeoPoint(
            timeMs = time,
            lat = latitude,
            lon = longitude,
            altitudeM = if (hasAltitude()) altitude else null,
            accuracyM = if (hasAccuracy()) accuracy else 0f,
        )
}
