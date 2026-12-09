package com.abitusd.app.feature.train.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.HeroCard
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppShapes
import com.abitusd.app.core.designsystem.theme.AppSizes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.core.i18n.dayLabel
import com.abitusd.app.feature.cardio.ui.CardioFormat
import com.abitusd.app.feature.cardio.ui.CardioHero
import com.abitusd.app.feature.cardio.ui.Metric
import com.abitusd.app.feature.train.ui.WorkoutActions

/**
 * Main card of Entrenar: continue the session running, start today's planned one or, with
 * nothing pending, this week on the brand gradient (as Cardio), which opens the calendar.
 */
@Composable
internal fun TrainHeroCard(
    s: TrainHomeState,
    workout: WorkoutActions,
    onOpenCalendar: () -> Unit,
) {
    when (s.hero) {
        TrainHero.ACTIVE -> {
            HeroCard(
                stringResource(R.string.workout_in_progress),
                s.activeTitle.orEmpty(),
                stringResource(R.string.workout_continue),
                workout.onContinue,
            )
        }

        TrainHero.TODAY -> {
            val today = s.today
            HeroCard(stringResource(R.string.workout_today), s.todayName, stringResource(R.string.workout_start), {
                workout.onStart(today?.routineId, today?.id)
            })
        }

        TrainHero.WEEK -> {
            TrainWeekHero(s, onOpenCalendar)
        }
    }
}

@Composable
private fun TrainWeekHero(
    s: TrainHomeState,
    onOpen: () -> Unit,
) {
    val c = AppTheme.colors
    val next = s.next?.let { dayLabel(it) } ?: stringResource(R.string.train_week_none)
    CardioHero(
        Metric(stringResource(R.string.train_week_sessions), s.week.sessions.toString()),
        listOf(
            Metric(stringResource(R.string.train_week_time), CardioFormat.duration(s.week.seconds)),
            Metric(stringResource(R.string.train_week_next), next),
        ),
        Modifier
            .clip(AppShapes.hero)
            .clickable(onClickLabel = stringResource(R.string.train_week_open), role = Role.Button, onClick = onOpen),
        stackOnLargeText = true,
    ) {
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
                stringResource(R.string.train_week_title),
                style = AppTheme.typography.titleMedium,
                color = c.onHero,
                modifier = Modifier.weight(1f),
            )
            Icon(painterResource(AppIcons.ChevronRight), null, tint = c.onHero)
        }
    }
}
