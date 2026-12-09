package com.abitusd.app.feature.progress.ui.home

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
import androidx.compose.ui.platform.LocalConfiguration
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
import com.abitusd.app.core.designsystem.theme.LightAppColors
import com.abitusd.app.feature.cardio.ui.CardioHero
import com.abitusd.app.feature.cardio.ui.Metric
import com.abitusd.app.feature.progress.ui.ProgressState
import com.abitusd.app.feature.progress.ui.verdictLine
import kotlin.math.roundToLong

/**
 * Main card of Progreso on the brand blue: the exercise that improves most, with the data behind
 * it; without one, this week in three figures; without any data, an invitation to train.
 */
@Composable
internal fun ProgressHeroCard(
    s: ProgressState,
    onOpen: (ProgressTarget) -> Unit,
    onTrain: () -> Unit,
) {
    when (ProgressHomeFacts.hero(s.analyses, s.thisWeek, s.trained.size)) {
        ProgressHero.IMPROVING -> {
            val best = ProgressHomeFacts.best(s.analyses) ?: return
            HeroCard(
                stringResource(R.string.pg_hero_up),
                best.name,
                stringResource(R.string.pg_hero_up_action),
                { onOpen(ProgressTarget(ProgressSection.EXERCISES, best.exerciseId)) },
            ) {
                Text(verdictLine(best), style = AppTheme.typography.body, color = LightAppColors.onPrimary)
            }
        }

        ProgressHero.WEEK -> {
            ProgressWeekHero(s) { onOpen(ProgressTarget(ProgressSection.SUMMARY)) }
        }

        ProgressHero.EMPTY -> {
            HeroCard(
                stringResource(R.string.nav_progress),
                stringResource(R.string.pg_hero_empty),
                stringResource(R.string.pg_go_train),
                onTrain,
            ) {
                Text(
                    stringResource(R.string.pg_hero_empty_hint),
                    style = AppTheme.typography.body,
                    color = LightAppColors.onPrimary,
                )
            }
        }
    }
}

@Composable
private fun ProgressWeekHero(
    s: ProgressState,
    onOpen: () -> Unit,
) {
    val c = AppTheme.colors
    val locale = LocalConfiguration.current.locales[0]
    val week = s.thisWeek
    val number = { v: Long -> String.format(locale, "%,d", v) }
    CardioHero(
        Metric(stringResource(R.string.progress_sessions), number(week?.sessions?.toLong() ?: 0)),
        listOf(
            Metric(stringResource(R.string.progress_sets), number(week?.sets?.toLong() ?: 0)),
            Metric(stringResource(R.string.progress_volume), number(week?.volumeKg?.roundToLong() ?: 0)),
        ),
        Modifier
            .clip(AppShapes.hero)
            .clickable(onClickLabel = stringResource(R.string.pg_hero_open), role = Role.Button, onClick = onOpen),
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
                stringResource(R.string.summary_this_week),
                style = AppTheme.typography.titleMedium,
                color = c.onHero,
                modifier = Modifier.weight(1f),
            )
            Icon(painterResource(AppIcons.ChevronRight), null, tint = c.onHero)
        }
    }
}
