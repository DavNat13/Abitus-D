package com.abitusd.app.feature.train.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.InfoButton
import com.abitusd.app.core.designsystem.component.ScreenInfo
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.data.ui.ImportInfo
import com.abitusd.app.feature.train.ui.TrainInfo
import com.abitusd.app.feature.train.ui.calendar.CalendarTab
import com.abitusd.app.feature.train.ui.home.TrainSection
import com.abitusd.app.feature.train.ui.programs.ProgramsTab
import com.abitusd.app.feature.train.ui.routines.RoutinesTab
import com.abitusd.app.feature.workout.ui.hub.BlockProgressCard

/**
 * One screen of the Entrenar tab (as the Cardio ones): back arrow, then title and subtitle that
 * scroll with the list the tab used to show, reused as it was.
 */
@Composable
fun TrainSectionScreen(
    section: TrainSection,
    onBack: () -> Unit,
    onOpenRoutine: (String?) -> Unit,
    onTrain: (String) -> Unit,
    onOpenProgram: (String?) -> Unit,
    onSection: (TrainSection) -> Unit,
    onAthlete: () -> Unit,
) {
    val colors = AppTheme.colors
    val title: @Composable () -> Unit = { SectionTitleBlock(section) }
    val header: LazyListScope.() -> Unit = { item(key = "section-title") { title() } }
    Column(Modifier.fillMaxSize().background(colors.background).safeDrawingPadding()) {
        Row(
            Modifier.fillMaxWidth().padding(start = AppSpacing.xs, end = AppSpacing.xs, top = AppSpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(painterResource(AppIcons.Back), stringResource(R.string.common_back), tint = colors.textPrimary)
            }
            Spacer(Modifier.weight(1f))
            InfoButton(section.info())
        }
        when (section) {
            TrainSection.ROUTINES -> {
                RoutinesTab(onOpenRoutine, onTrain, { onSection(TrainSection.TEMPLATES) }, header)
            }

            TrainSection.PROGRAMS -> {
                ProgramsTab(onOpenProgram, {
                    header()
                    item(key = "block-progress") { BlockProgressCard() }
                })
            }

            TrainSection.CALENDAR -> {
                CalendarTab(top = title)
            }

            TrainSection.TEMPLATES -> {
                TemplatesSection(header, onAthlete)
            }
        }
    }
}

private fun TrainSection.info(): ScreenInfo =
    when (this) {
        TrainSection.ROUTINES -> ImportInfo.routines
        TrainSection.PROGRAMS -> TrainInfo.programs
        TrainSection.CALENDAR -> TrainInfo.calendar
        TrainSection.TEMPLATES -> TrainInfo.templates
    }

/** Title and subtitle of the screen, as in FormScreen. */
@Composable
private fun SectionTitleBlock(section: TrainSection) {
    val colors = AppTheme.colors
    Column(Modifier.padding(bottom = AppSpacing.xs), verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
        Text(
            stringResource(section.title),
            style = AppTheme.typography.headline,
            color = colors.textPrimary,
            modifier = Modifier.semantics { heading() },
        )
        Text(stringResource(section.subtitle), style = AppTheme.typography.body, color = colors.textSecondary)
    }
}
