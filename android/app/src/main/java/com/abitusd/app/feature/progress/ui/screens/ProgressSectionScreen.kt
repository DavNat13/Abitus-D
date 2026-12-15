package com.abitusd.app.feature.progress.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.abitusd.app.core.designsystem.component.FormScreen
import com.abitusd.app.core.designsystem.component.InfoButton
import com.abitusd.app.feature.progress.ui.HabitsCard
import com.abitusd.app.feature.progress.ui.LoadCard
import com.abitusd.app.feature.progress.ui.MeasurementsTab
import com.abitusd.app.feature.progress.ui.ProgressHistory
import com.abitusd.app.feature.progress.ui.SkillsTab
import com.abitusd.app.feature.progress.ui.body.BalanceTab
import com.abitusd.app.feature.progress.ui.body.BodyTab
import com.abitusd.app.feature.progress.ui.home.ProgressSection
import com.abitusd.app.feature.progress.ui.home.ProgressTarget

/** Navigation of the Progreso screens, passed down from the shell. */
data class ProgressActions(
    val onBack: () -> Unit,
    val onOpen: (ProgressTarget) -> Unit,
    val onOpenSession: (String) -> Unit,
    val onOpenHistory: () -> Unit,
    val onTrain: () -> Unit,
)

/**
 * One screen of the Progreso tab (as the Entrenar ones): back arrow and its own info button, then
 * the title and the single main block it is about.
 */
@Composable
fun ProgressSectionScreen(
    target: ProgressTarget,
    actions: ProgressActions,
) {
    val section = target.section
    FormScreen(
        title = stringResource(section.title),
        subtitle = stringResource(section.subtitle),
        onBack = actions.onBack,
        info = { InfoButton(ProgressSectionInfo.of(section)) },
    ) {
        when (section) {
            ProgressSection.SUMMARY,
            ProgressSection.EXERCISES,
            ProgressSection.TRENDS,
            ProgressSection.RECORDS,
            ProgressSection.ASSESS,
            ProgressSection.GOALS,
            -> {
                AnalysisSection(target, actions)
            }

            ProgressSection.SKILLS -> {
                SkillsTab()
            }

            ProgressSection.HABITS -> {
                HabitsCard()
            }

            ProgressSection.LOAD -> {
                LoadCard()
            }

            ProgressSection.HISTORY -> {
                ProgressHistory(actions.onOpenSession, actions.onOpenHistory)
            }

            ProgressSection.BODY -> {
                BodyTab()
            }

            ProgressSection.BALANCE -> {
                BalanceTab()
            }

            ProgressSection.MEASURES -> {
                MeasurementsTab()
            }
        }
    }
}
