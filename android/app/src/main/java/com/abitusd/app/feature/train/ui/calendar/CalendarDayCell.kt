package com.abitusd.app.feature.train.ui.calendar

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.DayMark
import com.abitusd.app.core.designsystem.theme.AppTheme
import java.time.LocalDate

internal fun statusOf(
    s: CalendarState,
    date: LocalDate,
): String? {
    val rows = s.scheduled.filter { it.date == date.toString() }
    return when {
        rows.isEmpty() -> null
        rows.any { it.status == "planned" } -> "planned"
        rows.all { it.status == CalendarViewModel.STATUS_SKIPPED } -> CalendarViewModel.STATUS_SKIPPED
        else -> CalendarViewModel.STATUS_DONE
    }
}

/** The dot and words for a calendar day: done, skipped or planned (never color alone). */
@Composable
internal fun dayMark(status: String?): DayMark? {
    val colors = AppTheme.colors
    return when (status) {
        null -> null
        CalendarViewModel.STATUS_DONE -> DayMark(colors.success, stringResource(R.string.day_status_done))
        CalendarViewModel.STATUS_SKIPPED -> DayMark(colors.textSecondary, stringResource(R.string.day_status_skipped))
        else -> DayMark(colors.primary, stringResource(R.string.day_status_planned))
    }
}
