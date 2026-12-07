package com.abitusd.app.feature.cardio.ui.summary

import android.graphics.PointF
import android.graphics.RectF
import kotlin.math.cos
import kotlin.math.min

/** Projects lat/lon (east scaled by cos of the latitude) into [box], north up, keeping the shape. */
internal fun fitRoute(
    route: List<Pair<Double, Double>>,
    box: RectF,
): List<PointF> {
    val k = cos(Math.toRadians(route.map { it.first }.average()))
    val xs = route.map { it.second * k }
    val ys = route.map { it.first }
    val minX = xs.min()
    val maxY = ys.max()
    val spanX = xs.max() - minX
    val spanY = maxY - ys.min()
    if (route.size < 2 || (spanX <= 0.0 && spanY <= 0.0)) return emptyList()
    val byWidth = if (spanX > 0) box.width() / spanX else Double.MAX_VALUE
    val byHeight = if (spanY > 0) box.height() / spanY else Double.MAX_VALUE
    val scale = min(byWidth, byHeight).toFloat()
    val offX = box.left + (box.width() - spanX.toFloat() * scale) / 2
    val offY = box.top + (box.height() - spanY.toFloat() * scale) / 2
    return route.mapIndexed { i, (lat, _) ->
        PointF(offX + (xs[i] - minX).toFloat() * scale, offY + (maxY - lat).toFloat() * scale)
    }
}
