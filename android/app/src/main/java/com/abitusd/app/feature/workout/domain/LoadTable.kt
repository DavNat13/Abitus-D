package com.abitusd.app.feature.workout.domain

import com.abitusd.app.feature.progress.domain.OneRepMax
import com.abitusd.app.feature.progress.domain.OneRmFormula
import kotlin.math.roundToInt

/** A load as a share of the one-rep maximum, rounded to what a barbell can hold. */
data class LoadShare(
    val percent: Int,
    val kg: Double,
)

/**
 * Percentage table and competition attempts from a one-rep maximum. The attempt shares are the
 * usual coaching guidance (safe opener, near-best second, new best third), only orientative.
 */
object LoadTable {
    private const val STEP_KG = 2.5
    private const val HUNDRED = 100.0
    private val TABLE = listOf(95, 90, 85, 80, 75, 70, 65, 60, 50)
    private val ATTEMPTS = listOf(91, 96, 102)

    /** The maximum itself for one repetition, else estimated (Epley); null outside 1 to 10. */
    fun oneRm(
        kg: Double,
        reps: Int,
    ): Double? = if (reps == 1 && kg > 0.0) kg else OneRepMax.estimate(kg, reps, OneRmFormula.EPLEY)

    fun table(oneRmKg: Double): List<LoadShare> = TABLE.map { share(oneRmKg, it) }

    fun attempts(oneRmKg: Double): List<LoadShare> = ATTEMPTS.map { share(oneRmKg, it) }

    private fun share(
        oneRmKg: Double,
        percent: Int,
    ) = LoadShare(percent, (oneRmKg * percent / HUNDRED / STEP_KG).roundToInt() * STEP_KG)
}
