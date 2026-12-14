package com.abitusd.app.feature.train.ui.screens.templates

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.InfoPill
import com.abitusd.app.core.designsystem.component.SectionCard
import com.abitusd.app.core.designsystem.icon.PlanIcons
import com.abitusd.app.core.designsystem.icon.RoutineIcons
import com.abitusd.app.core.designsystem.icon.SetIcons
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.core.i18n.AppLocale
import com.abitusd.app.feature.train.domain.PreviewExercise
import com.abitusd.app.feature.train.domain.PreviewRoutine
import com.abitusd.app.feature.train.domain.TemplatePreview
import java.time.DayOfWeek
import java.time.format.TextStyle
import java.util.Locale

@Composable
internal fun TemplateSummary(preview: TemplatePreview) {
    val template = preview.template
    Text(
        stringResource(template.description),
        style = AppTheme.typography.body,
        color = AppTheme.colors.textSecondary,
    )
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
    ) {
        val routines = preview.routines.size
        InfoPill(pluralStringResource(R.plurals.tpl_preview_routines, routines, routines), emphasized = true)
        if (preview.days.isNotEmpty()) {
            val days = preview.days.size
            InfoPill(pluralStringResource(R.plurals.tpl_preview_days_week, days, days))
        }
        if (template.weeks > 0) {
            InfoPill(pluralStringResource(R.plurals.tpl_preview_weeks, template.weeks, template.weeks))
        }
    }
}

@Composable
internal fun TemplateEquipmentCard(preview: TemplatePreview) {
    SectionCard(stringResource(R.string.tpl_preview_equipment), icon = SetIcons.Load) {
        if (preview.equipment.isEmpty()) {
            Text(
                stringResource(R.string.tpl_preview_no_equipment),
                style = AppTheme.typography.body,
                color = AppTheme.colors.textPrimary,
            )
        } else {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
            ) {
                preview.equipment.forEach { InfoPill(it) }
            }
        }
    }
}

@Composable
internal fun TemplateRoutineCard(routine: PreviewRoutine) {
    SectionCard(stringResource(routine.name), icon = PlanIcons.Templates) {
        routine.exercises.forEach { ExerciseLine(it) }
    }
}

@Composable
private fun ExerciseLine(exercise: PreviewExercise) {
    val colors = AppTheme.colors
    val range = if (exercise.min == exercise.max) "${exercise.min}" else "${exercise.min}-${exercise.max}"
    val work = stringResource(if (exercise.timed) R.string.unit_s else R.string.unit_reps, range)
    val rest = "%d:%02d".format(Locale.ROOT, exercise.restSeconds / 60, exercise.restSeconds % 60)
    val sets = pluralStringResource(R.plurals.volume_sets, exercise.sets, exercise.sets.toString())
    val group = exercise.group.takeIf { it.isNotEmpty() }?.let { stringResource(R.string.tpl_preview_superset, it) }
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xxxs)) {
        Text(exercise.name, style = AppTheme.typography.body, color = colors.textPrimary)
        Text(
            listOfNotNull(group, "$sets x $work", stringResource(R.string.tpl_preview_rest, rest)).joinToString(", "),
            style = AppTheme.typography.caption,
            color = colors.textSecondary,
        )
    }
}

@Composable
internal fun TemplateDaysCard(preview: TemplatePreview) {
    SectionCard(stringResource(R.string.tpl_preview_days), icon = RoutineIcons.Rest) {
        if (preview.days.isEmpty()) {
            Text(
                stringResource(R.string.tpl_preview_no_days),
                style = AppTheme.typography.body,
                color = AppTheme.colors.textPrimary,
            )
        }
        preview.days.forEach { day ->
            val locale = Locale.forLanguageTag(AppLocale.current())
            val name = DayOfWeek.of(day.day + 1).getDisplayName(TextStyle.FULL, locale)
            Text(
                "${name.replaceFirstChar { it.titlecase(locale) }}: ${stringResource(day.routine)}",
                style = AppTheme.typography.body,
                color = AppTheme.colors.textPrimary,
            )
        }
    }
}
