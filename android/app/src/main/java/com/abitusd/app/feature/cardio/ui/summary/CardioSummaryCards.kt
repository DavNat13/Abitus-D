package com.abitusd.app.feature.cardio.ui.summary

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
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.database.session.WorkoutSessionEntity
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.AppButtonStyle
import com.abitusd.app.core.designsystem.component.NumberField
import com.abitusd.app.core.designsystem.component.SectionCard
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.core.i18n.DistanceUnit
import com.abitusd.app.core.i18n.UnitConversion
import com.abitusd.app.feature.cardio.domain.CardioSummaries
import com.abitusd.app.feature.cardio.ui.CardioFormat
import com.abitusd.app.feature.cardio.ui.CardioLabels

/** Splits stored by km, shown in the chosen unit (miles derived, data unchanged). */
@Composable
fun SplitsCard(
    json: String,
    unit: DistanceUnit,
) {
    val km = CardioSummaries.decode(json)
    if (km.isEmpty()) return
    val unitM = if (unit == DistanceUnit.KM) CardioSummaries.KM else UnitConversion.METERS_PER_MILE
    val unitLabel = stringResource(CardioLabels.unit(unit))
    SectionCard(stringResource(R.string.cardio_splits), icon = AppIcons.Lap) {
        CardioSummaries.splitsIn(km, unitM).forEach { split ->
            val label = "${split.index} · ${CardioFormat.distance(split.distanceM, unit)} $unitLabel"
            Line(label, CardioFormat.duration(Math.round(split.seconds)))
        }
    }
}

/** Fastest 1, 5 and 10 km and half marathon inside this activity. */
@Composable
fun BestEffortsCard(json: String) {
    val efforts = CardioSummaries.decode(json)
    if (efforts.isEmpty()) return
    SectionCard(stringResource(R.string.cardio_best_efforts), icon = AppIcons.Favorite) {
        efforts.forEach {
            val name =
                when (it.m) {
                    1000.0 -> R.string.cardio_effort_1k
                    5000.0 -> R.string.cardio_effort_5k
                    10_000.0 -> R.string.cardio_effort_10k
                    else -> R.string.cardio_effort_half
                }
            Line(stringResource(name), CardioFormat.duration(Math.round(it.s)))
        }
    }
}

/** Temperature, humidity and altitude noted by hand, without a weather service (11f). */
@Composable
fun ConditionsCard(
    session: WorkoutSessionEntity?,
    onSave: (Conditions) -> Unit,
) {
    if (session == null) return
    var temp by remember(session.id) { mutableStateOf(session.temperatureC) }
    var humidity by remember(session.id) { mutableStateOf(session.humidityPct) }
    var altitude by remember(session.id) { mutableStateOf(session.altitudeM) }
    SectionCard(stringResource(R.string.cardio_conditions), icon = AppIcons.Notes) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
            NumberField(temp, stringResource(R.string.cardio_temperature), {
                temp = it.toDoubleOrNull()
            }, Modifier.weight(1f), decimal = true, compact = true)
            NumberField(humidity, stringResource(R.string.cardio_humidity), {
                humidity = it.toIntOrNull()
            }, Modifier.weight(1f), compact = true)
            NumberField(altitude, stringResource(R.string.cardio_altitude), {
                altitude = it.toIntOrNull()
            }, Modifier.weight(1f), compact = true)
        }
        AppButton(stringResource(R.string.cardio_save_conditions), {
            onSave(Conditions(temp, humidity, altitude))
        }, style = AppButtonStyle.Tonal, icon = AppIcons.Check)
    }
}

@Composable
private fun Line(
    label: String,
    value: String,
) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = AppTheme.typography.body, color = AppTheme.colors.textSecondary)
        Text(value, style = AppTheme.typography.titleMedium, color = AppTheme.colors.textPrimary)
    }
}
