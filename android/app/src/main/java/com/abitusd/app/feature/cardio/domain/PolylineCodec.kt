package com.abitusd.app.feature.cardio.domain

import kotlin.math.roundToLong

/**
 * Encoded polyline algorithm format (Google Maps Platform documentation), precision 1e-5
 * degrees (about 1.1 m). Only latitude and longitude; times are not kept.
 */
object PolylineCodec {
    private const val FACTOR = 1e5
    private const val CHUNK = 0x20
    private const val MASK = 0x1f
    private const val OFFSET = 63
    private const val SHIFT = 5

    fun encode(points: List<Pair<Double, Double>>): String {
        val out = StringBuilder()
        var lastLat = 0L
        var lastLon = 0L
        for ((lat, lon) in points) {
            val la = (lat * FACTOR).roundToLong()
            val lo = (lon * FACTOR).roundToLong()
            encodeValue(la - lastLat, out)
            encodeValue(lo - lastLon, out)
            lastLat = la
            lastLon = lo
        }
        return out.toString()
    }

    fun decode(encoded: String): List<Pair<Double, Double>> {
        val out = mutableListOf<Pair<Double, Double>>()
        var index = 0
        var lat = 0L
        var lon = 0L
        while (index < encoded.length) {
            val (dLat, next) = decodeValue(encoded, index)
            val (dLon, after) = decodeValue(encoded, next)
            lat += dLat
            lon += dLon
            index = after
            out += lat / FACTOR to lon / FACTOR
        }
        return out
    }

    private fun encodeValue(
        value: Long,
        out: StringBuilder,
    ) {
        var v = if (value < 0) (value shl 1).inv() else value shl 1
        while (v >= CHUNK) {
            out.append(((CHUNK or (v and MASK.toLong()).toInt()) + OFFSET).toChar())
            v = v shr SHIFT
        }
        out.append((v + OFFSET).toInt().toChar())
    }

    private fun decodeValue(
        s: String,
        start: Int,
    ): Pair<Long, Int> {
        var result = 0L
        var shift = 0
        var index = start
        var b: Int
        do {
            b = s[index++].code - OFFSET
            result = result or ((b and MASK).toLong() shl shift)
            shift += SHIFT
        } while (b >= CHUNK)
        val value = if (result and 1L != 0L) (result shr 1).inv() else result shr 1
        return value to index
    }
}
