package com.abitusd.app.feature.workout.ui.active

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.abitusd.app.core.designsystem.theme.AppTheme

/** Countdown ring: the colored arc is what is left, the time sits in the middle. */
@Composable
internal fun RestRing(
    fraction: Float,
    time: String,
    caption: String,
    icon: Int,
    color: Color,
) {
    val track = AppTheme.colors.surfaceSoft
    Box(Modifier.size(RING.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(RING.dp)) {
            val width = STROKE.dp.toPx()
            val corner = Offset(width / 2, width / 2)
            val arc = Size(size.width - width, size.height - width)
            drawArc(track, 0f, FULL, false, corner, arc, style = Stroke(width))
            val sweep = FULL * fraction.coerceIn(0f, 1f)
            drawArc(color, TOP, sweep, false, corner, arc, style = Stroke(width, cap = StrokeCap.Round))
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(painterResource(icon), null, tint = color)
            val style =
                if (time.length > SHORT) AppTheme.typography.headline else AppTheme.typography.displayNumeric
            Text(time, style = style, color = AppTheme.colors.textPrimary)
            Text(caption, style = AppTheme.typography.label, color = color)
        }
    }
}

private const val RING = 224
private const val SHORT = 5
private const val STROKE = 14
private const val FULL = 360f
private const val TOP = -90f
