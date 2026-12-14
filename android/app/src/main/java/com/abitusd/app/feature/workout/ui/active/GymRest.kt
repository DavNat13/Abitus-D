package com.abitusd.app.feature.workout.ui.active

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppShapes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme

/** The rest, big enough to read from the bar, with what comes after it. */
@Composable
internal fun GymRest(
    left: Long,
    total: Int,
    next: String?,
    onAdjust: (Int) -> Unit,
) {
    RestRing(
        fraction = if (total > 0) left.toFloat() / total else 0f,
        time = clockText(left),
        caption = stringResource(R.string.gym_resting),
        icon = AppIcons.Rest,
        color = AppTheme.colors.primary,
    )
    Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.lg)) {
        GymRound("-15", stringResource(R.string.gym_less_rest)) { onAdjust(-STEP) }
        GymRound("+15", stringResource(R.string.gym_more_rest)) { onAdjust(STEP) }
    }
    next?.let {
        Column(
            Modifier
                .fillMaxWidth()
                .clip(AppShapes.card)
                .background(AppTheme.colors.surfaceSoft)
                .padding(AppSpacing.md),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                stringResource(R.string.gym_next_title),
                style = AppTheme.typography.label,
                color = AppTheme.colors.textSecondary,
            )
            Text(
                it,
                style = AppTheme.typography.titleMedium,
                color = AppTheme.colors.textPrimary,
                textAlign = TextAlign.Center,
            )
        }
    }
}

private const val STEP = 15
