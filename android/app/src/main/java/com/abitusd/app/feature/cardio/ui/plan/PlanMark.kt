package com.abitusd.app.feature.cardio.ui.plan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppDropdown
import com.abitusd.app.core.designsystem.component.ChoiceOption
import com.abitusd.app.core.designsystem.component.NumberField
import com.abitusd.app.core.designsystem.component.Stepper
import com.abitusd.app.core.designsystem.theme.AppSpacing

private const val MINUTE = 60
private const val MAX_MINUTES = 420

/** A recent time over a known distance; the training paces come from it. */
@Composable
internal fun PlanMark(
    a: PlanAnswers,
    onChange: (PlanAnswers) -> Unit,
) {
    val context = LocalContext.current
    AppDropdown(
        stringResource(R.string.plan_mark),
        PlanAnswers.MARKS.map { ChoiceOption(it, PlanFormat.goal(context, it)) },
        a.mark,
        { onChange(a.copy(mark = it)) },
        noneLabel = stringResource(R.string.plan_mark_none),
    )
    if (a.mark != null) {
        Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
            NumberField(
                (a.markSeconds / MINUTE).takeIf { a.markSeconds > 0 },
                stringResource(R.string.plan_mark_min),
                { text ->
                    val minutes = text.toIntOrNull()?.coerceIn(0, MAX_MINUTES) ?: 0
                    onChange(a.copy(markSeconds = minutes * MINUTE + a.markSeconds % MINUTE))
                },
                Modifier.weight(1f),
            )
            NumberField(
                (a.markSeconds % MINUTE).takeIf { a.markSeconds > 0 },
                stringResource(R.string.plan_mark_s),
                { text ->
                    val seconds = text.toIntOrNull()?.coerceIn(0, MINUTE - 1) ?: 0
                    onChange(a.copy(markSeconds = a.markSeconds / MINUTE * MINUTE + seconds))
                },
                Modifier.weight(1f),
            )
        }
    }
    PlanText(stringResource(if (a.hasMark) R.string.plan_mark_used else R.string.plan_mark_estimated), soft = true)
}

@Composable
internal fun PlanMinutes(
    value: Int,
    onChange: (Int) -> Unit,
) {
    val at = PlanAnswers.MINUTES.indexOfLast { it <= value }.coerceAtLeast(0)
    Stepper(
        label = stringResource(R.string.plan_continuous),
        value = stringResource(R.string.plan_minutes, value),
        minusDescription = stringResource(R.string.plan_less),
        plusDescription = stringResource(R.string.plan_more),
        onMinus = { onChange(PlanAnswers.MINUTES[(at - 1).coerceAtLeast(0)]) },
        onPlus = { onChange(PlanAnswers.MINUTES[minOf(at + 1, PlanAnswers.MINUTES.lastIndex)]) },
    )
}
