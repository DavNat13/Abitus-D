package com.abitusd.app.feature.workout.domain

/** Two published field estimates. Both are orientative, not a laboratory measure. */
object SportCalculators {
    private const val GRAVITY = 9.81
    private const val MAX_FLIGHT_MS = 1500
    private const val MS = 1000.0
    private const val SHORT_M = 200.0
    private const val LONG_M = 400.0
    private const val PER = 100.0

    /** Bosco, Luhtanen and Komi (1983): h = g t^2 / 8, with [flightMs] the time in the air. */
    fun jumpHeightM(flightMs: Int?): Double? {
        if (flightMs == null || flightMs !in 1..MAX_FLIGHT_MS) return null
        val t = flightMs / MS
        return GRAVITY * t * t / 8
    }

    /**
     * Critical swim speed (Wakayoshi and others, 1992) from all-out 200 m and 400 m times, given
     * back as seconds per 100 m. Null when the longer trial was not slower per metre.
     */
    fun swimPacePer100(
        seconds200: Int?,
        seconds400: Int?,
    ): Double? {
        if (seconds200 == null || seconds400 == null || seconds200 <= 0) return null
        if (seconds400 <= seconds200 * 2) return null
        return (seconds400 - seconds200) / ((LONG_M - SHORT_M) / PER)
    }
}
