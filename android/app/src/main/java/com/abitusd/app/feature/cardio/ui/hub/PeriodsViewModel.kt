package com.abitusd.app.feature.cardio.ui.hub

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abitusd.app.core.database.AbitusDatabase
import com.abitusd.app.core.i18n.UnitConversion
import com.abitusd.app.feature.cardio.data.CardioPrefs
import com.abitusd.app.feature.cardio.data.CardioSettings
import com.abitusd.app.feature.cardio.domain.CardioDay
import com.abitusd.app.feature.cardio.domain.CardioPeriods
import com.abitusd.app.feature.cardio.domain.Period
import com.abitusd.app.feature.cardio.domain.PeriodTotal
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject

data class PeriodsState(
    val settings: CardioSettings = CardioSettings(),
    val week: PeriodTotal = PeriodTotal(LocalDate.now(), 0.0, 0, 0.0, 0),
    val streak: Int = 0,
    val totals: Map<Period, List<PeriodTotal>> = Period.entries.associateWith { emptyList() },
    /** Distance of each day of this week, first day first (19e). */
    val weekDays: List<Pair<LocalDate, Double>> = emptyList(),
)

@HiltViewModel
class PeriodsViewModel
    @Inject
    constructor(
        database: AbitusDatabase,
        private val prefs: CardioPrefs,
    ) : ViewModel() {
        private val zone = ZoneId.systemDefault()
        val state =
            combine(database.cardioDao().history(), prefs.settings) { rows, settings ->
                val today = LocalDate.now()
                val days =
                    rows.map {
                        val t = it.track
                        CardioDay(
                            Instant.ofEpochMilli(it.startedAt).atZone(zone).toLocalDate(),
                            t.distanceM,
                            t.movingDurationS,
                            t.elevationGainM ?: 0.0,
                        )
                    }
                val totals = Period.entries.associateWith { CardioPeriods.totals(days, it, today, COUNTS.getValue(it)) }
                PeriodsState(
                    settings,
                    totals.getValue(Period.WEEK).last(),
                    CardioPeriods.weekStreak(days, today),
                    totals,
                    CardioPeriods.weekDays(days, today),
                )
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MS), PeriodsState())

        /** Weekly distance goal in the unit shown; empty or zero removes it. */
        fun setGoal(value: Double?) {
            val s = prefs.settings.value
            val meters =
                value?.takeIf { it > 0 }?.let {
                    UnitConversion
                        .distanceToMeters(
                            it,
                            s.unit,
                        ).coerceAtMost(MAX_GOAL_M)
                }
            prefs.set(s.copy(weeklyGoalM = meters))
        }

        private companion object {
            const val STOP_MS = 5_000L
            const val MAX_GOAL_M = 1_000_000.0
            val COUNTS = mapOf(Period.WEEK to 8, Period.MONTH to 6, Period.YEAR to 3)
        }
    }
