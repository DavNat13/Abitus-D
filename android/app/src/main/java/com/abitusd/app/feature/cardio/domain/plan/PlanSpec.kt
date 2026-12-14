package com.abitusd.app.feature.cardio.domain.plan

/**
 * The answers a running plan is built from. A session key carries all of them plus week and
 * session, so any device rebuilds the same steps from the calendar row. The "p1" prefix is the
 * generator version: once released, a change of the numbers must use a new one.
 */
data class PlanSpec(
    /** Goal code in km; 21 is the half marathon and 42 the marathon. */
    val distance: Int,
    val improve: Boolean,
    val continuousMin: Int,
    val days: Int,
    val gentle: Boolean,
    /** Reference pace in seconds per km over 5 km. */
    val pace: Int,
) {
    fun key(
        week: Int,
        session: Int,
    ) = listOf(
        VERSION,
        distance,
        if (improve) "i" else "f",
        continuousMin,
        days,
        if (gentle) "g" else "n",
        pace,
        week,
        session,
    ).joinToString(".")

    companion object {
        const val VERSION = "p1"
        val DISTANCES = listOf(1, 2, 3, 5, 6, 7, 8, 10, 12, 15, 18, 21, 42)
        val DAYS = 2..5
        val CONTINUOUS_MIN = 0..180
        val PACE = 150..900
        private const val HALF_M = 21_097.5
        private const val MARATHON_M = 42_195.0
        private const val LONG_GOAL = 15
        private const val PARTS = 9

        fun meters(distance: Int): Double =
            when (distance) {
                21 -> HALF_M
                42 -> MARATHON_M
                else -> distance * 1000.0
            }

        /** Long goals need three runs a week. */
        fun minDays(distance: Int) = if (distance >= LONG_GOAL) 3 else DAYS.first

        /** Spec, week and session of a key, or null when it is not a valid plan key. */
        fun parse(key: String): Triple<PlanSpec, Int, Int>? {
            val p = key.split('.')
            if (p.size != PARTS || p[0] != VERSION) return null
            val distance = p[1].toIntOrNull()?.takeIf { it in DISTANCES }
            val minutes = p[3].toIntOrNull()?.takeIf { it in CONTINUOUS_MIN }
            val days = p[4].toIntOrNull()?.takeIf { it in DAYS }
            val pace = p[6].toIntOrNull()?.takeIf { it in PACE }
            val week = p[7].toIntOrNull()
            val session = p[8].toIntOrNull()
            if (distance == null || minutes == null || days == null || pace == null) return null
            if (week == null || session == null) return null
            return Triple(PlanSpec(distance, p[2] == "i", minutes, days, p[5] == "g", pace), week, session)
        }
    }
}
