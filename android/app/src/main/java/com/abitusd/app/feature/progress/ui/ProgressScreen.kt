package com.abitusd.app.feature.progress.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import com.abitusd.app.core.designsystem.component.AppBottomSheet
import com.abitusd.app.core.designsystem.component.InfoButton
import com.abitusd.app.core.designsystem.component.QuickTile
import com.abitusd.app.core.designsystem.component.ScreenHeader
import com.abitusd.app.core.designsystem.component.SkeletonListItem
import com.abitusd.app.core.designsystem.component.SectionTitle
import com.abitusd.app.core.designsystem.component.TileGrid
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.icon.ProgressIcons
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.progress.ui.home.ProgressAccess
import com.abitusd.app.feature.progress.ui.home.ProgressHeroCard
import com.abitusd.app.feature.progress.ui.home.ProgressSection
import com.abitusd.app.feature.progress.ui.home.ProgressTarget

/**
 * Progreso front page (redesign after Entrenar, 19f): the main card with the best news, two
 * shortcuts and one card per screen. Lists, charts and the body map live in their own screens;
 * as a tab it has no back arrow and the shell leaves room for the bar.
 */
@Composable
fun ProgressScreen(
    onOpen: (ProgressTarget) -> Unit,
    onTrain: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProgressViewModel = hiltViewModel(),
) {
    val s by viewModel.state.collectAsStateWithLifecycle()
    var settingsOpen by rememberSaveable { mutableStateOf(false) }
    if (settingsOpen) {
        AppBottomSheet(stringResource(R.string.progress_settings_title), { settingsOpen = false }) {
            AnalysisSettingsCard(s.settings, viewModel::settings)
        }
    }
    Column(
        modifier.fillMaxSize().background(AppTheme.colors.background).statusBarsPadding().verticalScroll(
            rememberScrollState(),
        ),
    ) {
        ScreenHeader(stringResource(R.string.nav_progress), subtitle = stringResource(R.string.pg_home_subtitle)) {
            Row {
                IconButton(onClick = { settingsOpen = true }) {
                    Icon(painterResource(AppIcons.Filter), stringResource(R.string.progress_settings_title))
                }
                InfoButton(ProgressInfo.progress)
            }
        }
        if (s.loading) {
            Column(
                Modifier.padding(start = AppSpacing.screenMargin, end = AppSpacing.screenMargin, bottom = AppSpacing.xl),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.md),
            ) {
                SkeletonListItem()
                SkeletonListItem()
                SkeletonListItem()
            }
            return@Column
        }
        Column(
            Modifier.padding(start = AppSpacing.screenMargin, end = AppSpacing.screenMargin, bottom = AppSpacing.xl),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.md),
        ) {
            ProgressHeroCard(s, onOpen, onTrain)
            SectionTitle(stringResource(R.string.pg_quick))
            ProgressQuick(onOpen)
            SectionTitle(stringResource(R.string.pg_explore))
            ProgressAccess(s, viewModel::isStagnant, onOpen)
        }
    }
}

/** The two things done most from here, side by side: compare two periods and log a measurement. */
@Composable
private fun ProgressQuick(onOpen: (ProgressTarget) -> Unit) {
    val items =
        listOf(
            Triple(ProgressIcons.Compare, stringResource(R.string.compare_open)) {
                onOpen(ProgressTarget(ProgressSection.SUMMARY, compare = true))
            },
            Triple(AppIcons.Add, stringResource(R.string.pg_quick_measure)) {
                onOpen(ProgressTarget(ProgressSection.MEASURES))
            },
        )
    TileGrid(items) { (icon, title, onClick), modifier -> QuickTile(icon, title, onClick, modifier) }
}
