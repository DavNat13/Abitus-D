package com.abitusd.app.feature.train.domain

import com.abitusd.app.R

/**
 * A week of strength built from movement slots, only with catalog exercises that can be done
 * with the available equipment. Full body up to 3 days, upper and lower for 4 and 5, push,
 * pull and legs twice for 6.
 */
object StrengthPlan {
    const val KEY = "own_strength"

    /** False when nothing in the plan loads the back: superman and bird dog are not a pull. */
    fun pulls(plan: PlanTemplate): Boolean {
        val back = Slot.ROW.slugs + Slot.PULL_UP.slugs - setOf("superman", "bird_dog")
        return plan.routines.any { r -> r.exercises.any { it.slug in back } }
    }

    /** Exercises of a template that cannot be done with [available]. */
    fun missing(
        template: PlanTemplate,
        available: Set<String>,
        catalog: Map<String, Set<String>>,
    ): Int =
        template.routines
            .flatMap { it.exercises }
            .map { it.slug }
            .distinct()
            .count { !StrengthSlots.fits(it, available, catalog) }

    fun build(
        input: StrengthInput,
        catalog: Map<String, Set<String>>,
    ): PlanTemplate {
        val days = input.days.coerceIn(2, 6)
        val routines =
            StrengthSplits.forDays(days).map { (name, slots) ->
                TemplateRoutine(name, fill(slots, input, catalog))
            }
        return PlanTemplate(
            KEY,
            R.string.tpl_own,
            R.string.tpl_own_desc,
            routines,
            StrengthSplits.weekdays(days).mapIndexed { i, day -> day to i % routines.size },
        )
    }

    /** The same template with each exercise that cannot be done replaced, or left out. */
    fun adapt(
        template: PlanTemplate,
        available: Set<String>,
        catalog: Map<String, Set<String>>,
    ): PlanTemplate =
        template.copy(
            routines =
                template.routines.map { routine ->
                    val used = routine.exercises.map { it.slug }.toMutableSet()
                    val exercises =
                        routine.exercises.mapNotNull { planned ->
                            if (StrengthSlots.fits(planned.slug, available, catalog)) return@mapNotNull planned
                            val slot = Slot.entries.firstOrNull { planned.slug in it.slugs }
                            val other =
                                slot?.slugs?.firstOrNull { it !in used && StrengthSlots.fits(it, available, catalog) }
                            other?.let {
                                used += it
                                planned.withSlug(it).easedIf(catalog[it] == BODYWEIGHT)
                            }
                        }
                    routine.copy(exercises = exercises)
                },
        )

    private fun TemplateExercise.withSlug(other: String) =
        when {
            StrengthSlots.timed(other) -> copy(slug = other, repsMin = TIMED_MIN, repsMax = TIMED_MAX)
            StrengthSlots.timed(slug) -> copy(slug = other, repsMin = REPS_MIN, repsMax = REPS_MAX)
            else -> copy(slug = other)
        }

    /** Heavy low-rep schemes with long rests make no sense with only bodyweight. */
    private fun TemplateExercise.easedIf(bodyweight: Boolean) =
        if (bodyweight && !StrengthSlots.timed(slug) && repsMin < REPS_MIN) {
            copy(repsMin = REPS_MIN, repsMax = REPS_MAX, restSeconds = BASE_REST)
        } else {
            this
        }

    private fun fill(
        slots: List<Slot>,
        input: StrengthInput,
        catalog: Map<String, Set<String>>,
    ): List<TemplateExercise> {
        val count =
            when {
                input.minutes <= 20 -> 4
                input.minutes <= 35 -> 5
                input.minutes <= 50 -> 6
                else -> 7
            }
        val used = mutableSetOf<String>()
        return slots
            .mapNotNull { slot ->
                slot.slugs
                    .firstOrNull { it !in used && StrengthSlots.fits(it, input.available, catalog) }
                    ?.let { used.add(it).run { exercise(it, slot.main, input).easedIf(catalog[it] == BODYWEIGHT) } }
            }.take(count)
    }

    private fun exercise(
        slug: String,
        main: Boolean,
        input: StrengthInput,
    ): TemplateExercise {
        val beginner = input.level == "beginner"
        val sets = if (beginner) 3 else 4
        return when {
            StrengthSlots.timed(slug) -> TemplateExercise(slug, 3, TIMED_MIN, TIMED_MAX, SHORT_REST)
            input.goal == "strength" && main && !beginner -> TemplateExercise(slug, sets, 3, 6, LONG_REST)
            input.goal == "strength" && main -> TemplateExercise(slug, sets, 5, 8, LONG_REST)
            input.goal == "hypertrophy" && main -> TemplateExercise(slug, sets, 6, 10, MID_REST)
            main -> TemplateExercise(slug, 3, REPS_MIN, REPS_MAX, BASE_REST)
            else -> TemplateExercise(slug, 3, 10, REPS_MAX, SHORT_REST)
        }
    }

    private val BODYWEIGHT = setOf("bodyweight")
    private const val TIMED_MIN = 30
    private const val TIMED_MAX = 45
    private const val REPS_MIN = 8
    private const val REPS_MAX = 12
    private const val SHORT_REST = 60
    private const val BASE_REST = 90
    private const val MID_REST = 120
    private const val LONG_REST = 180
}
