package com.abitusd.app.feature.cardio.domain

/** One split: its index from 1, the meters covered and the moving seconds it took. */
data class Split(
    val index: Int,
    val distanceM: Double,
    val seconds: Double,
)

/** Fastest moving time over a standard distance inside one activity. */
data class BestEffort(
    val distanceM: Double,
    val seconds: Double,
)

object SplitsAndEfforts {
    /** 400 m, 1 km, 1 and 2 miles, 5, 10, 15 and 20 km, half and full marathon (World Athletics). */
    val EFFORT_DISTANCES_M =
        listOf(400.0, 1000.0, 1609.344, 3218.688, 5000.0, 10_000.0, 15_000.0, 20_000.0, 21_097.5, 42_195.0)
    private const val MIN_PARTIAL_M = 50.0

    /** Splits every [unitM] meters (1000 or 1609.344); the last one may be partial. */
    fun splits(
        progress: List<Progress>,
        unitM: Double,
    ): List<Split> {
        val total = progress.lastOrNull()?.distanceM ?: return emptyList()
        val out = mutableListOf<Split>()
        var lastTime = 0.0
        var mark = unitM
        while (mark <= total) {
            val t = timeAt(progress, mark)
            out += Split(out.size + 1, unitM, t - lastTime)
            lastTime = t
            mark += unitM
        }
        val rest = total - (mark - unitM)
        if (rest >= MIN_PARTIAL_M) out += Split(out.size + 1, rest, progress.last().movingS - lastTime)
        return out
    }

    /** Best moving time for each standard distance the activity covers. */
    fun bestEfforts(progress: List<Progress>): List<BestEffort> {
        val total = progress.lastOrNull()?.distanceM ?: return emptyList()
        return EFFORT_DISTANCES_M.filter { it <= total }.map { target ->
            var best = Double.MAX_VALUE
            for (end in progress.indices) {
                val startDistance = progress[end].distanceM - target
                if (startDistance < 0) continue
                val seconds = progress[end].movingS - timeAt(progress, startDistance)
                if (seconds < best) best = seconds
            }
            BestEffort(target, best)
        }
    }

    /** Moving time when the cumulative distance reaches [distanceM], interpolated linearly. */
    fun timeAt(
        progress: List<Progress>,
        distanceM: Double,
    ): Double {
        var lo = 0
        var hi = progress.lastIndex
        while (lo < hi) {
            val mid = (lo + hi) / 2
            if (progress[mid].distanceM < distanceM) lo = mid + 1 else hi = mid
        }
        if (lo == 0) return progress[0].movingS
        val a = progress[lo - 1]
        val b = progress[lo]
        val span = b.distanceM - a.distanceM
        return if (span <= 0) b.movingS else a.movingS + (b.movingS - a.movingS) * (distanceM - a.distanceM) / span
    }
}
