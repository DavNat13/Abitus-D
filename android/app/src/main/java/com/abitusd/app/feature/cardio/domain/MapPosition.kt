package com.abitusd.app.feature.cardio.domain

/** What the map shows before starting: the GPS fix, or meanwhile the rough network position. */
object MapPosition {
    fun of(
        gps: GeoPoint?,
        rough: GeoPoint?,
    ): GeoPoint? = gps ?: rough
}

/** Seconds counted before recording; 0 starts at once. */
object CountdownChoice {
    val SECONDS = listOf(0, 3, 10)
    const val DEFAULT = 3

    fun of(stored: Int): Int = stored.takeIf { it in SECONDS } ?: DEFAULT
}
