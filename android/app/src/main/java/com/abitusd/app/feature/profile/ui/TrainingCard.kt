package com.abitusd.app.feature.profile.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppCard
import com.abitusd.app.core.designsystem.component.GroupDivider
import com.abitusd.app.core.designsystem.component.GroupList
import com.abitusd.app.core.designsystem.component.GroupRow
import com.abitusd.app.core.designsystem.component.InfoPill
import com.abitusd.app.core.designsystem.component.InlineEmpty
import com.abitusd.app.core.designsystem.component.SectionTitle
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.progress.domain.TrainingAgeCalc
import com.abitusd.app.feature.progress.domain.TrainingLevel
import java.time.format.DateTimeFormatter

/** Level and training age with the data behind them, and the highlighted records (18b item 4). */
@Composable
fun TrainingCard(viewModel: TrainingViewModel = hiltViewModel()) {
    val s by viewModel.state.collectAsStateWithLifecycle()
    val age = s.age ?: return
    val colors = AppTheme.colors
    val locale = LocalConfiguration.current.locales[0]
    SectionTitle(stringResource(R.string.training_title))
    AppCard {
        Column(Modifier.padding(AppSpacing.md), verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
            if (age.level == TrainingLevel.NONE) {
                InlineEmpty(AppIcons.Progress, stringResource(R.string.training_none))
                return@Column
            }
            InfoPill(stringResource(LEVELS.getValue(age.level)), emphasized = true)
            val evidence =
                listOfNotNull(
                    age.firstSession?.let {
                        stringResource(
                            R.string.training_since,
                            it.format(DateTimeFormatter.ofPattern("MMMM yyyy", locale)),
                            age.loggedMonths ?: 0,
                        )
                    },
                    age.reportedYears?.let { stringResource(R.string.training_reported, it) },
                    stringResource(
                        R.string.training_frequency,
                        String.format(locale, "%.1f", age.perWeek),
                        TrainingAgeCalc.WINDOW_WEEKS,
                    ),
                )
            evidence.forEach { Text(it, style = AppTheme.typography.body, color = colors.textSecondary) }
            Text(
                stringResource(R.string.training_rule),
                style = AppTheme.typography.caption,
                color = colors.textSecondary,
            )
        }
    }
    if (s.records.isNotEmpty()) {
        SectionTitle(stringResource(R.string.training_records))
        GroupList {
            s.records.forEachIndexed { index, r ->
                if (index > 0) GroupDivider()
                GroupRow(
                    r.name,
                    supporting =
                        stringResource(
                            R.string.progress_record_e1rm,
                            String.format(locale, "%.1f kg", r.bestE1rm),
                        ),
                    icon = AppIcons.Progression,
                )
            }
        }
    }
    BodyweightRecordsSection(s.bodyweight)
}

private val LEVELS =
    mapOf(
        TrainingLevel.BEGINNER to R.string.training_level_beginner,
        TrainingLevel.INTERMEDIATE to R.string.training_level_intermediate,
        TrainingLevel.ADVANCED to R.string.training_level_advanced,
    )
