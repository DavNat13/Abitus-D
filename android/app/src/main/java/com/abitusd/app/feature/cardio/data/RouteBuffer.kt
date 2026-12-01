package com.abitusd.app.feature.cardio.data

import com.abitusd.app.feature.cardio.domain.GeoPoint

/** Accepted fixes of the activity in progress, shared between the service and the screen. */
class RouteBuffer {
    private val points = ArrayList<GeoPoint>()

    fun snapshot(): List<GeoPoint> = synchronized(points) { points.toList() }

    fun add(p: GeoPoint) = synchronized(points) { points.add(p) }

    fun reset(list: List<GeoPoint>) =
        synchronized(points) {
            points.clear()
            points.addAll(list)
        }
}
