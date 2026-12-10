package com.abitusd.app.feature.cardio.ui.summary

import android.content.Context
import android.graphics.Bitmap
import android.graphics.PointF
import kotlinx.coroutines.suspendCancellableCoroutine
import org.maplibre.android.MapLibre
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.geometry.LatLngBounds
import org.maplibre.android.snapshotter.MapSnapshot
import org.maplibre.android.snapshotter.MapSnapshotter
import kotlin.coroutines.resume

/** A map picture of the route, with the function that places a coordinate on it. */
class ShareBasemap(
    val bitmap: Bitmap,
    private val snapshot: MapSnapshot,
) {
    /** Pixel of [point] (lat, lon) on the bitmap, which is [width] pixels wide. */
    fun pixel(point: Pair<Double, Double>): PointF = snapshot.pixelForLatLng(LatLng(point.first, point.second))
}

/**
 * Draws the map of the route with MapLibre's snapshotter (OpenFreeMap tiles, fetched once per
 * export). Returns null when the map cannot be drawn, so the card keeps a plain background.
 */
suspend fun captureBasemap(
    context: Context,
    route: List<Pair<Double, Double>>,
    format: ShareFormat,
    style: String,
    scale: Float,
): ShareBasemap? {
    if (route.size < 2) return null
    MapLibre.getInstance(context)
    val bounds =
        LatLngBounds
            .Builder()
            .includes(route.map { LatLng(it.first, it.second) })
            .build()
    val options =
        MapSnapshotter
            .Options((format.width * scale).toInt(), (format.height * scale).toInt())
            .withStyle(style)
            .withRegion(bounds)
            .withPadding(
                (PAD_SIDE * scale).toInt(),
                ((PAD_TOP + format.safeTop) * scale).toInt(),
                (PAD_SIDE * scale).toInt(),
                ((PAD_BOTTOM + format.safeBottom) * scale).toInt(),
            ).withLogo(false)
            .withAttribution(false)
    return suspendCancellableCoroutine { cont ->
        val snapshotter = MapSnapshotter(context, options)
        snapshotter.start(
            { snap ->
                if (cont.isActive) cont.resume(ShareBasemap(snap.bitmap, snap))
            },
            { _ -> if (cont.isActive) cont.resume(null) },
        )
        cont.invokeOnCancellation { snapshotter.cancel() }
    }
}

/** Map margins in base pixels: room for the title block on top and the figures below. */
private const val PAD_SIDE = 120f
private const val PAD_TOP = 250f
private const val PAD_BOTTOM = 470f
