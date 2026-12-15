package com.abitusd.app.feature.cardio.data

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Looper
import android.os.SystemClock
import com.abitusd.app.feature.cardio.domain.GeoPoint
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailability
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

/**
 * A quick position to centre the map while the GPS locks: the last one the phone knows, then the
 * network one. It is never recorded and never counts as distance.
 */
object RoughLocation {
    private const val INTERVAL_MS = 2000L
    private const val FRESH_NS = 5L * 60 * 1_000_000_000

    /** Callers check the location permission before collecting. */
    @SuppressLint("MissingPermission")
    fun fixes(context: Context): Flow<GeoPoint> =
        callbackFlow {
            val manager = context.getSystemService(LocationManager::class.java)
            val now = SystemClock.elapsedRealtimeNanos()
            manager
                .getProviders(true)
                .mapNotNull { manager.getLastKnownLocation(it) }
                .filter { now - it.elapsedRealtimeNanos < FRESH_NS }
                .maxByOrNull { it.elapsedRealtimeNanos }
                ?.let { trySend(it.toRough()) }
            val hasPlay =
                GoogleApiAvailability.getInstance().isGooglePlayServicesAvailable(context) == ConnectionResult.SUCCESS
            if (hasPlay) {
                LocationServices
                    .getFusedLocationProviderClient(context)
                    .lastLocation
                    .addOnSuccessListener { it?.let { last -> trySend(last.toRough()) } }
            }
            val listener = LocationListener { trySend(it.toRough()) }
            if (LocationManager.NETWORK_PROVIDER in manager.allProviders) {
                manager.requestLocationUpdates(
                    LocationManager.NETWORK_PROVIDER,
                    INTERVAL_MS,
                    0f,
                    listener,
                    Looper.getMainLooper(),
                )
            }
            awaitClose { manager.removeUpdates(listener) }
        }

    private fun Location.toRough() =
        GeoPoint(timeMs = time, lat = latitude, lon = longitude, accuracyM = if (hasAccuracy()) accuracy else 0f)
}
