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

/** Strength-rep curve and effort distribution of one exercise (phase 6b, análisis). */
@Composable
internal fun ExerciseInsights(a: ExerciseAnalysis) {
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

private val BANDS =
    listOf(
        EffortBand.NEAR_FAILURE to R.string.insight_near,
        EffortBand.MODERATE to R.string.insight_moderate,
        EffortBand.EASY to R.string.insight_easy,
        EffortBand.UNKNOWN to R.string.insight_unknown,
    )
