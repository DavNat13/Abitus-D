package com.abitusd.app.feature.cardio.domain

import kotlin.math.sqrt

/** Fastest time over a standard distance across all runs, with the activity it came from. */
data class RunRecord(
    val distanceM: Double,
    val seconds: Double,
    val sessionId: String,
    val startedAt: Long,
)

object RunningRecords {
    /** Best time per standard distance from each run's stored best efforts (11c Récords). */
    fun records(rows: List<Triple<String, Long, String>>): List<RunRecord> =
        rows
            .flatMap { (id, at, json) -> CardioSummaries.decode(json).map { RunRecord(it.m, it.s, id, at) } }
            .groupBy { it.distanceM }
            .mapNotNull { (_, list) -> list.minByOrNull { it.seconds } }
            .sortedBy { it.distanceM }

    /**
     * Pace consistency (11d): coefficient of variation of the full splits' pace, in percent.
     * Lower is steadier; null with fewer than two full splits.
     */
    fun consistencyPct(splits: List<MetersSeconds>): Double? {
        val full = splits.filter { it.m >= FULL_SPLIT_M && it.s > 0 }.map { it.s * CardioSummaries.KM / it.m }
        if (full.size < 2) return null
        val mean = full.average()
        val sd = sqrt(full.sumOf { (it - mean) * (it - mean) } / full.size)
        return sd / mean * PERCENT
    }

    private const val FULL_SPLIT_M = 999.0
    private const val PERCENT = 100.0
}
