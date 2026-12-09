package com.abitusd.app.feature.cardio.ui.hub

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppBottomSheet
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.CompactTextButton
import com.abitusd.app.core.designsystem.component.NumberField
import com.abitusd.app.core.designsystem.component.SectionCard
import com.abitusd.app.core.designsystem.component.SegmentedTabs
import com.abitusd.app.core.designsystem.component.VolumeBars
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.motion.rememberAnimatedFraction
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.core.i18n.UnitConversion
import com.abitusd.app.feature.cardio.domain.Period
import com.abitusd.app.feature.cardio.ui.CardioFormat
import com.abitusd.app.feature.cardio.ui.CardioLabels
import com.abitusd.app.feature.cardio.ui.summary.Line
import java.time.format.DateTimeFormatter

/** This week (11g B5, C): distance against the weekly goal, activities, time and streak of weeks. */
@Composable
fun WeekCard(viewModel: PeriodsViewModel = hiltViewModel()) {
    val s by viewModel.state.collectAsStateWithLifecycle()
    var editing by rememberSaveable { mutableStateOf(false) }
    val unit = s.settings.unit
    val unitLabel = stringResource(CardioLabels.unit(unit))
    val week = s.week
    SectionCard(stringResource(R.string.cardio_this_week), icon = AppIcons.Calendar) {
        Line(
            stringResource(R.string.cardio_distance),
            stringResource(R.string.cardio_value_unit, CardioFormat.distance(week.distanceM, unit), unitLabel),
        )
        s.settings.weeklyGoalM?.let { goal ->
            val fraction = rememberAnimatedFraction((week.distanceM / goal).toFloat())
            LinearProgressIndicator(
                progress = { fraction },
                modifier = Modifier.fillMaxWidth(),
                color = AppTheme.colors.cardio,
                trackColor = AppTheme.colors.cardioContainer,
            )
            Line(
                stringResource(R.string.cardio_goal),
                stringResource(R.string.cardio_value_unit, CardioFormat.distance(goal, unit), unitLabel),
            )
        }
        Line(stringResource(R.string.cardio_activities), week.count.toString())
        Line(stringResource(R.string.cardio_moving_time), CardioFormat.duration(week.movingS.toLong()))
        Line(stringResource(R.string.cardio_streak), s.streak.toString())
        CompactTextButton(stringResource(R.string.cardio_goal_edit), { editing = true })
    }
    if (editing) {
        var value by rememberSaveable {
            mutableStateOf(s.settings.weeklyGoalM?.let { UnitConversion.distanceFromMeters(it, unit) })
        }
        AppBottomSheet(stringResource(R.string.cardio_goal), { editing = false }) {
            NumberField(value, stringResource(R.string.cardio_goal_field, unitLabel), {
                value =
                    it.replace(',', '.').toDoubleOrNull()
            }, decimal = true)
            AppButton(stringResource(R.string.cardio_manual_save), {
                viewModel.setGoal(value)
                editing = false
            }, icon = AppIcons.Check)
        }
    }
}

/** Distance by week, month or year (11g B2). */
@Composable
fun PeriodsCard(viewModel: PeriodsViewModel = hiltViewModel()) {
    val s by viewModel.state.collectAsStateWithLifecycle()
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val period = Period.entries[tab]
    val totals = s.totals.getValue(period)
    if (totals.none { it.count > 0 }) return
    val unit = s.settings.unit
    val format =
        DateTimeFormatter.ofPattern(
            if (period ==
                Period.YEAR
            ) {
                "yyyy"
            } else if (period == Period.MONTH) {
                "MMM"
            } else {
                "d MMM"
            },
        )
    SectionCard(stringResource(R.string.cardio_progress), icon = AppIcons.Progression) {
        SegmentedTabs(
            listOf(
                stringResource(R.string.cardio_period_week),
                stringResource(R.string.cardio_period_month),
                stringResource(R.string.cardio_period_year),
            ),
            tab,
            { tab = it },
        )
        val unitLabel = stringResource(CardioLabels.unit(unit))
        val distances =
            totals.map {
                stringResource(R.string.cardio_value_unit, CardioFormat.distance(it.distanceM, unit), unitLabel)
            }
        VolumeBars(
            totals.map { it.start.format(format) to UnitConversion.distanceFromMeters(it.distanceM, unit) },
            barColors = totals.map { AppTheme.colors.cardio },
            labels = distances,
        )
        val total = totals.sumOf { it.distanceM }
        Line(
            stringResource(R.string.cardio_total),
            stringResource(
                R.string.cardio_value_unit,
                CardioFormat.distance(total, unit),
                unitLabel,
            ),
        )
        Line(
            stringResource(R.string.cardio_gain),
            stringResource(R.string.cardio_meters, totals.sumOf { it.gainM }.toInt()),
        )
    }
}
