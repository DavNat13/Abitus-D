package com.abitusd.app.feature.cardio.data

import com.abitusd.app.core.database.cardio.GpsPointEntity
import com.abitusd.app.feature.cardio.domain.GeoPoint

/** Stored fix to domain fix and back; the pause flags travel with the point. */
internal fun GpsPointEntity.toGeo() = GeoPoint(timeMs, lat, lon, altitudeM, accuracyM, paused, autoPaused)

internal fun GeoPoint.toEntity(sessionExerciseId: String) =
    GpsPointEntity(
        sessionExerciseId = sessionExerciseId,
        timeMs = timeMs,
        lat = lat,
        lon = lon,
        altitudeM = altitudeM,
        accuracyM = accuracyM,
        paused = paused,
        autoPaused = autoPaused,
    )
