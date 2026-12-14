package com.abitusd.app.feature.cardio.domain.plan

/** Whether the longest run of a plan gets close enough to the race to be a safe preparation. */
enum class PlanReach {
    OK,

    /** Offered with a warning: the last stretch of the race was never run in training. */
    SHORT,

    /** Not offered: less than half of the race would have been run. */
    TOO_SHORT,
    ;

    companion object {
        private const val LONG_GOAL = 15
        private const val WARN_BELOW = 0.7
        private const val REFUSE_BELOW = 0.5

        fun of(spec: PlanSpec): PlanReach {
            if (spec.distance < LONG_GOAL) return OK
            val km = PlanSpec.meters(spec.distance) / 1000
            val share = PlanShape.peak(spec, PlanPaces(spec.pace).long) / km
            return when {
                share < REFUSE_BELOW -> TOO_SHORT
                share < WARN_BELOW -> SHORT
                else -> OK
            }
        }
    }
}
