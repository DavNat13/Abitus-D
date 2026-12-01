package com.abitusd.app.feature.cardio.domain

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * Weather during an activity: [t] seconds from the start, [c] temperature in Celsius, [h]
 * humidity in percent, [w] wind in m/s and [k] the WMO weather code (Open-Meteo).
 */
@Serializable
data class WeatherSample(
    val t: Int,
    val c: Double? = null,
    val h: Int? = null,
    val w: Double? = null,
    val k: Int? = null,
)

/** When to ask Open-Meteo: at the start, every 15 minutes (its current data step) and at the end. */
object WeatherSchedule {
    const val INTERVAL_MS = 15 * 60 * 1000L
    private const val MAX_SAMPLES = 40
    private val json = Json { ignoreUnknownKeys = true }

    fun due(
        lastAskedMs: Long?,
        nowMs: Long,
        intervalMs: Long = INTERVAL_MS,
    ): Boolean = lastAskedMs == null || nowMs - lastAskedMs >= intervalMs

    fun decode(text: String): List<WeatherSample> =
        runCatching {
            json.decodeFromString<List<WeatherSample>>(text)
        }.getOrDefault(emptyList())

    /** Adds a sample keeping time order, one per second offset and at most 40 (10 hours). */
    fun append(
        text: String,
        sample: WeatherSample,
    ): String {
        val list = (decode(text).filter { it.t != sample.t } + sample).sortedBy { it.t }.takeLast(MAX_SAMPLES)
        return json.encodeToString(list)
    }
}
