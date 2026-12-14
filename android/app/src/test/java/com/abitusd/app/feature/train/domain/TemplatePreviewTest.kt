package com.abitusd.app.feature.train.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** What the preview sheet of a template shows before anything is created. */
class TemplatePreviewTest {
    private val template =
        PlanTemplate(
            "two_days",
            name = 1,
            description = 2,
            routines =
                listOf(
                    TemplateRoutine(10, listOf(TemplateExercise("squat", 3, 5, 8, 180))),
                    TemplateRoutine(
                        11,
                        listOf(TemplateExercise("plank", 3, 30, 45, 60), TemplateExercise("press", 3, 8, 12, 90, "A")),
                    ),
                ),
            schedule = listOf(0 to 0, 2 to 1),
            weeks = 4,
        )

    private val facts =
        listOf(
            CatalogFact("squat", "Sentadilla", "weight_reps", mapOf("barbell" to "Barra", "rack" to "Soporte")),
            CatalogFact("plank", "Plancha", "duration", mapOf("bodyweight" to "Peso corporal")),
            CatalogFact("press", "Press", "weight_reps", mapOf("barbell" to "Barra")),
        ).associateBy { it.slug }

    @Test
    fun listsEveryRoutineWithItsExercisesInOrder() {
        val preview = TemplatePreviews.build(template, facts)

        assertTrue(preview.ready)
        assertEquals(listOf(10, 11), preview.routines.map { it.name })
        assertEquals(listOf("Plancha", "Press"), preview.routines[1].exercises.map { it.name })
        assertTrue(preview.routines[1].exercises[0].timed)
        assertFalse(preview.routines[0].exercises[0].timed)
    }

    @Test
    fun equipmentIsTheUnionWithoutBodyweight() {
        val preview = TemplatePreviews.build(template, facts)

        assertEquals(listOf("Barra", "Soporte"), preview.equipment)
    }

    @Test
    fun daysNameTheRoutineOfEachWeekday() {
        val preview = TemplatePreviews.build(template, facts)

        assertEquals(listOf(PreviewDay(0, 10), PreviewDay(2, 11)), preview.days)
    }

    @Test
    fun aMissingExerciseMeansTheCatalogIsNotReady() {
        val preview = TemplatePreviews.build(template, facts - "press")

        assertFalse(preview.ready)
    }

    @Test
    fun knowsWhenTheTemplateWasAlreadyCreated() {
        val names = listOf("Dos días", "Two days")

        assertTrue(TemplatePreviews.alreadyCreated(listOf("Otra", "Two days"), names))
        assertFalse(TemplatePreviews.alreadyCreated(listOf("Otra", ""), names))
    }
}
