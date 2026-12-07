package com.abitusd.app.feature.train.domain

import com.abitusd.app.core.database.planning.ProgramDayEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgramWeekRepeatTest {
    private val program = "programa-1"

    private fun day(
        week: Int,
        index: Int,
        routine: String?,
    ) = ProgramDayEntity(
        id = "d-$week-$index",
        programId = program,
        weekIndex = week,
        dayIndex = index,
        routineId = routine,
        isRest = routine == null,
        updatedAt = 1,
    )

    @Test
    fun `copies week one into every other week with the same routines`() {
        val days = listOf(day(0, 0, "upper"), day(0, 1, null), day(1, 0, "lower"))

        val result = copyFirstWeek(days, program, weeks = 3)

        assertEquals(3 * 2, result.size)
        for (week in 0..2) {
            assertEquals("upper", result.first { it.weekIndex == week && it.dayIndex == 0 }.routineId)
            assertTrue(result.first { it.weekIndex == week && it.dayIndex == 1 }.isRest)
        }
    }

    @Test
    fun `copies get new ids so every row is unique`() {
        val days = listOf(day(0, 0, "upper"))

        val result = copyFirstWeek(days, program, weeks = 4)

        assertEquals(4, result.map { it.id }.toSet().size)
        assertNotEquals("d-0-0", result.last().id)
    }

    @Test
    fun `one week program keeps only week one`() {
        val days = listOf(day(0, 0, "upper"), day(1, 0, "lower"))

        val result = copyFirstWeek(days, program, weeks = 1)

        assertEquals(listOf(0), result.map { it.weekIndex }.distinct())
    }
}
