package com.abitusd.app.feature.cardio.ui.summary

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val CELL = 12.dp
private val LIGHT_CELL = Color(0xFF3A4152)
private val DARK_CELL = Color(0xFF2B3140)

/**
 * Grey checkerboard behind a transparent card, so its transparency and white text can be judged.
 * It only paints in the preview; the exported PNG stays transparent.
 */
internal fun Modifier.transparencyBackdrop(enabled: Boolean): Modifier =
    if (!enabled) {
        this
    } else {
        drawBehind {
            val cell = CELL.toPx()
            val cols = kotlin.math.ceil(size.width / cell).toInt()
            val rows = kotlin.math.ceil(size.height / cell).toInt()
            for (row in 0 until rows) {
                for (col in 0 until cols) {
                    val color = if ((row + col) % 2 == 0) DARK_CELL else LIGHT_CELL
                    drawRect(color, Offset(col * cell, row * cell), Size(cell, cell))
                }
            }
        }
    }
