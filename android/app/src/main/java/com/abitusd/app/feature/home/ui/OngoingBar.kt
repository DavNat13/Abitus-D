package com.abitusd.app.feature.home.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.icon.CardioIcons
import com.abitusd.app.core.designsystem.theme.AppSizes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.cardio.domain.Ongoing
import com.abitusd.app.feature.cardio.ui.CardioLabels

/** The bar hides on the tab whose main card already shows the same activity. */
internal fun ongoingBarVisible(
    ongoing: Ongoing?,
    tab: MainTab,
): Boolean =
    when (ongoing) {
        null -> false
        is Ongoing.Gym -> tab != MainTab.TRAIN
        else -> tab != MainTab.CARDIO
    }

/**
 * Persistent bar of 05-UI-UX.md above the bottom bar: the activity in progress and a way back to it
 * from any section. Cardio uses its warm container, the gym session the brand one.
 */
@Composable
internal fun OngoingBar(
    ongoing: Ongoing,
    onOpen: () -> Unit,
) {
    val colors = AppTheme.colors
    val gym = ongoing is Ongoing.Gym
    val container = if (gym) colors.primaryContainer else colors.cardioContainer
    val content = if (gym) colors.onPrimaryContainer else colors.onCardioContainer
    val icon =
        when (ongoing) {
            is Ongoing.Gps -> CardioIcons.of(ongoing.activity.key)
            is Ongoing.Pool -> CardioIcons.of("pool")
            is Ongoing.Gym -> AppIcons.Train
        }
    val text =
        when (ongoing) {
            is Ongoing.Gps -> {
                stringResource(R.string.ongoing_gps, stringResource(CardioLabels.name(ongoing.activity)))
            }

            is Ongoing.Pool -> {
                stringResource(R.string.ongoing_pool, ongoing.lengths)
            }

            is Ongoing.Gym -> {
                ongoing.title.takeIf { it.isNotBlank() }?.let { stringResource(R.string.ongoing_gym, it) }
                    ?: stringResource(R.string.ongoing_gym_untitled)
            }
        }
    val hint = stringResource(R.string.ongoing_return_hint)
    Row(
        Modifier
            .fillMaxWidth()
            .background(container)
            .clickable(onClickLabel = hint, role = Role.Button, onClick = onOpen)
            .heightIn(min = AppSizes.touchTarget)
            .padding(horizontal = AppSpacing.screenMargin, vertical = AppSpacing.xs),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(icon), null, tint = content, modifier = Modifier.size(AppSizes.iconSmall))
        Text(
            text,
            style = AppTheme.typography.label,
            color = content,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Text(stringResource(R.string.ongoing_return), style = AppTheme.typography.label, color = content)
        Icon(painterResource(AppIcons.ChevronRight), null, tint = content, modifier = Modifier.size(AppSizes.iconSmall))
    }
}
