package com.abitusd.app.feature.cardio.domain.plan

import com.abitusd.app.feature.cardio.domain.RacePredictor
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Training paces (s per km) from the 5 km pace. The factors are our own reference values, not a
 * published table (PENDIENTE de revisión humana). Race times use Riegel (1981); beyond the half
 * marathon the exponent is raised because it predicts too fast there (Vickers, Vertosick 2016).
 */
class PlanPaces(
    private val fiveK: Int,
) {
    val easy = factor(EASY)
    val long = factor(LONG)
    val tempo = factor(TEMPO)
    val interval = factor(INTERVAL)

    fun raceSeconds(meters: Double): Double {
        val exponent = if (meters > LONG_M) LONG_EXPONENT else RacePredictor.RIEGEL_EXPONENT
        return fiveK * FIVE_KM * (meters / (FIVE_KM * 1000)).pow(exponent)
    }

    fun race(meters: Double): Int = (raceSeconds(meters) / (meters / 1000)).roundToInt()

    private fun factor(by: Double) = (fiveK * by).roundToInt()

    companion object {
        /** Walking pace, for the minutes of warm up, breaks and cool down. */
        const val WALK = 660
        private const val EASY = 1.28
        private const val LONG = 1.30
        private const val TEMPO = 1.07
        private const val INTERVAL = 0.98
        private const val FIVE_KM = 5.0
        private const val LONG_M = 21_100.0
        private const val LONG_EXPONENT = 1.08

        /** Without a mark: an assumed 5 km pace for the declared level. */
        fun assumed(level: String?) =
            when (level) {
                "advanced" -> 315
                "intermediate" -> 375
                else -> 450
            }

        fun fiveKPace(
            meters: Double,
            seconds: Double,
        ): Int =
            (RacePredictor.riegel(meters, seconds, FIVE_KM * 1000) / FIVE_KM)
                .roundToInt()
                .coerceIn(PlanSpec.PACE)
    }
}
