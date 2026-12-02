package com.abitusd.app.feature.cardio.ui.summary

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.database.session.WorkoutSessionEntity
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.AppButtonStyle
import com.abitusd.app.core.designsystem.component.SectionCard
import com.abitusd.app.core.designsystem.component.Stepper
import com.abitusd.app.core.designsystem.icon.AppIcons

private const val MIN_EFFORT = 1
private const val MAX_EFFORT = 10
private const val DEFAULT_EFFORT = 5

/**
 * Perceived effort of the activity, 1 to 10 (11g A5). With the minutes it gives the session load
 * (sRPE, Foster et al. 2001) behind fitness and fatigue, so no heart rate is needed.
 */
@Composable
fun EffortCard(
    session: WorkoutSessionEntity?,
    onSave: (Int) -> Unit,
) {
    session ?: return
    var value by remember(session.id, session.sessionRpe) {
        mutableIntStateOf(session.sessionRpe?.toInt() ?: DEFAULT_EFFORT)
    }
    val saved = session.sessionRpe?.toInt() == value
    SectionCard(stringResource(R.string.cardio_manual_effort), icon = AppIcons.Progression) {
        Stepper(
            stringResource(R.string.cardio_effort_hint),
            value.toString(),
            stringResource(R.string.cardio_manual_less),
            stringResource(R.string.cardio_manual_more),
            { value = (value - 1).coerceAtLeast(MIN_EFFORT) },
            { value = (value + 1).coerceAtMost(MAX_EFFORT) },
        )
        if (!saved) {
            AppButton(stringResource(R.string.cardio_manual_save), {
                onSave(value)
            }, style = AppButtonStyle.Tonal, icon = AppIcons.Check)
        }
    }
}
