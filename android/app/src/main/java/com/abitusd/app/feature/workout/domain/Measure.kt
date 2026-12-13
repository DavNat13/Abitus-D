package com.abitusd.app.feature.workout.domain

/**
 * One datum a set can record. The exercise type only proposes them: the athlete chooses any
 * combination per routine (19h). The order here is the order on screen.
 */
enum class Measure(
    val key: String,
) {
    REPS("reps"),
    DURATION("duration"),
    DISTANCE("distance"),
    LOAD("load"),
    TEMPO("tempo"),
    HEIGHT("height"),
    CALORIES("calories"),
    SPEED("speed"),
    PACE("pace"),
    INCLINE("incline"),
    RPE("rpe"),
    RIR("rir"),
}

/** The measures of a planned or performed exercise, stored as comma-separated keys. */
object Measures {
    /** The stored choice, or the proposal of the catalog [metricType] when nothing is stored. */
    fun of(
        stored: String,
        metricType: String?,
    ): Set<Measure> {
        val keys = stored.split(',').toSet()
        val chosen = Measure.entries.filter { it.key in keys }.toSet()
        return chosen.ifEmpty { defaults(metricType) }
    }

    fun encode(measures: Set<Measure>): String = Measure.entries.filter { it in measures }.joinToString(",") { it.key }

    fun defaults(metricType: String?): Set<Measure> =
        when (metricType) {
            "bodyweight_reps" -> setOf(Measure.REPS, Measure.RPE, Measure.RIR)
            "duration" -> setOf(Measure.DURATION, Measure.RPE)
            "distance_duration", "swim_laps" -> setOf(Measure.DURATION, Measure.DISTANCE, Measure.RPE)
            "plyo" -> setOf(Measure.REPS, Measure.RPE)
            else -> setOf(Measure.REPS, Measure.LOAD, Measure.RPE, Measure.RIR)
        }
}
