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
import com.abitusd.app.core.designsystem.component.SectionTitle
import com.abitusd.app.core.designsystem.icon.WeatherIcons
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.home.data.HomePlace
import com.abitusd.app.feature.home.data.SportWeatherNow
import com.abitusd.app.feature.home.data.WeatherDetail
import java.time.LocalTime

/** Everything on the weather page once the data has loaded, in reading order. */
@Composable
internal fun WeatherDetailContent(
    now: SportWeatherNow,
    detail: WeatherDetail,
    place: HomePlace?,
    updatedAt: LocalTime?,
    busy: Boolean,
    onRefresh: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
        WeatherNowBlock(now, detail, place, updatedAt, busy, onRefresh)
        SectionTitle(stringResource(R.string.weather_detail_hours))
        WeatherHourStrip(detail.hours, detail.isDay)
        SectionTitle(stringResource(R.string.weather_detail_days))
        WeatherDayList(detail.days)
        SectionTitle(stringResource(R.string.weather_detail_details))
        WeatherDetailRows(now, detail)
    }
}

@Composable
private fun WeatherNowBlock(
    now: SportWeatherNow,
    detail: WeatherDetail,
    place: HomePlace?,
    updatedAt: LocalTime?,
    busy: Boolean,
    onRefresh: () -> Unit,
) {
    val colors = AppTheme.colors
    val none = stringResource(R.string.home_weather_no_value)
    val condition = conditionOf(detail.code, detail.isDay)
    val today = detail.days.firstOrNull()
    AppCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(AppSpacing.md), verticalArrangement = Arrangement.spacedBy(AppSpacing.xxs)) {
            place?.label()?.let { Text(it, style = AppTheme.typography.caption, color = colors.textSecondary) }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    now.tempC?.let { stringResource(R.string.home_weather_celsius, whole(it)) } ?: none,
                    style = AppTheme.typography.displayNumeric,
                    color = colors.textPrimary,
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    painterResource(condition.icon),
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(NOW_ICON.dp),
                )
            }
            Text(stringResource(condition.label), style = AppTheme.typography.body, color = colors.textPrimary)
            if (today != null && today.minC != null && today.maxC != null) {
                Text(
                    stringResource(R.string.weather_detail_min_max, whole(today.minC), whole(today.maxC)),
                    style = AppTheme.typography.caption,
                    color = colors.textSecondary,
                )
            }
            WeatherUpdatedRow(updatedAt, busy, onRefresh, Modifier.padding(top = AppSpacing.xs))
        }
    }
}

@Composable
private fun WeatherDetailRows(
    now: SportWeatherNow,
    detail: WeatherDetail,
) {
    val none = stringResource(R.string.home_weather_no_value)
    val today = detail.days.firstOrNull()
    val rows =
        readingRows(now, none) +
            listOfNotNull(
                detail.precipMm?.let {
                    ReadingRow(
                        stringResource(R.string.weather_detail_precip),
                        stringResource(R.string.weather_detail_precip_value, oneDecimal(it)),
                        null,
                        WeatherIcons.Rain,
                    )
                },
                detail.windDirDeg?.let {
                    ReadingRow(
                        stringResource(R.string.weather_detail_wind_dir),
                        stringResource(R.string.weather_detail_degrees, whole(it)),
                        null,
                        WeatherIcons.Wind,
                    )
                },
                today?.sunrise?.let {
                    ReadingRow(stringResource(R.string.weather_detail_sunrise), it.takeLast(CLOCK_LEN), null, WeatherIcons.Uv)
                },
                today?.sunset?.let {
                    ReadingRow(stringResource(R.string.weather_detail_sunset), it.takeLast(CLOCK_LEN), null, WeatherIcons.Uv)
                },
            )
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
}

private const val NOW_ICON = 48
private const val CLOCK_LEN = 5
