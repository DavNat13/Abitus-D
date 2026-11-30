package com.abitusd.app.feature.progress.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppBottomSheet
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.AppButtonStyle
import com.abitusd.app.core.designsystem.component.AppCard
import com.abitusd.app.core.designsystem.component.GroupDivider
import com.abitusd.app.core.designsystem.component.GroupList
import com.abitusd.app.core.designsystem.component.GroupRow
import com.abitusd.app.core.designsystem.component.InlineEmpty
import com.abitusd.app.core.designsystem.component.SectionTitle
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme

/** Streaks, weekly goal and what to train today, each with the figure behind it (phase 6b). */
@Composable
internal fun HabitsCard(viewModel: HabitsViewModel = hiltViewModel()) {
    val s by viewModel.state.collectAsStateWithLifecycle()
    val st = s.streaks ?: return
    var pausing by rememberSaveable { mutableStateOf(false) }
    val locale = LocalConfiguration.current.locales[0]
    SectionTitle(
        stringResource(
            R.string.habits_title,
        ),
        actionLabel = stringResource(R.string.habits_pause),
        onAction = {
            pausing =
                true
        },
    )
    GroupList {
        GroupRow(
            stringResource(R.string.habits_goal, st.thisWeek, st.goal),
            supporting = stringResource(R.string.habits_goal_hint),
            icon = AppIcons.Today,
        )
        GroupDivider()
        GroupRow(
            pluralStringResource(R.plurals.habits_streak, st.strict, st.strict),
            supporting = pluralStringResource(R.plurals.habits_tolerant, st.tolerant, st.tolerant),
            icon = AppIcons.Progression,
        )
        if (s.paused) {
            GroupDivider()
            GroupRow(stringResource(R.string.habits_paused), icon = AppIcons.Rest)
        }
    }
    SectionTitle(stringResource(R.string.habits_today))
    if (s.trainToday.isEmpty()) {
        AppCard {
            InlineEmpty(
                AppIcons.Check,
                stringResource(R.string.habits_today_none),
                Modifier.padding(AppSpacing.md),
            )
        }
    } else {
        GroupList {
            s.trainToday.forEachIndexed { i, m ->
                if (i > 0) GroupDivider()
                GroupRow(
                    m.name,
                    supporting =
                        stringResource(
                            R.string.habits_muscle_line,
                            String.format(locale, "%.1f", m.sets),
                            s.minSets,
                            String.format(locale, "%.1f", m.perWeek),
                        ),
                    icon = AppIcons.Muscles,
                )
            }
        }
    }
    if (pausing) PauseSheet({ weeks, reason -> viewModel.pause(weeks, reason) }, { pausing = false })
}

@Composable
private fun PauseSheet(
    onPause: (Int, String) -> Unit,
    onDismiss: () -> Unit,
) {
    val reason = stringResource(R.string.habits_pause_reason)
    AppBottomSheet(stringResource(R.string.habits_pause), onDismiss) {
        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
            Text(
                stringResource(R.string.habits_pause_body),
                style = AppTheme.typography.body,
                color = AppTheme.colors.textSecondary,
            )
            listOf(1, 2).forEach { weeks ->
                AppButton(
                    pluralStringResource(R.plurals.habits_pause_weeks, weeks, weeks),
                    {
                        onPause(weeks, reason)
                        onDismiss()
                    },
                    style = AppButtonStyle.Tonal,
                    icon = AppIcons.Rest,
                )
            }
        }
    }
}
