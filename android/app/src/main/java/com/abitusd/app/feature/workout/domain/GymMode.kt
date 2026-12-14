package com.abitusd.app.feature.workout.domain

/** Rules of the distraction free screen: which exercise is up and what one tap changes. */
object GymMode {
    private const val LOAD_STEP = 2.5
    private const val MAX_LOAD = 1000.0
    private const val MAX_REPS = 1000
    private const val SECONDS_STEP = 5
    private const val MAX_SECONDS = 86_400

    /** Ids are session exercises: the superset partner, else the one in hand, else the first left. */
    fun focus(
        order: List<String>,
        pending: Set<String>,
        last: String?,
        superset: String?,
    ): String? =
        superset?.takeIf { it in pending }
            ?: last?.takeIf { it in pending }
            ?: order.firstOrNull { it in pending }

    fun reps(
        value: Int?,
        direction: Int,
    ) = ((value ?: 0) + direction).coerceIn(0, MAX_REPS)

    fun load(
        value: Double?,
        direction: Int,
    ) = ((value ?: 0.0) + direction * LOAD_STEP).coerceIn(0.0, MAX_LOAD)

    fun seconds(
        value: Int?,
        direction: Int,
    ) = ((value ?: 0) + direction * SECONDS_STEP).coerceIn(0, MAX_SECONDS)
}
