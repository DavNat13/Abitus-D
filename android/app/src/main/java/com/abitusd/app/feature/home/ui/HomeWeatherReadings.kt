package com.abitusd.app.feature.home.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppCard
import com.abitusd.app.core.designsystem.component.GroupDivider
import com.abitusd.app.core.designsystem.component.GroupList
import com.abitusd.app.core.designsystem.component.GroupRow
import com.abitusd.app.core.designsystem.icon.WeatherIcons
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.home.data.HomePlace
import com.abitusd.app.feature.home.data.SportWeatherNow

/** Current conditions: place and temperature first, then the training readings in a fixed order. */
@Composable
internal fun WeatherReadings(
    now: SportWeatherNow,
    place: HomePlace?,
) {
    val none = stringResource(R.string.home_weather_no_value)
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
        WeatherHero(now, place, none)
        val rows = readingRows(now, none)
        GroupList {
            rows.forEachIndexed { index, row ->
                if (index > 0) GroupDivider()
                GroupRow(
                    title = row.title,
                    supporting = row.supporting,
                    icon = row.icon,
                    trailing = { Text(row.value, style = AppTheme.typography.titleMedium, color = AppTheme.colors.textPrimary) },
                )
            }
        }
        Text(
            stringResource(R.string.home_weather_credit),
            style = AppTheme.typography.caption,
            color = AppTheme.colors.textSecondary,
            modifier = Modifier.padding(horizontal = AppSpacing.xxs),
        )
    }
}

@Composable
private fun WeatherHero(
    now: SportWeatherNow,
    place: HomePlace?,
    none: String,
) {
    AppCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(AppSpacing.md), verticalArrangement = Arrangement.spacedBy(AppSpacing.xxs)) {
            place?.label()?.let { label ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painterResource(WeatherIcons.Place),
                        contentDescription = null,
                        tint = AppTheme.colors.primary,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        label,
                        style = AppTheme.typography.caption,
                        color = AppTheme.colors.textSecondary,
                        modifier = Modifier.padding(start = AppSpacing.xxs),
                    )
                }
            }
            Text(
                now.tempC?.let { stringResource(R.string.home_weather_celsius, whole(it)) } ?: none,
                style = AppTheme.typography.displayNumeric,
                color = AppTheme.colors.textPrimary,
            )
            now.feelsC?.let {
                Text(
                    stringResource(R.string.home_weather_feels_value, stringResource(R.string.home_weather_celsius, whole(it))),
                    style = AppTheme.typography.body,
                    color = AppTheme.colors.textSecondary,
                )
            }
            now.observedAt?.substringAfter('T', "")?.take(TIME_LEN)?.takeIf { it.isNotEmpty() }?.let { time ->
                Text(
                    stringResource(R.string.home_weather_updated, time),
                    style = AppTheme.typography.caption,
                    color = AppTheme.colors.textSecondary,
                )
            }
        }
    }
}

private const val TIME_LEN = 5
