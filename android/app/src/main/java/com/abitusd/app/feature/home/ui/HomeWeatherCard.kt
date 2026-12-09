package com.abitusd.app.feature.home.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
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
import com.abitusd.app.core.designsystem.component.AppCard
import com.abitusd.app.core.designsystem.component.GroupList
import com.abitusd.app.core.designsystem.component.GroupRow
import com.abitusd.app.core.designsystem.component.SectionTitle
import com.abitusd.app.core.designsystem.component.SkeletonListItem
import com.abitusd.app.core.designsystem.component.StatusBanner
import com.abitusd.app.core.designsystem.component.StatusKind
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.cardio.ui.hub.LocationExplainSheet
import com.abitusd.app.feature.cardio.ui.hub.rememberLocationGate

/** Weather for training on Inicio (Open-Meteo), refreshed every 5 minutes while it is shown. */
@Composable
fun HomeWeatherCard(
    onOpenWeather: () -> Unit,
    viewModel: HomeWeatherViewModel = hiltViewModel(),
) {
    val s by viewModel.state.collectAsStateWithLifecycle()
    var explain by remember { mutableStateOf(false) }
    val gate = rememberLocationGate { granted -> viewModel.onPermissionResult(granted) }
    val title = stringResource(R.string.home_weather_title)
    when (s.panel) {
        WeatherPanel.Off -> Unit

        WeatherPanel.Loading -> SkeletonListItem()

        WeatherPanel.NeedsLocation -> {
            Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                SectionTitle(title)
                AppCard {
                    Column(Modifier.padding(AppSpacing.md), verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                        Text(
                            stringResource(R.string.home_weather_need_location),
                            style = AppTheme.typography.body,
                            color = AppTheme.colors.textSecondary,
                        )
                        AppButton(stringResource(R.string.home_weather_allow), { explain = true }, icon = AppIcons.Check)
                    }
                }
            }
        }

        WeatherPanel.Unavailable -> {
            Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                SectionTitle(title)
                AppCard {
                    Column(Modifier.padding(AppSpacing.md), verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                        StatusBanner(stringResource(R.string.home_weather_unavailable), StatusKind.Warning)
                        AppButton(
                            stringResource(R.string.home_weather_retry),
                            viewModel::refresh,
                            style = AppButtonStyle.Tonal,
                            icon = AppIcons.Sync,
                        )
                    }
                }
            }
        }

        WeatherPanel.Ready -> {
            Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                SectionTitle(title)
                s.now?.let { WeatherReadings(it, s.place, s.updatedAt, s.busy, viewModel::refresh) }
                GroupList {
                    GroupRow(
                        stringResource(R.string.weather_detail_open),
                        onClick = onOpenWeather,
                    )
                }
            }
        }
    }
    if (explain) {
        LocationExplainSheet(onContinue = {
            explain = false
            gate.ask()
        }, onDismiss = { explain = false })
    }
}
