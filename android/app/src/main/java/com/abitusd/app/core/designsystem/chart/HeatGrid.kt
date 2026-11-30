package com.abitusd.app.core.designsystem.chart

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.abitusd.app.core.designsystem.theme.AppTheme
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

/**
 * Annual calendar (phase 6b): one column per week, Monday at the top, cells shaded by count.
 * Tapping a cell writes its day and count; [describe] is the screen reader summary.
 */
@Composable
fun HeatGrid(
    counts: Map<LocalDate, Int>,
    today: LocalDate,
    describe: String,
    label: (LocalDate, Int) -> String,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    val start =
        remember(today) { today.minusWeeks(WEEKS - 1L).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)) }
    var picked by remember(counts) { mutableStateOf<LocalDate?>(null) }
    Column(modifier.fillMaxWidth()) {
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(HEIGHT.dp)
                .semantics { contentDescription = describe }
                .pointerInput(start) {
                    detectTapGestures { tap ->
                        val cell = size.width / WEEKS.toFloat()
                        val day =
                            start
                                .plusWeeks(
                                    (tap.x / cell).toLong(),
                                ).plusDays((tap.y / (size.height / DAYS)).toLong())
                        if (!day.isAfter(today)) picked = day
                    }
                },
        ) {
            val cell = size.width / WEEKS
            val h = size.height / DAYS
            val gap = GAP.dp.toPx()
            for (w in 0 until WEEKS) {
                for (d in 0 until DAYS) {
                    val day = start.plusWeeks(w.toLong()).plusDays(d.toLong())
                    if (day.isAfter(today)) continue
                    val n = counts[day] ?: 0
                    val fill =
                        if (n ==
                            0
                        ) {
                            colors.surfaceSoft
                        } else {
                            colors.primary.copy(alpha = minOf(1f, ALPHA_BASE + n * ALPHA_STEP))
                        }
                    drawRoundRect(fill, Offset(w * cell, d * h), Size(cell - gap, h - gap), CornerRadius(gap))
                }
            }
        }
        picked?.let {
            Text(
                label(it, counts[it] ?: 0),
                style = AppTheme.typography.caption,
                color = colors.textSecondary,
            )
        }
    }
}

private const val WEEKS = 53
private const val DAYS = 7
private const val HEIGHT = 84
private const val GAP = 1.5f
private const val ALPHA_BASE = 0.35f
private const val ALPHA_STEP = 0.3f
