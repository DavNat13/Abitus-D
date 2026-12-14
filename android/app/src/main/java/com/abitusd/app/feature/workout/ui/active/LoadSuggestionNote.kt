package com.abitusd.app.feature.workout.ui.active

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.AppButtonStyle
import com.abitusd.app.core.designsystem.theme.AppShapes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.workout.domain.Suggestion
import java.text.NumberFormat

/** The proposed load and why; nothing changes unless the person takes it. */
@Composable
internal fun LoadSuggestionNote(
    suggestion: Suggestion,
    onUse: () -> Unit,
    onIgnore: () -> Unit,
) {
    val colors = AppTheme.colors
    val kg = NumberFormat.getNumberInstance().format(suggestion.kg)
    val reason =
        if (suggestion.failed) {
            stringResource(R.string.suggest_failed)
        } else if (suggestion.missedReps > 0) {
            pluralStringResource(R.plurals.suggest_missed, suggestion.missedReps, suggestion.missedReps)
        } else {
            stringResource(R.string.suggest_reserve, suggestion.reserve ?: 0, suggestion.planned ?: 0)
        }
    Column(
        Modifier
            .fillMaxWidth()
            .clip(AppShapes.field)
            .background(colors.surfaceSoft)
            .padding(AppSpacing.sm),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.xxs),
    ) {
        Text(stringResource(R.string.suggest_title, kg), style = AppTheme.typography.label, color = colors.textPrimary)
        Text(reason, style = AppTheme.typography.caption, color = colors.textSecondary)
        Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
            AppButton(stringResource(R.string.suggest_use), onUse, Modifier.weight(1f), AppButtonStyle.Text)
            AppButton(stringResource(R.string.suggest_ignore), onIgnore, Modifier.weight(1f), AppButtonStyle.Text)
        }
    }
}
