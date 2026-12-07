package com.abitusd.app.feature.home.ui

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.AppButtonStyle
import com.abitusd.app.core.designsystem.component.SectionCard
import com.abitusd.app.core.designsystem.component.SkeletonListItem
import com.abitusd.app.core.designsystem.component.StatusBanner
import com.abitusd.app.core.designsystem.component.StatusKind
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.icon.WeatherIcons
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.cardio.ui.hub.LocationExplainSheet
import com.abitusd.app.feature.cardio.ui.hub.rememberLocationGate

/** Weather for training on Inicio (Open-Meteo): feels-like, rain, wind, UV and air quality. */
@Composable
fun HomeWeatherCard(viewModel: HomeWeatherViewModel = hiltViewModel()) {
    val s by viewModel.state.collectAsStateWithLifecycle()
    var explain by remember { mutableStateOf(false) }
    val gate = rememberLocationGate { granted -> viewModel.onPermissionResult(granted) }
    when (s.panel) {
        WeatherPanel.Off -> {
            Unit
        }

        WeatherPanel.Loading -> {
            SkeletonListItem()
        }

        WeatherPanel.NeedsLocation -> {
            SectionCard(stringResource(R.string.home_weather_title), icon = WeatherIcons.Temperature) {
                Text(
                    stringResource(R.string.home_weather_need_location),
                    style = AppTheme.typography.body,
                    color = AppTheme.colors.textSecondary,
                )
                AppButton(stringResource(R.string.home_weather_allow), { explain = true }, icon = AppIcons.Check)
            }
        }

        WeatherPanel.Unavailable -> {
            SectionCard(stringResource(R.string.home_weather_title), icon = WeatherIcons.Temperature) {
                StatusBanner(stringResource(R.string.home_weather_unavailable), StatusKind.Warning)
                AppButton(
                    stringResource(R.string.home_weather_retry),
                    viewModel::refresh,
                    style = AppButtonStyle.Tonal,
                    icon = AppIcons.Sync,
                )
            }
        }

        WeatherPanel.Ready -> {
            s.now?.let { WeatherReadings(it) }
        }
    }
    if (explain) {
        LocationExplainSheet(onContinue = {
            explain = false
            gate.ask()
        }, onDismiss = { explain = false })
    }
}
