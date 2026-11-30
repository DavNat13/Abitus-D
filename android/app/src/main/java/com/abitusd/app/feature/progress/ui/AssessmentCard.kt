package com.abitusd.app.feature.progress.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.AppButtonStyle
import com.abitusd.app.core.designsystem.component.GroupDivider
import com.abitusd.app.core.designsystem.component.GroupList
import com.abitusd.app.core.designsystem.component.GroupRow
import com.abitusd.app.core.designsystem.component.SectionTitle
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.i18n.dayLabel
import com.abitusd.app.feature.progress.domain.ExerciseProgress
import com.abitusd.app.feature.progress.domain.Metric
import com.abitusd.app.feature.progress.ui.AssessmentViewModel.Companion.E1RM_PREFIX
import java.util.Locale

/** Periodic assessments in Medidas: reminder, button and each result against the previous one. */
@Composable
internal fun AssessmentCard(
    analyses: ProgressState,
    vm: AssessmentViewModel = hiltViewModel(),
) {
    val s by vm.state.collectAsStateWithLifecycle()
    val locale = LocalConfiguration.current.locales[0]
    val e1rm =
        analyses.analyses
            .filter { ExerciseProgress.metricOf(it.metricType) == Metric.E1RM }
            .mapNotNull { a -> a.records.bestE1rm?.let { a.exerciseId to it } }
            .toMap()
    val names = analyses.analyses.associate { it.exerciseId to it.name }
    SectionTitle(stringResource(R.string.assess_title))
    GroupList {
        val status =
            when {
                s.due -> stringResource(R.string.assess_due)
                else -> s.next?.let { stringResource(R.string.assess_next, dayLabel(it)) }
            }
        GroupRow(
            status ?: stringResource(R.string.assess_title),
            supporting =
                s.last?.let { stringResource(R.string.assess_last, dayLabel(it)) }
                    ?: stringResource(R.string.assess_hint),
            icon = AppIcons.Calendar,
        )
        s.deltas.forEach { d ->
            GroupDivider()
            val label =
                LABELS[d.key]?.let { stringResource(it) }
                    ?: stringResource(R.string.assess_e1rm, names[d.key.removePrefix(E1RM_PREFIX)].orEmpty())
            val now = show(d.key, d.value, locale)
            val text = d.previous?.let { stringResource(R.string.assess_value, now, show(d.key, it, locale)) } ?: now
            GroupRow(label, supporting = text)
        }
    }
    AppButton(
        stringResource(R.string.assess_new),
        { vm.assess(e1rm) },
        style = if (s.due) AppButtonStyle.Primary else AppButtonStyle.Tonal,
        icon = AppIcons.Check,
    )
}

/** Perimeters are stored in m and shown in cm; the rest are kg. */
private fun show(
    key: String,
    v: Double,
    locale: Locale,
): String =
    if (key.endsWith("_m")) {
        String.format(locale, "%.1f cm", v * CM)
    } else {
        String.format(locale, "%.1f kg", v)
    }

private const val CM = 100.0

private val LABELS =
    mapOf(
        AssessmentViewModel.KEY_WEIGHT to R.string.assess_weight,
        AssessmentViewModel.KEY_WAIST to R.string.assess_waist,
        AssessmentViewModel.KEY_CHEST to R.string.assess_chest,
        AssessmentViewModel.KEY_HIP to R.string.assess_hip,
        AssessmentViewModel.KEY_ARM to R.string.assess_arm,
        AssessmentViewModel.KEY_THIGH to R.string.assess_thigh,
    )
