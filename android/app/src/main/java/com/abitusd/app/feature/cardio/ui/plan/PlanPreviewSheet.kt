package com.abitusd.app.feature.cardio.ui.plan

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.database.athlete.AthleteProfileEntity
import com.abitusd.app.core.designsystem.component.AppBottomSheet
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.AppButtonStyle
import com.abitusd.app.core.designsystem.component.ButtonRow
import com.abitusd.app.core.designsystem.component.StatusBanner
import com.abitusd.app.core.designsystem.component.StatusKind
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.icon.InfoIcons
import com.abitusd.app.core.i18n.DistanceUnit
import com.abitusd.app.feature.cardio.domain.plan.DatedSession
import com.abitusd.app.feature.cardio.domain.plan.PlanCalendar
import com.abitusd.app.feature.cardio.domain.plan.PlanMetrics
import com.abitusd.app.feature.cardio.domain.plan.PlanPaces
import com.abitusd.app.feature.cardio.domain.plan.PlanReach
import com.abitusd.app.feature.cardio.domain.plan.RunningPlan
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.TextStyle

/** The whole plan before accepting it: every week and session, rest days and warnings. */
@Composable
internal fun PlanPreviewSheet(
    profile: AthleteProfileEntity,
    answers: PlanAnswers,
    unit: DistanceUnit,
    onDismiss: () -> Unit,
    onAccept: (List<DatedSession>) -> Unit,
) {
    val spec = answers.spec(profile)
    val reach = PlanReach.of(spec)
    val weeks = remember(spec) { RunningPlan.weeks(spec) }
    val today = LocalDate.now()
    val start = PlanCalendar.start(today, answers.target, weeks.size)
    val dated =
        remember(spec, answers.weekdays, start, answers.target) {
            PlanCalendar.dates(spec, answers.weekdays, start, answers.target)
        }
    val end = dated.last().date
    val paces = PlanPaces(spec.pace)
    val amounts = weeks.map { PlanMetrics.week(it, paces) }
    val longest = weeks.flatten().maxOf { PlanMetrics.of(it, paces).seconds }
    val locale = LocalConfiguration.current.locales[0]
    val rest =
        DayOfWeek.entries
            .filterNot { it in answers.weekdays }
            .joinToString(", ") { it.getDisplayName(TextStyle.FULL, locale) }
    AppBottomSheet(
        stringResource(R.string.plan_active, PlanFormat.goal(LocalContext.current, spec.distance)),
        onDismiss,
        icon = AppIcons.Calendar,
        footer = {
            ButtonRow(
                first = { AppButton(stringResource(R.string.common_cancel), onDismiss, it, AppButtonStyle.Secondary) },
                second = {
                    val offered = reach != PlanReach.TOO_SHORT
                    AppButton(stringResource(R.string.plan_accept), { onAccept(dated) }, it, enabled = offered)
                },
            )
        },
    ) {
        if (reach == PlanReach.TOO_SHORT) Warning(R.string.plan_reach_too_short)
        if (reach == PlanReach.SHORT) Warning(R.string.plan_reach_short)
        PlanText(stringResource(R.string.plan_summary, weeks.size, spec.days))
        PlanText(stringResource(R.string.plan_starts, planDate(dated.first().date), planDate(end)))
        PlanText(stringResource(R.string.plan_rest, rest), soft = true)
        if (answers.target?.isBefore(end) == true) Warning(R.string.plan_date_tight)
        if (longest > (profile.sessionDurationS ?: 0)) Warning(R.string.plan_over_duration)
        if (PlanAnswers.needsCare(profile)) Warning(R.string.plan_health_warning)
        PlanOverview(spec, amounts, weeks, answers.hasMark, unit)
        var at = 0
        weeks.forEachIndexed { index, sessions ->
            PlanWeekCard(index, sessions, dated.subList(at, at + sessions.size), paces, unit)
            at += sessions.size
        }
        PlanTips(spec.distance)
        PlanText(stringResource(R.string.plan_disclaimer), soft = true)
        PlanText(stringResource(R.string.plan_sources), soft = true)
    }
}

@Composable
private fun Warning(text: Int) {
    StatusBanner(stringResource(text), StatusKind.Warning, icon = InfoIcons.Warning)
}
