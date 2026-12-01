package com.abitusd.app.feature.cardio.ui.summary

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.database.session.WorkoutSessionEntity
import com.abitusd.app.core.designsystem.chart.LineChart
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.cardio.domain.WeatherSample
import java.util.Locale

private const val SECONDS_PER_MINUTE = 60
private const val MIN_CHANGE_C = 0.5

/** Start and end values ("17 °C -> 21 °C") and the temperature over the minutes when it changed. */
@Composable
fun WeatherSummary(
    session: WorkoutSessionEntity,
    samples: List<WeatherSample>,
) {
    val first = samples.firstOrNull()
    val last = samples.lastOrNull()
    val startC = first?.c ?: session.temperatureC
    val endC = last?.c
    startC?.let {
        Line(
            stringResource(R.string.cardio_temperature_label),
            range(it, endC, stringResource(R.string.cardio_unit_celsius)),
        )
    }
    (first?.h ?: session.humidityPct)?.let { h ->
        Line(
            stringResource(R.string.cardio_humidity_label),
            range(h.toDouble(), last?.h?.toDouble(), stringResource(R.string.cardio_unit_percent)),
        )
    }
    (first?.w ?: session.windMps)?.let { w ->
        Line(stringResource(R.string.cardio_wind), range(w, last?.w, stringResource(R.string.cardio_unit_mps)))
    }
    session.altitudeM?.let {
        Line(stringResource(R.string.cardio_altitude_label), stringResource(R.string.cardio_meters, it))
    }
    val celsius = stringResource(R.string.cardio_unit_celsius)
    val temps = samples.mapNotNull { s -> s.c?.let { (s.t / SECONDS_PER_MINUTE).toLong() to it } }
    if (temps.size >= 2 && temps.maxOf { it.second } - temps.minOf { it.second } >= MIN_CHANGE_C) {
        LineChart(temps, {
            "${format(it)} $celsius"
        }, stringResource(R.string.cardio_chart_temperature), color = AppTheme.colors.cardio)
    }
}

@Composable
private fun range(
    start: Double,
    end: Double?,
    unit: String,
): String {
    val a = format(start)
    return if (end == null || format(end) == a) {
        stringResource(R.string.cardio_value_unit, a, unit)
    } else {
        stringResource(R.string.cardio_value_range, a, format(end), unit)
    }
}

private fun format(v: Double) =
    if (v % 1.0 ==
        0.0
    ) {
        v.toInt().toString()
    } else {
        String.format(Locale.getDefault(), "%.1f", v)
    }
