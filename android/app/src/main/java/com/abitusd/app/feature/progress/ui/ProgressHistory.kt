package com.abitusd.app.feature.progress.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppBottomSheet
import com.abitusd.app.core.designsystem.component.AppCard
import com.abitusd.app.core.designsystem.component.DayMark
import com.abitusd.app.core.designsystem.component.GroupDivider
import com.abitusd.app.core.designsystem.component.GroupList
import com.abitusd.app.core.designsystem.component.GroupRow
import com.abitusd.app.core.designsystem.component.MonthCalendar
import com.abitusd.app.core.designsystem.component.SectionTitle
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.core.i18n.dayLabel
import com.abitusd.app.feature.workout.ui.history.HistoryViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

/**
 * History with a calendar inside Progress (phase 6, 18b item 3): days with finished sessions are
 * marked; tapping one lists its sessions, and each opens its summary. "See all" opens the list.
 */
@Composable
internal fun ProgressHistory(
    onOpenSession: (String) -> Unit,
    onOpenHistory: () -> Unit,
    viewModel: HistoryViewModel = hiltViewModel(),
) {
    val items by viewModel.items.collectAsStateWithLifecycle()
    val zone = remember { ZoneId.systemDefault() }
    val byDay =
        remember(items) {
            items.groupBy { (s, _) ->
                Instant.ofEpochMilli(s.startedAt).atZone(zone).toLocalDate()
            }
        }
    var monthText by rememberSaveable { mutableStateOf(YearMonth.now().toString()) }
    var dayText by rememberSaveable { mutableStateOf<String?>(null) }
    val month = YearMonth.parse(monthText)
    val done = stringResource(R.string.day_status_done)
    val colors = AppTheme.colors
    SectionTitle(
        stringResource(R.string.workout_history),
        actionLabel = stringResource(R.string.progress_history_all),
        onAction = onOpenHistory,
    )
    AppCard {
        androidx.compose.foundation.layout.Column(Modifier.padding(AppSpacing.sm)) {
            MonthCalendar(
                month,
                dayText?.let(LocalDate::parse),
                { date -> byDay[date]?.let { DayMark(colors.success, done) } },
                { monthText = month.plusMonths(it).toString() },
                { date -> if (byDay.containsKey(date)) dayText = date.toString() },
            )
        }
    }
    val day = dayText?.let(LocalDate::parse) ?: return
    AppBottomSheet(dayLabel(day), { dayText = null }) {
        GroupList {
            byDay[day].orEmpty().forEachIndexed { index, (session, sets) ->
                if (index > 0) GroupDivider()
                GroupRow(
                    session.title,
                    supporting = pluralStringResource(R.plurals.volume_sets, sets, sets.toString()),
                    icon = AppIcons.History,
                    onClick = {
                        dayText = null
                        onOpenSession(session.id)
                    },
                )
            }
        }
    }
}
