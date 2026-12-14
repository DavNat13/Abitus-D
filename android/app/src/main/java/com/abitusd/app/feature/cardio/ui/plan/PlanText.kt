package com.abitusd.app.feature.cardio.ui.plan

import androidx.annotation.StringRes
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.cardio.domain.plan.SessionType
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
internal fun PlanText(
    text: String,
    soft: Boolean = false,
) {
    Text(
        text,
        style = if (soft) AppTheme.typography.caption else AppTheme.typography.body,
        color = if (soft) AppTheme.colors.textSecondary else AppTheme.colors.textPrimary,
    )
}

@Composable
internal fun planDate(date: LocalDate): String =
    DateTimeFormatter
        .ofLocalizedDate(FormatStyle.MEDIUM)
        .withLocale(LocalConfiguration.current.locales[0])
        .format(date)

@StringRes
internal fun SessionType.label(): Int =
    when (this) {
        SessionType.RUN_WALK -> R.string.plan_type_run_walk
        SessionType.EASY -> R.string.plan_type_easy
        SessionType.LONG -> R.string.plan_type_long
        SessionType.INTERVALS -> R.string.plan_type_intervals
        SessionType.TEMPO -> R.string.plan_type_tempo
        SessionType.RACE -> R.string.plan_type_race
    }
