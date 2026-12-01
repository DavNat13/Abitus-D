package com.abitusd.app.core.designsystem.chart

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.abitusd.app.core.designsystem.theme.AppTheme
import kotlin.math.cos
import kotlin.math.max

private const val HEIGHT = 220
private const val PAD = 16
private const val LINE = 4
private const val DOT = 6

/**
 * Route drawn on a neutral background without a base map (09c, 11c Trazado sin mapa base).
 * Equirectangular projection around the mean latitude keeps the shape; start and end dots.
 */
@Composable
fun RouteTrace(
    points: List<Pair<Double, Double>>,
    description: String,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    val projected =
        remember(points) {
            val refLat = points.map { it.first }.average()
            val k = cos(Math.toRadians(refLat))
            points.map { (lat, lon) -> lon * k to lat }
        }
    Canvas(
        modifier
            .fillMaxWidth()
            .height(HEIGHT.dp)
            .semantics { contentDescription = description },
    ) {
        if (projected.size < 2) return@Canvas
        val pad = PAD.dp.toPx()
        val minX = projected.minOf { it.first }
        val maxX = projected.maxOf { it.first }
        val minY = projected.minOf { it.second }
        val maxY = projected.maxOf { it.second }
        val span = max(maxX - minX, maxY - minY).takeIf { it > 0 } ?: 1.0
        val scale = minOf(size.width - 2 * pad, size.height - 2 * pad) / span
        val offX = (size.width - (maxX - minX) * scale) / 2
        val offY = (size.height - (maxY - minY) * scale) / 2
        val at = { p: Pair<Double, Double> ->
            Offset(
                (offX + (p.first - minX) * scale).toFloat(),
                (size.height - offY - (p.second - minY) * scale).toFloat(),
            )
        }
        val path = Path()
        projected.forEachIndexed { i, p ->
            val o = at(p)
            if (i == 0) path.moveTo(o.x, o.y) else path.lineTo(o.x, o.y)
        }
        drawPath(path, colors.primary, style = Stroke(LINE.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawCircle(colors.success, DOT.dp.toPx(), at(projected.first()))
        drawCircle(colors.ink, DOT.dp.toPx(), at(projected.last()))
    }
}
