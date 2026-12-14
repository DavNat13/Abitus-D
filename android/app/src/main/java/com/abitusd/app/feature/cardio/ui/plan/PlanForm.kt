package com.abitusd.app.feature.cardio.ui.plan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.database.athlete.AthleteProfileEntity
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.AppButtonStyle
import com.abitusd.app.core.designsystem.component.AppDropdown
import com.abitusd.app.core.designsystem.component.ChoiceOption
import com.abitusd.app.core.designsystem.component.SectionCard
import com.abitusd.app.core.designsystem.component.SegmentedTabs
import com.abitusd.app.core.designsystem.component.StatusBanner
import com.abitusd.app.core.designsystem.component.StatusKind
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.icon.InfoIcons
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.core.i18n.DistanceUnit
import com.abitusd.app.feature.cardio.domain.RunRecord
import com.abitusd.app.feature.cardio.domain.plan.DatedSession
import com.abitusd.app.feature.cardio.domain.plan.PlanSpec
import com.abitusd.app.feature.train.ui.calendar.RescheduleDialog
import com.abitusd.app.feature.train.ui.routines.DayCircle
import java.time.DayOfWeek
import java.time.LocalDate

/** The questions; nothing is written until the plan preview is accepted. */
@Composable
internal fun PlanForm(
    profile: AthleteProfileEntity,
    records: List<RunRecord>,
    unit: DistanceUnit,
    onAccept: (List<DatedSession>) -> Unit,
) {
    var a by remember(profile.id, records.size) { mutableStateOf(PlanAnswers.from(profile, records)) }
    var preview by remember { mutableStateOf(false) }
    var picking by remember { mutableStateOf(false) }
    if (PlanAnswers.needsCare(profile)) {
        StatusBanner(stringResource(R.string.plan_health_warning), StatusKind.Warning, icon = InfoIcons.Warning)
    }
    SectionCard(stringResource(R.string.plan_questions), icon = AppIcons.Progression) {
        val context = LocalContext.current
        AppDropdown(
            stringResource(R.string.plan_distance),
            PlanSpec.DISTANCES.map { ChoiceOption(it, PlanFormat.goal(context, it)) },
            a.distance,
            { a = a.copy(distance = it ?: a.distance) },
        )
        Label(R.string.plan_goal)
        SegmentedTabs(
            listOf(stringResource(R.string.plan_goal_finish), stringResource(R.string.plan_goal_improve)),
            if (a.improve) 1 else 0,
            { a = a.copy(improve = it == 1) },
        )
        PlanMark(a) { a = it }
        PlanMinutes(a.continuousMin) { a = a.copy(continuousMin = it) }
        Label(R.string.plan_days)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            DayOfWeek.entries.forEach { day ->
                DayCircle(day, day in a.weekdays) {
                    val next = if (day in a.weekdays) a.weekdays - day else a.weekdays + day
                    if (next.size in PlanSpec.DAYS) a = a.copy(weekdays = next)
                }
            }
        }
        Hint(R.string.plan_days_hint)
        if (!a.enoughDays()) {
            StatusBanner(stringResource(R.string.plan_days_long), StatusKind.Warning, icon = InfoIcons.Warning)
        }
        Label(R.string.plan_date)
        AppButton(
            a.target?.let { stringResource(R.string.plan_date_value, planDate(it)) }
                ?: stringResource(R.string.plan_date_pick),
            { picking = true },
            style = AppButtonStyle.Secondary,
            icon = AppIcons.Calendar,
        )
        if (a.target != null) {
            AppButton(
                stringResource(R.string.plan_date_clear),
                { a = a.copy(target = null) },
                style = AppButtonStyle.Text,
            )
        }
    }
    AppButton(stringResource(R.string.plan_see), { preview = true }, enabled = a.enoughDays())
    if (picking) {
        RescheduleDialog(a.target ?: LocalDate.now().plusWeeks(12), { picking = false }, R.string.plan_date_confirm) {
            a = a.copy(target = it)
        }
    }
    if (preview) {
        PlanPreviewSheet(profile, a, unit, { preview = false }) {
            preview = false
            onAccept(it)
        }
    }
}

@Composable
private fun Label(text: Int) {
    Text(stringResource(text), style = AppTheme.typography.label, color = AppTheme.colors.textPrimary)
}

@Composable
private fun Hint(text: Int) = PlanText(stringResource(text), soft = true)
