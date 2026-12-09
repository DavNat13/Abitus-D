package com.abitusd.app.feature.auth.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.abitusd.app.core.designsystem.theme.LightAppColors

private val LaneTop = 14.dp
private val LaneGap = 12.dp
private const val LANES = 5
private const val ACCENT_LANE = 2

/** Slanted track lanes with one warm accent lane, drawn into the parent box. Decorative: no semantics. */
@Composable
fun TrackLanes(modifier: Modifier) {
    val brand = LightAppColors
    val laneColor = brand.onPrimary.copy(alpha = 0.10f)
    val accentColor = brand.heroAccent
    Canvas(modifier) { drawTrackLanes(laneColor, accentColor) }
}

private fun DrawScope.drawTrackLanes(laneColor: Color, accentColor: Color) {
    val gap = LaneGap.toPx()
    val top = LaneTop.toPx()
    rotate(-8f) {
        for (i in 0 until LANES) {
            val accent = i == ACCENT_LANE
            val y = top + i * gap
            drawLine(
                color = if (accent) accentColor else laneColor,
                start = Offset(-size.width, y),
                end = Offset(size.width * 2, y),
                strokeWidth = (if (accent) 4.dp else 2.dp).toPx(),
            )
        }
    }
}
