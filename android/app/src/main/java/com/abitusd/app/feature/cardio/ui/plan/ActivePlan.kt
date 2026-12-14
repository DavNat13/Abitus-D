package com.abitusd.app.feature.cardio.ui.plan

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.database.planning.ScheduledWorkoutEntity
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.AppButtonStyle
import com.abitusd.app.core.designsystem.component.ConfirmDialog
import com.abitusd.app.core.designsystem.component.GroupDivider
import com.abitusd.app.core.designsystem.component.GroupList
import com.abitusd.app.core.designsystem.component.GroupRow
import com.abitusd.app.core.designsystem.component.SectionCard
import com.abitusd.app.core.designsystem.component.SectionTitle
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.i18n.DistanceUnit
import com.abitusd.app.feature.cardio.domain.CardioWorkout
import com.abitusd.app.feature.cardio.domain.plan.PlanPaces
import com.abitusd.app.feature.cardio.domain.plan.PlanSpec
import com.abitusd.app.feature.cardio.domain.plan.RunningPlan
import com.abitusd.app.feature.cardio.ui.WorkoutLabels
import com.abitusd.app.feature.cardio.ui.hub.WorkoutBrief
import com.abitusd.app.feature.cardio.ui.hub.WorkoutDetailSheet
import java.time.LocalDate

/** The plan in course: progress, the next run, what comes after and how to leave it. */
@Composable
internal fun ActivePlan(
    days: List<ScheduledWorkoutEntity>,
    unit: DistanceUnit,
    onCancel: () -> Unit,
    onStart: (CardioWorkout) -> Unit,
) {
    val context = LocalContext.current
    var opened by remember { mutableStateOf<CardioWorkout?>(null) }
    var cancelling by remember { mutableStateOf(false) }
    val pending = days.filter { it.status == "planned" }
    val next = pending.first()
    val spec = next.cardioKey?.let { PlanSpec.parse(it) }?.first ?: return
    val total = RunningPlan.weeks(spec).size * spec.days
    SectionCard(
        stringResource(R.string.plan_active, PlanFormat.goal(context, spec.distance)),
        icon = AppIcons.Progression,
    ) {
        PlanText(stringResource(R.string.plan_progress, (total - pending.size).coerceAtLeast(0), total))
    }
    SectionCard(stringResource(R.string.plan_next), icon = AppIcons.Calendar) {
        PlanText(WorkoutLabels.name(context, next.cardioKey))
        PlanText(planDate(LocalDate.parse(next.date)), soft = true)
        PlanText(figures(context, next.cardioKey, unit))
        AppButton(stringResource(R.string.plan_open), { opened = RunningPlan.workout(next.cardioKey) })
    }
    val upcoming = pending.drop(1).take(SHOWN)
    if (upcoming.isNotEmpty()) {
        SectionTitle(stringResource(R.string.plan_upcoming))
        GroupList {
            upcoming.forEachIndexed { i, day ->
                val key = day.cardioKey ?: return@forEachIndexed
                if (i > 0) GroupDivider()
                GroupRow(
                    WorkoutLabels.name(context, key),
                    supporting = "${planDate(LocalDate.parse(day.date))}. ${figures(context, key, unit)}",
                    icon = AppIcons.Timer,
                    onClick = { opened = RunningPlan.workout(key) },
                )
            }
        }
    }
    AppButton(stringResource(R.string.plan_cancel), { cancelling = true }, style = AppButtonStyle.Text)
    opened?.let { w ->
        WorkoutDetailSheet(
            WorkoutLabels.name(context, w.key),
            WorkoutBrief.of(w),
            w.steps,
            summary = figures(context, w.key, unit),
            onContinue = {
                opened = null
                onStart(w)
            },
            onDismiss = { opened = null },
        )
    }
    if (cancelling) {
        ConfirmDialog(
            stringResource(R.string.plan_cancel_title),
            stringResource(R.string.plan_cancel_body),
            stringResource(R.string.plan_cancel),
            stringResource(R.string.plan_cancel_keep),
            {
                cancelling = false
                onCancel()
            },
            { cancelling = false },
        )
    }
}

private const val SHOWN = 6

private fun figures(
    context: Context,
    key: String,
    unit: DistanceUnit,
): String {
    val (spec, week, index) = PlanSpec.parse(key) ?: return ""
    val session = RunningPlan.weeks(spec).getOrNull(week)?.getOrNull(index) ?: return ""
    return sessionFigures(context, session, PlanPaces(spec.pace), unit)
}
