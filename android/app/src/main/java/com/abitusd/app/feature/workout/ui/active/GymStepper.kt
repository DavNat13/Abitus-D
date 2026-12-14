package com.abitusd.app.feature.workout.ui.active

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.theme.AppShapes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme

/** One value with a big button on each side, so it can be changed without the keyboard. */
@Composable
internal fun GymStepper(
    label: String,
    value: String,
    onStep: (Int) -> Unit,
) {
    val colors = AppTheme.colors
    Column(
        Modifier
            .fillMaxWidth()
            .clip(AppShapes.card)
            .background(colors.surfaceSoft)
            .padding(AppSpacing.sm),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(label, style = AppTheme.typography.label, color = colors.textSecondary)
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GymRound("-", stringResource(R.string.gym_less, label)) { onStep(-1) }
            Text(
                value,
                Modifier.weight(1f),
                style = AppTheme.typography.displayNumeric,
                color = colors.textPrimary,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
            GymRound("+", stringResource(R.string.gym_more, label)) { onStep(1) }
        }
    }
}

/** A large round button; [description] is what a screen reader says instead of the sign. */
@Composable
internal fun GymRound(
    text: String,
    description: String,
    onClick: () -> Unit,
) {
    Box(
        Modifier
            .size(SIZE.dp)
            .clip(AppShapes.pill)
            .background(AppTheme.colors.primaryContainer)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = AppTheme.typography.headline, color = AppTheme.colors.onPrimaryContainer)
    }
}

private const val SIZE = 64
