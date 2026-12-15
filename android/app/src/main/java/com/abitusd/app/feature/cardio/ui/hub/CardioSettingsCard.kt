package com.abitusd.app.feature.cardio.ui.hub

import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppDropdown
import com.abitusd.app.core.designsystem.component.ChoiceOption
import com.abitusd.app.core.designsystem.component.SectionCard
import com.abitusd.app.core.designsystem.component.SegmentedTabs
import com.abitusd.app.core.designsystem.icon.CardioIcons
import com.abitusd.app.core.i18n.DistanceUnit
import com.abitusd.app.feature.cardio.data.CardioSettings
import com.abitusd.app.feature.cardio.domain.CountdownChoice
import com.abitusd.app.feature.cardio.ui.map.MapStyle

/** Unit, automatic pause, battery saver and voice; the unit only changes what is shown. */
@Composable
fun CardioSettingsCard(
    settings: CardioSettings,
    onChange: (CardioSettings) -> Unit,
) {
    SectionCard(stringResource(R.string.cardio_settings), icon = CardioIcons.Settings) {
        SegmentedTabs(
            listOf(stringResource(R.string.cardio_unit_km_long), stringResource(R.string.cardio_unit_mi_long)),
            if (settings.unit == DistanceUnit.KM) 0 else 1,
            { onChange(settings.copy(unit = if (it == 0) DistanceUnit.KM else DistanceUnit.MI)) },
        )
        AppDropdown(
            stringResource(R.string.map_style),
            MapStyle.available(null).map { ChoiceOption(it.key, stringResource(it.label)) },
            MapStyle.general(settings.mapStyle).key,
            { key -> key?.let { onChange(settings.copy(mapStyle = it)) } },
        )
        AppDropdown(
            stringResource(R.string.cardio_countdown),
            CountdownChoice.SECONDS.map { ChoiceOption(it, countdownLabel(it)) },
            settings.countdownS,
            { s -> s?.let { onChange(settings.copy(countdownS = it)) } },
        )
        Toggle(R.string.cardio_auto_pause, R.string.cardio_auto_pause_hint, settings.autoPause) {
            onChange(settings.copy(autoPause = it))
        }
        Toggle(R.string.cardio_saver, R.string.cardio_saver_hint, settings.batterySaver) {
            onChange(settings.copy(batterySaver = it))
        }
        Toggle(R.string.cardio_voice, R.string.cardio_voice_hint, settings.voice) {
            onChange(settings.copy(voice = it))
        }
        Toggle(R.string.cardio_weather, R.string.cardio_weather_hint, settings.weather) {
            onChange(settings.copy(weather = it))
        }
    }
}

@Composable
private fun countdownLabel(seconds: Int): String =
    if (seconds == 0) {
        stringResource(R.string.cardio_countdown_none)
    } else {
        stringResource(R.string.cardio_countdown_seconds, seconds)
    }

@Composable
private fun Toggle(
    title: Int,
    hint: Int,
    value: Boolean,
    onChange: (Boolean) -> Unit,
) {
    val label = stringResource(title)
    com.abitusd.app.core.designsystem.component.GroupRow(
        label,
        supporting = stringResource(hint),
        onClick = { onChange(!value) },
    ) {
        Switch(value, onChange, Modifier.semantics { contentDescription = label })
    }
}
