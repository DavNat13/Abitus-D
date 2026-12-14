package com.abitusd.app.feature.train.domain

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class StrengthPlanTest {
    /** The real seed catalog: slug to required equipment. */
    private val catalog: Map<String, Set<String>> =
        File("../../database/seeds/exercises")
            .listFiles { f -> f.name.endsWith(".jsonl") }!!
            .flatMap { it.readLines().filter(String::isNotBlank) }
            .associate { line ->
                val row = Json.parseToJsonElement(line).jsonObject
                row.getValue("slug").jsonPrimitive.content to
                    row
                        .getValue("equipment")
                        .jsonArray
                        .map { it.jsonPrimitive.content }
                        .toSet()
            }

    private val kits =
        listOf(
            StrengthGear.available("gym", ""),
            StrengthGear.available("home", ""),
            StrengthGear.available("home", "dumbbell"),
            StrengthGear.available("home", "dumbbell,bench,band"),
            StrengthGear.available("home", "barbell"),
            StrengthGear.available("park", ""),
            StrengthGear.available(null, "pull_up_bar,band"),
        )

    private val inputs =
        kits.flatMap { kit ->
            (1..7).flatMap { days ->
                listOf("general", "strength", "hypertrophy").flatMap { goal ->
                    listOf(15, 30, 45, 90).map { StrengthInput(days, kit, goal, "beginner", it) }
                }
            }
        }

    private fun exercises(plan: PlanTemplate) = plan.routines.flatMap { it.exercises }

    @Test
    fun `every slot candidate is a catalog exercise`() {
        StrengthSlots.all().forEach { assertTrue(it, it in catalog) }
    }

    @Test
    fun `no proposed exercise needs equipment that is not available`() {
        inputs.forEach { input ->
            exercises(StrengthPlan.build(input, catalog)).forEach {
                assertTrue("${it.slug} $input", input.available.containsAll(catalog.getValue(it.slug)))
            }
        }
    }

    @Test
    fun `the week has as many training days as asked, between two and six`() {
        inputs.forEach { input ->
            val plan = StrengthPlan.build(input, catalog)
            val days = input.days.coerceIn(2, 6)
            assertEquals(days, plan.schedule.size)
            assertEquals(
                days,
                plan.schedule
                    .map { it.first }
                    .distinct()
                    .size,
            )
            assertTrue(plan.schedule.all { it.second in plan.routines.indices })
        }
    }

    @Test
    fun `no routine is empty or repeats an exercise, and short sessions are shorter`() {
        inputs.forEach { input ->
            StrengthPlan.build(input, catalog).routines.forEach { routine ->
                val slugs = routine.exercises.map { it.slug }
                assertTrue("$input", slugs.size >= 2)
                assertEquals(slugs.size, slugs.distinct().size)
                if (input.minutes <= 20) assertTrue(slugs.size <= 4)
            }
        }
    }

    @Test
    fun `adapting a template leaves only exercises that can be done`() {
        kits.forEach { kit ->
            TemplateCatalog.all.forEach { template ->
                exercises(StrengthPlan.adapt(template, kit, catalog)).forEach {
                    assertTrue("${template.key} ${it.slug}", kit.containsAll(catalog.getValue(it.slug)))
                }
            }
        }
    }

    @Test
    fun `the gym keeps a template as it is`() {
        val gym = StrengthGear.available("gym", "")
        TemplateCatalog.all.filter { it.key != "express_20" }.forEach {
            assertEquals(it.routines, StrengthPlan.adapt(it, gym, catalog).routines)
        }
    }

    @Test
    fun `a plan without bar, band or weights says it has no pulling`() {
        val input = StrengthInput(3, StrengthGear.available("home", ""), "general", "beginner", 45)
        assertTrue(!StrengthPlan.pulls(StrengthPlan.build(input, catalog)))
        val bar = input.copy(available = StrengthGear.available("home", "pull_up_bar"))
        assertTrue(StrengthPlan.pulls(StrengthPlan.build(bar, catalog)))
    }

    @Test
    fun `bodyweight exercises never get heavy low reps`() {
        inputs.forEach { input ->
            exercises(StrengthPlan.build(input, catalog))
                .filter { catalog.getValue(it.slug) == setOf("bodyweight") && !StrengthSlots.timed(it.slug) }
                .forEach { assertTrue("${it.slug} $input", it.repsMin >= 8) }
        }
    }

    @Test
    fun `gear from the profile uses the catalog names`() {
        assertEquals(
            setOf("bodyweight", "bands", "dumbbell"),
            StrengthGear.available("home", "band,dumbbell,bodyweight"),
        )
        assertEquals(setOf("bodyweight"), StrengthGear.available("home", ""))
        assertTrue("machine" in StrengthGear.available("gym", "dumbbell"))
    }
}
