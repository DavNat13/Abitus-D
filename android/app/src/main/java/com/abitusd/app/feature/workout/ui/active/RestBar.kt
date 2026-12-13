package com.abitusd.app.feature.workout.ui.active

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppShapes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme

/** The minimized clock: time left and skip; a tap opens the clock again. */
@Composable
internal fun RestBar(
    endsAt: Long,
    onOpen: () -> Unit,
    onSkip: () -> Unit,
) {
    val left = restLeft(endsAt, rememberNow())
    if (left <= 0) return
    val colors = AppTheme.colors
    Row(
        Modifier
            .fillMaxWidth()
            .padding(AppSpacing.sm)
            .clip(AppShapes.card)
            .background(colors.primaryContainer)
            .clickable(role = Role.Button, onClick = onOpen)
            .padding(horizontal = AppSpacing.md, vertical = AppSpacing.xxs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painterResource(if (endsAt < 0) AppIcons.Pause else AppIcons.Rest),
            null,
            Modifier.padding(end = AppSpacing.xs),
            tint = colors.onPrimaryContainer,
        )
        Text(
            stringResource(R.string.workout_rest_left, clockText(left)),
            style = AppTheme.typography.titleMedium,
            color = colors.onPrimaryContainer,
            modifier = Modifier.weight(1f),
        )
        TextButton(onClick = onSkip) { Text(stringResource(R.string.rest_skip), style = AppTheme.typography.label) }
    }
}
