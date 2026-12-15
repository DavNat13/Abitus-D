package com.abitusd.app.feature.workout.domain

import com.abitusd.app.core.database.planning.RoutineExerciseEntity
import kotlin.math.roundToInt

/**
 * Lighter loads after a pause. Strength holds for about three weeks and then falls faster
 * (McMaster et al. 2013, pubmed 23529287); how much to take off is our own criterion.
 */
object ReturnPlan {
    private const val SHORT_PAUSE = 21L
    private const val LONG_PAUSE = 56L
    private const val SHORT_CUT = 10
    private const val LONG_CUT = 20
    private const val STEP_KG = 2.5
    private const val HUNDRED = 100.0

    /** Light loads move in smaller steps, so the cut stays close to the percent announced. */
    private fun step(kg: Double) =
        when {
            kg < LIGHT_KG -> LIGHT_STEP_KG
            kg < MEDIUM_KG -> MEDIUM_STEP_KG
            else -> STEP_KG
        }

    private const val LIGHT_KG = 10.0
    private const val MEDIUM_KG = 20.0
    private const val LIGHT_STEP_KG = 0.5
    private const val MEDIUM_STEP_KG = 1.0

    /** Percent to take off after [days] without training these exercises; null is never trained. */
    fun cut(days: Long?): Int =
        when {
            days == null || days < SHORT_PAUSE -> 0
            days < LONG_PAUSE -> SHORT_CUT
            else -> LONG_CUT
        }

    fun apply(
        planned: List<RoutineExerciseEntity>,
        percent: Int,
    ): List<RoutineExerciseEntity> =
        planned.map { e ->
            val load = e.targetLoadKg?.takeIf { percent > 0 && it >= STEP_KG }
            val lighter = load?.let { (it * (1 - percent / HUNDRED) / step(it)).roundToInt() * step(it) }
            if (lighter == null) e else e.copy(targetLoadKg = lighter.coerceAtLeast(STEP_KG))
        }
}
