package com.abitusd.app.core.i18n

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * The single date format of the app (05d, Evolución 2026-11-29): "Today", "Tomorrow",
 * "Yesterday", or "Saturday 28 Nov"; the year only when it is not the current one.
 */
@Composable
fun dayLabel(
    date: LocalDate,
    today: LocalDate = LocalDate.now(),
): String {
    val locale = LocalConfiguration.current.locales[0]
    val text =
        when (date) {
            today -> {
                stringResource(R.string.day_today)
            }

            today.plusDays(1) -> {
                stringResource(R.string.day_tomorrow)
            }

            today.minusDays(1) -> {
                stringResource(R.string.day_yesterday)
            }

            else -> {
                val pattern = if (date.year == today.year) "EEEE d MMM" else "EEEE d MMM yyyy"
                date.format(DateTimeFormatter.ofPattern(pattern, locale))
            }
        }
    return text.replaceFirstChar { it.titlecase(locale) }
}
