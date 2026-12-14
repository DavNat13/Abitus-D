package com.abitusd.app.feature.home.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import com.abitusd.app.feature.cardio.ui.WorkoutLabels
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppCard
import com.abitusd.app.core.designsystem.component.EmptyState
import com.abitusd.app.core.designsystem.component.HeroCard
import com.abitusd.app.core.designsystem.component.InlineEmpty
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.motion.rememberAnimatedFraction
import com.abitusd.app.core.designsystem.theme.AppShapes
import com.abitusd.app.core.designsystem.theme.AppSizes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.core.designsystem.theme.LightAppColors
import com.abitusd.app.core.i18n.dayLabel

/**
 * Main card (05d, Evolución 2026-11-29): today's workout when there is one; otherwise one line
 * about today and the next workout as the main card, so Home is useful on rest days too.
 */
@Composable
internal fun HomeMain(
    s: HomeState,
    onGoTrain: () -> Unit,
    onGoCardio: () -> Unit,
) {
    val colors = AppTheme.colors
    val all = s.today.filterNot { it.activeRest }
    val training = all.filter { it.status != STATUS_DONE }
    if (training.isNotEmpty()) {
        HeroCard(
            stringResource(R.string.home_today),
            training.first().title(),
            stringResource(if (training.first().cardioKey != null) R.string.home_go_cardio else R.string.home_go_train),
            if (training.first().cardioKey != null) onGoCardio else onGoTrain,
        ) {
            if (training.size > 1) {
                Text(
                    stringResource(R.string.home_more_today, training.size - 1),
                    style = AppTheme.typography.body,
                    color = LightAppColors.onPrimary,
                )
            }
        }
        return
    }
    val line =
        when {
            all.isNotEmpty() -> stringResource(R.string.home_done_today, all.first().title())
            s.today.any { it.activeRest } -> stringResource(R.string.home_active_rest_line)
            else -> stringResource(R.string.home_rest_line)
        }
    val next = s.next
    // Without a next workout, one message only: the line when something happened today,
    // otherwise the empty state with its action (review, 19c).
    if (next != null || all.isNotEmpty() || s.today.isNotEmpty()) {
        Text(line, style = AppTheme.typography.body, color = colors.textSecondary)
    }
    if (next == null) {
        if (s.today.isNotEmpty()) return
        EmptyState(
            AppIcons.Calendar,
            stringResource(R.string.home_rest_day),
            actionLabel = stringResource(R.string.home_plan),
            onAction = onGoTrain,
        )
    } else {
        HeroCard(
            stringResource(R.string.home_next, dayLabel(next.date)),
            next.title(),
            stringResource(R.string.home_view_plan),
            if (next.cardioKey != null) onGoCardio else onGoTrain,
        )
    }
}

/** This week as one large figure with a progress bar and what is left, in words. */
@Composable
internal fun HomeWeek(s: HomeState) {
    val colors = AppTheme.colors
    if (s.weekPlanned == 0) {
        AppCard {
            InlineEmpty(
                AppIcons.Today,
                stringResource(R.string.home_week_none),
                Modifier.padding(AppSpacing.md),
            )
        }
        return
    }
    val value = stringResource(R.string.home_week_value, s.weekDone, s.weekPlanned)
    val left = (s.weekPlanned - s.weekDone).coerceAtLeast(0)
    val fraction = rememberAnimatedFraction(s.weekDone.toFloat() / s.weekPlanned)
    val leftText = pluralStringResource(R.plurals.home_week_left, left, left)
    val label = stringResource(R.string.home_week_label)
    AppCard(Modifier.semantics(mergeDescendants = true) { contentDescription = "$label, $value. $leftText" }) {
        Column(Modifier.padding(AppSpacing.md), verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
            Text(
                label,
                style = AppTheme.typography.label,
                color = colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(value, style = AppTheme.typography.stat, color = colors.textPrimary)
            LinearProgressIndicator(
                progress = { fraction },
                modifier = Modifier.fillMaxWidth().height(AppSizes.volumeBar).clip(AppShapes.pill),
                color = colors.success,
                trackColor = colors.surfaceSoft,
                drawStopIndicator = {},
                gapSize = AppSizes.none,
            )
            Text(leftText, style = AppTheme.typography.caption, color = colors.textSecondary)
        }
    }
}

internal const val STATUS_DONE = "done"

@Composable
internal fun HomeWorkout.title(): String =
    cardioKey?.let { WorkoutLabels.name(LocalContext.current, it) } ?: routineName
