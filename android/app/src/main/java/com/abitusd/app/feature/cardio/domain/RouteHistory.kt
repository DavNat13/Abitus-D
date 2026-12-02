package com.abitusd.app.feature.cardio.domain

/** One past activity reduced to what route matching and predictions need. */
data class PastRoute(
    val sessionId: String,
    val startedAt: Long,
    val distanceM: Double,
    val movingS: Int,
    val start: Pair<Double, Double>?,
    val end: Pair<Double, Double>?,
    val bestEfforts: String,
)

/**
 * Same route over time and predictions over time (11g B3, B6). Two activities share a route when
 * they start and end within 150 m of each other and their distances differ by less than 5 %.
 */
object RouteHistory {
    const val NEAR_M = 150.0
    const val DISTANCE_SHARE = 0.05
    private const val FIVE_K_M = 5000.0

    fun sameRoute(
        target: PastRoute,
        others: List<PastRoute>,
    ): List<PastRoute> =
        others
            .filter { o -> o.sessionId == target.sessionId || matches(target, o) }
            .sortedBy { it.startedAt }

    private fun matches(
        a: PastRoute,
        b: PastRoute,
    ): Boolean {
        val near = { p: Pair<Double, Double>?, q: Pair<Double, Double>? ->
            p != null && q != null && GeoMath.distanceM(p.first, p.second, q.first, q.second) <= NEAR_M
        }
        val longest = maxOf(a.distanceM, b.distanceM).takeIf { it > 0 } ?: return false
        return near(a.start, b.start) && near(a.end, b.end) &&
            kotlin.math.abs(a.distanceM - b.distanceM) / longest < DISTANCE_SHARE
    }

    /**
     * Predicted 5 km time after each run, using the records known up to that run (Riegel), so the
     * line shows how the prediction moved. Runs that do not change the records are skipped.
     */
    fun fiveKOverTime(runs: List<PastRoute>): List<Pair<Long, Double>> {
        val sorted = runs.sortedBy { it.startedAt }
        val out = mutableListOf<Pair<Long, Double>>()
        sorted.forEachIndexed { i, run ->
            val known = sorted.take(i + 1).map { Triple(it.sessionId, it.startedAt, it.bestEfforts) }
            val p = RacePredictor.predict(RunningRecords.records(known)).firstOrNull { it.first == FIVE_K_M }?.second
            if (p != null && (out.isEmpty() || p != out.last().second)) out += run.startedAt to p
        }
        return out
    }
}
