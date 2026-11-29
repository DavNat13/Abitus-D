package com.abitusd.app.feature.train.ui.calendar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.AppButtonStyle
import com.abitusd.app.core.designsystem.component.AppCard
import com.abitusd.app.core.designsystem.component.MonthCalendar
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.train.domain.IcsBuilder
import com.abitusd.app.feature.train.domain.IcsEvent
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun CalendarTab(
    top: @Composable () -> Unit = {},
    viewModel: CalendarViewModel = hiltViewModel(),
) {
    val s by viewModel.state.collectAsStateWithLifecycle()
    val locale = LocalConfiguration.current.locales[0]
    val context = LocalContext.current
    val shareTitle = stringResource(R.string.calendar_share_title)
    Column(
        Modifier
            .fillMaxWidth()
            .verticalScroll(
                rememberScrollState(),
            ).padding(horizontal = AppSpacing.screenMargin)
            .padding(bottom = AppSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
    ) {
        top()
        AppCard {
            Column(Modifier.padding(AppSpacing.sm), verticalArrangement = Arrangement.spacedBy(AppSpacing.xxs)) {
                MonthCalendar(
                    s.month,
                    s.selected,
                    { dayMark(statusOf(s, it)) },
                    viewModel::shiftMonth,
                    viewModel::select,
                )
            }
        }
        CalendarDayDetail(s, viewModel)
        WeekAvailability(viewModel::fitWeek)
        WeekTemplate(s.selected)
        AppButton(
            stringResource(R.string.calendar_export),
            {
                val events =
                    s.scheduled
                        .filter {
                            it.status != CalendarViewModel.STATUS_SKIPPED &&
                                LocalDate.parse(it.date).month == s.month.month
                        }.map {
                            IcsEvent(it.id, LocalDate.parse(it.date), s.routineNames[it.routineId].orEmpty())
                        }
                shareIcs(context, IcsBuilder.build(events), shareTitle)
            },
            style = AppButtonStyle.Tonal,
            icon = AppIcons.Share,
        )
    }
}
