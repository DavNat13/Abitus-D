@file:Suppress("MagicNumber") // Drawing proportions and the IWF plate color table.

package com.abitusd.app.feature.workout.ui.active

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abitusd.app.core.designsystem.theme.AppShapes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme

/**
 * Clean Olympic barbell diagram drawn to scale: central shaft, inner collar stops on both sides,
 * outer sleeves, and IWF competition-colored plates with legible weight labels on both ends.
 */
@Composable
fun PlateBar(
    perSide: List<Double>,
    description: String,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    val measurer = rememberTextMeasurer()
    Box(
        modifier
            .fillMaxWidth()
            .clip(AppShapes.card)
            .background(colors.surfaceSoft)
            .border(1.dp, colors.outline.copy(alpha = 0.35f), AppShapes.card)
            .padding(horizontal = AppSpacing.md, vertical = AppSpacing.sm),
    ) {
        Canvas(Modifier.fillMaxWidth().height(HEIGHT.dp).semantics { contentDescription = description }) {
            val midY = size.height / 2
            val shaftH = size.height * SHAFT
            val sleeveH = shaftH * SLEEVE_RATIO
            val collarStart = size.width * COLLAR_OFFSET
            val collarW = size.width * COLLAR_WIDTH
            val sleeveStart = collarStart + collarW

            // Outer sleeves (left and right).
            val sleeveBrush = Brush.verticalGradient(listOf(colors.textSecondary.copy(alpha = 0.65f), colors.textSecondary, colors.textSecondary.copy(alpha = 0.55f)))
            drawRoundRect(sleeveBrush, Offset(0f, midY - sleeveH / 2), Size(size.width * 0.5f - collarStart, sleeveH), CornerRadius(sleeveH / 3))
            drawRoundRect(sleeveBrush, Offset(size.width * 0.5f + collarStart, midY - sleeveH / 2), Size(size.width * 0.5f - collarStart, sleeveH), CornerRadius(sleeveH / 3))

            // Central steel shaft.
            val shaftBrush = Brush.verticalGradient(listOf(colors.textPrimary.copy(alpha = 0.45f), colors.textSecondary, colors.textPrimary.copy(alpha = 0.5f)))
            drawRect(shaftBrush, Offset(size.width * 0.5f - collarStart, midY - shaftH / 2), Size(collarStart * 2, shaftH))

            // Inner collar stops on both sides.
            val collarH = shaftH * 3.1f
            for (left in listOf(size.width * 0.5f - sleeveStart, size.width * 0.5f + collarStart)) {
                drawRoundRect(colors.textPrimary, Offset(left, midY - collarH / 2), Size(collarW, collarH), CornerRadius(collarW * 0.35f))
            }

            // Plates loaded outward from each collar.
            val unit = size.width / UNITS
            var x = size.width * 0.5f + sleeveStart + unit * GAP
            for (kg in perSide.sortedDescending()) {
                val (fill, ink) = plateColors(kg, colors.outline)
                val h = size.height * heightFactor(kg)
                val w = unit * widthFactor(kg)
                val leftEdge = size.width - x - w
                for (left in listOf(leftEdge, x)) {
                    drawRoundRect(fill, Offset(left, midY - h / 2), Size(w, h), CornerRadius(w * 0.28f))
                    drawRoundRect(colors.textPrimary.copy(alpha = 0.35f), Offset(left, midY - h / 2), Size(w, h), CornerRadius(w * 0.28f), style = Stroke(1.2f))
                    val label = measurer.measure(formatPlate(kg), TextStyle(fontSize = LABEL.sp, fontWeight = FontWeight.Bold, color = ink))
                    if (label.size.width <= w) {
                        drawText(label, topLeft = Offset(left + (w - label.size.width) / 2, midY - label.size.height / 2))
                    }
                }
                x += w + unit * GAP
            }
        }
    }
}

private fun formatPlate(kg: Double) = if (kg % 1.0 == 0.0) kg.toInt().toString() else kg.toString()

private fun heightFactor(kg: Double) =
    when {
        kg >= BIG_KG -> 1f
        kg >= MID_KG -> MID_H
        kg >= SMALL_KG -> SMALL_H
        else -> TINY_H
    }

private fun widthFactor(kg: Double) = if (kg >= MID_KG) WIDE else NARROW

private fun plateColors(
    kg: Double,
    other: Color,
): Pair<Color, Color> =
    when (kg) {
        25.0 -> Color(0xFFC62828) to Color.White
        20.0 -> Color(0xFF1565C0) to Color.White
        15.0 -> Color(0xFFF9A825) to Color.Black
        10.0 -> Color(0xFF2E7D32) to Color.White
        5.0 -> Color.White to Color.Black
        2.5 -> Color(0xFFC62828) to Color.White
        else -> other to Color.Black
    }

private const val HEIGHT = 120
private const val SHAFT = 0.065f
private const val SLEEVE_RATIO = 1.45f
private const val COLLAR_OFFSET = 0.22f
private const val COLLAR_WIDTH = 0.022f
private const val UNITS = 34f
private const val GAP = 0.16f
private const val WIDE = 1.85f
private const val NARROW = 1.15f
private const val LABEL = 10
private const val BIG_KG = 10.0
private const val MID_KG = 5.0
private const val SMALL_KG = 2.5
private const val MID_H = 0.55f
private const val SMALL_H = 0.42f
private const val TINY_H = 0.34f
