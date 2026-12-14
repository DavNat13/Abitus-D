package com.abitusd.app.feature.cardio.domain

import kotlin.math.roundToInt

/** What a step is within the session. */
enum class StepRole { WARM_UP, WORK, RECOVERY, COOL_DOWN }

/** [steps] done [times] in a row. */
data class WorkoutBlock(
    val times: Int,
    val steps: List<WorkoutStep>,
)

/** Readable form of the steps of a workout, for the detail shown before starting it. */
object WorkoutOutline {
    private const val MAX_BLOCK = 3
    private const val PACE_S_PER_M = 0.36
    private const val SECONDS_PER_MINUTE = 60.0

    /** Groups consecutive repetitions of one to three steps. */
    fun blocks(steps: List<WorkoutStep>): List<WorkoutBlock> {
        val out = mutableListOf<WorkoutBlock>()
        var i = 0
        while (i < steps.size) {
            val best =
                (1..MAX_BLOCK)
                    .filter { i + it <= steps.size }
                    .map { size -> size to repeats(steps, i, size) }
                    .filter { it.second > 1 }
                    .maxByOrNull { it.first * it.second }
            val (size, times) = best ?: (1 to 1)
            out += WorkoutBlock(times, steps.subList(i, i + size).toList())
            i += size * times
        }
        return out
    }

    /** Workouts open with an easy warm up and close with an easy cool down. */
    fun role(
        index: Int,
        total: Int,
        kind: String,
    ): StepRole =
        when {
            kind == WorkoutTracker.WORK -> StepRole.WORK
            index == 0 && total > 1 -> StepRole.WARM_UP
            index == total - 1 && total > 1 -> StepRole.COOL_DOWN
            else -> StepRole.RECOVERY
        }

    /** Approximate total: distance steps are counted at an easy 6 min/km. */
    fun estimatedMinutes(steps: List<WorkoutStep>): Int {
        val seconds = steps.sumOf { it.durationS?.toDouble() ?: ((it.distanceM ?: 0.0) * PACE_S_PER_M) }
        return (seconds / SECONDS_PER_MINUTE).roundToInt()
    }

    private fun repeats(
        steps: List<WorkoutStep>,
        from: Int,
        size: Int,
    ): Int {
        val block = steps.subList(from, from + size)
        var times = 1
        while (from + (times + 1) * size <= steps.size &&
            steps.subList(from + times * size, from + (times + 1) * size) == block
        ) {
            times++
        }
        return times
    }
}
