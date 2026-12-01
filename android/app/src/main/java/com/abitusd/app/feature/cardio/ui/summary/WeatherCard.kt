package com.abitusd.app.feature.cardio.ui.summary

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.database.session.WorkoutSessionEntity
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.AppButtonStyle
import com.abitusd.app.core.designsystem.component.InfoPill
import com.abitusd.app.core.designsystem.component.NumberField
import com.abitusd.app.core.designsystem.component.SectionCard
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.cardio.domain.WeatherSchedule

private const val OPEN_METEO = "https://open-meteo.com/"

/** WMO 4677 code groups as used by Open-Meteo (the codes are the table), to one short description. */
@Suppress("MagicNumber")
fun weatherLabel(code: Int): Int =
    when (code) {
        0 -> R.string.weather_clear
        in 1..3 -> R.string.weather_partly_cloudy
        45, 48 -> R.string.weather_fog
        in 51..57 -> R.string.weather_drizzle
        in 61..67, in 80..82 -> R.string.weather_rain
        in 71..77, 85, 86 -> R.string.weather_snow
        in 95..99 -> R.string.weather_storm
        else -> R.string.weather_cloudy
    }

/**
 * Conditions recorded on their own during the activity (Open-Meteo at the start, every 15 minutes
 * and at the end, CC BY 4.0 credit next to the data): sky, start and end values and the
 * temperature over time. Editing by hand stays behind Editar, and opens by itself when there is
 * no recorded weather (offline or manual log).
 */
@Composable
fun ConditionsCard(
    session: WorkoutSessionEntity?,
    weatherJson: String,
    onSave: (Conditions) -> Unit,
) {
    if (session == null) return
    val samples = WeatherSchedule.decode(weatherJson)
    val recorded = samples.isNotEmpty() || session.weatherCode != null
    var editing by remember(session.id, recorded) { mutableStateOf(!recorded) }
    val uri = LocalUriHandler.current
    SectionCard(stringResource(R.string.cardio_conditions), icon = AppIcons.Info) {
        (samples.lastOrNull()?.k ?: session.weatherCode)?.let {
            InfoPill(
                stringResource(weatherLabel(it)),
                emphasized = true,
            )
        }
        WeatherSummary(session, samples)
        if (editing) {
            ConditionsForm(session, onSave = {
                onSave(it)
                editing = !recorded
            })
        } else {
            AppButton(stringResource(R.string.cardio_edit_conditions), {
                editing = true
            }, style = AppButtonStyle.Text, icon = AppIcons.Edit)
        }
        if (recorded) {
            Text(
                stringResource(R.string.cardio_weather_credit),
                style = AppTheme.typography.caption,
                color = AppTheme.colors.primary,
                modifier = Modifier.clickable { uri.openUri(OPEN_METEO) },
            )
        }
    }
}

@Composable
private fun ConditionsForm(
    session: WorkoutSessionEntity,
    onSave: (Conditions) -> Unit,
) {
    var temp by remember(session.id, session.temperatureC) { mutableStateOf(session.temperatureC) }
    var humidity by remember(session.id, session.humidityPct) { mutableStateOf(session.humidityPct) }
    var altitude by remember(session.id, session.altitudeM) { mutableStateOf(session.altitudeM) }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
        NumberField(temp, stringResource(R.string.cardio_temperature), {
            temp = it.toDoubleOrNull()
        }, Modifier.weight(1f), decimal = true)
        NumberField(
            humidity,
            stringResource(R.string.cardio_humidity),
            { humidity = it.toIntOrNull() },
            Modifier.weight(1f),
        )
        NumberField(
            altitude,
            stringResource(R.string.cardio_altitude),
            { altitude = it.toIntOrNull() },
            Modifier.weight(1f),
        )
    }
    AppButton(stringResource(R.string.cardio_save_conditions), {
        onSave(Conditions(temp, humidity, altitude))
    }, style = AppButtonStyle.Tonal, icon = AppIcons.Check)
}
