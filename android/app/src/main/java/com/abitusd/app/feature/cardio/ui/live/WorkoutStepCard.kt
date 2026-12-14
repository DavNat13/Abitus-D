package com.abitusd.app.feature.cardio.ui.live

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.InfoPill
import com.abitusd.app.core.designsystem.component.SectionCard
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.feature.cardio.domain.WorkoutStatus
import com.abitusd.app.feature.cardio.ui.CardioFormat
import com.abitusd.app.feature.cardio.ui.WorkoutLabels
import com.abitusd.app.feature.cardio.ui.summary.Line

/** Current step of the workout, what is left of it and the step number. */
@Composable
fun WorkoutStepCard(
    status: WorkoutStatus?,
    total: Int,
) {
    status ?: return
    val context = LocalContext.current
    SectionCard(stringResource(R.string.workout_title), icon = AppIcons.Timer) {
        if (status.done) {
            InfoPill(stringResource(R.string.cardio_workout_done), emphasized = true)
            return@SectionCard
        }
        InfoPill(WorkoutLabels.step(context, status.step, status.index, total), emphasized = true)
        val left =
            if (status.step.durationS != null) {
                CardioFormat.duration(Math.round(status.remaining))
            } else {
                stringResource(R.string.cardio_meters, status.remaining.toInt())
            }
        Line(stringResource(R.string.workout_left), left)
        Line(
            stringResource(R.string.workout_step_number),
            stringResource(R.string.workout_step_of, status.index + 1, total),
        )
    }
}
