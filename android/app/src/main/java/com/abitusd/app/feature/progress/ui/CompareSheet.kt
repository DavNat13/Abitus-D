package com.abitusd.app.feature.progress.ui

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abitusd.app.R
import com.abitusd.app.core.database.progress.RangeTotals
import com.abitusd.app.core.designsystem.component.AppBottomSheet
import com.abitusd.app.core.designsystem.component.AppDropdown
import com.abitusd.app.core.designsystem.component.ButtonRow
import com.abitusd.app.core.designsystem.component.ChoiceOption
import com.abitusd.app.core.designsystem.component.GroupDivider
import com.abitusd.app.core.designsystem.component.GroupList
import com.abitusd.app.core.designsystem.component.GroupRow
import com.abitusd.app.core.designsystem.component.InlineEmpty
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.progress.domain.Period
import com.abitusd.app.feature.progress.domain.Periods
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Compare two weeks, months or program blocks; each row shows both values and the change. */
@Composable
internal fun CompareSheet(
    onDismiss: () -> Unit,
    viewModel: CompareViewModel = hiltViewModel(),
) {
    val s by viewModel.state.collectAsStateWithLifecycle()
    val locale = LocalConfiguration.current.locales[0]
    AppBottomSheet(stringResource(R.string.compare_title), onDismiss) {
        val kinds = KIND_LABELS.map { (k, label) -> ChoiceOption(k, stringResource(label)) }
        AppDropdown(stringResource(R.string.compare_what), kinds, s.kind, { it?.let(viewModel::setKind) })
        if (s.options.size < 2) {
            InlineEmpty(AppIcons.Calendar, stringResource(R.string.compare_no_blocks))
            return@AppBottomSheet
        }
        val options = s.options.mapIndexed { i, p -> ChoiceOption(i, label(p, locale)) }
        ButtonRow(
            first = {
                AppDropdown(
                    stringResource(R.string.compare_a),
                    options,
                    s.left,
                    { i -> i?.let(viewModel::setLeft) },
                    it,
                )
            },
            second = {
                AppDropdown(
                    stringResource(R.string.compare_b),
                    options,
                    s.right,
                    { i -> i?.let(viewModel::setRight) },
                    it,
                )
            },
        )
        val a = s.leftTotals
        val b = s.rightTotals
        if (a == null || b == null) return@AppBottomSheet
        GroupList {
            rows(a, b).forEachIndexed { index, (label, x, y) ->
                if (index > 0) GroupDivider()
                GroupRow(
                    stringResource(label),
                    supporting =
                        stringResource(
                            R.string.compare_row,
                            fmt(x, locale),
                            fmt(y, locale),
                            change(x, y, locale),
                        ),
                )
            }
        }
        Text(
            stringResource(R.string.compare_note),
            style = AppTheme.typography.caption,
            color = AppTheme.colors.textSecondary,
        )
    }
}

private fun rows(
    a: RangeTotals,
    b: RangeTotals,
) = listOf(
    Triple(R.string.progress_sessions, a.sessions.toDouble(), b.sessions.toDouble()),
    Triple(R.string.progress_sets, a.sets.toDouble(), b.sets.toDouble()),
    Triple(R.string.progress_volume, a.volumeKg, b.volumeKg),
    Triple(R.string.progress_minutes, a.minutes.toDouble(), b.minutes.toDouble()),
)

private fun fmt(
    v: Double,
    locale: Locale,
) = String.format(locale, "%,.0f", v)

@Composable
private fun change(
    a: Double,
    b: Double,
    locale: Locale,
): String =
    Periods.percent(a, b)?.let { stringResource(R.string.compare_change, String.format(locale, "%+.0f", it)) }
        ?: stringResource(R.string.compare_no_base)

private fun label(
    p: Period,
    locale: Locale,
): String {
    val f = DateTimeFormatter.ofPattern("d MMM yyyy", locale)
    return "${p.start.format(f)} - ${p.end.minusDays(1).format(f)}"
}

private val KIND_LABELS =
    listOf(
        CompareKind.WEEK to R.string.compare_weeks,
        CompareKind.MONTH to R.string.compare_months,
        CompareKind.BLOCK to R.string.compare_blocks,
    )
