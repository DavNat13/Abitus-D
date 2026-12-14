package com.abitusd.app.feature.cardio.ui.plan

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.SectionCard
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.core.i18n.DistanceUnit
import com.abitusd.app.feature.cardio.domain.WorkoutOutline
import com.abitusd.app.feature.cardio.domain.plan.DatedSession
import com.abitusd.app.feature.cardio.domain.plan.PlanMetrics
import com.abitusd.app.feature.cardio.domain.plan.PlanPaces
import com.abitusd.app.feature.cardio.domain.plan.PlanSession
import com.abitusd.app.feature.cardio.ui.WorkoutLabels

/** One week: each session with its date, purpose by name, length and steps. */
@Composable
internal fun PlanWeekCard(
    week: Int,
    sessions: List<PlanSession>,
    dates: List<DatedSession>,
    paces: PlanPaces,
    unit: DistanceUnit,
) {
    val context = LocalContext.current
    val total = PlanMetrics.week(sessions, paces)
    SectionCard(stringResource(R.string.plan_week, week + 1)) {
        PlanText(
            stringResource(
                R.string.plan_week_total,
                PlanFormat.distance(context, total.distanceM, unit),
                PlanFormat.time(context, total.seconds),
            ),
            soft = true,
        )
        // Equal sessions of the week are told once, with all their dates.
        sessions.indices.groupBy { sessions[it] }.forEach { (session, same) ->
            Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xxxs)) {
                Text(
                    stringResource(session.type.label()),
                    style = AppTheme.typography.titleMedium,
                    color = AppTheme.colors.textPrimary,
                )
                PlanText(sessionFigures(context, session, paces, unit))
                val days = same.map { planDate(dates[it].date) }
                PlanText(days.joinToString(", "), soft = true)
                val steps = session.steps
                var at = 0
                val text =
                    WorkoutOutline.blocks(steps).joinToString("\n") { block ->
                        val first = at
                        at += block.times * block.steps.size
                        val inside =
                            block.steps
                                .mapIndexed { n, s -> WorkoutLabels.step(context, s, first + n, steps.size) }
                                .joinToString(" + ")
                        if (block.times > 1) context.getString(R.string.brief_times, block.times, inside) else inside
                    }
                PlanText(text, soft = true)
            }
        }
    }
}

/** "8,0 km, 52 min, 6:30 min/km" for a session. */
internal fun sessionFigures(
    context: Context,
    session: PlanSession,
    paces: PlanPaces,
    unit: DistanceUnit,
): String {
    val amount = PlanMetrics.of(session, paces)
    return context.getString(
        R.string.plan_session_figures,
        PlanFormat.distance(context, amount.distanceM, unit),
        PlanFormat.time(context, amount.seconds),
        PlanFormat.pace(context, PlanMetrics.pace(session, paces), unit),
    )
}
