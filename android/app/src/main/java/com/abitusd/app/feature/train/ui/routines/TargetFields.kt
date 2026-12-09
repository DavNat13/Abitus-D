package com.abitusd.app.feature.train.ui.routines

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppShapes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme

private val STEP_BUTTON = 48.dp

/** Soft tile of one target: small icon and one-line label above its [content]. */
@Composable
internal fun TargetTile(
    @DrawableRes icon: Int,
    label: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val colors = AppTheme.colors
    Column(
        modifier.background(colors.surfaceSoft, AppShapes.field).padding(AppSpacing.xs),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.xxs),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.xxs), verticalAlignment = Alignment.CenterVertically) {
            Icon(painterResource(icon), null, tint = colors.primary, modifier = Modifier.size(16.dp))
            Text(
                label,
                style = AppTheme.typography.caption,
                color = colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.clearAndSetSemantics {},
            )
        }
        content()
    }
}

/** Compact minus / value / plus row; an unset value shows a dash. */
@Composable
internal fun TargetStepper(
    label: String,
    value: Int?,
    minusDescription: String,
    plusDescription: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
) {
    val colors = AppTheme.colors
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        StepButton(AppIcons.Remove, minusDescription, onMinus)
        Text(
            value?.toString() ?: "–",
            style = AppTheme.typography.titleLarge,
            color = if (value == null) colors.textSecondary else colors.textPrimary,
            textAlign = TextAlign.Center,
            maxLines = 1,
            modifier = Modifier.weight(1f).semantics { contentDescription = "$label ${value ?: ""}" },
        )
        StepButton(AppIcons.Add, plusDescription, onPlus)
    }
}

@Composable
private fun StepButton(
    icon: Int,
    description: String,
    onClick: () -> Unit,
) {
    FilledTonalIconButton(
        onClick = onClick,
        modifier = Modifier.size(STEP_BUTTON),
        colors =
            IconButtonDefaults.filledTonalIconButtonColors(
                containerColor = AppTheme.colors.primaryContainer,
                contentColor = AppTheme.colors.onPrimaryContainer,
            ),
    ) { Icon(painterResource(icon), description) }
}
