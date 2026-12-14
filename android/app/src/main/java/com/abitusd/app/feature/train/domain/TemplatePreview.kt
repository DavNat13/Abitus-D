package com.abitusd.app.feature.train.domain

import androidx.annotation.StringRes

private const val BODYWEIGHT = "bodyweight"
private const val TIMED_METRIC = "duration"

/** What the catalog knows of a template exercise; [equipment] maps slug to localized name. */
data class CatalogFact(
    val slug: String,
    val name: String,
    val metricType: String,
    val equipment: Map<String, String>,
)

/** An exercise of the preview; [timed] means the range is in seconds, not repetitions. */
data class PreviewExercise(
    val name: String,
    val sets: Int,
    val min: Int,
    val max: Int,
    val restSeconds: Int,
    val group: String,
    val timed: Boolean,
)

data class PreviewRoutine(
    @param:StringRes val name: Int,
    val exercises: List<PreviewExercise>,
)

/** Weekday (0 = Monday) and the routine trained that day. */
data class PreviewDay(
    val day: Int,
    @param:StringRes val routine: Int,
)

data class TemplatePreview(
    val template: PlanTemplate,
    val routines: List<PreviewRoutine>,
    val equipment: List<String>,
    val days: List<PreviewDay>,
    /** False while the exercise catalog has not been downloaded: nothing can be created. */
    val ready: Boolean,
)

object TemplatePreviews {
    fun build(
        template: PlanTemplate,
        facts: Map<String, CatalogFact>,
    ): TemplatePreview {
        val slugs = template.routines.flatMap { r -> r.exercises.map { it.slug } }.distinct()
        val routines =
            template.routines.map { routine ->
                PreviewRoutine(routine.name, routine.exercises.map { preview(it, facts[it.slug]) })
            }
        val equipment =
            slugs
                .flatMap { facts[it]?.equipment?.entries.orEmpty() }
                .filter { it.key != BODYWEIGHT }
                .map { it.value }
                .distinct()
                .sorted()
        val days = template.schedule.map { (day, index) -> PreviewDay(day, template.routines[index].name) }
        return TemplatePreview(template, routines, equipment, days, slugs.all { it in facts })
    }

    /** True when a routine folder carries the name of the template in any language. */
    fun alreadyCreated(
        folders: Collection<String>,
        names: Collection<String>,
    ): Boolean = folders.any { folder -> folder.isNotBlank() && names.any { it.equals(folder.trim(), true) } }

    private fun preview(
        planned: TemplateExercise,
        fact: CatalogFact?,
    ) = PreviewExercise(
        name = fact?.name ?: planned.slug,
        sets = planned.sets,
        min = planned.repsMin,
        max = planned.repsMax,
        restSeconds = planned.restSeconds,
        group = planned.group,
        timed = fact?.metricType == TIMED_METRIC,
    )
}
