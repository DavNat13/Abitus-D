package com.abitusd.app.feature.cardio.domain

private const val GOOD_ACCURACY_M = 25f

/** How usable the GPS is before starting, from the accuracy radius of the last fix. */
enum class GpsSignal {
    SEARCHING,
    WEAK,
    GOOD,
    ;

    companion object {
        fun of(accuracyM: Float?): GpsSignal =
            when {
                accuracyM == null -> SEARCHING
                accuracyM <= GOOD_ACCURACY_M -> GOOD
                else -> WEAK
            }
    }
}
