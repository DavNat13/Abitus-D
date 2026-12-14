package com.abitusd.app.feature.cardio.ui.plan

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme

/** A name and its figure on one line; with large text the figure drops below. */
@Composable
internal fun PlanFigure(
    @StringRes label: Int,
    value: String,
) {
    FlowRow(
        Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.spacedBy(AppSpacing.xxxs),
    ) {
        Text(stringResource(label), style = AppTheme.typography.body, color = AppTheme.colors.textSecondary)
        Text(value, style = AppTheme.typography.titleMedium, color = AppTheme.colors.textPrimary)
    }
}
