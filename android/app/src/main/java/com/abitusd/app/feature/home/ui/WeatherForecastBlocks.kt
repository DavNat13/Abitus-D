package com.abitusd.app.feature.home.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.GroupDivider
import com.abitusd.app.core.designsystem.component.GroupList
import com.abitusd.app.core.designsystem.component.GroupRow
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.home.data.ForecastDay
import com.abitusd.app.feature.home.data.ForecastHour
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

/** Next hours as flat chips that scroll sideways: time, condition, temperature and rain when it matters. */
@Composable
fun WeatherHourStrip(
    hours: List<ForecastHour>,
    isDayNow: Boolean?,
) {
    val colors = AppTheme.colors
    val none = stringResource(R.string.home_weather_no_value)
    Row(
        Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
    ) {
        hours.forEachIndexed { index, hour ->
            val clock = hour.time.substring(HOUR_START, HOUR_END)
            val daylight =
                if (index == 0 && isDayNow != null) {
                    isDayNow
                } else {
                    clock.take(2).toIntOrNull()?.let { it in DAY_FROM..DAY_TO } ?: true
                }
            val condition = conditionOf(hour.code, isDay = daylight)
            Column(
                Modifier
                    .width(HOUR_WIDTH.dp)
                    .height(HOUR_HEIGHT.dp)
                    .background(colors.surfaceSoft, RoundedCornerShape(12.dp))
                    .padding(vertical = AppSpacing.sm),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    if (index == 0) stringResource(R.string.weather_detail_now) else clock,
                    style = AppTheme.typography.label,
                    color = colors.textSecondary,
                )
                Icon(painterResource(condition.icon), contentDescription = null, tint = colors.primary, modifier = Modifier.size(24.dp))
                Text(
                    hour.tempC?.let { stringResource(R.string.weather_detail_degrees, whole(it)) } ?: none,
                    style = AppTheme.typography.titleMedium,
                    color = colors.textPrimary,
                )
                Text(
                    hour.rainPct?.takeIf { it >= RAIN_SHOW }?.let { stringResource(R.string.home_weather_percent, it) } ?: "",
                    style = AppTheme.typography.caption,
                    color = colors.textSecondary,
                )
            }
        }
    }
}

/** Seven days as a grouped list: name, condition and rain chance, then the min and max temperatures. */
@Composable
fun WeatherDayList(days: List<ForecastDay>) {
    val none = stringResource(R.string.home_weather_no_value)
    GroupList {
        days.forEachIndexed { index, day ->
            if (index > 0) GroupDivider()
            GroupRow(
                title = if (index == 0) stringResource(R.string.weather_detail_today) else dayName(day.date),
                supporting = day.rainPct?.let { stringResource(R.string.home_weather_percent, it) },
                icon = conditionOf(day.code).icon,
                trailing = {
                    Text(
                        if (day.minC != null && day.maxC != null) {
                            stringResource(R.string.weather_detail_min_max, whole(day.minC), whole(day.maxC))
                        } else {
                            none
                        },
                        style = AppTheme.typography.titleMedium,
                        color = AppTheme.colors.textPrimary,
                    )
                },
            )
        }
    }
}

private fun dayName(date: String): String =
    LocalDate.parse(date).dayOfWeek.getDisplayName(TextStyle.FULL, Locale.getDefault()).replaceFirstChar { it.uppercase() }

private const val HOUR_START = 11
private const val HOUR_END = 16
private const val HOUR_WIDTH = 64
private const val HOUR_HEIGHT = 112
private const val DAY_FROM = 7
private const val DAY_TO = 19
private const val RAIN_SHOW = 10
