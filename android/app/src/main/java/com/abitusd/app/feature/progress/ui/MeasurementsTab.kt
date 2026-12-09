package com.abitusd.app.feature.progress.ui

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.chart.LineChart
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.AppButtonStyle
import com.abitusd.app.core.designsystem.component.ConfirmDialog
import com.abitusd.app.core.designsystem.component.NumberField
import com.abitusd.app.core.designsystem.component.SectionCard
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.progress.domain.BodyTrends

/** Body measurements (11c): log today, weight trend with goal, and the saved records. */
@Composable
fun MeasurementsTab(vm: MeasurementsViewModel = hiltViewModel()) {
    val s by vm.state.collectAsStateWithLifecycle()
    MeasurementForm(vm::save)
    WeightTrendCard(s, vm::setGoal)
    HistoryCard(s, vm::delete)
}

@Composable
internal fun fmt(): (Double, Int) -> String {
    val locale = LocalConfiguration.current.locales[0]
    return { v, d -> String.format(locale, "%.${d}f", v) }
}

@Composable
private fun WeightTrendCard(
    s: MeasurementsState,
    onGoal: (Double?) -> Unit,
) {
    val f = fmt()
    val latest = s.weights.lastOrNull()?.value
    SectionCard(stringResource(R.string.measure_weight_trend), icon = AppIcons.Progress) {
        if (s.smoothed.size < 2) {
            Hint(R.string.measure_trend_empty)
        } else {
            LineChart(
                s.smoothed.map {
                    it.day * DAY_MS to it.value
                },
                { kg(it) },
                stringResource(R.string.measure_chart_desc, s.weights.size),
            )
        }
        val rate = s.rateKgWeek
        if (rate != null) Text(stringResource(R.string.measure_rate, f(rate, 2)), style = AppTheme.typography.body)
        if (rate != null && latest != null && BodyTrends.tooFast(rate, latest)) Hint(R.string.measure_too_fast)
        NumberField(s.goalKg, stringResource(R.string.measure_goal), { onGoal(it.toDoubleOrNull()) }, decimal = true)
        val goal = s.goalKg
        val weeks =
            if (latest != null && goal != null &&
                rate != null
            ) {
                BodyTrends.weeksToGoal(latest, goal, rate)
            } else {
                null
            }
        if (weeks !=
            null
        ) {
            Text(stringResource(R.string.measure_weeks_goal, f(weeks, 1)), style = AppTheme.typography.body)
        }
    }
}

private const val DAY_MS = 86_400_000L
