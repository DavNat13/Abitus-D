package com.abitusd.app.feature.cardio.domain

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** One pool length: seconds and stroke key (freestyle, backstroke, breaststroke, butterfly, individual_medley). */
@Serializable
data class SwimLap(
    val s: Double,
    val k: String,
)

/** Swim set (11c Series de natación): [reps] x [repM] meters, starting every [sendOffS] seconds. */
@Serializable
data class SwimSet(
    val reps: Int,
    val repM: Double,
    val sendOffS: Int,
)

/** Where the swimmer is in the set: repetition from 1, meters left in it and seconds to the next start. */
data class SetStatus(
    val rep: Int,
    val leftM: Double,
    val nextStartS: Long,
    val done: Boolean,
)

/** Totals of a pool swim. Distance in m, times in s; pace per 100 m or per 100 yd. */
data class PoolTotals(
    val laps: Int,
    val distanceM: Double,
    val swimS: Double,
    val pacePer100M: Double?,
)

/**
 * Pool swimming (11c, 09c): GPS does not work indoors, so the swimmer taps once per length. The
 * pool length is fixed (25 m, 50 m, 25 yd = 22.86 m or custom); distance = lengths x pool length.
 * Swolf and strokes per length are not estimated (only from a watch, 09c).
 */
object PoolSwim {
    const val YARD_POOL_M = 22.86
    val POOL_LENGTHS_M = listOf(25.0, 50.0, YARD_POOL_M)
    val STROKES = listOf("freestyle", "backstroke", "breaststroke", "butterfly", "individual_medley")
    val EQUIPMENT = listOf("pull_buoy", "paddles", "fins", "kickboard")
    private const val HUNDRED = 100.0
    private val json = Json { ignoreUnknownKeys = true }

    fun totals(
        laps: List<SwimLap>,
        poolM: Double,
    ): PoolTotals {
        val distance = laps.size * poolM
        val swim = laps.sumOf { it.s }
        return PoolTotals(laps.size, distance, swim, if (distance > 0) swim * HUNDRED / distance else null)
    }

    /** Pace per 100 of the unit shown: meters, or yards when [perYards] (100 yd = 91.44 m). */
    fun pacePer100(
        pacePer100M: Double,
        perYards: Boolean,
    ): Double = if (perYards) pacePer100M * YARD_100_M / HUNDRED else pacePer100M

    /** Most swum stroke, used for the catalog exercise of the session. */
    fun mainStroke(laps: List<SwimLap>): String =
        laps
            .groupBy { it.k }
            .maxByOrNull { it.value.size }
            ?.key ?: STROKES.first()

    fun encode(laps: List<SwimLap>): String = json.encodeToString(laps)

    fun decode(text: String): List<SwimLap> =
        runCatching {
            json.decodeFromString<List<SwimLap>>(text)
        }.getOrDefault(emptyList())

    private const val YARD_100_M = 91.44
    private const val MS = 1000L

    /** Saved sets offered when starting: 8 x 100 every 2:00, 4 x 200 every 4:00, 10 x 50 every 1:00. */
    val SETS = listOf(SwimSet(8, 100.0, 120), SwimSet(4, 200.0, 240), SwimSet(10, 50.0, 60))

    /** Status of a set from the distance swum and the time since the start (send-offs are fixed). */
    fun setStatus(
        set: SwimSet,
        distanceM: Double,
        elapsedMs: Long,
    ): SetStatus {
        val rep = (distanceM / set.repM).toInt()
        val done = rep >= set.reps
        val nextStart = (minOf(rep, set.reps - 1) + 1) * set.sendOffS * MS - elapsedMs
        return SetStatus(
            minOf(rep + 1, set.reps),
            set.repM - distanceM % set.repM,
            (nextStart / MS).coerceAtLeast(0),
            done,
        )
    }
}
