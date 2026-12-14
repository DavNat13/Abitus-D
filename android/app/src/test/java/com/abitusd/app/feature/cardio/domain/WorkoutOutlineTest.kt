package com.abitusd.app.feature.cardio.domain

import org.junit.Assert.assertEquals
import org.junit.Test

private const val WORK = "WORK"
private const val REST = "REST"

/** The readable outline of a workout: repeated blocks grouped and an estimated duration. */
class WorkoutOutlineTest {
    private fun preset(key: String) = WorkoutTemplates.presets.first { it.key == key }

    @Test
    fun groupsTheRepetitionsOfAnIntervalSession() {
        val blocks = WorkoutOutline.blocks(preset("6x400").steps)

        assertEquals(listOf(1, 6, 1), blocks.map { it.times })
        assertEquals(listOf(1, 2, 1), blocks.map { it.steps.size })
        assertEquals(400.0, blocks[1].steps.first().distanceM)
    }

    @Test
    fun aContinuousRunStaysAsThreeSingleBlocks() {
        val blocks =
            WorkoutOutline.blocks(
                listOf(WorkoutStep(REST, 300), WorkoutStep(WORK, 600), WorkoutStep(REST, 300)),
            )

        assertEquals(listOf(1, 1, 1), blocks.map { it.times })
    }

    @Test
    fun theEdgesAreWarmUpAndCoolDown() {
        val steps = preset("8x1min").steps

        assertEquals(StepRole.WARM_UP, WorkoutOutline.role(0, steps.size, steps.first().kind))
        assertEquals(StepRole.WORK, WorkoutOutline.role(1, steps.size, steps[1].kind))
        assertEquals(StepRole.RECOVERY, WorkoutOutline.role(2, steps.size, steps[2].kind))
        assertEquals(StepRole.COOL_DOWN, WorkoutOutline.role(steps.lastIndex, steps.size, steps.last().kind))
    }

    @Test
    fun timeStepsAddUpExactly() {
        val minutes = WorkoutOutline.estimatedMinutes(preset("8x1min").steps)

        // 10 warm up + 8 x (1 + 1) + 5 cool down.
        assertEquals(31, minutes)
    }

    @Test
    fun distanceStepsAreEstimatedAtAnEasyPace() {
        // 10 min + 6 x 400 m at 6 min/km (2:24) + 6 x 90 s + 5 min = 38.4 min.
        assertEquals(38, WorkoutOutline.estimatedMinutes(preset("6x400").steps))
    }
}
