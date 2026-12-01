package com.abitusd.app.feature.cardio.domain

import kotlin.math.hypot

/**
 * Douglas-Peucker simplification (Douglas and Peucker, 1973) on a local planar projection.
 * Every removed point lies within [toleranceM] of the kept route. Iterative to avoid deep
 * recursion on long activities.
 */
object RouteSimplifier {
    const val DEFAULT_TOLERANCE_M = 5.0
    private const val MIN_POINTS = 3

    fun simplify(
        points: List<GeoPoint>,
        toleranceM: Double = DEFAULT_TOLERANCE_M,
    ): List<GeoPoint> {
        if (points.size < MIN_POINTS) return points
        val refLat = points.first().lat
        val xs = DoubleArray(points.size) { GeoMath.projectX(points[it].lon, refLat) }
        val ys = DoubleArray(points.size) { GeoMath.projectY(points[it].lat) }
        val keep = BooleanArray(points.size)
        keep[0] = true
        keep[points.lastIndex] = true
        val stack = ArrayDeque<Pair<Int, Int>>()
        stack.addLast(0 to points.lastIndex)
        while (stack.isNotEmpty()) {
            val (first, last) = stack.removeLast()
            var maxDistance = 0.0
            var index = -1
            for (i in first + 1 until last) {
                val d = segmentDistance(xs[i], ys[i], xs[first], ys[first], xs[last], ys[last])
                if (d > maxDistance) {
                    maxDistance = d
                    index = i
                }
            }
            if (index >= 0 && maxDistance > toleranceM) {
                keep[index] = true
                stack.addLast(first to index)
                stack.addLast(index to last)
            }
        }
        return points.filterIndexed { i, _ -> keep[i] }
    }

    /** Distance from (px, py) to the segment a-b, in the same planar units. */
    fun segmentDistance(
        px: Double,
        py: Double,
        ax: Double,
        ay: Double,
        bx: Double,
        by: Double,
    ): Double {
        val dx = bx - ax
        val dy = by - ay
        val lengthSq = dx * dx + dy * dy
        if (lengthSq == 0.0) return hypot(px - ax, py - ay)
        val t = (((px - ax) * dx + (py - ay) * dy) / lengthSq).coerceIn(0.0, 1.0)
        return hypot(px - (ax + t * dx), py - (ay + t * dy))
    }
}
