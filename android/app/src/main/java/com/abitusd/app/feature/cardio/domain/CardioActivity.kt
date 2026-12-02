package com.abitusd.app.feature.cardio.domain

/**
 * Activities with GPS or manual entry (phase 7). The top speed bounds the jump filter (12 m/s is
 * above the 100 m world record pace); below the stop speed the automatic pause starts. The
 * speeds are the table of this enum, one row per activity.
 */
@Suppress("MagicNumber")
enum class CardioActivity(
    val key: String,
    val usesGps: Boolean,
    val maxSpeedMps: Double,
    val stopSpeedMps: Double,
) {
    RUN("run", true, 12.0, 0.6),
    WALK("walk", true, 4.0, 0.3),
    HIKE("hike", true, 4.0, 0.25),
    RIDE("ride", true, 25.0, 1.5),
    SWIM("swim", true, 3.0, 0.2),
    ROW("row", false, 8.0, 0.0),
    FREE("free", false, 0.0, 0.0),
    MATCH("match", false, 0.0, 0.0),
    ;

    companion object {
        fun of(key: String): CardioActivity = entries.firstOrNull { it.key == key } ?: FREE
    }
}
