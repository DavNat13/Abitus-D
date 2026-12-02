package com.abitusd.app.feature.cardio.domain

import kotlin.math.roundToInt

/** One heart rate reading: epoch ms and beats per minute. */
data class HrSample(
    val timeMs: Long,
    val bpm: Int,
)

/** Average, maximum and seconds per zone of an activity. */
data class HrSummary(
    val avg: Int,
    val max: Int,
    val zoneSeconds: List<Int>,
)

/**
 * Heart rate from Health Connect (11c, 11f): five zones by percent of the maximum heart rate (50-60,
 * 60-70, 70-80, 80-90 and 90-100 %, the usual 5-zone model; zone limits PENDIENTE de revisión
 * humana). Maximum estimated with Tanaka, H. et al. (2001), Age-predicted maximal heart rate
 * revisited, J Am Coll Cardiol 37(1), 153-156: 208 - 0.7 x age, about +-10 bpm for one person.
 */
object HeartZones {
    val LOWER_SHARES = listOf(0.5, 0.6, 0.7, 0.8, 0.9)
    const val ESTIMATE_MARGIN = 10
    private const val TANAKA_BASE = 208.0
    private const val TANAKA_SLOPE = 0.7
    private const val MAX_GAP_MS = 30_000L
    private const val MS_PER_S = 1000L

    fun tanaka(age: Int): Int = (TANAKA_BASE - TANAKA_SLOPE * age).roundToInt()

    /** Zone index 0..4 of a bpm, or null below 50 % of the maximum. */
    fun zoneOf(
        bpm: Int,
        maxHr: Int,
    ): Int? = LOWER_SHARES.indexOfLast { bpm >= it * maxHr }.takeIf { it >= 0 }

    /**
     * Summary of the samples: each sample counts until the next one (gaps over 30 s count 30 s,
     * so a watch that paused recording does not fill the zones).
     */
    fun summarize(
        samples: List<HrSample>,
        maxHr: Int,
    ): HrSummary? {
        val sorted = samples.sortedBy { it.timeMs }
        if (sorted.isEmpty()) return null
        val zones = IntArray(LOWER_SHARES.size)
        sorted.zipWithNext().forEach { (a, b) ->
            val seconds = (minOf(b.timeMs - a.timeMs, MAX_GAP_MS) / MS_PER_S).toInt()
            zoneOf(a.bpm, maxHr)?.let { zones[it] += seconds }
        }
        return HrSummary(sorted.map { it.bpm }.average().roundToInt(), sorted.maxOf { it.bpm }, zones.toList())
    }
}
