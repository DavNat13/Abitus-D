package com.abitusd.app.feature.cardio.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import com.abitusd.app.core.designsystem.motion.rememberAnimatedFraction
import com.abitusd.app.core.designsystem.theme.AppShapes
import com.abitusd.app.core.designsystem.theme.AppSizes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import java.time.LocalDate
import java.time.format.TextStyle

/**
 * Vertical bars of the seven days of the week (05f, like the running apps): the bar in cardio,
 * the figure above it and the day below. Each day reads as one phrase with the full day name.
 */
@Composable
internal fun DayBars(
    days: List<Pair<LocalDate, Double>>,
    format: (Double) -> String,
    unit: String,
) {
    val max = days.maxOfOrNull { it.second }?.takeIf { it > 0 } ?: return
    val c = AppTheme.colors
    val locale = LocalConfiguration.current.locales[0]
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppSpacing.xxs)) {
        days.forEach { (date, value) ->
            val full = date.dayOfWeek.getDisplayName(TextStyle.FULL, locale)
            val shown = if (value > 0) format(value) else ""
            Column(
                Modifier.weight(1f).clearAndSetSemantics {
                    contentDescription = "$full, ${format(value)} $unit"
                },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(AppSpacing.xxs),
            ) {
                Text(shown, style = AppTheme.typography.caption, color = c.textSecondary, maxLines = 1)
                Box(Modifier.fillMaxWidth().height(AppSizes.dayBarsHeight), contentAlignment = Alignment.BottomCenter) {
                    val fraction = rememberAnimatedFraction((value / max).toFloat())
                    Box(Modifier.fillMaxWidth().fillMaxHeight().background(c.cardioContainer, AppShapes.field))
                    if (value > 0) {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .fillMaxHeight(fraction.coerceAtLeast(MIN_FRACTION))
                                .background(c.cardio, AppShapes.field),
                        )
                    }
                }
                Text(
                    date.dayOfWeek.getDisplayName(TextStyle.NARROW, locale),
                    style = AppTheme.typography.label,
                    color = c.textPrimary,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                )
            }
        }
    }
}

private const val MIN_FRACTION = 0.04f
