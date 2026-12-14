package com.abitusd.app.feature.cardio.ui.hub

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppBottomSheet
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.AppButtonStyle
import com.abitusd.app.core.designsystem.component.ButtonRow
import com.abitusd.app.core.designsystem.component.IconRow
import com.abitusd.app.core.designsystem.component.InfoPill
import com.abitusd.app.core.designsystem.component.NumberedStep
import com.abitusd.app.core.designsystem.component.SectionCard
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.cardio.domain.WorkoutBlock
import com.abitusd.app.feature.cardio.domain.WorkoutOutline
import com.abitusd.app.feature.cardio.domain.WorkoutStep
import com.abitusd.app.feature.cardio.ui.WorkoutLabels

/** Detail of a workout or field test; nothing starts until the runner presses Continue. */
@Composable
fun WorkoutDetailSheet(
    title: String,
    brief: WorkoutBrief,
    steps: List<WorkoutStep>,
    summary: String? = null,
    onContinue: () -> Unit,
    onDismiss: () -> Unit,
) {
    AppBottomSheet(
        title,
        onDismiss,
        icon = AppIcons.Timer,
        footer = {
            ButtonRow(
                first = {
                    AppButton(stringResource(R.string.common_cancel), onDismiss, it, AppButtonStyle.Secondary)
                },
                second = { AppButton(stringResource(R.string.brief_continue), onContinue, it) },
            )
        },
    ) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        ) {
            if (steps.isNotEmpty()) {
                val minutes = WorkoutOutline.estimatedMinutes(steps)
                InfoPill(stringResource(R.string.brief_minutes, minutes), emphasized = true)
            }
            summary?.let { InfoPill(it, emphasized = steps.isEmpty()) }
        }
        SectionCard(stringResource(R.string.brief_purpose), icon = AppIcons.Progression) {
            BriefText(stringResource(brief.purpose))
        }
        SectionCard(stringResource(R.string.brief_effort), icon = AppIcons.Tip) {
            BriefText(stringResource(brief.effort))
        }
        if (steps.isNotEmpty()) {
            SectionCard(stringResource(R.string.brief_steps), icon = AppIcons.Steps) {
                val context = LocalContext.current
                var at = 0
                WorkoutOutline.blocks(steps).forEachIndexed { index, block ->
                    val first = at
                    at += block.times * block.steps.size
                    NumberedStep(
                        index + 1,
                        blockText(block) { i, s -> WorkoutLabels.step(context, s, first + i, steps.size) },
                    )
                }
            }
        }
        SectionCard(stringResource(R.string.brief_prepare), icon = AppIcons.Safety) {
            IconRow(AppIcons.Check, stringResource(R.string.brief_prepare_body))
            IconRow(AppIcons.Check, stringResource(R.string.brief_prepare_gear))
            IconRow(AppIcons.Check, stringResource(R.string.brief_prepare_route))
            if (brief.maximal) IconRow(AppIcons.Safety, stringResource(R.string.brief_prepare_maximal))
        }
    }
}

@Composable
private fun BriefText(text: String) {
    Text(text, style = AppTheme.typography.body, color = AppTheme.colors.textPrimary)
}

@Composable
private fun blockText(
    block: WorkoutBlock,
    step: (Int, WorkoutStep) -> String,
): String {
    val inside = block.steps.mapIndexed { i, s -> step(i, s) }.joinToString(" + ")
    return if (block.times > 1) stringResource(R.string.brief_times, block.times, inside) else inside
}
