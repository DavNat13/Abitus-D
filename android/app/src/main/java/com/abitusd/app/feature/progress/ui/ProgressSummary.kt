package com.abitusd.app.feature.progress.ui

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.AppButtonStyle
import com.abitusd.app.core.designsystem.component.AppDropdown
import com.abitusd.app.core.designsystem.component.ChoiceOption
import com.abitusd.app.core.designsystem.icon.ProgressIcons
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.progress.domain.PeriodUnit

/** Weekly or monthly figures against the previous period, and the comparison of any two periods. */
@Composable
fun ProgressSummary(
    s: ProgressState,
    unit: PeriodUnit,
    onUnit: (PeriodUnit) -> Unit,
    openCompare: Boolean = false,
) {
    var comparing by rememberSaveable { mutableStateOf(openCompare) }
    val units =
        listOf(
            ChoiceOption(PeriodUnit.WEEK, stringResource(R.string.summary_this_week)),
            ChoiceOption(PeriodUnit.MONTH, stringResource(R.string.summary_this_month)),
        )
    AppDropdown(stringResource(R.string.summary_period), units, unit, { it?.let(onUnit) })
    ProgressMetrics(s.thisWeek, s.lastWeek)
    AppButton(
        stringResource(R.string.compare_open),
        { comparing = true },
        style = AppButtonStyle.Secondary,
        icon = ProgressIcons.Compare,
    )
    if (comparing) CompareSheet({ comparing = false })
}

@Composable
internal fun Hint(text: Int) {
    Text(stringResource(text), style = AppTheme.typography.body, color = AppTheme.colors.textSecondary)
}
