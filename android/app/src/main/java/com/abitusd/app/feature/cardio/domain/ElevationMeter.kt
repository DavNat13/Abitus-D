package com.abitusd.app.feature.cardio.domain

/** Altitude changes below this are GPS noise (hysteresis). */
private const val THRESHOLD_M = 3.0

/** Accumulated climb and descent, fed one altitude at a time. */
class ElevationMeter {
    private var anchor: Double? = null
    var gainM = 0.0
        private set
    var lossM = 0.0
        private set

    /** Last altitude read, or null while the device has not reported any. */
    var altitudeM: Double? = null
        private set

    fun add(altitude: Double?) {
        altitude ?: return
        altitudeM = altitude
        val from = anchor ?: altitude.also { anchor = it }
        val diff = altitude - from
        if (diff >= THRESHOLD_M) {
            gainM += diff
            anchor = altitude
        } else if (diff <= -THRESHOLD_M) {
            lossM -= diff
            anchor = altitude
        }
    }
}
