package com.abitusd.app.feature.home.data

import android.annotation.SuppressLint
import android.content.Context
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

/** One approximate position for the Home weather; callers check the permission first. */
@Singleton
class HomeLocation
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
    ) {
        /** A fresh fix when possible, else the last known one; null when neither is available. */
        @SuppressLint("MissingPermission")
        suspend fun position(): Pair<Double, Double>? {
            val client = LocationServices.getFusedLocationProviderClient(context)
            val fresh =
                suspendCancellableCoroutine { cont ->
                    val source = CancellationTokenSource()
                    cont.invokeOnCancellation { source.cancel() }
                    client
                        .getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, source.token)
                        .addOnSuccessListener { cont.resume(it?.let { l -> l.latitude to l.longitude }) }
                        .addOnFailureListener { cont.resume(null) }
                }
            if (fresh != null) return fresh
            return suspendCancellableCoroutine { cont ->
                client.lastLocation
                    .addOnSuccessListener { cont.resume(it?.let { l -> l.latitude to l.longitude }) }
                    .addOnFailureListener { cont.resume(null) }
            }
        }
    }
