package com.abitusd.app.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppShapes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.core.i18n.WeekStart
import com.abitusd.app.core.i18n.dayLabel
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle

/** A day mark: the dot color and the words that say the same for screen readers. */
data class DayMark(
    val color: Color,
    val description: String,
)

/**
 * Month grid, Monday first, with previous and next buttons. [markOf] returns the dot of a day,
 * never only a color: its description is read with the date.
 */
@Composable
fun MonthCalendar(
    month: YearMonth,
    selected: LocalDate?,
    markOf: @Composable (LocalDate) -> DayMark?,
    onShift: (Long) -> Unit,
    onSelect: (LocalDate) -> Unit,
) {
    val colors = AppTheme.colors
    val locale = LocalConfiguration.current.locales[0]
    val title =
        remember(month, locale) {
            month.format(DateTimeFormatter.ofPattern("LLLL yyyy", locale)).replaceFirstChar { it.titlecase(locale) }
        }
    val weeks =
        remember(month) {
            val first = month.atDay(1)
            val offset = WeekStart.index(first.dayOfWeek)
            (0 until WEEKS_SHOWN * DAYS).map { first.plusDays((it - offset).toLong()) }.chunked(DAYS).filter { w ->
                w.any {
                    it.month ==
                        month.month
                }
            }
        }
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xxs)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { onShift(-1) }) {
                Icon(
                    painterResource(AppIcons.ChevronLeft),
                    stringResource(R.string.calendar_previous),
                    tint = colors.primary,
                )
            }
            Text(
                title,
                style = AppTheme.typography.titleMedium,
                color = colors.textPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = { onShift(1) }) {
                Icon(
                    painterResource(AppIcons.ChevronRight),
                    stringResource(R.string.calendar_next),
                    tint = colors.primary,
                )
            }
        }
        Row {
            WeekStart.days().forEach {
                Text(
                    it.getDisplayName(TextStyle.NARROW, locale),
                    style = AppTheme.typography.caption,
                    textAlign = TextAlign.Center,
                    color = colors.textSecondary,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        weeks.forEach { week ->
            Row {
                week.forEach { date ->
                    MonthDayCell(
                        date,
                        date.month == month.month,
                        date == selected,
                        markOf(date),
                        Modifier.weight(1f),
                    ) { onSelect(date) }
                }
            }
        }
    }
}

private const val DAYS = 7
private const val WEEKS_SHOWN = 6
