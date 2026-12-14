package com.abitusd.app.feature.cardio.ui.plan

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.IconRow
import com.abitusd.app.core.designsystem.component.SectionCard
import com.abitusd.app.core.designsystem.component.VolumeBars
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.i18n.DistanceUnit
import com.abitusd.app.feature.cardio.domain.plan.PlanAmount
import com.abitusd.app.feature.cardio.domain.plan.PlanPaces
import com.abitusd.app.feature.cardio.domain.plan.PlanSession
import com.abitusd.app.feature.cardio.domain.plan.PlanSpec
import com.abitusd.app.feature.cardio.domain.plan.SessionType
import com.abitusd.app.feature.cardio.ui.CardioFormat
import kotlin.math.roundToLong

/** The plan at a glance: totals, goal time, kilometres of every week and the paces to run at. */
@Composable
internal fun PlanOverview(
    spec: PlanSpec,
    amounts: List<PlanAmount>,
    weeks: List<List<PlanSession>>,
    hasMark: Boolean,
    unit: DistanceUnit,
) {
    val context = LocalContext.current
    val paces = PlanPaces(spec.pace)
    val meters = PlanSpec.meters(spec.distance)
    val total = amounts.reduce(PlanAmount::plus)
    val longRun =
        weeks
            .flatten()
            .filter { it.type == SessionType.LONG }
            .maxOf { session -> session.steps.sumOf { it.distanceM ?: 0.0 } }
    SectionCard(stringResource(R.string.plan_overview), icon = AppIcons.Progression) {
        PlanFigure(R.string.plan_total, PlanFormat.distance(context, total.distanceM, unit))
        PlanFigure(R.string.plan_total_time, PlanFormat.time(context, total.seconds))
        PlanFigure(R.string.plan_longest, PlanFormat.distance(context, longRun, unit))
        PlanFigure(R.string.plan_predicted, CardioFormat.duration(paces.raceSeconds(meters).roundToLong()))
        PlanFigure(R.string.plan_race_pace, PlanFormat.pace(context, paces.race(meters), unit))
        if (!hasMark) PlanText(stringResource(R.string.plan_mark_estimated), soft = true)
    }
    SectionCard(stringResource(R.string.plan_weekly), icon = AppIcons.Week) {
        VolumeBars(
            amounts.mapIndexed { i, a -> stringResource(R.string.plan_week_short, i + 1) to a.distanceM },
            labels = amounts.map { PlanFormat.distance(context, it.distanceM, unit) },
        )
    }
    SectionCard(stringResource(R.string.plan_paces), icon = AppIcons.Timer) {
        PlanFigure(R.string.plan_type_easy, PlanFormat.pace(context, paces.easy, unit))
        PlanFigure(R.string.plan_type_long, PlanFormat.pace(context, paces.long, unit))
        if (spec.improve) {
            PlanFigure(R.string.plan_type_tempo, PlanFormat.pace(context, paces.tempo, unit))
            PlanFigure(R.string.plan_type_intervals, PlanFormat.pace(context, paces.interval, unit))
        }
        PlanText(stringResource(R.string.plan_paces_hint), soft = true)
    }
}

/** Habits that go with the plan; the long distance ones only when they apply. */
@Composable
internal fun PlanTips(distance: Int) {
    SectionCard(stringResource(R.string.plan_tips), icon = AppIcons.Tip) {
        IconRow(AppIcons.Check, stringResource(R.string.plan_tip_strength))
        IconRow(AppIcons.Check, stringResource(R.string.plan_tip_easy))
        IconRow(AppIcons.Check, stringResource(R.string.plan_tip_miss))
        if (distance >= LONG_GOAL) {
            IconRow(AppIcons.Check, stringResource(R.string.plan_tip_water))
            IconRow(AppIcons.Check, stringResource(R.string.plan_tip_shoes))
        }
    }
}

private const val LONG_GOAL = 10
