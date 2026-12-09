package com.abitusd.app.feature.train.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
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
    onOpenProgram: (String?) -> Unit,
    onSection: (TrainSection) -> Unit,
) {
    val colors = AppTheme.colors
    val title: @Composable () -> Unit = { SectionTitleBlock(section) }
    val header: LazyListScope.() -> Unit = { item(key = "section-title") { title() } }
    Column(Modifier.fillMaxSize().background(colors.background).safeDrawingPadding()) {
        IconButton(onClick = onBack, modifier = Modifier.padding(start = AppSpacing.xs, top = AppSpacing.xs)) {
            Icon(painterResource(AppIcons.Back), stringResource(R.string.common_back), tint = colors.textPrimary)
        }
        when (section) {
            TrainSection.ROUTINES -> {
                RoutinesTab(onOpenRoutine, { onSection(TrainSection.TEMPLATES) }, header)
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
                TemplatesSection(header)
            }
        }
    }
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
