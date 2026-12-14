package com.abitusd.app.feature.train.ui.routines

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.AppButtonStyle
import com.abitusd.app.core.designsystem.component.SectionCard
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppSizes
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.train.domain.WeeklyPlan
import com.abitusd.app.feature.train.ui.calendar.RescheduleDialog
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.TextStyle

/** Fixed training days of the routine, and a single date for the odd extra session. */
@Composable
internal fun TrainingDaysCard(
    weekdays: Int,
    onToggle: (DayOfWeek) -> Unit,
    onSchedule: ((LocalDate) -> Unit)?,
) {
    var picking by rememberSaveable { mutableStateOf(false) }
    SectionCard(stringResource(R.string.routine_days), icon = AppIcons.Calendar) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            DayOfWeek.entries.forEach { day -> DayCircle(day, WeeklyPlan.has(weekdays, day)) { onToggle(day) } }
        }
        Text(
            stringResource(if (weekdays == 0) R.string.routine_days_none else R.string.routine_days_weekly),
            style = AppTheme.typography.caption,
            color = AppTheme.colors.textSecondary,
        )
        if (onSchedule != null) {
            AppButton(
                stringResource(R.string.routine_schedule_date),
                { picking = true },
                style = AppButtonStyle.Text,
                icon = AppIcons.Today,
            )
        }
    }
    if (picking && onSchedule != null) {
        RescheduleDialog(LocalDate.now(), { picking = false }, R.string.routine_schedule_confirm, onSchedule)
    }
}

@Composable
internal fun DayCircle(
    day: DayOfWeek,
    on: Boolean,
    onClick: () -> Unit,
) {
    val colors = AppTheme.colors
    val locale = LocalConfiguration.current.locales[0]
    val name = day.getDisplayName(TextStyle.FULL_STANDALONE, locale)
    Box(
        Modifier
            .size(AppSizes.dayCircle)
            .clip(CircleShape)
            .background(if (on) colors.primary else colors.surfaceSoft)
            .border(1.dp, if (on) colors.primary else colors.outline, CircleShape)
            .toggleable(on, role = Role.Checkbox) { onClick() }
            .semantics { contentDescription = name },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            day.getDisplayName(TextStyle.NARROW_STANDALONE, locale).uppercase(locale),
            style = AppTheme.typography.label,
            color = if (on) colors.onPrimary else colors.textPrimary,
        )
    }
}
