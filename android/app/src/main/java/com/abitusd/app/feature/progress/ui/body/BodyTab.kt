package com.abitusd.app.feature.progress.ui.body

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppBottomSheet
import com.abitusd.app.core.designsystem.component.AppDropdown
import com.abitusd.app.core.designsystem.component.ChoiceOption
import com.abitusd.app.core.designsystem.component.SectionCard
import com.abitusd.app.core.designsystem.component.SegmentedTabs
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppColors
import com.abitusd.app.core.designsystem.theme.AppTheme

/** Body screen (09d): front and back maps by weekly sets per muscle, with exact values and a legend. */
@Composable
fun BodyTab(vm: BodyViewModel = hiltViewModel()) {
    val s by vm.state.collectAsStateWithLifecycle()
    val female by vm.female.collectAsStateWithLifecycle()
    val colors = AppTheme.colors
    var selected by rememberSaveable { mutableStateOf<String?>(null) }
    var front by rememberSaveable { mutableStateOf(true) }
    BodyPeriodPicker(s, vm::setPeriod)
    val colorOf = { key: String ->
        s.byKey[key]?.takeIf { it.perWeek > 0.0 }?.let { statusColor(status(it.perWeek, s.minSets, s.maxSets), colors) }
    }
    SectionCard(stringResource(R.string.body_map), icon = AppIcons.Muscles) {
        SegmentedTabs(
            listOf(stringResource(R.string.body_front_short), stringResource(R.string.body_back_short)),
            if (front) 0 else 1,
            { front = it == 0 },
        )
        BodyMap(
            female,
            front,
            colorOf,
            selected,
            stringResource(if (front) R.string.body_front else R.string.body_back),
            { selected = it },
            Modifier.fillMaxWidth(),
        )
        Legend(s.minSets, s.maxSets)
        Text(stringResource(R.string.body_deep_muscle_note), style = AppTheme.typography.caption)
    }
    selected?.let { key ->
        val m = s.byKey[key]
        AppBottomSheet(m?.name ?: stringResource(R.string.body_no_sets), { selected = null }) {
            Text(
                stringResource(R.string.body_detail, perWeek(m?.perWeek ?: 0.0), perWeek(m?.previousPerWeek ?: 0.0)),
                style = AppTheme.typography.body,
            )
        }
    }
    BodyVolumeList(s) { selected = it }
}

@Composable
private fun perWeek(v: Double) = String.format(LocalConfiguration.current.locales[0], "%.1f", v)

internal const val LOW = 0
private const val IN_RANGE = 1
private const val HIGH = 2

internal fun status(
    perWeek: Double,
    min: Int,
    max: Int,
) = when {
    perWeek < min -> LOW
    perWeek > max -> HIGH
    else -> IN_RANGE
}

internal fun statusColor(
    status: Int,
    c: AppColors,
): Color =
    when (status) {
        LOW -> c.dataLow
        HIGH -> c.dataHigh
        else -> c.dataInRange
    }

internal val STATUS_LABELS =
    listOf(
        LOW to R.string.body_low,
        IN_RANGE to R.string.body_in_range,
        HIGH to R.string.body_high,
    )

/** Period of the body screens: last week, last four weeks or last year. */
@Composable
internal fun BodyPeriodPicker(
    s: BodyState,
    onPeriod: (BodyPeriod) -> Unit,
) {
    val periods = BodyPeriod.entries.map { ChoiceOption(it, stringResource(PERIOD_LABELS.getValue(it))) }
    AppDropdown(stringResource(R.string.body_period), periods, s.period, { it?.let(onPeriod) })
}

private val PERIOD_LABELS =
    mapOf(
        BodyPeriod.WEEK to R.string.body_week,
        BodyPeriod.MONTH to R.string.body_month,
        BodyPeriod.YEAR to R.string.body_year,
    )
