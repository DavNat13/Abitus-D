package com.abitusd.app.feature.cardio.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.motion.rememberAnimatedFraction
import com.abitusd.app.core.designsystem.theme.AppShapes
import com.abitusd.app.core.designsystem.theme.AppSizes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.cardio.ui.CardioFormat
import com.abitusd.app.feature.cardio.ui.CardioHero
import com.abitusd.app.feature.cardio.ui.CardioLabels
import com.abitusd.app.feature.cardio.ui.Metric
import com.abitusd.app.feature.cardio.ui.hub.PeriodsViewModel

/**
 * Main card of the cardio front page (05f, CardioHero): this week's distance with the goal,
 * activities, time and streak. Opens the "Esta semana" screen.
 */
@Composable
internal fun WeekHero(
    onOpen: () -> Unit,
    viewModel: PeriodsViewModel = hiltViewModel(),
) {
    val s by viewModel.state.collectAsStateWithLifecycle()
    val c = AppTheme.colors
    val unit = s.settings.unit
    val unitLabel = stringResource(CardioLabels.unit(unit))
    val week = s.week
    CardioHero(
        Metric(stringResource(R.string.cardio_distance), CardioFormat.distance(week.distanceM, unit), unitLabel),
        listOf(
            Metric(stringResource(R.string.cardio_activities), week.count.toString()),
            Metric(stringResource(R.string.cardio_moving_time), CardioFormat.duration(week.movingS.toLong())),
            Metric(stringResource(R.string.cardio_streak), s.streak.toString()),
        ),
        Modifier
            .clip(AppShapes.hero)
            .clickable(onClickLabel = stringResource(R.string.cardio_week_open), role = Role.Button, onClick = onOpen),
        stackOnLargeText = true,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
            ) {
                Icon(
                    painterResource(AppIcons.Week),
                    null,
                    tint = c.heroAccent,
                    modifier = Modifier.size(AppSizes.iconSmall),
                )
                Text(
                    stringResource(R.string.cardio_this_week),
                    style = AppTheme.typography.titleMedium,
                    color = c.onHero,
                    modifier = Modifier.weight(1f),
                )
                Icon(painterResource(AppIcons.ChevronRight), null, tint = c.onHero)
            }
            s.settings.weeklyGoalM?.let { goal ->
                val fraction = rememberAnimatedFraction((week.distanceM / goal).toFloat())
                LinearProgressIndicator(
                    progress = { fraction },
                    modifier = Modifier.fillMaxWidth(),
                    color = c.heroAccent,
                    trackColor = c.heroStart,
                )
                Text(
                    stringResource(
                        R.string.cardio_week_goal_progress,
                        CardioFormat.distance(week.distanceM, unit),
                        CardioFormat.distance(goal, unit),
                        unitLabel,
                    ),
                    style = AppTheme.typography.caption,
                    color = c.onHero,
                )
            }
        }
    }
}
