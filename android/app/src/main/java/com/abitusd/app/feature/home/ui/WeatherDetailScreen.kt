package com.abitusd.app.feature.home.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.AppButtonStyle
import com.abitusd.app.core.designsystem.component.AppCard
import com.abitusd.app.core.designsystem.component.InfoButton
import com.abitusd.app.core.designsystem.component.SkeletonListItem
import com.abitusd.app.core.designsystem.component.StatusBanner
import com.abitusd.app.core.designsystem.component.StatusKind
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppShapes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.core.designsystem.theme.LightAppColors
import com.abitusd.app.feature.auth.ui.AuthTrackBand
import com.abitusd.app.feature.cardio.ui.hub.LocationExplainSheet
import com.abitusd.app.feature.cardio.ui.hub.rememberLocationGate
import com.abitusd.app.feature.workout.ui.BrowseInfo

private val SheetOverlap = 24.dp
private const val SKELETON_ROWS = 3

/** Full weather page opened from Inicio: now, the next hours, the 7-day outlook and every reading. */
@Composable
fun WeatherDetailScreen(
    onBack: () -> Unit,
    viewModel: WeatherDetailViewModel = hiltViewModel(),
) {
    val s by viewModel.state.collectAsStateWithLifecycle()
    var explain by remember { mutableStateOf(false) }
    val gate = rememberLocationGate { granted -> viewModel.onPermissionResult(granted) }
    val colors = AppTheme.colors
    Column(
        Modifier
            .fillMaxSize()
            .background(colors.background)
            .verticalScroll(rememberScrollState()),
    ) {
        Spacer(Modifier.windowInsetsTopHeight(WindowInsets.statusBars).fillMaxWidth().background(colors.background))
        Box(Modifier.fillMaxWidth()) {
            AuthTrackBand(stringResource(R.string.weather_detail_title), onBack)
            Box(Modifier.align(Alignment.TopEnd).padding(AppSpacing.xxs)) {
                InfoButton(BrowseInfo.weather, LightAppColors.onHero)
            }
        }
        Column(
            Modifier
                .offset(y = -SheetOverlap)
                .fillMaxWidth()
                .clip(AppShapes.sheet)
                .background(colors.background)
                .padding(
                    start = AppSpacing.screenMargin,
                    end = AppSpacing.screenMargin,
                    top = AppSpacing.md,
                    bottom = AppSpacing.xl,
                ),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            when (s.panel) {
                WeatherDetailPanel.Loading -> repeat(SKELETON_ROWS) { SkeletonListItem() }
                WeatherDetailPanel.NeedsLocation -> NeedsLocation { explain = true }
                WeatherDetailPanel.Unavailable -> Unavailable(viewModel::refresh)
                WeatherDetailPanel.Ready -> {
                    val now = s.now
                    val detail = s.detail
                    if (now != null && detail != null) {
                        WeatherDetailContent(now, detail, s.place, s.updatedAt, s.busy, viewModel::refresh)
                    }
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

@Composable
private fun NeedsLocation(onAllow: () -> Unit) {
    AppCard {
        Column(Modifier.padding(AppSpacing.md), verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
            Text(
                stringResource(R.string.home_weather_need_location),
                style = AppTheme.typography.body,
                color = AppTheme.colors.textSecondary,
            )
            AppButton(stringResource(R.string.home_weather_allow), onAllow, icon = AppIcons.Check)
        }
    }
}

@Composable
private fun Unavailable(onRetry: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
        StatusBanner(stringResource(R.string.weather_detail_unavailable), StatusKind.Warning)
        AppButton(
            stringResource(R.string.home_weather_retry),
            onRetry,
            style = AppButtonStyle.Tonal,
            icon = AppIcons.Sync,
        )
    }
}
