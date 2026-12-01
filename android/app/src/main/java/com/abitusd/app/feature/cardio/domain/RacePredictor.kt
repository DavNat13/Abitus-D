package com.abitusd.app.feature.cardio.domain

import kotlin.math.pow

/**
 * Race times and field tests with published formulas (11c, 11f):
 * - Riegel, P. S. (1981). Athletic records and human endurance. American Scientist 69(3), 285-290:
 *   T2 = T1 * (D2 / D1) ^ 1.06. Valid roughly from 1.5 km to the marathon.
 * - Cooper, K. H. (1968). A means of assessing maximal oxygen intake. JAMA 203(3), 201-204:
 *   VO2max (ml/kg/min) = (meters in 12 minutes - 504.9) / 44.73.
 * Paces derived from the prediction are race-pace references, not training zones; zone ranges
 * need a coaching source and stay PENDIENTE de revisión humana (03, regla 16).
 */
object RacePredictor {
    const val RIEGEL_EXPONENT = 1.06
    const val COOPER_SECONDS = 720
    const val MARATHON_M = 42_195.0
    val TARGETS_M = listOf(1000.0, 5000.0, 10_000.0, 21_097.5, MARATHON_M)
    private const val COOPER_OFFSET = 504.9
    private const val COOPER_SLOPE = 44.73
    private const val MIN_SOURCE_M = 1500.0

    fun riegel(
        knownM: Double,
        knownS: Double,
        targetM: Double,
    ): Double = knownS * (targetM / knownM).pow(RIEGEL_EXPONENT)

    /** Predictions from the longest record of at least 1.5 km (longer sources predict better). */
    fun predict(records: List<RunRecord>): List<Pair<Double, Double>> {
        val source = records.filter { it.distanceM >= MIN_SOURCE_M }.maxByOrNull { it.distanceM } ?: return emptyList()
        return TARGETS_M.map { it to riegel(source.distanceM, source.seconds, it) }
    }

    /** Estimated VO2max from the Cooper 12 minute test distance; null below the formula's range. */
    fun cooperVo2(meters: Double): Double? = ((meters - COOPER_OFFSET) / COOPER_SLOPE).takeIf { it > 0 }
}
