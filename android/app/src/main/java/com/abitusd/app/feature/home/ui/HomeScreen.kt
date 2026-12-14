package com.abitusd.app.feature.home.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.GroupDivider
import com.abitusd.app.core.designsystem.component.GroupList
import com.abitusd.app.core.designsystem.component.GroupRow
import com.abitusd.app.core.designsystem.component.InfoButton
import com.abitusd.app.core.designsystem.component.ListItemCard
import com.abitusd.app.core.designsystem.component.ScreenHeader
import com.abitusd.app.core.designsystem.component.SectionTitle
import com.abitusd.app.core.designsystem.component.SkeletonListItem
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.core.i18n.dayLabel
import com.abitusd.app.feature.workout.ui.BrowseInfo
import com.abitusd.app.feature.workout.ui.WorkoutInfo
import com.abitusd.app.feature.workout.ui.tools.LoadCalculatorSheet

/**
 * Home (05d, Evolución 2026-11-29): the main card with today's or the next workout, this week as
 * one figure, and the tools. The header keeps two icons: help and profile.
 */
@Composable
fun HomeScreen(
    onOpenProfile: () -> Unit,
    onOpenClock: () -> Unit,
    onOpenWeather: () -> Unit,
    onGoTrain: () -> Unit,
    onGoCardio: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenSearch: () -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val s by viewModel.state.collectAsStateWithLifecycle()
    Column(
        modifier
            .fillMaxSize()
            .background(AppTheme.colors.background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState()),
    ) {
        ScreenHeader(stringResource(R.string.nav_home)) {
            InfoButton(BrowseInfo.home)
            IconButton(onClick = onOpenSearch) {
                Icon(
                    painterResource(AppIcons.Search),
                    stringResource(R.string.search_title),
                    tint = AppTheme.colors.textPrimary,
                )
            }
            IconButton(onClick = onOpenProfile) {
                Icon(
                    painterResource(AppIcons.Profile),
                    stringResource(R.string.home_open_profile),
                    tint = AppTheme.colors.textPrimary,
                )
            }
        }
        Column(
            Modifier.padding(start = AppSpacing.screenMargin, end = AppSpacing.screenMargin, bottom = AppSpacing.xl),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            com.abitusd.app.core.update
                .UpdateRow()
            if (s.loading) {
                repeat(SKELETON_ROWS) { SkeletonListItem() }
                return@Column
            }
            HomeMain(s, onGoTrain, onGoCardio)
            val todayTraining = s.today.any { !it.activeRest && it.status != STATUS_DONE }
            s.next?.takeIf { todayTraining }?.let { next ->
                ListItemCard(
                    next.title(),
                    if (next.cardioKey != null) onGoCardio else onGoTrain,
                    icon = AppIcons.Calendar,
                    meta = stringResource(R.string.home_next, dayLabel(next.date)),
                )
            }
            HomeWeatherCard(onOpenWeather)
            SectionTitle(stringResource(R.string.home_week))
            HomeWeek(s)
            var calculating by rememberSaveable { mutableStateOf(false) }
            SectionTitle(stringResource(R.string.home_tools))
            GroupList {
                GroupRow(
                    stringResource(R.string.clock_title),
                    supporting = stringResource(R.string.home_clock_supporting),
                    icon = AppIcons.Timer,
                    onClick = onOpenClock,
                )
                GroupDivider()
                GroupRow(
                    stringResource(R.string.load_calc_title),
                    supporting = stringResource(R.string.load_calc_help),
                    icon = AppIcons.Calculator,
                    onClick = { calculating = true },
                )
            }
            if (calculating) LoadCalculatorSheet { calculating = false }
        }
    }
}

private const val SKELETON_ROWS = 3
