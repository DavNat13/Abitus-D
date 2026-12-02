package com.abitusd.app.feature.cardio.domain

import java.time.LocalDate
import kotlin.math.exp

/** Fitness (chronic load), fatigue (acute load) and form of one day, in sRPE units. */
data class FitnessDay(
    val date: LocalDate,
    val fitness: Double,
    val fatigue: Double,
) {
    val form: Double get() = fitness - fatigue
}

/**
 * Fitness, fatigue and form without heart rate (11g B1): impulse-response model of Banister,
 * E. W. et al. (1975), Aust J Sports Med 7, 57-61, as exponentially weighted moving averages of
 * the daily session load (sRPE, Foster et al. 2001) with the usual 42 and 7 day time constants.
 */
object FitnessModel {
    const val FITNESS_DAYS = 42.0
    const val FATIGUE_DAYS = 7.0

    /** One value per day from [from] to [to]; days without sessions count as zero load. */
    fun series(
        dailyLoad: Map<LocalDate, Double>,
        from: LocalDate,
        to: LocalDate,
    ): List<FitnessDay> {
        val kFit = 1 - exp(-1 / FITNESS_DAYS)
        val kFat = 1 - exp(-1 / FATIGUE_DAYS)
        val out = mutableListOf<FitnessDay>()
        var fit = 0.0
        var fat = 0.0
        var day = from
        while (!day.isAfter(to)) {
            val load = dailyLoad[day] ?: 0.0
            fit += (load - fit) * kFit
            fat += (load - fat) * kFat
            out += FitnessDay(day, fit, fat)
            day = day.plusDays(1)
        }
        return out
    }
}
