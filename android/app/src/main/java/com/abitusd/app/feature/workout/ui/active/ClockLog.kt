package com.abitusd.app.feature.workout.ui.active

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppShapes
import com.abitusd.app.core.designsystem.theme.AppSizes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.workout.domain.failed
import com.abitusd.app.feature.workout.domain.TimelineEvent

/** The story of the session, newest first, with the time of each moment since the start. */
@Composable
internal fun ClockLog(
    events: List<TimelineEvent>,
    blocks: List<ExerciseBlock>,
    startedAt: Long,
) {
    val colors = AppTheme.colors
    Text(
        stringResource(R.string.clock_log),
        style = AppTheme.typography.titleMedium,
        color = colors.textPrimary,
        modifier = Modifier.fillMaxWidth(),
    )
    events.forEachIndexed { index, event ->
        val block = blocks.firstOrNull { b -> b.sets.any { it.id == event.setId } }
        val number = block?.sets?.indexOfFirst { it.id == event.setId }?.plus(1)
        val title =
            when {
                event.amrap -> stringResource(R.string.clock_log_amrap_end)
                event.restEnd -> stringResource(R.string.clock_log_rest_end)
                number != null -> {
                    val missed = block.sets.firstOrNull { it.id == event.setId }?.failed == true
                    val line = if (missed) R.string.clock_log_set_failed else R.string.clock_log_set
                    stringResource(line, block.name, number)
                }
                else -> stringResource(R.string.clock_log_start)
            }
        val icon =
            when {
                event.restEnd -> AppIcons.Rest
                number != null -> AppIcons.Check
                else -> AppIcons.Start
            }
        val value = block?.sets?.firstOrNull { it.id == event.setId }?.let { setSummary(it).takeUnless { _ -> it.failed } }
        // Time since the moment before: what the set or the rest took.
        val lap = events.getOrNull(index + 1)?.let { "+" + elapsed(it.at, event.at) }
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            Box(
                Modifier
                    .size(AppSizes.headerBadge)
                    .background(
                        if (number != null) colors.successContainer else colors.primaryContainer,
                        AppShapes.pill,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                val tint = if (number != null) colors.successText else colors.onPrimaryContainer
                Icon(painterResource(icon), null, Modifier.size(AppSizes.iconSmall), tint = tint)
            }
            Column(Modifier.weight(1f)) {
                Text(title, style = AppTheme.typography.label, color = colors.textPrimary)
                val detail = listOfNotNull(value?.ifBlank { null }, lap).joinToString("  ")
                if (detail.isNotEmpty()) {
                    Text(detail, style = AppTheme.typography.caption, color = colors.textSecondary)
                }
            }
            val since = elapsed(startedAt, event.at)
            Text(since, style = AppTheme.typography.caption, color = colors.textSecondary)
        }
    }
}
