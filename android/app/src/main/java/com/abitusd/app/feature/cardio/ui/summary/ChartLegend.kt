package com.abitusd.app.feature.cardio.ui.summary

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.cardio.domain.Band

/** Word and color of each intensity band (data palette for color blindness). */
fun bandLabel(b: Band): Int =
    when (b) {
        Band.FASTER -> R.string.cardio_band_faster
        Band.STEADY -> R.string.cardio_band_steady
        Band.SLOWER -> R.string.cardio_band_slower
    }

fun bandColor(
    b: Band,
    c: com.abitusd.app.core.designsystem.theme.AppColors,
) = when (b) {
    Band.FASTER -> c.dataHigh
    Band.STEADY -> c.dataInRange
    Band.SLOWER -> c.dataLow
}

/** Color dot and its word, so the bands never rely on color alone. */
@Composable
fun LegendDot(
    color: androidx.compose.ui.graphics.Color,
    label: String,
) {
    Row(
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xxs),
    ) {
        Canvas(Modifier.size(AppSpacing.sm)) { drawCircle(color) }
        androidx.compose.material3.Text(
            label,
            style = AppTheme.typography.caption,
            color = AppTheme.colors.textSecondary,
        )
    }
}
