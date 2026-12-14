package com.abitusd.app.feature.cardio.ui.hub

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppBottomSheet
import com.abitusd.app.core.designsystem.component.GroupDivider
import com.abitusd.app.core.designsystem.component.GroupList
import com.abitusd.app.core.designsystem.component.GroupRow
import com.abitusd.app.core.designsystem.component.SectionTitle
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.feature.cardio.domain.CardioWorkout
import com.abitusd.app.feature.cardio.domain.WorkoutTemplates
import com.abitusd.app.feature.cardio.ui.WorkoutLabels

/** Intervals, fartlek and the 5 or 10 km plans; picking one shows its detail before anything starts. */
@Composable
fun WorkoutsCard(onStart: (CardioWorkout) -> Unit) {
    val context = LocalContext.current
    var plan by remember { mutableStateOf<Int?>(null) }
    var chosen by remember { mutableStateOf<CardioWorkout?>(null) }
    SectionTitle(stringResource(R.string.workout_section))
    GroupList {
        WorkoutTemplates.presets.forEach { w ->
            GroupRow(WorkoutLabels.name(context, w.key), icon = AppIcons.Timer, onClick = { chosen = w })
            GroupDivider()
        }
        listOf(WorkoutTemplates.FIVE_K, WorkoutTemplates.TEN_K).forEachIndexed { i, km ->
            if (i > 0) GroupDivider()
            GroupRow(
                stringResource(R.string.workout_plan, km),
                supporting = stringResource(R.string.workout_plan_hint, WorkoutTemplates.PLAN_WEEKS),
                icon = AppIcons.Calendar,
                onClick = { plan = km },
            )
        }
    }
    plan?.let { km ->
        AppBottomSheet(stringResource(R.string.workout_plan, km), { plan = null }) {
            GroupList {
                for (week in 1..WorkoutTemplates.PLAN_WEEKS) {
                    if (week > 1) GroupDivider()
                    val w = WorkoutTemplates.plan(km, week)
                    GroupRow(WorkoutLabels.name(context, w.key), icon = AppIcons.Start, onClick = {
                        plan = null
                        chosen = w
                    })
                }
            }
        }
    }
    chosen?.let { w ->
        WorkoutDetailSheet(
            WorkoutLabels.name(context, w.key),
            WorkoutBrief.of(w),
            w.steps,
            onContinue = {
                chosen = null
                onStart(w)
            },
            onDismiss = { chosen = null },
        )
    }
}
