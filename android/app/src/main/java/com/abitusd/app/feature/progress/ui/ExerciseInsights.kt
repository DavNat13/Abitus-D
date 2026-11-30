package com.abitusd.app.feature.progress.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.GroupDivider
import com.abitusd.app.core.designsystem.component.GroupList
import com.abitusd.app.core.designsystem.component.GroupRow
import com.abitusd.app.core.designsystem.component.SectionTitle
import com.abitusd.app.feature.progress.data.ExerciseAnalysis
import com.abitusd.app.feature.progress.domain.EffortBand
import com.abitusd.app.feature.progress.domain.ExerciseProgress
import com.abitusd.app.feature.progress.domain.Metric

/** Strength-rep curve and effort distribution of one exercise (phase 6b, análisis). */
@Composable
internal fun ExerciseInsights(a: ExerciseAnalysis) {
    SessionsAndEfficiency(a)
    if (a.repCurve.isNotEmpty()) {
        SectionTitle(stringResource(R.string.insight_curve))
        GroupList {
            a.repCurve.forEachIndexed { i, r ->
                if (i > 0) GroupDivider()
                GroupRow(pluralStringResource(R.plurals.insight_reps, r.reps, r.reps), supporting = kg(r.loadKg))
            }
        }
    }
    val total = a.effort.values.sum()
    if (total > 0) {
        SectionTitle(stringResource(R.string.insight_effort))
        GroupList {
            BANDS.forEachIndexed { i, (band, label) ->
                if (i > 0) GroupDivider()
                val n = a.effort[band] ?: 0
                GroupRow(
                    stringResource(label),
                    supporting =
                        stringResource(
                            R.string.insight_share,
                            n,
                            n * PERCENT / total,
                        ),
                )
            }
        }
    }
}

private const val PERCENT = 100
private const val MIN_PER_H = 60.0

private fun unitOf(m: Metric) =
    when (m) {
        Metric.E1RM -> R.string.insight_unit_kg
        Metric.DURATION -> R.string.insight_unit_s
        Metric.REPS -> R.string.insight_unit_reps
    }

/** Last two sessions side by side and progress per hour trained (phase 6b, análisis). */
@Composable
private fun SessionsAndEfficiency(a: ExerciseAnalysis) {
    val metric = ExerciseProgress.metricOf(a.metricType)
    val last = a.points.lastOrNull() ?: return
    val first = a.points.first()
    SectionTitle(stringResource(R.string.insight_sessions))
    GroupList {
        a.points.getOrNull(a.points.size - 2)?.let { prev ->
            GroupRow(
                stringResource(R.string.insight_last_two),
                supporting =
                    stringResource(
                        R.string.insight_last_two_value,
                        formatValue(metric, last.value),
                        formatValue(metric, prev.value),
                    ),
            )
            GroupDivider()
        }
        val hours = a.minutes / MIN_PER_H
        val text =
            if (hours > 0 && a.points.size > 1) {
                val perHour = (last.value - first.value) / hours
                stringResource(R.string.insight_efficiency_value, perHour, stringResource(unitOf(metric)), hours)
            } else {
                stringResource(R.string.insight_efficiency_none)
            }
        GroupRow(stringResource(R.string.insight_efficiency), supporting = text)
    }
}

private val BANDS =
    listOf(
        EffortBand.NEAR_FAILURE to R.string.insight_near,
        EffortBand.MODERATE to R.string.insight_moderate,
        EffortBand.EASY to R.string.insight_easy,
        EffortBand.UNKNOWN to R.string.insight_unknown,
    )
