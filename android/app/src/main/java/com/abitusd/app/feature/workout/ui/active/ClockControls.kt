package com.abitusd.app.feature.workout.ui.active

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppShapes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme

/** Seconds less and more, then restart, a big pause or resume, and skip. */
@Composable
internal fun ClockControls(
    paused: Boolean,
    accent: Color,
    actions: ClockActions,
) {
    val colors = AppTheme.colors
    Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
        STEPS.forEach { step ->
            val text = if (step > 0) "+$step" else step.toString()
            Box(
                Modifier
                    // Grows with large text: "-15" must never be cut.
                    .sizeIn(minWidth = AppSpacing.xxl, minHeight = AppSpacing.xxl)
                    .clip(AppShapes.pill)
                    .background(if (step > 0) colors.primaryContainer else colors.surfaceSoft)
                    .clickable(role = Role.Button) { actions.onAdjust(step) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text,
                    Modifier.padding(horizontal = AppSpacing.xs),
                    style = AppTheme.typography.titleMedium,
                    color = colors.textPrimary,
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
    }
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Round(AppIcons.Reset, stringResource(R.string.clock_restart_short), colors.surfaceSoft, accent, actions.onRestart)
        Round(
            if (paused) AppIcons.Start else AppIcons.Pause,
            stringResource(if (paused) R.string.clock_resume else R.string.clock_pause),
            accent,
            colors.onPrimary,
            actions.onPause,
            MAIN,
        )
        Round(AppIcons.Skip, stringResource(R.string.rest_skip), colors.surfaceSoft, accent, actions.onSkip)
    }
}

@Composable
private fun Round(
    icon: Int,
    label: String,
    container: Color,
    content: Color,
    onClick: () -> Unit,
    size: Int = SIDE,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier
                .size(size.dp)
                .clip(AppShapes.pill)
                .background(container)
                .clickable(role = Role.Button, onClick = onClick)
                .semantics { contentDescription = label },
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(icon), null, tint = content)
        }
        Text(label, style = AppTheme.typography.caption, color = AppTheme.colors.textSecondary)
    }
}

private val STEPS = listOf(-15, -5, 5, 15)
private const val MAIN = 80
private const val SIDE = 56
