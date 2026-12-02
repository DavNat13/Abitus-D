package com.abitusd.app.feature.cardio.ui.hub

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.abitusd.app.R
import com.abitusd.app.core.database.AbitusDatabase
import com.abitusd.app.core.designsystem.chart.LineChart
import com.abitusd.app.core.designsystem.component.InfoPill
import com.abitusd.app.core.designsystem.component.SectionCard
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.cardio.domain.FitnessDay
import com.abitusd.app.feature.cardio.domain.FitnessModel
import com.abitusd.app.feature.cardio.ui.summary.Line
import com.abitusd.app.feature.progress.domain.Load
import com.abitusd.app.feature.progress.domain.LoadSession
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import kotlin.math.roundToInt

/** Fitness and fatigue of the last 90 days from every session with effort (gym and cardio). */
@HiltViewModel
class FormViewModel
    @Inject
    constructor(
        database: AbitusDatabase,
    ) : ViewModel() {
        private val zone = ZoneId.systemDefault()
        val days =
            database
                .sessionDao()
                .finishedSessions()
                .map { sessions ->
                    val today = LocalDate.now()
                    val load =
                        sessions
                            .mapNotNull { s ->
                                Load.srpe(LoadSession(s.startedAt, s.endedAt, s.sessionRpe))?.let {
                                    s.startedAt to
                                        it
                                }
                            }.groupBy(
                                { Instant.ofEpochMilli(it.first).atZone(zone).toLocalDate() },
                                { it.second.toDouble() },
                            ).mapValues { it.value.sum() }
                    FitnessModel.series(load, today.minusDays(HISTORY_DAYS), today).takeLast(SHOWN_DAYS)
                }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MS), emptyList())

        private companion object {
            const val HISTORY_DAYS = 180L
            const val SHOWN_DAYS = 90
            const val STOP_MS = 5_000L
        }
    }

/** Form card (11g B1): fitness over time, today's fitness, fatigue and form with its meaning. */
@Composable
fun FormCard(viewModel: FormViewModel = hiltViewModel()) {
    val days by viewModel.days.collectAsStateWithLifecycle()
    val today = days.lastOrNull() ?: return
    if (days.none { it.fitness > 0 }) return
    SectionCard(stringResource(R.string.cardio_form_title), icon = AppIcons.Progression) {
        InfoPill(stringResource(formLabel(today)), emphasized = true)
        LineChart(
            days
                .mapIndexed {
                    i,
                    d,
                    ->
                    i.toLong() to d.fitness
                }.filterIndexed { i, _ -> (days.lastIndex - i) % WEEK == 0 },
            { it.roundToInt().toString() },
            stringResource(R.string.cardio_form_chart),
            color = AppTheme.colors.cardio,
        )
        Line(stringResource(R.string.cardio_fitness), today.fitness.roundToInt().toString())
        Line(stringResource(R.string.cardio_fatigue), today.fatigue.roundToInt().toString())
        Line(stringResource(R.string.cardio_form), today.form.roundToInt().toString())
        Line(stringResource(R.string.cardio_source), stringResource(R.string.cardio_form_source))
    }
}

/**
 * Orientative reading of form relative to fitness (sRPE units differ from power-based scores, so
 * fixed point limits do not apply): above +5 % rested, below -30 % heavy fatigue, between building.
 */
private fun formLabel(d: FitnessDay): Int {
    val ratio = if (d.fitness > 0) d.form / d.fitness else 0.0
    return when {
        ratio > REST_SHARE -> R.string.cardio_form_fresh
        ratio < TIRED_SHARE -> R.string.cardio_form_tired
        else -> R.string.cardio_form_building
    }
}

private const val REST_SHARE = 0.05
private const val WEEK = 7
private const val TIRED_SHARE = -0.3
