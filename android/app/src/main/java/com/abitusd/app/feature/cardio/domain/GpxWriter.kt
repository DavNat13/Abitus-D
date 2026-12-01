package com.abitusd.app.feature.cardio.domain

import java.time.Instant
import java.util.Locale

/**
 * GPX 1.1 track (topografix.com/GPX/1/1) from the simplified route. The fixes are deleted after
 * an activity, so each point's time is estimated from the profile (moving time every 100 m) by
 * its distance along the route; decided at the start of phase 7c (02o).
 */
object GpxWriter {
    private const val MS_PER_S = 1000.0

    fun write(
        name: String,
        startedAtMs: Long,
        route: List<Pair<Double, Double>>,
        profile: List<ProfilePoint>,
    ): String {
        val sb = StringBuilder()
        sb.append("""<?xml version="1.0" encoding="UTF-8"?>""").append('\n')
        sb.append("""<gpx version="1.1" creator="Abitus-D" xmlns="http://www.topografix.com/GPX/1/1">""").append('\n')
        sb.append("<trk><name>").append(escape(name)).append("</name><trkseg>\n")
        var along = 0.0
        route.forEachIndexed { i, (lat, lon) ->
            if (i > 0) along += GeoMath.distanceM(route[i - 1].first, route[i - 1].second, lat, lon)
            val time = Instant.ofEpochMilli(startedAtMs + (secondsAt(profile, along) * MS_PER_S).toLong())
            sb.append(
                String.format(Locale.ROOT, """<trkpt lat="%.6f" lon="%.6f"><time>%s</time></trkpt>""", lat, lon, time),
            )
            sb.append('\n')
        }
        sb.append("</trkseg></trk></gpx>\n")
        return sb.toString()
    }

    /** Moving seconds at a distance, interpolated in the profile (0 without profile). */
    fun secondsAt(
        profile: List<ProfilePoint>,
        meters: Double,
    ): Double {
        val next = profile.indexOfFirst { it.m >= meters }
        return when {
            profile.isEmpty() -> {
                0.0
            }

            next == 0 -> {
                profile[0].s
            }

            next < 0 -> {
                profile.last().s
            }

            else -> {
                val a = profile[next - 1]
                val b = profile[next]
                a.s + (b.s - a.s) * (meters - a.m) / (b.m - a.m)
            }
        }
    }

    private fun escape(text: String) =
        text
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
}
