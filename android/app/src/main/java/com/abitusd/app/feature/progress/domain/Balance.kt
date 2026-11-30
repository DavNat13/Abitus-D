package com.abitusd.app.feature.progress.domain

/** Two sides of a balance in weekly sets; [alert] when one side exceeds the other by the ratio. */
data class BalancePair(
    val kind: BalanceKind,
    val left: Double,
    val right: Double,
    val alert: Boolean,
)

enum class BalanceKind { PUSH_PULL, UPPER_LOWER, CHEST_BACK, QUADS_HAMSTRINGS }

/**
 * Balance between muscle groups (phase 6b) from weekly sets per catalog muscle slug. A pair is
 * flagged as an orientation, not a prescription, when one side has more than [RATIO] times the
 * other and the pair adds at least [MIN_SETS] sets, so a light week raises no alarm.
 */
object Balance {
    const val RATIO = 1.5
    const val MIN_SETS = 6.0

    private val push = setOf("chest", "deltoid_anterior", "deltoid_lateral", "triceps")
    private val pull = setOf("lats", "rhomboids", "traps_middle_lower", "deltoid_posterior", "biceps")
    private val lower = setOf("quadriceps", "hamstrings", "glutes", "adductors", "calves", "tibialis_anterior")
    private val upper =
        push + pull + setOf("traps_upper", "forearm_flexors", "forearm_extensors")
    private val back = setOf("lats", "rhomboids", "traps_middle_lower")

    fun pairs(perWeekBySlug: Map<String, Double>): List<BalancePair> {
        fun sum(group: Set<String>) = group.sumOf { perWeekBySlug[it] ?: 0.0 }
        return listOf(
            pair(BalanceKind.PUSH_PULL, sum(push), sum(pull)),
            pair(BalanceKind.UPPER_LOWER, sum(upper), sum(lower)),
            pair(BalanceKind.CHEST_BACK, sum(setOf("chest")), sum(back)),
            pair(BalanceKind.QUADS_HAMSTRINGS, sum(setOf("quadriceps")), sum(setOf("hamstrings"))),
        )
    }

    private fun pair(
        kind: BalanceKind,
        left: Double,
        right: Double,
    ): BalancePair {
        val big = maxOf(left, right)
        val small = minOf(left, right)
        val alert = left + right >= MIN_SETS && (small == 0.0 || big / small > RATIO)
        return BalancePair(kind, left, right, alert)
    }
}
