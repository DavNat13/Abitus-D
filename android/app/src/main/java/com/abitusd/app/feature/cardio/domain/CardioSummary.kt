package com.abitusd.app.feature.cardio.domain

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** Split or best effort on the wire: meters and seconds, both rounded to 0.1. */
@Serializable
data class MetersSeconds(
    val m: Double,
    val s: Double,
)

/** Everything stored for a finished GPS activity; the raw points can be deleted after this. */
data class CardioSummary(
    val totals: TrackTotals,
    val avgPaceSPerKm: Double?,
    val polyline: String,
    val pointsCount: Int,
    val splitsJson: String,
    val bestEffortsJson: String,
    val profileJson: String,
)

object CardioSummaries {
    private val json = Json { ignoreUnknownKeys = true }
    private const val TENTHS = 10.0

    /**
     * Summarizes the stored fixes (already filtered while recording). Splits are always by km
     * so a later change to miles never alters saved data; miles are derived when shown.
     */
    fun summarize(
        points: List<GeoPoint>,
        activity: CardioActivity,
        toleranceM: Double = RouteSimplifier.DEFAULT_TOLERANCE_M,
    ): CardioSummary {
        val totals = TrackMetrics.totals(points, activity.stopSpeedMps)
        val progress = TrackMetrics.progress(points, activity.stopSpeedMps)
        val route = RouteSimplifier.simplify(points, toleranceM)
        val splits = SplitsAndEfforts.splits(progress, KM).map { MetersSeconds(round(it.distanceM), round(it.seconds)) }
        val efforts = SplitsAndEfforts.bestEfforts(progress).map { MetersSeconds(it.distanceM, round(it.seconds)) }
        return CardioSummary(
            totals = totals.copy(distanceM = round(totals.distanceM)),
            avgPaceSPerKm = TrackMetrics.paceSPerKm(totals.distanceM, totals.movingS.toDouble())?.let(::round),
            polyline = PolylineCodec.encode(route.map { it.lat to it.lon }),
            pointsCount = route.size,
            splitsJson = json.encodeToString(splits),
            bestEffortsJson = json.encodeToString(efforts),
            profileJson = json.encodeToString(ActivityProfile.build(points, progress)),
        )
    }

    fun decodeProfile(text: String): List<ProfilePoint> =
        runCatching { json.decodeFromString<List<ProfilePoint>>(text) }.getOrDefault(emptyList())

    fun decode(text: String): List<MetersSeconds> =
        runCatching {
            json.decodeFromString<List<MetersSeconds>>(text)
        }.getOrDefault(emptyList())

    /** Splits in another unit, rebuilt from the km splits by linear interpolation of time. */
    fun splitsIn(
        kmSplits: List<MetersSeconds>,
        unitM: Double,
    ): List<Split> {
        var d = 0.0
        var t = 0.0
        val progress = mutableListOf(Progress(0.0, 0.0))
        kmSplits.forEach {
            d += it.m
            t += it.s
            progress += Progress(d, t)
        }
        return if (unitM == KM) {
            kmSplits.mapIndexed { i, s -> Split(i + 1, s.m, s.s) }
        } else {
            SplitsAndEfforts.splits(progress, unitM)
        }
    }

    private fun round(v: Double) = Math.round(v * TENTHS) / TENTHS

    const val KM = 1000.0
}
