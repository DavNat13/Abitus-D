package com.abitusd.app.feature.progress.domain

/** How close the athlete is to the next progression of one exercise. */
data class SkillState(
    val best: Int,
    /** Sets of the last session that reached the mark. */
    val done: Int,
    val ready: Boolean,
)

/**
 * The next progression is only proposed when the last session shows it: three sets of 12 reps, or
 * of 30 seconds in holds. The marks are the app's own reference, not a training rule.
 */
object SkillStep {
    const val SETS = 3
    const val REPS = 12
    const val SECONDS = 30

    fun of(
        sets: List<WorkSet>,
        metric: Metric,
    ): SkillState {
        val value = { s: WorkSet -> (if (metric == Metric.DURATION) s.durationS else s.reps) ?: 0 }
        val mark = if (metric == Metric.DURATION) SECONDS else REPS
        val last = sets.maxByOrNull { it.at }?.sessionId
        val good = sets.filter { it.sessionId == last && value(it) >= mark }
        // Left and right of the same set are one set: the weaker side decides.
        val sided = sets.any { it.sessionId == last && it.side != "both" }
        val done =
            if (sided) {
                val of = { side: String -> good.count { it.side == side } }
                of("both") + minOf(of("left"), of("right"))
            } else {
                good.size
            }
        return SkillState(sets.maxOfOrNull(value) ?: 0, done, done >= SETS)
    }
}
